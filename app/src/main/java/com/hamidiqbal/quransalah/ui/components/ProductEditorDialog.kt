package com.hamidiqbal.quransalah.ui.components

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hamidiqbal.quransalah.data.shop.ShopCatalog
import com.hamidiqbal.quransalah.data.shop.ShopProduct
import com.hamidiqbal.quransalah.data.shop.ShopStore
import com.hamidiqbal.quransalah.ui.screens.ShopImage
import com.hamidiqbal.quransalah.ui.theme.*
import kotlinx.coroutines.launch

/**
 * Admin-only editor for a shop product: category, kind, name, description, price & offer price,
 * sizes, photos (from the phone or links), video link, store link, stock and visibility.
 * [initial] with a blank id = new product.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductEditorDialog(
    initial: ShopProduct,
    onDismiss: () -> Unit,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isNew = !initial.fromCloud

    var categoryId by remember { mutableStateOf(initial.categoryId.ifBlank { ShopCatalog.categories.first().id }) }
    var type by remember { mutableStateOf(initial.type) }
    var name by remember { mutableStateOf(initial.name) }
    var description by remember { mutableStateOf(initial.description) }
    var price by remember { mutableStateOf(if (initial.price > 0) initial.price.toString() else "") }
    // When there's an offer, "price before offer" is the MRP
    var mrp by remember { mutableStateOf(if (initial.mrp > 0) initial.mrp.toString() else "") }
    var sizes by remember { mutableStateOf(initial.sizes.joinToString(", ")) }
    val images = remember { mutableStateListOf<String>().apply { addAll(initial.images) } }
    var videoUrl by remember { mutableStateOf(initial.videoUrl) }
    var storeUrl by remember { mutableStateOf(initial.storeUrl) }
    var inStock by remember { mutableStateOf(initial.inStock) }
    var hidden by remember { mutableStateOf(initial.hidden) }
    val outlets by ShopStore.outlets.collectAsState()
    val outletIds = remember { mutableStateListOf<String>().apply { addAll(initial.outletIds) } }

    var uploading by remember { mutableIntStateOf(0) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showLinkDialog by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var categoryMenu by remember { mutableStateOf(false) }

    val pickPhotos = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(8)) { uris ->
        uris.forEach { uri ->
            uploading++
            scope.launch {
                val ref = ShopStore.uploadPhoto(uri)
                uploading--
                if (ref != null) images.add(ref)
                else Toast.makeText(context, "Couldn't upload a photo. Check your connection.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val category = ShopCatalog.category(categoryId)
    val priceInt = price.toIntOrNull() ?: 0
    val mrpInt = mrp.toIntOrNull() ?: 0
    val canSave = name.isNotBlank() && priceInt > 0 && uploading == 0 && !saving

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false, dismissOnClickOutside = false)) {
        com.hamidiqbal.quransalah.ui.components.LightSystemBarsInDialog()
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                    IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                    Text(
                        if (isNew) "Add product" else "Edit product",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (!isNew) {
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color(0xFFB91C1C))
                        }
                    }
                }

                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // ---- Photos
                    Label("Photos", "First photo is the cover. Swipe through them on the product page.")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        itemsIndexed(images, key = { i, ref -> "$i-$ref" }) { index, ref ->
                            Box(
                                Modifier
                                    .size(96.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            ) {
                                ShopImage(ref, category?.emoji ?: "🛍️", Modifier.fillMaxSize())
                                IconButton(
                                    onClick = { images.removeAt(index) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xCC000000))
                                ) { Icon(Icons.Filled.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(16.dp)) }
                                if (index == 0) {
                                    Surface(color = CleanMinPrimary, shape = RoundedCornerShape(topEnd = 8.dp), modifier = Modifier.align(Alignment.BottomStart)) {
                                        Text("Cover", color = Color.White, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                } else {
                                    IconButton(
                                        onClick = {
                                            val r = images.removeAt(index)
                                            images.add(0, r)
                                        },
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(4.dp)
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xCCFFFFFF))
                                    ) { Icon(Icons.Filled.Star, contentDescription = "Make cover", tint = CleanMinPrimary, modifier = Modifier.size(16.dp)) }
                                }
                            }
                        }
                        repeat(uploading) {
                            item {
                                Box(
                                    Modifier
                                        .size(96.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CleanMinSurfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) { CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp, color = CleanMinPrimary) }
                            }
                        }
                        item {
                            AddTile("From phone", Icons.Filled.AddPhotoAlternate) {
                                pickPhotos.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        }
                        item { AddTile("Photo link", Icons.Filled.Link) { showLinkDialog = true } }
                    }

                    // ---- Category & kind
                    Label("Category", null)
                    ExposedDropdownMenuBox(expanded = categoryMenu, onExpandedChange = { categoryMenu = it }) {
                        OutlinedTextField(
                            value = "${category?.emoji.orEmpty()}  ${category?.name.orEmpty()}",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(categoryMenu) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(expanded = categoryMenu, onDismissRequest = { categoryMenu = false }) {
                            ShopCatalog.categories.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text("${c.emoji}  ${c.name}") },
                                    onClick = {
                                        categoryId = c.id
                                        categoryMenu = false
                                    }
                                )
                            }
                        }
                    }
                    Label("Kind", "Pick one or type your own.")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        category?.types.orEmpty().forEach { t ->
                            FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                        }
                    }
                    Field(type, { type = it }, "Kind (e.g. Kufi, Attar, Abaya)")

                    // ---- Details
                    Field(name, { name = it }, "Product name *")
                    Field(description, { description = it }, "Description", singleLine = false, minLines = 3)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Field(price, { price = it.filter(Char::isDigit).take(7) }, "Price ₹ *", number = true, modifier = Modifier.weight(1f))
                        Field(mrp, { mrp = it.filter(Char::isDigit).take(7) }, "Price before offer ₹", number = true, modifier = Modifier.weight(1f))
                    }
                    if (mrpInt > priceInt && priceInt > 0) {
                        Text(
                            "Shown as an offer: ${(mrpInt - priceInt) * 100 / mrpInt}% off",
                            fontSize = 12.sp,
                            color = Color(0xFFB91C1C),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Field(sizes, { sizes = it }, "Sizes, separated by commas (e.g. S, M, L, XL)")

                    // ---- Links
                    Field(videoUrl, { videoUrl = it.trim() }, "Video link (YouTube, Instagram, Drive…)", leading = Icons.Filled.PlayCircle)
                    Field(storeUrl, { storeUrl = it.trim() }, "Store link (where to buy)", leading = Icons.Filled.Storefront)

                    // ---- Where it's available
                    Label("Available at stores", if (outlets.isEmpty()) "Add your stores from the Shop page (\"Add store\"), then pick them here." else "Shoppers near these stores will see them on the product page.")
                    if (outlets.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            outlets.forEach { o ->
                                val on = o.id in outletIds
                                FilterChip(
                                    selected = on,
                                    onClick = { if (on) outletIds.remove(o.id) else outletIds.add(o.id) },
                                    label = { Text(o.name) },
                                    leadingIcon = if (on) ({ Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }) else null
                                )
                            }
                        }
                    }

                    // ---- Stock & visibility
                    SwitchRow("In stock", "Turn off when sold out", inStock) { inStock = it }
                    SwitchRow("Hide from shoppers", "Only you can see it while hidden", hidden) { hidden = it }

                    error?.let { Text(it, color = Color(0xFFB91C1C), fontSize = 13.sp) }
                    Spacer(Modifier.height(8.dp))
                }

                Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                    Button(
                        onClick = {
                            saving = true
                            error = null
                            scope.launch {
                                val err = ShopStore.save(
                                    initial.copy(
                                        categoryId = categoryId,
                                        type = type.trim(),
                                        name = name.trim(),
                                        description = description.trim(),
                                        price = priceInt,
                                        mrp = if (mrpInt > priceInt) mrpInt else 0,
                                        sizes = sizes.split(",").map { it.trim() }.filter { it.isNotBlank() },
                                        imageUrl = images.firstOrNull().orEmpty(),
                                        extraImages = images.drop(1),
                                        videoUrl = videoUrl,
                                        storeUrl = storeUrl,
                                        inStock = inStock,
                                        hidden = hidden,
                                        outletIds = outletIds.toList()
                                    )
                                )
                                saving = false
                                if (err == null) {
                                    Toast.makeText(context, if (isNew) "Product added" else "Product updated", Toast.LENGTH_SHORT).show()
                                    onDone()
                                } else error = err
                            }
                        },
                        enabled = canSave,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(50.dp)
                    ) {
                        if (saving) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        else Text(
                            when {
                                uploading > 0 -> "Uploading photos…"
                                isNew -> "Save product"
                                else -> "Save changes"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showLinkDialog) {
        var link by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showLinkDialog = false },
            title = { Text("Add photo link") },
            text = {
                OutlinedTextField(
                    value = link,
                    onValueChange = { link = it.trim() },
                    placeholder = { Text("https://…jpg") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = link.startsWith("http"),
                    onClick = {
                        images.add(link)
                        showLinkDialog = false
                    }
                ) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showLinkDialog = false }) { Text("Cancel") } }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this product?") },
            text = { Text("\"${initial.name}\" and its uploaded photos will be removed for everyone. This can't be undone. (To take it down for a while, use \"Hide from shoppers\" instead.)") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    scope.launch {
                        val err = ShopStore.delete(initial)
                        if (err == null) {
                            Toast.makeText(context, "Product deleted", Toast.LENGTH_SHORT).show()
                            onDone()
                        } else error = err
                    }
                }) { Text("Delete", color = Color(0xFFB91C1C)) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun Label(title: String, hint: String?) {
    Column {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        if (hint != null) Text(hint, fontSize = 12.sp, color = CleanMinTextSecondary)
    }
}

@Composable
private fun Field(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    number: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    leading: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = singleLine,
        minLines = minLines,
        leadingIcon = leading?.let { { Icon(it, contentDescription = null) } },
        keyboardOptions = if (number) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    )
}

@Composable
private fun AddTile(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = CleanMinSurfaceVariant,
        modifier = Modifier
            .size(96.dp)
            .border(1.dp, CleanMinBorder, RoundedCornerShape(12.dp))
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, contentDescription = null, tint = CleanMinPrimary)
            Spacer(Modifier.height(4.dp))
            Text(label, fontSize = 11.sp, color = CleanMinPrimary, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, fontSize = 12.sp, color = CleanMinTextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = CleanMinPrimary)
        )
    }
}
