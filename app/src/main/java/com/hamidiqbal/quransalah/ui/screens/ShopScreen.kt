@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.hamidiqbal.quransalah.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.hamidiqbal.quransalah.data.shop.CartLine
import com.hamidiqbal.quransalah.data.shop.ShopCart
import com.hamidiqbal.quransalah.data.shop.ShopCatalog
import com.hamidiqbal.quransalah.data.shop.ShopCategory
import com.hamidiqbal.quransalah.data.shop.ShopProduct
import com.hamidiqbal.quransalah.data.shop.ShopStore
import com.hamidiqbal.quransalah.ui.components.ProductEditorDialog
import com.hamidiqbal.quransalah.data.shop.ShopOutlet
import com.hamidiqbal.quransalah.ui.components.OutletActions
import com.hamidiqbal.quransalah.ui.components.OutletCard
import com.hamidiqbal.quransalah.ui.components.StoreEditorDialog
import com.hamidiqbal.quransalah.ui.components.formatKm
import com.hamidiqbal.quransalah.ui.viewmodel.SalahViewModel
import com.hamidiqbal.quransalah.ui.components.ShopCustomer
import com.hamidiqbal.quransalah.ui.components.CheckoutDialog
import com.hamidiqbal.quransalah.ui.components.OrdersDialog
import com.hamidiqbal.quransalah.ui.components.OrderPlacedDialog
import com.hamidiqbal.quransalah.data.shop.ShopOrder
import com.hamidiqbal.quransalah.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

private const val OFFERS_ID = "offers"
private val OfferRed = Color(0xFFB91C1C)
private val Gold = Color(0xFFB45309)

fun formatRupees(amount: Int): String =
    "₹" + NumberFormat.getIntegerInstance(Locale("en", "IN")).format(amount)

/**
 * Shop tab: offers, categories → kinds of item → product → cart.
 * When [isAdmin] (role read from the database after sign-in), editing tools appear:
 * add / edit / hide / delete products with photos, video and store links.
 */
@Composable
fun ShopScreen(
    modifier: Modifier = Modifier,
    isAdmin: Boolean = false,
    salahViewModel: SalahViewModel? = null,
    /** Signed-in shopper, or null when signed out (ordering needs sign-in). */
    customer: ShopCustomer? = null
) {
    val cart by ShopCart.items.collectAsState()
    val products by ShopStore.products.collectAsState()
    val outlets by ShopStore.outlets.collectAsState()
    val cartCount = ShopCart.lines(cart).sumOf { it.quantity }
    val location = salahViewModel?.userLocation?.collectAsState()?.value

    LaunchedEffect(isAdmin) {
        ShopStore.refresh(includeHidden = isAdmin)
        ShopStore.refreshOutlets()
    }

    val showingSamples by ShopStore.usingSamples.collectAsState()
    if (showingSamples && !ComingSoonNotice.shownThisLaunch) {
        AlertDialog(
            onDismissRequest = { ComingSoonNotice.shownThisLaunch = true },
            icon = { Icon(Icons.Filled.Storefront, contentDescription = null, tint = Gold, modifier = Modifier.size(36.dp)) },
            title = {
                Text(
                    "Shop coming soon",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            },
            text = {
                Text(
                    "The items, prices and photos you see are samples only.\n\n" +
                        "Real products, cart checkout and ordering will be available soon, in shā' Allāh.",
                    fontSize = 15.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            },
            confirmButton = {
                TextButton(onClick = { ComingSoonNotice.shownThisLaunch = true }) {
                    Text("OK, got it", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Stores sorted by distance from the user (all within 50 km; Admins see every store)
    val nearbyOutlets: List<Pair<ShopOutlet, Double?>> = outlets
        .map { o -> o to location?.let { o.distanceKm(it.latitude, it.longitude) } }
        .filter { (_, d) -> isAdmin || d == null || d <= 50.0 }
        .sortedBy { it.second ?: Double.MAX_VALUE }

    var openOutletId by rememberSaveable { mutableStateOf<String?>(null) }
    var showOrders by remember { mutableStateOf(false) }
    var showCheckout by remember { mutableStateOf(false) }
    var placedOrder by remember { mutableStateOf<ShopOrder?>(null) }
    var checkoutBlock by remember { mutableStateOf<String?>(null) }
    var editingOutlet by remember { mutableStateOf<ShopOutlet?>(null) }
    var addingOutlet by remember { mutableStateOf(false) }

    // Admin editor: null = closed; a product with blank id = new product (category preset)
    var editing by remember { mutableStateOf<ShopProduct?>(null) }

    var openCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var openProductId by rememberSaveable { mutableStateOf<String?>(null) }
    var showCart by rememberSaveable { mutableStateOf(false) }

    if (openOutletId != null && openProductId == null && !showCart) {
        BackHandler { openOutletId = null }
    } else if (openCategoryId != null && openProductId == null && !showCart) {
        BackHandler { openCategoryId = null }
    }

    Box(modifier.fillMaxSize()) {
        val catId = openCategoryId
        val outletOpen = openOutletId?.let { id -> nearbyOutlets.firstOrNull { it.first.id == id } }
        if (outletOpen != null) {
            OutletPage(
                outlet = outletOpen.first,
                distanceKm = outletOpen.second,
                products = products.filter { outletOpen.first.id in it.outletIds },
                isAdmin = isAdmin,
                cartCount = cartCount,
                onBack = { openOutletId = null },
                onCart = { showCart = true },
                onEdit = { editingOutlet = outletOpen.first },
                onProduct = { openProductId = it.id }
            )
        } else if (catId == null) {
            ShopHome(
                onOrders = if (customer != null || isAdmin) ({ showOrders = true }) else null,
                products = products,
                nearbyOutlets = nearbyOutlets,
                onOutlet = { openOutletId = it.id },
                onAddOutlet = { addingOutlet = true },
                isAdmin = isAdmin,
                cartCount = cartCount,
                onCart = { showCart = true },
                onCategory = { openCategoryId = it },
                onProduct = { openProductId = it.id }
            )
        } else {
            CategoryPage(
                categoryId = catId,
                products = products,
                isAdmin = isAdmin,
                cartCount = cartCount,
                onBack = { openCategoryId = null },
                onCart = { showCart = true },
                onProduct = { openProductId = it.id }
            )
        }

        if (isAdmin) {
            ExtendedFloatingActionButton(
                onClick = {
                    editing = ShopProduct(
                        id = "", categoryId = catId?.takeIf { it != OFFERS_ID } ?: ShopCatalog.categories.first().id,
                        type = "", name = "", description = "", price = 0, imageUrl = ""
                    )
                },
                containerColor = CleanMinPrimary,
                contentColor = Color.White,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Add product") },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            )
        }
    }

    if (addingOutlet || editingOutlet != null) {
        StoreEditorDialog(
            initial = editingOutlet,
            salahViewModel = salahViewModel,
            onDismiss = {
                addingOutlet = false
                editingOutlet = null
            }
        )
    }

    editing?.let { p ->
        ProductEditorDialog(
            initial = p,
            onDismiss = { editing = null },
            onDone = { editing = null }
        )
    }

    openProductId?.let { id ->
        products.firstOrNull { it.id == id }?.let { p ->
            ProductDialog(
                product = p,
                availableAt = nearbyOutlets.filter { it.first.id in p.outletIds },
                isAdmin = isAdmin,
                onEdit = {
                    openProductId = null
                    editing = p
                },
                onDismiss = { openProductId = null },
                onGoToCart = {
                    openProductId = null
                    showCart = true
                }
            )
        }
    }

    if (showCart) {
        CartDialog(
            lines = ShopCart.lines(cart),
            onDismiss = { showCart = false },
            onProduct = { openProductId = it.id },
            onCheckout = {
                val lines = ShopCart.lines(cart)
                checkoutBlock = when {
                    customer == null -> "Please sign in first (Profile → Continue with Google) so we can send you order updates."
                    lines.any { !it.product.fromCloud } -> "Sample items can't be ordered. Remove them from your cart — real products are coming soon."
                    lines.any { !it.product.inStock } -> "Some items in your cart are out of stock. Please remove them."
                    else -> null
                }
                if (checkoutBlock == null) showCheckout = true
            }
        )
    }

    checkoutBlock?.let { msg ->
        AlertDialog(
            onDismissRequest = { checkoutBlock = null },
            icon = { Icon(Icons.Filled.Info, contentDescription = null, tint = CleanMinPrimary) },
            title = { Text("Can't place the order yet") },
            text = { Text(msg) },
            confirmButton = { TextButton(onClick = { checkoutBlock = null }) { Text("OK") } }
        )
    }

    if (showCheckout && customer != null) {
        CheckoutDialog(
            lines = ShopCart.lines(cart),
            customer = customer,
            outlets = nearbyOutlets,
            onDismiss = { showCheckout = false },
            onPlaced = { order ->
                showCheckout = false
                showCart = false
                placedOrder = order
            }
        )
    }

    placedOrder?.let { o ->
        OrderPlacedDialog(
            order = o,
            onDismiss = { placedOrder = null },
            onViewOrders = {
                placedOrder = null
                showOrders = true
            }
        )
    }

    if (showOrders) {
        OrdersDialog(isAdmin = isAdmin, uid = customer?.uid, onDismiss = { showOrders = false })
    }
}

// ---------------------------------------------------------------- Shop home

@Composable
private fun ShopHome(
    onOrders: (() -> Unit)?,
    products: List<ShopProduct>,
    nearbyOutlets: List<Pair<ShopOutlet, Double?>>,
    onOutlet: (ShopOutlet) -> Unit,
    onAddOutlet: () -> Unit,
    isAdmin: Boolean,
    cartCount: Int,
    onCart: () -> Unit,
    onCategory: (String) -> Unit,
    onProduct: (ShopProduct) -> Unit
) {
    val offers = products.filter { it.isOnOffer }.sortedByDescending { it.discountPercent }
    val usingSamples by ShopStore.usingSamples.collectAsState()
    val bestDiscount = offers.maxOfOrNull { it.discountPercent } ?: 0

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 150.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            ShopTopBar(title = "Shop", subtitle = "Islamic essentials", cartCount = cartCount, onCart = onCart, onOrders = onOrders, ordersLabel = if (isAdmin) "Orders" else "My orders")
        }
        if (usingSamples) {
            item(span = { GridItemSpan(maxLineSpan) }) { ComingSoonBanner() }
        }
        if (isAdmin) {
            item(span = { GridItemSpan(maxLineSpan) }) { AdminStrip(usingSamples) }
        }

        // Offers banner
        item(span = { GridItemSpan(maxLineSpan) }) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onCategory(OFFERS_ID) }
            ) {
                ShopImage(ShopCatalog.offerBannerImage, "🎁", Modifier.fillMaxSize())
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xE61B3A17), Color(0x991B3A17), Color.Transparent)
                            )
                        )
                )
                Column(
                    Modifier
                        .align(Alignment.CenterStart)
                        .padding(18.dp)
                ) {
                    Surface(color = Color(0xFFFEF08A), shape = RoundedCornerShape(6.dp)) {
                        Text(
                            "OFFERS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1B3A17),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Up to $bestDiscount% off", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("Attar, tasbih, abaya, thobe & more", fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f))
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("See all offers", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFEF08A))
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Color(0xFFFEF08A), modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Stores near you
        if (nearbyOutlets.isNotEmpty() || isAdmin) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    SectionTitle(if (isAdmin) "Stores (nearest first)" else "Stores near you")
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(nearbyOutlets, key = { it.first.id }) { (o, d) ->
                            OutletCard(o, d, Modifier.width(170.dp), onClick = { onOutlet(o) })
                        }
                        if (isAdmin) {
                            item {
                                OutlinedCard(
                                    onClick = onAddOutlet,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .width(150.dp)
                                        .height(128.dp)
                                ) {
                                    Column(
                                        Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Filled.AddBusiness, contentDescription = null, tint = CleanMinPrimary)
                                        Spacer(Modifier.height(6.dp))
                                        Text("Add store", fontWeight = FontWeight.Bold, color = CleanMinPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Category grid
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionTitle("Shop by category")
        }
        items(ShopCatalog.categories, key = { it.id }) { cat ->
            CategoryTile(cat, onClick = { onCategory(cat.id) })
        }

        // Offers row
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle("Today's offers", Modifier.weight(1f))
                    TextButton(onClick = { onCategory(OFFERS_ID) }) { Text("See all") }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(offers.take(8), key = { it.id }) { p ->
                        ProductCard(p, Modifier.width(160.dp), onClick = { onProduct(p) })
                    }
                }
            }
        }

        if (usingSamples) {
            item(span = { GridItemSpan(maxLineSpan) }) { PreviewNote() }
        }
        item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(if (isAdmin) 72.dp else 0.dp)) }
    }
}

@Composable
private fun AdminStrip(usingSamples: Boolean) {
    Surface(
        color = Color(0xFFEFF6FF),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.EditNote, contentDescription = null, tint = Color(0xFF1D4ED8), modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                if (usingSamples) "You're seeing sample items. Tap \"Add product\" — once your first product is saved, the samples go away."
                else "Tap any product to edit, hide or delete it. Use \"Add product\" for new items.",
                fontSize = 12.sp,
                color = Color(0xFF1E3A8A)
            )
        }
    }
}

@Composable
private fun ShopTopBar(
    title: String,
    subtitle: String?,
    cartCount: Int,
    onCart: () -> Unit,
    onBack: (() -> Unit)? = null,
    onOrders: (() -> Unit)? = null,
    ordersLabel: String = "My orders"
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        if (onBack != null) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Spacer(Modifier.width(4.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) {
                Text(subtitle, fontSize = 13.sp, color = CleanMinTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (onOrders != null) {
            IconButton(
                onClick = onOrders,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(CleanMinSurfaceVariant)
            ) {
                Icon(Icons.Filled.ReceiptLong, contentDescription = ordersLabel, tint = CleanMinPrimary)
            }
            Spacer(Modifier.width(8.dp))
        }
        BadgedBox(badge = {
            if (cartCount > 0) Badge(containerColor = OfferRed) { Text("$cartCount") }
        }) {
            IconButton(
                onClick = onCart,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(CleanMinSurfaceVariant)
            ) {
                Icon(Icons.Outlined.ShoppingCart, contentDescription = "Cart", tint = CleanMinPrimary)
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(top = 6.dp)
    )
}

@Composable
private fun CategoryTile(cat: ShopCategory, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        ShopImage(
            cat.imageUrl,
            cat.emoji,
            Modifier
                .fillMaxWidth()
                .aspectRatio(1.25f)
        )
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(cat.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                cat.subtitle,
                fontSize = 11.sp,
                color = CleanMinTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ---------------------------------------------------------------- Category page

@Composable
private fun CategoryPage(
    categoryId: String,
    products: List<ShopProduct>,
    isAdmin: Boolean,
    cartCount: Int,
    onBack: () -> Unit,
    onCart: () -> Unit,
    onProduct: (ShopProduct) -> Unit
) {
    val isOffers = categoryId == OFFERS_ID
    val category = ShopCatalog.category(categoryId)
    val all = if (isOffers) products.filter { it.isOnOffer }.sortedByDescending { it.discountPercent }
    else products.filter { it.categoryId == categoryId }
    val usingSamples by ShopStore.usingSamples.collectAsState()
    // For offers, the "types" are the categories that have offers; otherwise the category's kinds plus any new ones
    val types = if (isOffers) ShopCatalog.categories.filter { c -> all.any { it.categoryId == c.id } }.map { it.name }
    else (category?.types.orEmpty() + all.map { it.type }.filter { it.isNotBlank() }).distinct()
    var selected by rememberSaveable(categoryId) { mutableStateOf<String?>(null) }
    val shown = all.filter { p ->
        selected == null || (if (isOffers) ShopCatalog.category(p.categoryId)?.name == selected else p.type == selected)
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 150.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            ShopTopBar(
                title = if (isOffers) "Offers" else category?.name ?: "Shop",
                subtitle = if (isOffers) "Best prices right now" else category?.subtitle,
                cartCount = cartCount,
                onCart = onCart,
                onBack = onBack
            )
        }
        if (usingSamples) {
            item(span = { GridItemSpan(maxLineSpan) }) { ComingSoonBanner(compact = true) }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(selected = selected == null, onClick = { selected = null }, label = { Text("All") })
                }
                items(types) { t ->
                    FilterChip(
                        selected = selected == t,
                        onClick = { selected = if (selected == t) null else t },
                        label = { Text(t) }
                    )
                }
            }
        }
        if (shown.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    "No items here yet — new stock coming soon.",
                    color = CleanMinTextSecondary,
                    modifier = Modifier.padding(vertical = 32.dp)
                )
            }
        }
        items(shown, key = { it.id }) { p ->
            ProductCard(p, onClick = { onProduct(p) })
        }
        if (usingSamples) {
            item(span = { GridItemSpan(maxLineSpan) }) { PreviewNote() }
        }
        item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(if (isAdmin) 72.dp else 0.dp)) }
    }
}

@Composable
private fun ProductCard(p: ShopProduct, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val emoji = ShopCatalog.category(p.categoryId)?.emoji ?: "🛍️"
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Box {
            ShopImage(
                p.imageUrl,
                emoji,
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )
            if (p.hidden || !p.inStock) {
                Surface(
                    color = Color(0xCC111827),
                    shape = RoundedCornerShape(bottomStart = 10.dp),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        if (p.hidden) "HIDDEN" else "OUT OF STOCK",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            if (p.isOnOffer) {
                Surface(
                    color = OfferRed,
                    shape = RoundedCornerShape(bottomEnd = 10.dp),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        "${p.discountPercent}% OFF",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
        Column(Modifier.padding(10.dp)) {
            Text(p.type, fontSize = 10.sp, color = Gold, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(
                p.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )
            Spacer(Modifier.height(4.dp))
            PriceRow(p, big = false)
        }
    }
}

@Composable
private fun PriceRow(p: ShopProduct, big: Boolean) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            formatRupees(p.price),
            fontSize = if (big) 24.sp else 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = CleanMinPrimary
        )
        if (p.isOnOffer) {
            Spacer(Modifier.width(6.dp))
            Text(
                formatRupees(p.mrp),
                fontSize = if (big) 15.sp else 11.sp,
                color = CleanMinTextSecondary,
                textDecoration = TextDecoration.LineThrough,
                modifier = Modifier.padding(bottom = if (big) 3.dp else 1.dp)
            )
            if (big) {
                Spacer(Modifier.width(8.dp))
                Text(
                    "${p.discountPercent}% off",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = OfferRed,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------------- Store page

@Composable
private fun OutletPage(
    outlet: ShopOutlet,
    distanceKm: Double?,
    products: List<ShopProduct>,
    isAdmin: Boolean,
    cartCount: Int,
    onBack: () -> Unit,
    onCart: () -> Unit,
    onEdit: () -> Unit,
    onProduct: (ShopProduct) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 150.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            ShopTopBar(
                title = outlet.name,
                subtitle = distanceKm?.let { "${formatKm(it)} away" },
                cartCount = cartCount,
                onCart = onCart,
                onBack = onBack
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(14.dp)) {
                    if (outlet.address.isNotBlank()) {
                        Row {
                            Icon(Icons.Filled.Place, contentDescription = null, tint = CleanMinPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(outlet.address, fontSize = 13.sp)
                        }
                    }
                    if (outlet.hours.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Row {
                            Icon(Icons.Filled.Schedule, contentDescription = null, tint = CleanMinPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(outlet.hours, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) { OutletActions(outlet) }
                        if (isAdmin) {
                            IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "Edit store", tint = CleanMinPrimary) }
                        }
                    }
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionTitle(if (products.isEmpty()) "No items listed for this store yet" else "Available here")
        }
        items(products, key = { it.id }) { p -> ProductCard(p, onClick = { onProduct(p) }) }
    }
}

// ---------------------------------------------------------------- Product detail

@Composable
private fun ProductDialog(
    product: ShopProduct,
    availableAt: List<Pair<ShopOutlet, Double?>>,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDismiss: () -> Unit,
    onGoToCart: () -> Unit
) {
    val context = LocalContext.current
    fun open(url: String) {
        val fixed = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
        runCatching { context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(fixed))) }
    }
    val category = ShopCatalog.category(product.categoryId)
    var size by remember(product.id) { mutableStateOf(product.sizes.firstOrNull().orEmpty()) }
    var qty by remember(product.id) { mutableIntStateOf(1) }
    var added by remember(product.id) { mutableStateOf(false) }

    com.hamidiqbal.quransalah.ui.components.FullScreenPage(onDismiss = onDismiss) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    Box {
                        val photos = product.images.ifEmpty { listOf("") }
                        val pager = androidx.compose.foundation.pager.rememberPagerState { photos.size }
                        androidx.compose.foundation.pager.HorizontalPager(
                            state = pager,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 420.dp)
                                .aspectRatio(1f)
                        ) { page ->
                            ShopImage(photos[page], category?.emoji ?: "🛍️", Modifier.fillMaxSize())
                        }
                        if (photos.size > 1) {
                            Row(
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                repeat(photos.size) { i ->
                                    Box(
                                        Modifier
                                            .size(if (i == pager.currentPage) 9.dp else 7.dp)
                                            .clip(CircleShape)
                                            .background(if (i == pager.currentPage) Color.White else Color.White.copy(alpha = 0.55f))
                                    )
                                }
                            }
                        }
                        if (isAdmin) {
                            FilledTonalButton(
                                onClick = onEdit,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Edit")
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .padding(12.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.9f))
                        ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                    }
                    Column(Modifier.padding(20.dp)) {
                        Text(
                            "${category?.name.orEmpty()} • ${product.type}",
                            fontSize = 12.sp,
                            color = Gold,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(product.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        PriceRow(product, big = true)
                        Text("Inclusive of all taxes", fontSize = 11.sp, color = CleanMinTextSecondary)
                        Spacer(Modifier.height(14.dp))
                        Text(product.description, fontSize = 14.sp, lineHeight = 20.sp)

                        if (product.videoUrl.isNotBlank() || product.storeUrl.isNotBlank()) {
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (product.videoUrl.isNotBlank()) {
                                    OutlinedButton(onClick = { open(product.videoUrl) }, shape = RoundedCornerShape(12.dp)) {
                                        Icon(Icons.Filled.PlayCircle, contentDescription = null, tint = OfferRed, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Watch video")
                                    }
                                }
                                if (product.storeUrl.isNotBlank()) {
                                    OutlinedButton(onClick = { open(product.storeUrl) }, shape = RoundedCornerShape(12.dp)) {
                                        Icon(Icons.Filled.Storefront, contentDescription = null, tint = CleanMinPrimary, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("View in store")
                                    }
                                }
                            }
                        }

                        if (availableAt.isNotEmpty()) {
                            Spacer(Modifier.height(18.dp))
                            Text("Available nearby", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            availableAt.forEach { (o, d) ->
                                Surface(
                                    color = CleanMinSurfaceVariant,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                ) {
                                    Column(Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.Storefront, contentDescription = null, tint = CleanMinPrimary, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(o.name, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                            if (d != null) Text(formatKm(d), fontSize = 12.sp, color = CleanMinPrimary, fontWeight = FontWeight.Bold)
                                        }
                                        if (o.address.isNotBlank()) Text(o.address, fontSize = 12.sp, color = CleanMinTextSecondary)
                                        Spacer(Modifier.height(6.dp))
                                        OutletActions(o)
                                    }
                                }
                            }
                        }

                        if (product.sizes.isNotEmpty()) {
                            Spacer(Modifier.height(18.dp))
                            Text("Size", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(product.sizes) { s ->
                                    FilterChip(selected = size == s, onClick = { size = s }, label = { Text(s) })
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))
                        Text("Quantity", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(Modifier.height(6.dp))
                        QuantityStepper(qty, onChange = { qty = it.coerceIn(1, 20) })

                        if (!product.fromCloud) {
                            Spacer(Modifier.height(16.dp))
                            PreviewNote()
                        }
                    }
                }

                // Bottom action bar
                Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (added) {
                            OutlinedButton(
                                onClick = onDismiss,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("Keep shopping") }
                            Button(
                                onClick = onGoToCart,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary)
                            ) { Text("Go to cart") }
                        } else {
                            Button(
                                onClick = {
                                    ShopCart.add(product.id, size, qty)
                                    added = true
                                },
                                enabled = product.inStock,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary)
                            ) {
                                Icon(Icons.Filled.AddShoppingCart, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (product.inStock) "Add to cart • ${formatRupees(product.price * qty)}" else "Out of stock",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuantityStepper(qty: Int, onChange: (Int) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CleanMinSurfaceVariant)
    ) {
        IconButton(onClick = { onChange(qty - 1) }, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Filled.Remove, contentDescription = "Less", modifier = Modifier.size(18.dp))
        }
        Text("$qty", fontWeight = FontWeight.Bold, modifier = Modifier.widthIn(min = 24.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        IconButton(onClick = { onChange(qty + 1) }, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Filled.Add, contentDescription = "More", modifier = Modifier.size(18.dp))
        }
    }
}

// ---------------------------------------------------------------- Cart

@Composable
private fun CartDialog(lines: List<CartLine>, onDismiss: () -> Unit, onProduct: (ShopProduct) -> Unit, onCheckout: () -> Unit) {
    val subtotal = lines.sumOf { it.total }
    val savings = lines.sumOf { if (it.product.isOnOffer) (it.product.mrp - it.product.price) * it.quantity else 0 }

    com.hamidiqbal.quransalah.ui.components.FullScreenPage(onDismiss = onDismiss) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                    IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                    Text("My cart", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    if (lines.isNotEmpty()) {
                        TextButton(onClick = { ShopCart.clear() }) { Text("Clear", color = OfferRed) }
                    }
                }

                if (lines.isEmpty()) {
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("🛒", fontSize = 56.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Your cart is empty", fontWeight = FontWeight.Bold)
                        Text("Add items from the shop to see them here.", fontSize = 13.sp, color = CleanMinTextSecondary)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary)) {
                            Text("Start shopping")
                        }
                    }
                } else {
                    LazyColumn(
                        Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(lines, key = { it.key }) { line ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    ShopImage(
                                        line.product.imageUrl,
                                        ShopCatalog.category(line.product.categoryId)?.emoji ?: "🛍️",
                                        Modifier
                                            .size(72.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onProduct(line.product) }
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(line.product.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        if (line.size.isNotBlank()) {
                                            Text("Size: ${line.size}", fontSize = 12.sp, color = CleanMinTextSecondary)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(formatRupees(line.total), fontWeight = FontWeight.Bold, color = CleanMinPrimary, modifier = Modifier.weight(1f))
                                            QuantityStepper(line.quantity, onChange = { ShopCart.setQuantity(line.key, it) })
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                        Column(Modifier.padding(16.dp)) {
                            Row {
                                Text("Subtotal (${lines.sumOf { it.quantity }} items)", modifier = Modifier.weight(1f))
                                Text(formatRupees(subtotal), fontWeight = FontWeight.Bold)
                            }
                            if (savings > 0) {
                                Text("You save ${formatRupees(savings)} on offers", fontSize = 12.sp, color = OfferRed, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = onCheckout,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CleanMinPrimary)
                            ) { Text("Place order", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }
    }

}

// ---------------------------------------------------------------- Shared bits

@Composable
private fun PreviewNote() {
    Surface(
        color = Color(0xFFFFF7ED),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFFED7AA)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Info, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                "Sample items, prices and photos. Ordering opens soon.",
                fontSize = 12.sp,
                color = Color(0xFF7C2D12)
            )
        }
    }
}

/** Product / category photo with an emoji tile underneath (shown while loading, offline, or with no photo). */
@Composable
internal fun ShopImage(url: String, emoji: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Box(
        modifier.background(Brush.linearGradient(listOf(CleanMinPrimaryContainer, Color(0xFFF1F5E9)))),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = 40.sp)
        val model: Any? = if (url.startsWith(ShopStore.MEDIA_PREFIX)) {
            produceState<java.io.File?>(null, url) { value = ShopStore.mediaFile(url) }.value
        } else url.takeIf { it.isNotBlank() }
        if (model != null) {
            AsyncImage(
                model = ImageRequest.Builder(context).data(model).crossfade(true).build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }
    }
}


/** Remembers that the "Shop coming soon" pop-up was seen during this app launch. */
private object ComingSoonNotice {
    var shownThisLaunch by mutableStateOf(false)
}

/** Big notice at the top of the Shop while it shows sample items. */
@Composable
private fun ComingSoonBanner(compact: Boolean = false) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFFFFF7ED),
        border = BorderStroke(1.5.dp, Color(0xFFF59E0B)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = if (compact) 10.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Storefront,
                contentDescription = null,
                tint = Color(0xFFB45309),
                modifier = Modifier.size(if (compact) 26.dp else 36.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    "COMING SOON",
                    fontSize = if (compact) 18.sp else 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF9A3412),
                    letterSpacing = 1.sp
                )
                Text(
                    "Sample items, prices & photos only. Cart checkout and ordering open soon.",
                    fontSize = if (compact) 12.sp else 13.sp,
                    color = Color(0xFF7C2D12),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
