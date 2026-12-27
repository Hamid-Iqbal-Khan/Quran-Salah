@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.hamidiqbal.quransalah.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.hamidiqbal.quransalah.data.shop.CartLine
import com.hamidiqbal.quransalah.data.shop.OrderItem
import com.hamidiqbal.quransalah.data.shop.OrderStatus
import com.hamidiqbal.quransalah.data.shop.OrderStore
import com.hamidiqbal.quransalah.data.shop.ShopCart
import com.hamidiqbal.quransalah.data.shop.ShopOrder
import com.hamidiqbal.quransalah.data.shop.ShopOutlet
import com.hamidiqbal.quransalah.ui.screens.formatRupees
import com.hamidiqbal.quransalah.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** The signed-in shopper (from their profile). */
data class ShopCustomer(val uid: String, val name: String, val email: String, val phone: String, val city: String)

private fun statusColor(s: OrderStatus) = when (s) {
    OrderStatus.PLACED -> Color(0xFFB45309)
    OrderStatus.CONFIRMED -> Color(0xFF1D4ED8)
    OrderStatus.READY -> Color(0xFF7C3AED)
    OrderStatus.DELIVERED -> Color(0xFF15803D)
    OrderStatus.CANCELLED -> Color(0xFFB91C1C)
}

private fun whenText(ms: Long) = if (ms <= 0) "" else SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()).format(Date(ms))

// ---------------------------------------------------------------- Checkout

@Composable
fun CheckoutDialog(
    lines: List<CartLine>,
    customer: ShopCustomer,
    outlets: List<Pair<ShopOutlet, Double?>>,
    onDismiss: () -> Unit,
    onPlaced: (ShopOrder) -> Unit
) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf(customer.name) }
    var phone by remember { mutableStateOf(customer.phone) }
    var pickup by remember { mutableStateOf(false) }
    var address by remember { mutableStateOf(if (customer.city.isNotBlank()) ", ${customer.city}" else "") }
    var outletId by remember { mutableStateOf(outlets.firstOrNull()?.first?.id.orEmpty()) }
    var note by remember { mutableStateOf("") }
    var placing by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val subtotal = lines.sumOf { it.total }
    val phoneOk = phone.count { it.isDigit() } in 10..15
    val canPlace = !placing && name.isNotBlank() && phoneOk &&
        (if (pickup) outletId.isNotBlank() else address.trim().trim(',').length >= 8)

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        com.hamidiqbal.quransalah.ui.components.LightSystemBarsInDialog()
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                    IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                    Text("Checkout", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Summary
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(Modifier.padding(14.dp)) {
                            lines.forEach { l ->
                                Row {
                                    Text(
                                        "${l.quantity} × ${l.product.name}" + if (l.size.isNotBlank()) " (${l.size})" else "",
                                        fontSize = 13.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(formatRupees(l.total), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            HorizontalDivider(Modifier.padding(vertical = 8.dp), color = CleanMinBorder)
                            Row {
                                Text("Total", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(formatRupees(subtotal), fontWeight = FontWeight.ExtraBold, color = CleanMinPrimary)
                            }
                        }
                    }

                    Text("Your details", fontWeight = FontWeight.Bold)
                    OutlinedTextField(name, { name = it.take(60) }, label = { Text("Name") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        phone, { v -> phone = v.filter { it.isDigit() || it == '+' || it == ' ' }.take(18) },
                        label = { Text("Mobile number") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                    )

                    Text("How do you want it?", fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !pickup, onClick = { pickup = false }, label = { Text("Home delivery") },
                            leadingIcon = { Icon(Icons.Filled.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp)) })
                        if (outlets.isNotEmpty()) {
                            FilterChip(selected = pickup, onClick = { pickup = true }, label = { Text("Pick up at store") },
                                leadingIcon = { Icon(Icons.Filled.Storefront, contentDescription = null, modifier = Modifier.size(16.dp)) })
                        }
                    }
                    if (pickup) {
                        outlets.forEach { (o, d) ->
                            Surface(
                                onClick = { outletId = o.id },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(if (outletId == o.id) 2.dp else 1.dp, if (outletId == o.id) CleanMinPrimary else CleanMinBorder),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(selected = outletId == o.id, onClick = { outletId = o.id })
                                    Column(Modifier.weight(1f)) {
                                        Text(o.name, fontWeight = FontWeight.SemiBold)
                                        if (o.address.isNotBlank()) Text(o.address, fontSize = 12.sp, color = CleanMinTextSecondary)
                                    }
                                    if (d != null) Text(formatKm(d), fontSize = 12.sp, color = CleanMinPrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            address, { address = it.take(300) },
                            label = { Text("Delivery address (house, street, area, city, PIN)") },
                            minLines = 3, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(note, { note = it.take(200) }, label = { Text("Note for the shop (optional)") }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())

                    Surface(color = CleanMinSurfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Payments, contentDescription = null, tint = CleanMinPrimary)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(if (pickup) "Pay at the store" else "Cash on delivery", fontWeight = FontWeight.SemiBold)
                                Text("The shop will call you to confirm your order.", fontSize = 12.sp, color = CleanMinTextSecondary)
                            }
                        }
                    }
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
                    Spacer(Modifier.height(8.dp))
                }
                Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                    Button(
                        onClick = {
                            placing = true
                            error = null
                            val outlet = outlets.firstOrNull { it.first.id == outletId }?.first
                            scope.launch {
                                try {
                                    val placed = OrderStore.place(
                                        ShopOrder(
                                            uid = customer.uid,
                                            customerName = name.trim(),
                                            phone = phone.trim(),
                                            email = customer.email,
                                            items = lines.map {
                                                OrderItem(it.product.id, it.product.name, it.product.price, it.quantity, it.size, it.product.imageUrl)
                                            },
                                            subtotal = subtotal,
                                            fulfilment = if (pickup) "PICKUP" else "DELIVERY",
                                            address = if (pickup) "" else address.trim().trim(',').trim(),
                                            outletId = if (pickup) outlet?.id.orEmpty() else "",
                                            outletName = if (pickup) outlet?.name.orEmpty() else "",
                                            note = note.trim(),
                                            payment = if (pickup) "PAY_AT_STORE" else "COD"
                                        )
                                    )
                                    ShopCart.clear()
                                    onPlaced(placed)
                                } catch (e: Exception) {
                                    error = e.message
                                }
                                placing = false
                            }
                        },
                        enabled = canPlace,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(50.dp)
                    ) {
                        if (placing) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        else Text("Place order • ${formatRupees(subtotal)}", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun OrderPlacedDialog(order: ShopOrder, onDismiss: () -> Unit, onViewOrders: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF15803D)) },
        title = { Text("Order placed") },
        text = {
            Text(
                "Your order ${order.code} for ${formatRupees(order.subtotal)} has been sent. " +
                    "The shop will call you on ${order.phone} to confirm. JazakAllahu khairan!"
            )
        },
        confirmButton = { TextButton(onClick = onViewOrders) { Text("My orders") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("OK") } }
    )
}

// ---------------------------------------------------------------- Orders list (customer or admin)

@Composable
fun OrdersDialog(isAdmin: Boolean, uid: String?, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var orders by remember { mutableStateOf<List<ShopOrder>?>(null) }
    var filter by remember { mutableStateOf<OrderStatus?>(if (isAdmin) OrderStatus.PLACED else null) }
    var cancelTarget by remember { mutableStateOf<ShopOrder?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    fun reload() {
        scope.launch {
            orders = null
            orders = if (isAdmin) OrderStore.allOrders() else uid?.let { OrderStore.myOrders(it) }.orEmpty()
        }
    }
    LaunchedEffect(Unit) { reload() }

    fun setStatus(o: ShopOrder, s: OrderStatus, reason: String = "") {
        scope.launch {
            val err = OrderStore.setStatus(o.id, s, reason)
            if (err == null) {
                orders = orders?.map { if (it.id == o.id) it.copy(status = s, cancelReason = reason) else it }
            } else message = err
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        com.hamidiqbal.quransalah.ui.components.LightSystemBarsInDialog()
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                    IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                    Text(if (isAdmin) "Orders" else "My orders", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = { reload() }) { Icon(Icons.Filled.Refresh, contentDescription = "Refresh") }
                }
                if (isAdmin) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        item { FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("All") }) }
                        items(OrderStatus.values().toList()) { s ->
                            val count = orders?.count { it.status == s } ?: 0
                            FilterChip(selected = filter == s, onClick = { filter = s }, label = { Text("${s.label} ($count)") })
                        }
                    }
                }
                message?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp)) }
                val list = orders
                when {
                    list == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = CleanMinPrimary) }
                    list.none { filter == null || it.status == filter } -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(if (isAdmin) "No orders here." else "You haven't placed any orders yet.", color = CleanMinTextSecondary)
                    }
                    else -> LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(list.filter { filter == null || it.status == filter }, key = { it.id }) { o ->
                            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Column(Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(o.code, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        Surface(color = statusColor(o.status).copy(alpha = 0.12f), shape = RoundedCornerShape(8.dp)) {
                                            Text(
                                                o.status.label, color = statusColor(o.status), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(whenText(o.createdAt), fontSize = 11.sp, color = CleanMinTextMuted)
                                    Spacer(Modifier.height(6.dp))
                                    o.items.forEach { i ->
                                        Text(
                                            "${i.quantity} × ${i.name}" + (if (i.size.isNotBlank()) " (${i.size})" else "") + " — ${formatRupees(i.total)}",
                                            fontSize = 13.sp
                                        )
                                    }
                                    Text("Total ${formatRupees(o.subtotal)} • " + if (o.payment == "PAY_AT_STORE") "Pay at store" else "Cash on delivery",
                                        fontWeight = FontWeight.Bold, color = CleanMinPrimary, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                                    Text(
                                        if (o.fulfilment == "PICKUP") "Pick up at ${o.outletName}" else "Deliver to: ${o.address}",
                                        fontSize = 12.sp, color = CleanMinTextSecondary
                                    )
                                    if (o.note.isNotBlank()) Text("Note: ${o.note}", fontSize = 12.sp, color = CleanMinTextSecondary)
                                    if (o.status == OrderStatus.CANCELLED && o.cancelReason.isNotBlank()) {
                                        Text("Reason: ${o.cancelReason}", fontSize = 12.sp, color = Color(0xFFB91C1C))
                                    }

                                    if (isAdmin) {
                                        Spacer(Modifier.height(6.dp))
                                        Text("${o.customerName} • ${o.phone}" + if (o.email.isNotBlank()) " • ${o.email}" else "", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            TextButton(onClick = {
                                                runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${o.phone}"))) }
                                            }) {
                                                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Call")
                                            }
                                        }
                                        val next = when (o.status) {
                                            OrderStatus.PLACED -> OrderStatus.CONFIRMED
                                            OrderStatus.CONFIRMED -> OrderStatus.READY
                                            OrderStatus.READY -> OrderStatus.DELIVERED
                                            else -> null
                                        }
                                        if (next != null) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { setStatus(o, next) },
                                                    shape = RoundedCornerShape(10.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                                                    modifier = Modifier.weight(1f)
                                                ) { Text("Mark ${next.label.lowercase()}", fontSize = 12.sp) }
                                                OutlinedButton(
                                                    onClick = { cancelTarget = o },
                                                    shape = RoundedCornerShape(10.dp)
                                                ) { Text("Cancel", fontSize = 12.sp, color = Color(0xFFB91C1C)) }
                                            }
                                        }
                                    } else if (o.status == OrderStatus.PLACED) {
                                        TextButton(onClick = { cancelTarget = o }, contentPadding = PaddingValues(horizontal = 0.dp)) {
                                            Text("Cancel order", color = Color(0xFFB91C1C))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    cancelTarget?.let { o ->
        var reason by remember(o.id) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { cancelTarget = null },
            title = { Text("Cancel order ${o.code}?") },
            text = {
                OutlinedTextField(reason, { reason = it.take(150) }, label = { Text("Reason (optional)") }, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                TextButton(onClick = {
                    setStatus(o, OrderStatus.CANCELLED, reason.trim())
                    cancelTarget = null
                }) { Text("Cancel order", color = Color(0xFFB91C1C)) }
            },
            dismissButton = { TextButton(onClick = { cancelTarget = null }) { Text("Keep") } }
        )
    }
}
