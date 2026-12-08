package com.example.ui.components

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
import com.example.data.firebase.PhoneAuthStep
import com.example.data.model.UserRole
import com.example.ui.theme.*
import com.example.ui.viewmodel.ProfileViewModel

/** Account section of the Profile tab: sign-in (Google / phone OTP) or the signed-in account. */
@Composable
fun AccountCard(profileViewModel: ProfileViewModel) {
    val isSignedIn by profileViewModel.isFirebaseAuthenticated.collectAsState()
    val name by profileViewModel.userName.collectAsState()
    val email by profileViewModel.userEmail.collectAsState()
    val phone by profileViewModel.userPhone.collectAsState()
    val role by profileViewModel.currentUserRole.collectAsState()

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
                    contact = email.ifBlank { phone },
                    role = role,
                    onSignOut = { profileViewModel.signOut() }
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
    onSignOut: () -> Unit
) {
    var confirmSignOut by remember { mutableStateOf(false) }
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
            Spacer(modifier = Modifier.height(6.dp))
            RoleBadge(role)
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF0FDF4), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFBBF7D0), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.CloudDone, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Last Seen, favourites & prayer tracker are backed up",
            fontSize = 12.sp,
            color = Color(0xFF166534),
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = { confirmSignOut = true }) {
            Text("Sign out", fontSize = 12.sp, color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
        }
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
        UserRole.MOSQUE_MANAGER -> Quad("Mosque Manager", Icons.Filled.Mosque, Color(0xFFFFF7ED), Color(0xFFB45309))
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
    val phoneStep by profileViewModel.phoneAuthStep.collectAsState()

    var usePhone by remember { mutableStateOf(false) }
    var phoneInput by remember { mutableStateOf("+91 ") }
    var codeInput by remember { mutableStateOf("") }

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
                text = "Back up your Last Seen, favourites and prayer tracker. Everything else works without an account.",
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

    if (!usePhone) {
        // Continue with Google
        Button(
            onClick = { profileViewModel.signInWithGoogle(activity ?: context) },
            enabled = !isSigningIn,
            colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("google_sign_in_btn")
        ) {
            if (isSigningIn) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
                Text("G", fontWeight = FontWeight.Black, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Text("Continue with Google", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Continue with phone number
        OutlinedButton(
            onClick = {
                profileViewModel.clearAuthError()
                usePhone = true
            },
            enabled = !isSigningIn,
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CleanMinPrimary.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("phone_sign_in_btn")
        ) {
            Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = CleanMinPrimary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text("Continue with phone number", color = CleanMinPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    } else {
        when (val step = phoneStep) {
            is PhoneAuthStep.CodeSent, PhoneAuthStep.Verifying -> {
                val sentTo = (step as? PhoneAuthStep.CodeSent)?.phoneNumber ?: phoneInput
                Text("Enter the 6-digit code sent to $sentTo", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { v -> codeInput = v.filter { it.isDigit() }.take(6) },
                    label = { Text("Verification code") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("otp_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { profileViewModel.verifyPhoneCode(codeInput) },
                    enabled = step !is PhoneAuthStep.Verifying && codeInput.length == 6,
                    colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    if (step is PhoneAuthStep.Verifying) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text("Verify & sign in", fontWeight = FontWeight.Bold)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = {
                        codeInput = ""
                        profileViewModel.cancelPhoneSignIn()
                    }) { Text("Change number", fontSize = 12.sp) }
                    TextButton(
                        onClick = { activity?.let { profileViewModel.sendPhoneCode(it, sentTo, resend = true) } },
                        enabled = step !is PhoneAuthStep.Verifying
                    ) { Text("Resend code", fontSize = 12.sp) }
                }
            }
            else -> {
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { v -> phoneInput = v.filter { it.isDigit() || it == '+' || it == ' ' }.take(18) },
                    label = { Text("Mobile number (with country code)") },
                    placeholder = { Text("+91 98765 43210") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("phone_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { activity?.let { profileViewModel.sendPhoneCode(it, phoneInput) } },
                    enabled = step !is PhoneAuthStep.SendingCode && activity != null,
                    colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    if (step is PhoneAuthStep.SendingCode) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text("Send code by SMS", fontWeight = FontWeight.Bold)
                    }
                }
                TextButton(onClick = {
                    profileViewModel.cancelPhoneSignIn()
                    usePhone = false
                }) { Text("Back", fontSize = 12.sp) }
            }
        }
    }

    if (error != null) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = error ?: "", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
    }

    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "Mosque Manager and Admin access is given by an Admin after you sign in.",
        fontSize = 11.sp,
        color = CleanMinTextMuted
    )
}

/** Admin tool: give a signed-up user a role by their email or phone number. */
@Composable
fun AdminRoleManager(profileViewModel: ProfileViewModel) {
    val message by profileViewModel.roleAssignMessage.collectAsState()
    var contact by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(UserRole.MOSQUE_MANAGER) }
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
                "Give a user Mosque Manager or Admin access. They must have signed in to the app once.",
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
