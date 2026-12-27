package com.hamidiqbal.quransalah.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.hamidiqbal.quransalah.ui.theme.*
import com.hamidiqbal.quransalah.ui.viewmodel.ProfileViewModel
import com.hamidiqbal.quransalah.ui.viewmodel.SalahViewModel
import com.google.android.gms.auth.api.identity.GetPhoneNumberHintIntentRequest
import com.google.android.gms.auth.api.identity.Identity

/**
 * Asked once after the first sign-in: name, mobile number and city.
 * The number can be picked from the phone's SIM in one tap (Android's phone-number hint; no permission
 * needed). The city comes from the device location, which is also used for nearby mosques and shops.
 */
@Composable
fun CompleteProfileDialog(profileViewModel: ProfileViewModel, salahViewModel: SalahViewModel) {
    val context = LocalContext.current
    val savedName by profileViewModel.userName.collectAsState()
    val savedPhone by profileViewModel.userPhone.collectAsState()
    val savedCity by profileViewModel.userCity.collectAsState()
    val saving by profileViewModel.savingProfile.collectAsState()
    val error by profileViewModel.authErrorMessage.collectAsState()
    val location by salahViewModel.userLocation.collectAsState()
    val detecting by salahViewModel.isDetectingLocation.collectAsState()

    var name by remember { mutableStateOf(savedName) }
    var phone by remember { mutableStateOf(savedPhone.ifBlank { "+91 " }) }
    var city by remember { mutableStateOf(savedCity) }
    var useLocation by remember { mutableStateOf(true) }
    var hintFailed by remember { mutableStateOf(false) }

    // Fill the city from the location the app already knows
    LaunchedEffect(location.cityName) {
        if (city.isBlank() && location.cityName.isNotBlank()) city = location.cityName
    }

    // One-tap "use my SIM number"
    val hintLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        runCatching { Identity.getSignInClient(context).getPhoneNumberFromIntent(result.data) }
            .onSuccess { if (it.isNotBlank()) phone = it }
    }
    fun pickSimNumber() {
        Identity.getSignInClient(context)
            .getPhoneNumberHintIntent(GetPhoneNumberHintIntentRequest.builder().build())
            .addOnSuccessListener { pending ->
                runCatching { hintLauncher.launch(IntentSenderRequest.Builder(pending.intentSender).build()) }
                    .onFailure { hintFailed = true }
            }
            .addOnFailureListener { hintFailed = true }
    }

    val locationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        if (granted.values.any { it }) {
            salahViewModel.detectDeviceLocation { ok -> if (ok) city = salahViewModel.userLocation.value.cityName }
        }
    }
    fun detectCity() {
        val has = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (has) salahViewModel.detectDeviceLocation { ok -> if (ok) city = salahViewModel.userLocation.value.cityName }
        else locationPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    val phoneDigits = phone.count { it.isDigit() }
    val phoneOk = phoneDigits in 10..15
    val canSave = name.isNotBlank() && phoneOk && city.isNotBlank() && !saving

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false, dismissOnBackPress = false, decorFitsSystemWindows = false)
    ) {
        com.hamidiqbal.quransalah.ui.components.LightSystemBarsInDialog()
      Box(
          Modifier
              .fillMaxSize()
              .windowInsetsPadding(WindowInsets.safeDrawing)
              .padding(vertical = 12.dp),
          contentAlignment = Alignment.Center
      ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 520.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp)
            ) {
                Box(
                    Modifier
                        .size(52.dp)
                        .background(CleanMinPrimaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = CleanMinPrimary, modifier = Modifier.size(30.dp)) }
                Spacer(Modifier.height(12.dp))
                Text("Complete your profile", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "Takes 20 seconds. We use your city to show mosques and shops near you.",
                    fontSize = 13.sp,
                    color = CleanMinTextSecondary
                )
                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    label = { Text("Full name") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { v -> phone = v.filter { it.isDigit() || it == '+' || it == ' ' }.take(18) },
                    label = { Text("Mobile number") },
                    placeholder = { Text("+91 98765 43210") },
                    singleLine = true,
                    isError = phone.isNotBlank() && phoneDigits > 2 && !phoneOk,
                    leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (!hintFailed) {
                    TextButton(onClick = { pickSimNumber() }, contentPadding = PaddingValues(horizontal = 4.dp)) {
                        Icon(Icons.Filled.SimCard, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Use the number on this phone", fontSize = 13.sp)
                    }
                } else {
                    Spacer(Modifier.height(10.dp))
                }
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it.take(60) },
                    label = { Text("City / area") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.LocationCity, contentDescription = null) },
                    trailingIcon = {
                        if (detecting) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = CleanMinPrimary)
                        else IconButton(onClick = { detectCity() }) {
                            Icon(Icons.Filled.MyLocation, contentDescription = "Use my location", tint = CleanMinPrimary)
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = useLocation, onCheckedChange = { useLocation = it })
                    Text(
                        "Show me mosques and shops near my location",
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    "Only your city and an approximate area (about 1 km) are saved — never your exact location. " +
                        "Your number is private to you and the app team.",
                    fontSize = 11.sp,
                    color = CleanMinTextMuted
                )

                error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        profileViewModel.clearAuthError()
                        profileViewModel.saveProfileDetails(
                            name = name,
                            phone = phone,
                            city = city,
                            latitude = if (useLocation) location.latitude else null,
                            longitude = if (useLocation) location.longitude else null
                        )
                    },
                    enabled = canSave,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (saving) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text("Save & continue", fontWeight = FontWeight.Bold)
                }
                TextButton(
                    onClick = { profileViewModel.skipProfileForNow() },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) { Text("Later", color = CleanMinTextSecondary) }
            }
        }
      }
    }
}

/** Admin: everyone who has signed up, with the details from their profile. */
@Composable
fun CustomersCard(profileViewModel: ProfileViewModel) {
    val customers by profileViewModel.customers.collectAsState()
    var expanded by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { profileViewModel.loadCustomers() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Customers", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CleanMinPrimary)
                    Text("${customers.size} signed up", fontSize = 12.sp, color = CleanMinTextSecondary)
                }
                IconButton(onClick = { profileViewModel.loadCustomers() }) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = CleanMinPrimary)
                }
                TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Hide" else "Show") }
            }
            if (expanded) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search name, email, phone, city") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                val shown = customers.filter { c ->
                    query.isBlank() || listOf(c.name, c.email, c.phone, c.city).any { it.contains(query.trim(), ignoreCase = true) }
                }
                if (shown.isEmpty()) {
                    Text("No customers yet.", fontSize = 13.sp, color = CleanMinTextSecondary, modifier = Modifier.padding(vertical = 8.dp))
                }
                shown.take(200).forEach { c ->
                    Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.Top) {
                        Box(
                            Modifier
                                .size(36.dp)
                                .background(CleanMinPrimaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                c.name.trim().firstOrNull()?.uppercase() ?: "?",
                                color = CleanMinPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(c.name.ifBlank { "(no name)" }, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                if (c.role == "ADMIN") {
                                    Spacer(Modifier.width(6.dp))
                                    Text("Admin", fontSize = 10.sp, color = Color(0xFF1D4ED8), fontWeight = FontWeight.Bold)
                                }
                            }
                            listOf(c.email, c.phone, c.city).filter { it.isNotBlank() }.forEach {
                                Text(it, fontSize = 12.sp, color = CleanMinTextSecondary)
                            }
                            if (c.joinedAt > 0) {
                                Text(
                                    "Joined " + java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(c.joinedAt)),
                                    fontSize = 11.sp,
                                    color = CleanMinTextMuted
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = CleanMinBorder)
                }
            }
        }
    }
}
