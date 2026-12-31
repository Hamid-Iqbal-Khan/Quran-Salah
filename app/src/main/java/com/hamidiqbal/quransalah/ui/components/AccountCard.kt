package com.hamidiqbal.quransalah.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamidiqbal.quransalah.data.model.UserRole
import com.hamidiqbal.quransalah.ui.theme.*
import com.hamidiqbal.quransalah.ui.viewmodel.ProfileViewModel

/** Account section of the Profile tab: sign-in (Google, or email) or the signed-in account. */
@Composable
fun AccountCard(profileViewModel: ProfileViewModel) {
    val isSignedIn by profileViewModel.isFirebaseAuthenticated.collectAsState()
    val name by profileViewModel.userName.collectAsState()
    val email by profileViewModel.userEmail.collectAsState()
    val phone by profileViewModel.userPhone.collectAsState()
    val role by profileViewModel.currentUserRole.collectAsState()
    val city by profileViewModel.userCity.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("account_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            if (isSignedIn) {
                SignedInAccount(
                    name = name,
                    contact = listOf(email, phone, city).filter { it.isNotBlank() }.joinToString(" • "),
                    role = role,
                    onEditProfile = { profileViewModel.editProfile() },
                    onSignOut = { profileViewModel.signOut() },
                    onDeleteAccount = { profileViewModel.deleteAccount() }
                )
            } else {
                SignInOptions(profileViewModel)
            }
        }
    }
}

@Composable
private fun SignedInAccount(
    name: String,
    contact: String,
    role: UserRole,
    onEditProfile: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit = {}
) {
    var confirmSignOut by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val displayName = name.ifBlank { contact.ifBlank { "Your account" } }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(CleanMinPrimary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = displayName.trim().firstOrNull()?.uppercase() ?: "?",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = displayName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (contact.isNotBlank() && contact != displayName) {
                Text(
                    text = contact,
                    fontSize = 12.sp,
                    color = CleanMinTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (role == UserRole.ADMIN) {
                Spacer(modifier = Modifier.height(6.dp))
                RoleBadge(role)
            }
        }
        IconButton(onClick = onEditProfile) {
            Icon(Icons.Filled.Edit, contentDescription = "Edit profile", tint = CleanMinPrimary)
        }
        IconButton(onClick = { confirmSignOut = true }) {
            Icon(
                Icons.AutoMirrored.Filled.Logout,
                contentDescription = "Sign out",
                tint = Color(0xFFDC2626)
            )
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Signed-in status with Google Drive backup / restore
    DriveBackupPanel()

    TextButton(
        onClick = { confirmDelete = true },
        contentPadding = PaddingValues(horizontal = 0.dp),
        modifier = Modifier.testTag("delete_account_btn")
    ) {
        Text("Delete my account", fontSize = 12.sp, color = CleanMinTextMuted)
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete your account?") },
            text = {
                Text(
                    "This permanently deletes your sign-in and your profile (name, email, phone, city) from the app. " +
                        "It can't be undone.\n\nYour Quran progress and prayer tracker stay on this phone and in your own Google Drive " +
                        "(you can remove the Drive backup in Drive → Settings → Manage apps)."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDeleteAccount()
                }) { Text("Delete account", color = Color(0xFFDC2626)) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }

    if (confirmSignOut) {
        AlertDialog(
            onDismissRequest = { confirmSignOut = false },
            title = { Text("Sign out?") },
            text = { Text("You can keep using the app. Sign in again any time to sync your data.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmSignOut = false
                    onSignOut()
                }) { Text("Sign out", color = Color(0xFFDC2626)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmSignOut = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun RoleBadge(role: UserRole) {
    val (label, icon, bg, fg) = when (role) {
        UserRole.NORMAL_USER -> Quad("Member", Icons.Filled.Person, CleanMinPrimaryContainer, CleanMinPrimary)
        UserRole.ADMIN -> Quad("Admin", Icons.Filled.AdminPanelSettings, Color(0xFFEFF6FF), Color(0xFF1D4ED8))
    }
    Surface(color = bg, shape = RoundedCornerShape(50)) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = fg)
        }
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

@Composable
private fun SignInOptions(profileViewModel: ProfileViewModel) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val isSigningIn by profileViewModel.isSigningIn.collectAsState()
    val error by profileViewModel.authErrorMessage.collectAsState()
    val info by profileViewModel.authInfoMessage.collectAsState()

    var showEmail by remember { mutableStateOf(false) }
    var createMode by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(CleanMinPrimaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Person, contentDescription = null, tint = CleanMinPrimary, modifier = Modifier.size(26.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("Sign in", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = "Back up your Last Seen, favourites and prayer tracker, and see mosques & shops near you.",
                fontSize = 12.sp,
                color = CleanMinTextSecondary
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    if (!profileViewModel.isSignInAvailable) {
        Text(
            text = "Sign-in will be available after the next app update.",
            fontSize = 12.sp,
            color = CleanMinTextMuted
        )
        return
    }

    // 1. Continue with Google (main option)
    Button(
        onClick = { profileViewModel.signInWithGoogle(activity ?: context) },
        enabled = !isSigningIn,
        colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("google_sign_in_btn")
    ) {
        if (isSigningIn && !showEmail) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
        } else {
            Box(
                Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) { Text("G", fontWeight = FontWeight.Black, fontSize = 14.sp, color = Color(0xFF4285F4)) }
            Spacer(modifier = Modifier.width(10.dp))
            Text("Continue with Google", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }

    Spacer(modifier = Modifier.height(12.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(Modifier.weight(1f), color = CleanMinBorder)
        Text("  or  ", fontSize = 12.sp, color = CleanMinTextMuted)
        HorizontalDivider(Modifier.weight(1f), color = CleanMinBorder)
    }
    Spacer(modifier = Modifier.height(12.dp))

    // 2. Email (second option)
    if (!showEmail) {
        OutlinedButton(
            onClick = {
                profileViewModel.clearAuthError()
                showEmail = true
            },
            enabled = !isSigningIn,
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinPrimary.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("email_sign_in_btn")
        ) {
            Icon(Icons.Filled.Email, contentDescription = null, tint = CleanMinPrimary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text("Continue with email", color = CleanMinPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    } else {
        // Sign in / Create account switch
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CleanMinSurfaceVariant)
                .padding(4.dp)
        ) {
            listOf(false to "Sign in", true to "Create account").forEach { (mode, label) ->
                val selected = createMode == mode
                Surface(
                    onClick = {
                        createMode = mode
                        profileViewModel.clearAuthError()
                        profileViewModel.clearAuthInfo()
                    },
                    color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                    shape = RoundedCornerShape(10.dp),
                    shadowElevation = if (selected) 1.dp else 0.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        label,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) CleanMinPrimary else CleanMinTextSecondary,
                        fontSize = 13.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        if (createMode) {
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it.take(60) },
                label = { Text("Your name") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        OutlinedTextField(
            value = emailInput,
            onValueChange = { emailInput = it.trim().take(100) },
            label = { Text("Email") },
            singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("email_input")
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = passwordInput,
            onValueChange = { passwordInput = it.take(64) },
            label = { Text(if (createMode) "Choose a password (6+ characters)" else "Password") },
            singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (showPassword) "Hide password" else "Show password"
                    )
                }
            },
            visualTransformation = if (showPassword) androidx.compose.ui.text.input.VisualTransformation.None
            else androidx.compose.ui.text.input.PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("password_input")
        )
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                if (createMode) profileViewModel.createAccountWithEmail(nameInput, emailInput, passwordInput)
                else profileViewModel.signInWithEmail(emailInput, passwordInput)
            },
            enabled = !isSigningIn,
            colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (isSigningIn) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
                Text(if (createMode) "Create account" else "Sign in", fontWeight = FontWeight.Bold)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = {
                showEmail = false
                profileViewModel.clearAuthError()
                profileViewModel.clearAuthInfo()
            }) { Text("Back", fontSize = 12.sp) }
            if (!createMode) {
                TextButton(onClick = { profileViewModel.sendPasswordReset(emailInput) }) {
                    Text("Forgot password?", fontSize = 12.sp)
                }
            }
        }
    }

    if (info != null) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = info ?: "", fontSize = 12.sp, color = Color(0xFF166534))
    }

    if (error != null) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = error ?: "", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
    }

    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "Signed in, you can add mosques and their prayer times. They appear for everyone after a quick review.",
        fontSize = 11.sp,
        color = CleanMinTextMuted
    )
}

/** Admin tool: give a signed-up user a role by their email or phone number. */
@Composable
fun AdminRoleManager(profileViewModel: ProfileViewModel) {
    val message by profileViewModel.roleAssignMessage.collectAsState()
    var contact by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(UserRole.ADMIN) }
    var showRoleMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Manage roles", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CleanMinPrimary)
            Text(
                "Make another user an Admin (or back to Member). They must have signed in to the app once.",
                fontSize = 12.sp,
                color = CleanMinTextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = contact,
                onValueChange = {
                    contact = it
                    profileViewModel.clearRoleAssignMessage()
                },
                label = { Text("User's email or phone (+91…)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { showRoleMenu = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(role.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Choose role")
                    }
                    DropdownMenu(expanded = showRoleMenu, onDismissRequest = { showRoleMenu = false }) {
                        UserRole.values().forEach { r ->
                            DropdownMenuItem(
                                text = { Text(r.displayName) },
                                onClick = {
                                    role = r
                                    showRoleMenu = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { profileViewModel.assignRole(contact, role) },
                    enabled = contact.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) { Text("Assign") }
            }
            if (message != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(message ?: "", fontSize = 12.sp, color = CleanMinTextSecondary)
            }
        }
    }
}

private fun Context.findActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
