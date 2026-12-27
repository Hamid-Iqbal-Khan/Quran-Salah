package com.hamidiqbal.quransalah.data.shop

/**
 * Shop catalogue.
 *
 * PLACEHOLDER DATA: the items, prices and photos below are samples so the shop can be seen and tried.
 * Photos are free-licence pictures from Unsplash (https://unsplash.com/license), loaded from the internet.
 * Replace [ShopCatalog.products] with your own articles (or load them from the cloud) before selling.
 */
data class ShopCategory(
    val id: String,
    val name: String,
    val subtitle: String,
    /** Kinds of item inside the category, shown as filter chips. */
    val types: List<String>,
    /** Cover photo; blank = drawn icon tile. */
    val imageUrl: String,
    val emoji: String
)

data class ShopProduct(
    val id: String,
    val categoryId: String,
    val type: String,
    val name: String,
    val description: String,
    /** Price in rupees. */
    val price: Int,
    /** Price before the offer; 0 = no offer. */
    val mrp: Int = 0,
    val imageUrl: String,
    val sizes: List<String> = emptyList(),
    val inStock: Boolean = true,
    /** More photos after [imageUrl] (links or "media:<id>"). */
    val extraImages: List<String> = emptyList(),
    /** Video link (YouTube, Instagram, Drive...). */
    val videoUrl: String = "",
    /** Link to buy this item in an online store. */
    val storeUrl: String = "",
    /** Hidden from shoppers (Admins still see it). */
    val hidden: Boolean = false,
    /** True for products added by an Admin (stored in the cloud), false for built-in samples. */
    val fromCloud: Boolean = false,
    /** Ids of the physical stores ([ShopOutlet]) where this item is available. */
    val outletIds: List<String> = emptyList()
) {
    val images: List<String> get() = (listOf(imageUrl) + extraImages).filter { it.isNotBlank() }
    val isOnOffer: Boolean get() = mrp > price
    val discountPercent: Int get() = if (isOnOffer) ((mrp - price) * 100 / mrp) else 0
}

/** A physical store (shop) with a location, added by an Admin; shown to shoppers by distance. */
data class ShopOutlet(
    val id: String = "",
    val name: String,
    val address: String = "",
    val latitude: Double,
    val longitude: Double,
    val phone: String = "",
    val hours: String = ""
) {
    val mapsUrl: String get() = "https://www.google.com/maps/search/?api=1&query=$latitude,$longitude"

    fun distanceKm(lat: Double, lng: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(latitude - lat)
        val dLng = Math.toRadians(longitude - lng)
        val a = Math.sin(dLat / 2).let { it * it } +
            Math.cos(Math.toRadians(lat)) * Math.cos(Math.toRadians(latitude)) * Math.sin(dLng / 2).let { it * it }
        return r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
    }
}

object ShopCatalog {

    /** Builds a sized Unsplash image link from a photo id. */
    private fun img(id: String, w: Int = 600) =
        "https://images.unsplash.com/photo-$id?auto=format&fit=crop&w=$w&q=70"

    // Photos (free Unsplash licence)
    private val CAPS_1 = img("1782237319321-bac65528d4a5")
    private val CAPS_2 = img("1765039425131-898be9e42b16")
    private val CAPS_3 = img("1768125806557-f0f180d77d66")
    private val HIJAB_1 = img("1585728748176-455ac5eed962")
    private val HIJAB_2 = img("1542380841-5eef57349ca1")
    private val HIJAB_3 = img("1693985007521-e08e64770947")
    private val VEIL_1 = img("1610117688139-6cf7225fb50d")
    private val VEIL_2 = img("1729200688422-e4ffe8ac73a1")
    private val ABAYA_1 = img("1772474500365-c2c520545f44")
    private val ABAYA_2 = img("1772474578035-bebcd90b355d")
    private val ABAYA_3 = img("1752794673269-dc356838c5fd")
    private val ABAYA_4 = img("1728487235101-664d87965931")
    private val THOBE_1 = img("1616147147027-60d49d3582c4")
    private val THOBE_2 = img("1789013761583-11f9c41bb6a1")
    private val JUBBA_1 = img("1756412066323-a336d2becc10")
    private val JUBBA_2 = img("1781106300863-9d309ef97d17")
    private val JUBBA_3 = img("1756412066334-faa0ba38261f")
    private val ATTAR_1 = img("1646149757906-e6e9e9a7c77f")
    private val ATTAR_2 = img("1612784641667-365798bba014")
    private val ATTAR_3 = img("1738414808975-201966230c59")
    private val ATTAR_4 = img("1739190940453-20900e9d18fb")
    private val ATTAR_5 = img("1700665053090-e64274eeba84")
    private val TASBIH_1 = img("1682761794593-9687dcfd1d1c")
    private val TASBIH_2 = img("1762328490563-9b9c300fba3e")
    private val TASBIH_3 = img("1778616364918-34490657598f")
    private val MAT_1 = img("1600814832809-579119f47045")
    private val MAT_2 = img("1761958150507-7bcc80840cf9")
    private val QURAN_1 = img("1587617425953-9075d28b8c46")
    private val QURAN_2 = img("1596125160970-6f02eeba00d3")
    private val QURAN_3 = img("1580220810949-e7ddee6a4954")

    val offerBannerImage = img("1587617425953-9075d28b8c46", 1000)

    val categories = listOf(
        ShopCategory("caps", "Caps & Kufi", "Skull caps, kufi, taqiyah", listOf("Skull cap", "Kufi", "Taqiyah", "Rumal & Turban"), CAPS_1, "🧢"),
        ShopCategory("hijab", "Hijab", "Everyday & occasion scarves", listOf("Jersey", "Chiffon", "Instant", "Underscarf"), HIJAB_1, "🧕"),
        ShopCategory("niqab", "Niqab", "Single & multi-layer", listOf("Single layer", "Two layer", "Tie-back"), VEIL_2, "🖤"),
        ShopCategory("burqa", "Burqa & Abaya", "Open, closed & umbrella cut", listOf("Abaya", "Burqa", "Jilbab", "Kids"), ABAYA_3, "👗"),
        ShopCategory("thobe", "Thobe", "Daily & Jumu'ah thobes", listOf("Saudi", "Emirati", "Moroccan", "Kids"), THOBE_1, "👘"),
        ShopCategory("jubba", "Jubba & Kurta", "Jubba, kurta-pyjama, bisht", listOf("Jubba", "Kurta pyjama", "Bisht"), JUBBA_1, "🥻"),
        ShopCategory("dresses", "Islamic Dresses", "Modest dresses & sets", listOf("Maxi dress", "Prayer dress", "Co-ord set"), ABAYA_2, "✨"),
        ShopCategory("fragrance", "Fragrances", "Attar, oud, bakhoor & musk", listOf("Attar", "Oud", "Bakhoor", "Musk"), ATTAR_2, "🌹"),
        ShopCategory("tasbih", "Tasbih", "Wooden, stone & digital", listOf("33 beads", "99 beads", "Digital counter"), TASBIH_1, "📿"),
        ShopCategory("miswak", "Miswak", "Natural Sunnah toothstick", listOf("Single", "Family pack", "With case"), "", "🌿"),
        ShopCategory("mats", "Prayer Mats", "Janamaz, travel & kids", listOf("Janamaz", "Travel", "Kids"), MAT_1, "🕌"),
        ShopCategory("books", "Quran & Books", "Mushaf, rehal & kids books", listOf("Mushaf", "Rehal stand", "Kids books"), QURAN_3, "📖")
    )

    private val S_M_L = listOf("S", "M", "L", "XL", "XXL")
    private val THOBE_SIZES = listOf("52", "54", "56", "58", "60", "62")

    val products = listOf(
        // Caps & Kufi
        ShopProduct("cap1", "caps", "Skull cap", "Crochet Skull Cap (White)", "Soft, breathable cotton crochet cap for daily salah.", 149, 199, CAPS_2),
        ShopProduct("cap2", "caps", "Kufi", "Embroidered Kufi Cap", "Stiff kufi with fine thread embroidery. Fits most heads.", 299, 0, CAPS_1),
        ShopProduct("cap3", "caps", "Taqiyah", "Kids Taqiyah (Pack of 2)", "Light cotton caps for children.", 199, 249, CAPS_3),
        ShopProduct("cap4", "caps", "Rumal & Turban", "Red & White Rumal", "Classic shemagh-style rumal, 100% cotton.", 449, 0, JUBBA_3),

        // Hijab
        ShopProduct("hj1", "hijab", "Jersey", "Premium Jersey Hijab", "Stretchy, no-slip jersey. Stays in place all day.", 349, 449, HIJAB_1, listOf("Standard")),
        ShopProduct("hj2", "hijab", "Chiffon", "Chiffon Hijab – Ocean Blue", "Light, flowing chiffon for occasions.", 299, 0, HIJAB_2, listOf("Standard")),
        ShopProduct("hj3", "hijab", "Instant", "Instant Hijab – Lilac", "Slip-on hijab, no pins needed.", 399, 499, HIJAB_3, listOf("Standard", "Large")),
        ShopProduct("hj4", "hijab", "Underscarf", "Cotton Underscarf (Set of 3)", "Tube underscarves in black, white and nude.", 249, 0, HIJAB_1),

        // Niqab
        ShopProduct("nq1", "niqab", "Single layer", "Single Layer Niqab", "Breathable georgette with elastic back.", 249, 0, VEIL_2),
        ShopProduct("nq2", "niqab", "Two layer", "Two Layer Saudi Niqab", "Extra layer for full coverage, adjustable ties.", 399, 499, VEIL_1),
        ShopProduct("nq3", "niqab", "Tie-back", "Tie-back Niqab – Black", "Long ties, soft nida fabric.", 299, 0, VEIL_2),

        // Burqa & Abaya
        ShopProduct("ab1", "burqa", "Abaya", "Black Nida Abaya with Lace Cuffs", "Flowing nida abaya with lace and floral detail.", 1899, 2499, ABAYA_1, S_M_L),
        ShopProduct("ab2", "burqa", "Abaya", "Pearl Sleeve Abaya", "Black abaya with pearl and bead work on sleeves.", 2299, 0, ABAYA_2, S_M_L),
        ShopProduct("ab3", "burqa", "Burqa", "Umbrella Cut Burqa", "Full-length umbrella cut, front zip, with matching scarf.", 1499, 1799, VEIL_1, S_M_L),
        ShopProduct("ab4", "burqa", "Jilbab", "Beige Open Jilbab", "Neutral, lightweight open abaya for everyday wear.", 1699, 0, ABAYA_3, S_M_L),
        ShopProduct("ab5", "burqa", "Kids", "Girls' Prayer Abaya", "Easy one-piece abaya for girls (5–12 yrs).", 799, 999, ABAYA_4, listOf("5-6", "7-8", "9-10", "11-12")),

        // Thobe
        ShopProduct("th1", "thobe", "Saudi", "Classic White Saudi Thobe", "Collar thobe in soft poly-cotton, ideal for Jumu'ah.", 1299, 1599, THOBE_1, THOBE_SIZES),
        ShopProduct("th2", "thobe", "Emirati", "Emirati Thobe with Tassel", "Collarless Emirati cut with front tassel.", 1499, 0, THOBE_2, THOBE_SIZES),
        ShopProduct("th3", "thobe", "Moroccan", "Moroccan Hooded Thobe", "Relaxed fit with hood, linen blend.", 1799, 0, JUBBA_2, THOBE_SIZES),
        ShopProduct("th4", "thobe", "Kids", "Boys' White Thobe", "Thobe for boys with matching cap.", 699, 899, CAPS_3, listOf("4-5", "6-7", "8-9", "10-11")),

        // Jubba & Kurta
        ShopProduct("jb1", "jubba", "Jubba", "Brown Arab Jubba", "Warm brown jubba with embroidered neckline.", 1599, 1999, JUBBA_1, THOBE_SIZES),
        ShopProduct("jb2", "jubba", "Jubba", "Olive Green Jubba", "Earthy green jubba, breathable fabric.", 1499, 0, JUBBA_2, THOBE_SIZES),
        ShopProduct("jb3", "jubba", "Kurta pyjama", "White Kurta Pyjama Set", "Cotton kurta with straight pyjama.", 999, 1299, THOBE_1, S_M_L),
        ShopProduct("jb4", "jubba", "Bisht", "Black Bisht with Gold Trim", "Ceremonial cloak for nikah and Eid.", 3499, 0, JUBBA_3, listOf("Free size")),

        // Islamic Dresses
        ShopProduct("dr1", "dresses", "Maxi dress", "Neutral Modest Maxi", "Full-sleeve maxi dress in soft crepe.", 1299, 1599, ABAYA_3, S_M_L),
        ShopProduct("dr2", "dresses", "Prayer dress", "One-piece Prayer Dress", "Wear over clothes for salah; packs small.", 899, 0, ABAYA_4, listOf("Free size")),
        ShopProduct("dr3", "dresses", "Co-ord set", "Black & Gold Co-ord Set", "Kaftan top with wide pants.", 1999, 2399, ABAYA_1, S_M_L),

        // Fragrances
        ShopProduct("fr1", "fragrance", "Attar", "Rose Attar (6 ml)", "Alcohol-free rose oil in a roll-on bottle.", 299, 399, ATTAR_1),
        ShopProduct("fr2", "fragrance", "Oud", "Oud Al Layl (12 ml)", "Deep, woody oud oil. Long lasting.", 899, 0, ATTAR_3),
        ShopProduct("fr3", "fragrance", "Musk", "White Musk (8 ml)", "Clean, soft musk for everyday use.", 349, 449, ATTAR_4),
        ShopProduct("fr4", "fragrance", "Attar", "Jannatul Firdaus (6 ml)", "Classic sweet floral attar.", 249, 0, ATTAR_2),
        ShopProduct("fr5", "fragrance", "Bakhoor", "Bakhoor Burner Set", "Incense chips with a small burner.", 599, 749, ATTAR_5),

        // Tasbih
        ShopProduct("tb1", "tasbih", "33 beads", "Wooden Tasbih – 33 Beads", "Hand-polished wooden beads.", 149, 0, TASBIH_1),
        ShopProduct("tb2", "tasbih", "99 beads", "Amber Stone Tasbih – 99 Beads", "Warm amber-coloured beads with tassel.", 499, 649, TASBIH_2),
        ShopProduct("tb3", "tasbih", "99 beads", "Crystal Tasbih – 99 Beads", "Clear crystal beads, gift box.", 399, 0, TASBIH_3),
        ShopProduct("tb4", "tasbih", "Digital counter", "Digital Tasbih Ring Counter", "Finger counter with LED, resets with a tap.", 199, 299, TASBIH_3),

        // Miswak
        ShopProduct("mw1", "miswak", "Single", "Natural Peelu Miswak", "Fresh, vacuum-packed peelu (arak) stick.", 49, 0, ""),
        ShopProduct("mw2", "miswak", "Family pack", "Miswak Family Pack (6)", "Six vacuum-packed miswak sticks.", 249, 299, ""),
        ShopProduct("mw3", "miswak", "With case", "Miswak with Travel Case", "Miswak with a hygienic snap case.", 129, 0, ""),

        // Prayer mats
        ShopProduct("pm1", "mats", "Janamaz", "Velvet Janamaz – Red", "Soft velvet prayer mat with mihrab design.", 799, 999, MAT_1),
        ShopProduct("pm2", "mats", "Janamaz", "Padded Janamaz – Green", "Extra thick foam padding for knees.", 1199, 0, MAT_2),
        ShopProduct("pm3", "mats", "Travel", "Pocket Travel Mat", "Folds to pocket size, with qibla card.", 349, 449, MAT_2),
        ShopProduct("pm4", "mats", "Kids", "Kids Prayer Mat", "Small, colourful mat for children.", 449, 0, MAT_1),

        // Quran & Books
        ShopProduct("bk1", "books", "Mushaf", "Indo-Pak Quran (13 lines)", "Clear 13-line Indo-Pak script, hard cover.", 499, 0, QURAN_3),
        ShopProduct("bk2", "books", "Rehal stand", "Wooden Rehal Stand", "Hand-carved folding Quran stand.", 399, 549, QURAN_1),
        ShopProduct("bk3", "books", "Mushaf", "Quran with Urdu Translation", "Arabic with Urdu translation, 2 colours.", 699, 899, QURAN_2),
        ShopProduct("bk4", "books", "Kids books", "My First Duas (Kids)", "Picture book of daily duas for children.", 249, 0, QURAN_1)
    )

    fun category(id: String) = categories.firstOrNull { it.id == id }
    fun product(id: String) = products.firstOrNull { it.id == id }
    fun productsIn(categoryId: String) = products.filter { it.categoryId == categoryId }
    val offers: List<ShopProduct> get() = products.filter { it.isOnOffer }.sortedByDescending { it.discountPercent }
}
