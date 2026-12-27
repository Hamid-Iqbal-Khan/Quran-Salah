package com.example.data.shop

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CartLine(val product: ShopProduct, val size: String, val quantity: Int) {
    val key: String get() = ShopCart.key(product.id, size)
    val total: Int get() = product.price * quantity
}

/** Shopping cart kept on the phone (survives restarts). */
object ShopCart {
    private const val PREFS = "shop_cart"
    private const val KEY = "lines"
    private var prefs: SharedPreferences? = null

    /** key = "productId|size" → quantity */
    private val _items = MutableStateFlow<Map<String, Int>>(emptyMap())
    val items: StateFlow<Map<String, Int>> = _items.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs?.getString(KEY, "").orEmpty()
        _items.value = raw.split(";").mapNotNull { entry ->
            val k = entry.substringBeforeLast("=", "")
            val q = entry.substringAfterLast("=", "").toIntOrNull()
            if (k.isBlank() || q == null || q <= 0 || ShopCatalog.product(k.substringBefore("|")) == null) null else k to q
        }.toMap()
    }

    fun key(productId: String, size: String) = "$productId|$size"

    fun add(productId: String, size: String = "", qty: Int = 1) {
        val k = key(productId, size)
        save(_items.value + (k to ((_items.value[k] ?: 0) + qty).coerceAtMost(20)))
    }

    fun setQuantity(lineKey: String, qty: Int) {
        save(if (qty <= 0) _items.value - lineKey else _items.value + (lineKey to qty.coerceAtMost(20)))
    }

    fun clear() = save(emptyMap())

    fun lines(map: Map<String, Int> = _items.value): List<CartLine> = map.mapNotNull { (k, q) ->
        ShopCatalog.product(k.substringBefore("|"))?.let { CartLine(it, k.substringAfter("|", ""), q) }
    }

    private fun save(map: Map<String, Int>) {
        _items.value = map
        prefs?.edit()?.putString(KEY, map.entries.joinToString(";") { "${it.key}=${it.value}" })?.apply()
    }
}
