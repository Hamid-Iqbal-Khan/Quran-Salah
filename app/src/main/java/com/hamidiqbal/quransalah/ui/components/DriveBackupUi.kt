package com.hamidiqbal.quransalah.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.auth.api.identity.Identity
import com.hamidiqbal.quransalah.data.backup.DriveBackup
import com.hamidiqbal.quransalah.ui.theme.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DriveBlue = Color(0xFF1A73E8)

/**
 * Returns a function that gets a Google Drive token, showing Google's permission screen when needed,
 * then runs [onToken] with it.
 */
@Composable
fun rememberDriveAccess(scope: CoroutineScope, onError: (String) -> Unit): (suspend (String) -> Unit) -> Unit {
    val context = LocalContext.current
    var pending by remember { mutableStateOf<(suspend (String) -> Unit)?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { res ->
        val action = pending
        pending = null
        scope.launch {
            try {
                val result = Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(res.data)
                val token = DriveBackup.onAuthorized(context, result)
                if (token != null && action != null) action(token) else onError("Google Drive permission wasn't given.")
            } catch (e: Exception) {
                onError("Google Drive permission wasn't given.")
            }
        }
    }
    return { action ->
        scope.launch {
            try {
                val result = Identity.getAuthorizationClient(context).authorize(DriveBackup.authorizationRequest()).await()
                val intent = result.pendingIntent
                if (result.hasResolution() && intent != null) {
                    pending = action
                    launcher.launch(IntentSenderRequest.Builder(intent.intentSender).build())
                } else {
                    val token = DriveBackup.onAuthorized(context, result)
                    if (token != null) action(token) else onError("Couldn't connect to Google Drive.")
                }
            } catch (e: Exception) {
                onError(
                    if (e.message?.contains("10:") == true || e.message?.contains("DEVELOPER_ERROR") == true)
                        "Google Drive isn't set up for this app yet."
                    else "Couldn't connect to Google Drive. Check your internet connection."
                )
            }
        }
    }
}

private fun formatWhen(ms: Long): String =
    if (ms <= 0) "never" else SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()).format(Date(ms))

private fun formatDriveTime(iso: String): String = runCatching {
    val f = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
    formatWhen(f.parse(iso.take(19))!!.time)
}.getOrDefault(iso)

/**
 * Signed-in status + Google Drive backup (back up / restore), shown inside the account card
 * as one green section.
 */
@Composable
fun DriveBackupPanel() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val email by DriveBackup.driveEmail.collectAsState()
    val last by DriveBackup.lastBackupAt.collectAsState()
    var message by remember { mutableStateOf<String?>(null) }
    var confirmRestore by remember { mutableStateOf<DriveBackup.BackupInfo?>(null) }
    var restoreToken by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val green = Color(0xFF166534)

    val drive = rememberDriveAccess(scope) { err ->
        busy = false
        message = err
    }

    Column(
        Modifier
            .fillMaxWidth()
            .background(Color(0xFFF0FDF4), RoundedCornerShape(14.dp))
            .border(1.dp, Color(0xFFBBF7D0), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                if (email != null) Icons.Filled.CloudDone else Icons.Filled.CloudUpload,
                contentDescription = null,
                tint = Color(0xFF16A34A),
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (email != null) "Signed in • backed up to Google Drive" else "Signed in",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = green
                )
                Text(
                    if (email != null) "Last backup ${formatWhen(last)} • automatic when you leave the app"
                    else "Back up your reading, favourites and prayer tracker to your own Google Drive",
                    fontSize = 11.5.sp,
                    color = green.copy(alpha = 0.85f)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    busy = true
                    message = null
                    drive { token ->
                        try {
                            DriveBackup.backup(context, token)
                            message = "Backed up ✓"
                        } catch (e: Exception) {
                            message = e.message
                        }
                        busy = false
                    }
                },
                enabled = !busy,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
            ) {
                if (busy) CircularProgressIndicator(Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                else {
                    Icon(Icons.Filled.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Back up", fontSize = 13.sp, maxLines = 1)
                }
            }
            OutlinedButton(
                onClick = {
                    busy = true
                    message = null
                    drive { token ->
                        try {
                            val info = DriveBackup.findBackup(token)
                            if (info == null) message = "No backup in your Google Drive yet."
                            else {
                                restoreToken = token
                                confirmRestore = info
                            }
                        } catch (e: Exception) {
                            message = e.message
                        }
                        busy = false
                    }
                },
                enabled = !busy,
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF86EFAC)),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
            ) {
                Icon(Icons.Filled.Restore, contentDescription = null, tint = green, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Restore", fontSize = 13.sp, color = green, maxLines = 1)
            }
        }
        message?.let {
            Spacer(Modifier.height(6.dp))
            Text(it, fontSize = 12.sp, color = if (it.endsWith("✓")) green else MaterialTheme.colorScheme.error)
        }
        if (email != null) {
            Text(
                "Turn off backup",
                fontSize = 11.5.sp,
                color = CleanMinTextSecondary,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .clickable { DriveBackup.disconnect(context) }
            )
        }
    }

    confirmRestore?.let { info ->
        AlertDialog(
            onDismissRequest = { confirmRestore = null },
            icon = { Icon(Icons.Filled.Restore, contentDescription = null, tint = DriveBlue) },
            title = { Text("Restore from Google Drive?") },
            text = {
                Text(
                    "Backup from ${formatDriveTime(info.modifiedTime)}.\n\n" +
                        "Your Last Seen, bookmarks, favourites, prayer tracker, Hadith progress, reminder settings and cart " +
                        "on this phone will be replaced. The app will restart."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val token = restoreToken
                    confirmRestore = null
                    if (token != null) {
                        busy = true
                        scope.launch {
                            try {
                                if (DriveBackup.restore(context, token)) DriveBackup.restartApp(context)
                                else message = "No backup found."
                            } catch (e: Exception) {
                                message = e.message
                            }
                            busy = false
                        }
                    }
                }) { Text("Restore") }
            },
            dismissButton = { TextButton(onClick = { confirmRestore = null }) { Text("Cancel") } }
        )
    }
}

/**
 * Shown once after signing in on this phone: offers to bring back data from the user's Google Drive
 * (e.g. after reinstalling), or to start backing up.
 */
@Composable
fun RestorePromptDialog(uid: String, onDone: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var step by remember { mutableStateOf("ask") } // ask, checking, found, none, restoring, error
    var info by remember { mutableStateOf<DriveBackup.BackupInfo?>(null) }
    var token by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf("") }

    fun finish() {
        DriveBackup.markRestoreOffered(context, uid)
        onDone()
    }

    val drive = rememberDriveAccess(scope) { err ->
        error = err
        step = "error"
    }

    AlertDialog(
        onDismissRequest = {},
        icon = { Icon(Icons.Filled.CloudUpload, contentDescription = null, tint = DriveBlue) },
        title = {
            Text(
                when (step) {
                    "found" -> "Backup found"
                    "none" -> "You're all set"
                    "error" -> "Google Drive"
                    else -> "Restore your data?"
                }
            )
        },
        text = {
            when (step) {
                "checking", "restoring" -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = DriveBlue)
                    Spacer(Modifier.width(12.dp))
                    Text(if (step == "checking") "Looking in your Google Drive…" else "Restoring…")
                }
                "found" -> Text(
                    "We found a backup from ${formatDriveTime(info?.modifiedTime.orEmpty())}.\n\n" +
                        "Restore your Quran Last Seen, bookmarks, favourites, prayer tracker, Hadith progress, " +
                        "reminder settings and cart? The app will restart."
                )
                "none" -> Text("There's no backup yet. From now on your progress is saved to your Google Drive automatically.")
                "error" -> Text("$error\n\nYou can try again later from Profile → Google Drive backup.")
                else -> Text(
                    "Reinstalled the app or using a new phone? Bring back your reading progress, favourites and " +
                        "prayer tracker from your Google Drive.\n\nYour data stays in your own Drive — the app doesn't keep it."
                )
            }
        },
        confirmButton = {
            when (step) {
                "ask" -> TextButton(onClick = {
                    step = "checking"
                    drive { t ->
                        try {
                            token = t
                            info = DriveBackup.findBackup(t)
                            if (info != null) step = "found"
                            else {
                                DriveBackup.backup(context, t)
                                step = "none"
                            }
                        } catch (e: Exception) {
                            error = e.message ?: "Something went wrong."
                            step = "error"
                        }
                    }
                }) { Text("Use Google Drive") }
                "found" -> TextButton(onClick = {
                    val t = token ?: return@TextButton
                    step = "restoring"
                    scope.launch {
                        try {
                            DriveBackup.restore(context, t)
                            DriveBackup.markRestoreOffered(context, uid)
                            DriveBackup.restartApp(context)
                        } catch (e: Exception) {
                            error = e.message ?: "Couldn't restore."
                            step = "error"
                        }
                    }
                }) { Text("Restore") }
                "none", "error" -> TextButton(onClick = { finish() }) { Text("OK") }
                else -> {}
            }
        },
        dismissButton = {
            when (step) {
                "ask" -> TextButton(onClick = { finish() }) { Text("Not now") }
                "found" -> TextButton(onClick = {
                    // Keep this phone's data; it will be backed up over the old one
                    scope.launch {
                        token?.let { runCatching { DriveBackup.backup(context, it) } }
                        finish()
                    }
                }) { Text("Keep this phone's data") }
                else -> {}
            }
        }
    )
}
