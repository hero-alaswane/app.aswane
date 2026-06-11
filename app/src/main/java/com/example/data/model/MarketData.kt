package com.example.data.model

import com.example.data.local.FavoriteOfferEntity
import kotlin.math.*

// --- Data Models ---

enum class MarketCategory(val id: String, val titleAr: String, val titleEn: String) {
    GROCERY("grocery", "مواد غذائية", "Groceries"),
    ELECTRONICS("electronics", "إلكترونيات", "Electronics"),
    FURNITURE("furniture", "أثاث", "Furniture"),
    APPAREL("apparel", "ملابس", "Apparel"),
    RESTAURANTS("restaurants", "مطاعم", "Restaurants"),
    APPLIANCES("appliances", "أجهزة منزلية", "Home Appliances"),
    OTHERS("others", "أخرى", "Others & Misc")
}

data class Store(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val logoBgColor: String, // Hex color code for custom high-contrast visual badge
    val descriptionAr: String,
    val descriptionEn: String
)

data class StoreBranch(
    val storeId: String,
    val nameAr: String,
    val nameEn: String,
    val latitude: Double,
    val longitude: Double,
    val cityAr: String,
    val cityEn: String
) {
    // Distance in km from user's simulated coordinate
    var calculatedDistance: Double = 0.0
}

data class ProductOffer(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val category: MarketCategory,
    val storeId: String,
    val originalPrice: Double,
    val discountedPrice: Double,
    val validUntil: String,
    val imageUrl: String, // Can refer to beautiful placeholder identifiers
    val descriptionAr: String,
    val descriptionEn: String,
    val isBestDeal: Boolean = false,
    val viewsCount: Int = (20..500).random(),
    val tagAr: String? = null,
    val tagEn: String? = null
) {
    val discountPercentage: Int
        get() = if (originalPrice > 0) (((originalPrice - discountedPrice) / originalPrice) * 100).toInt() else 0
}

data class Brochure(
    val id: String,
    val storeId: String,
    val titleAr: String,
    val titleEn: String,
    val validUntilAr: String,
    val validUntilEn: String,
    val pagesCount: Int,
    val pages: List<String>, // List of image placeholders or brochure sheet visual mock descriptions
    val views: Int = (150..2300).random()
)

data class PriceComparisonResult(
    val productName: String,
    val storeId: String,
    val price: Double,
    val descriptionAr: String,
    val descriptionEn: String,
    val availabilityStatusAr: String,
    val availabilityStatusEn: String,
    val isCheapest: Boolean = false
)

// --- Simulated Geographic Landmarks for Proximity Calculations ---

data class SimulatedLocation(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val latitude: Double,
    val longitude: Double
)

object MarketData {

    val LOCATIONS = listOf(
        SimulatedLocation("dubai_mall", "دبي (برج خليفة / دبي مول)", "Dubai (Burj Khalifa / Dubai Mall)", 25.1972, 55.2744),
        SimulatedLocation("ad_mosque", "أبوظبي (جامع الشيخ زايد)", "Abu Dhabi (Sheikh Zayed Mosque)", 24.4128, 54.4749),
        SimulatedLocation("shj_rolla", "الشارقة (ميدان الرولا)", "Sharjah (Rolla Square)", 25.3575, 55.3900),
        SimulatedLocation("ajman_city", "عجمان (عجمان سيتي سنتر)", "Ajman (Ajman City Centre)", 25.4055, 55.4855)
    )

    val STORES = listOf(
        Store("carrefour", "كارفور", "Carrefour", "#004B93", "كل ما تحتاجه تحت سقف واحد في الإمارات", "Everything you need under one roof in UAE"),
        Store("lulu", "لولو هايبر ماركت", "LuLu Hypermarket", "#F39C12", "توفير لا ينتهي وعروض طازجة يومية", "Where the world comes to shop - fresh daily specials"),
        Store("nesto", "نستو", "Nesto", "#C0392B", "عروض الدرهم المذهلة والجودة المناسبة", "Unbeatable deals and top values every single week"),
        Store("ansar", "أنصار جاليري", "Ansar Gallery", "#8E44AD", "وجهة التسوق العائلية الشاملة دبي والشارقة", "Premium mall and retail outlets for the whole family"),
        Store("safari", "سفاري مول", "Safari Mall", "#16A085", "تسوق ممتع وعروض مميزة في عجمان والشارقة", "A magnificent destination of discounts in the Emirates"),
        Store("viva", "فيفا سوبر ماركت", "Viva Supermarket", "#D35400", "أرخص الأسعار اليومية بجودة فريدة", "UAE's absolute fresh discount superstore chain"),
        Store("choithrams", "شويترام", "Choithrams", "#2980B9", "طعم المنزل مع جودة استثنائية وعالمية", "A taste of home with premium worldwide retail quality"),
        Store("spinneys", "سبينيس", "Spinneys", "#27AE60", "عالم متكامل للمنتجات الفاخرة والطازجة العضوية", "Fresh food and luxury organic produce specialists"),
        Store("unioncoop", "الاتحاد التعاونية", "Union Coop", "#1A5276", "المؤسسة الوطنية الأولى لدعم المستهلك والمواطن", "UAE's largest consumer cooperative society"),
        Store("sharafdg", "شرف دي جي", "Sharaf DG", "#E74C3C", "موطن الأجهزة الكهربائية والإلكترونية الأقوى", "Your ultimate electronics destination in the Emirates"),
        Store("ikea", "إيكيا", "Ikea", "#0051BA", "أفكار ذكية لتأثيث منزلك بتكلفة منخفضة ومودرن", "Smart home furnishings and meatballs at low price tag"),
        Store("amazon", "أمازون الإمارات", "Amazon UAE", "#FF9900", "أكبر متجر إلكتروني مع تسليم صاروخي وخاص خصم", "UAE's absolute biggest online marketplace and e-stores"),
        Store("noon", "نون", "Noon", "#FFE600", "سوبرماركت، أجهزة كهربائية وموضة شحن سريع", "Your home-grown UAE marketplace with lightning speed deliveries"),
        Store("d2d", "دي تو دي", "Day to Day", "#C0392B", "عروض التوفير الأسطورية وكل شيء بـ 1 إلى 10 درهم", "UAE's favorite discount department market from 1 to 10 AED")
    )

    // Expanded High-Fidelity Offers representation
    val OFFERS = listOf(
        ProductOffer(
            "o1",
            "أرز بسمتي فاخر تيلدا 5 كجم",
            "Tilda Pure Basmati Rice 5kg",
            MarketCategory.GROCERY,
            "carrefour",
            58.50,
            38.99,
            "2026-06-18",
            "https://images.unsplash.com/photo-1586201375761-83865001e31c?q=80&w=300",
            "أرز بسمتي نقي طويل الحبة ومثالي للعشاء الفاخر. كارفور يمنحك التوفير الأقوى.",
            "Long grain basmati rice, aromatic and delicious. Major savings exclusively at Carrefour.",
            isBestDeal = true,
            tagAr = "الأكثر مبيعاً",
            tagEn = "Best Seller"
        ),
        ProductOffer(
            "o2",
            "حليب كامل الدسم المراعي 4 لتر",
            "Almarai Fresh Milk Full Cream 4L",
            MarketCategory.GROCERY,
            "lulu",
            24.50,
            17.50,
            "2026-06-15",
            "https://images.unsplash.com/photo-1550583724-b2692b85b150?q=80&w=300",
            "حليب طازج 100% غني بالكالسيوم والفيتامينات، عروض لولو اليومية.",
            "100% fresh cow milk packed with nutrients, Lulu special price.",
            isBestDeal = true,
            tagAr = "عرض قوي",
            tagEn = "Super Deal"
        ),
        ProductOffer(
            "o3",
            "آيفون 15 برو 256 جيجابايت تيتانيوم",
            "iPhone 15 Pro 256GB Titanium",
            MarketCategory.ELECTRONICS,
            "noon",
            4299.0,
            3450.0,
            "2026-06-20",
            "https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?q=80&w=300",
            "هاتف آبل الأحدث بمعالجه الجبار وتصميمه المقاوم للصدمات بسعر غير مسبوق من نون.",
            "Apple's stellar smartphone with a dynamic titanium body and pro camera at competitive price.",
            isBestDeal = true,
            tagAr = "خصم ناري",
            tagEn = "Hot Price"
        ),
        ProductOffer(
            "o4",
            "خلاط منزلي كهربائي فيليبس 2 سرعة",
            "Philips Core Blender 2-Speed",
            MarketCategory.APPLIANCES,
            "sharafdg",
            199.00,
            119.00,
            "2026-06-16",
            "https://images.unsplash.com/photo-1578643463396-0997cb5328c1?q=80&w=300",
            "خلاط قوي سعة 1.5 لتر مع مفرمة لحاف ومطحنة حبوب البن تكنولوجيا متطورة شرف دي جي.",
            "Robust 1.5L blender with accessories, perfect for daily kitchen chores at Sharaf DG.",
            tagAr = "موصى به",
            tagEn = "Recommended"
        ),
        ProductOffer(
            "o5",
            "طاولة طعام إيكيا رملية أنيقة 4 مقاعد",
            "Ikea Sandsberg Elegant Dining Table",
            MarketCategory.FURNITURE,
            "ikea",
            349.00,
            245.00,
            "2026-06-30",
            "https://images.unsplash.com/photo-1615066390971-03e4e1c36ddf?q=80&w=300",
            "تصميم إسكندنافي كلاسيكي يناسب البيوت العصرية المحدودة المساحة.",
            "Classic Scandianvian design that fits beautifully inside cosy layouts.",
            isBestDeal = false,
            tagAr = "إيكيا كلاسيك",
            tagEn = "Ikea Classic"
        ),
        ProductOffer(
            "o6",
            "قميص رجالي صيفي قطن 100% أنيق",
            "Mens Summer 100% Premium Cotton Shirt",
            MarketCategory.APPAREL,
            "ansar",
            89.00,
            49.00,
            "2026-06-15",
            "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?q=80&w=300",
            "خامة قطنية مريحة وباردة لتلائم حرارة الصيف مع تصاميم عصرية.",
            "Light and breathable cotton shirt to survive the summer with ultimate swag.",
            tagAr = "صيف دبي",
            tagEn = "Summer Style"
        ),
        ProductOffer(
            "o7",
            "وجبة كباب عائلية لشخصين مع المقبلات",
            "Family Kabab Combo for 2 with Sides",
            MarketCategory.RESTAURANTS,
            "safari",
            75.00,
            45.00,
            "2026-06-14",
            "https://images.unsplash.com/photo-1603360946369-dc9bb6258143?q=80&w=300",
            "مشويات حلب على دهر الفحم متبل بالبهارات الشهية مع حمص وخبز ومشروبات باردة.",
            "BBQ grilled kababs over charcoal with hummus, hot breads, and refreshing drinks.",
            tagAr = "وجبة مشبعة",
            tagEn = "Meal Deal"
        ),
        ProductOffer(
            "o8",
            "تونة خفيفة في زيت دوار الشمس سيبلو 3 حبات",
            "Siblou Light Tuna in Sunflower Oil 3-Pack",
            MarketCategory.GROCERY,
            "viva",
            22.95,
            12.50,
            "2026-06-19",
            "https://images.unsplash.com/photo-1534422298391-e4f8c172dddb?q=80&w=300",
            "تونة ممتازة لحم متماسك وصحي خيار رائع للريجيم وصناعة السندوتشات عروض فيفا.",
            "High quality meat chunks. Perfect healthy dinner at absolute lowest price via VIVA.",
            isBestDeal = true,
            tagAr = "أرخص سعر",
            tagEn = "Lowest Price"
        ),
        ProductOffer(
            "o9",
            "شاشة ذكية إل جي 55 بوصة بدقة 4K",
            "LG 55-inch Premium 4K Smart TV",
            MarketCategory.ELECTRONICS,
            "amazon",
            2199.0,
            1349.0,
            "2026-06-17",
            "https://images.unsplash.com/photo-1593305841991-05c297ba4575?q=80&w=300",
            "سينما غامرة في صالتك مع نظام WebOS المتطور وشحن فائق السرعة عبر تطبيق أمازون الإمارات.",
            "Cinema-like experience at home with UHD sharpness under Amazon direct delivery ecosystem.",
            isBestDeal = true,
            tagAr = "توفير 850 درهم",
            tagEn = "Save 850 AED"
        ),
        ProductOffer(
            "o10",
            "زيت نباتي حياة للطبخ والقلي 1.5 لتر",
            "Hayat Vegetable Cooking Oil 1.5L",
            MarketCategory.GROCERY,
            "nesto",
            14.50,
            8.99,
            "2026-06-16",
            "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?q=80&w=300",
            "زيت نقي خفيف ومثالي لتحضير الوجبات، عروض نستو الخارقة للعادة.",
            "Pure and lightweight vegetable oil, Nesto unbelievable promotion.",
            isBestDeal = false,
            tagAr = "سعر مجنون",
            tagEn = "Crazy Price"
        )
    )

    // Official Brochures (Catalogues) for 14 stores
    val BROCHURES = listOf(
        Brochure(
            "b1", "carrefour", "عروض الصيف الكبرى والسلع الاستهلاكية", "Grand Summer Smart Grocery Bargains", "١٨ يونيو ٢٠٢٦", "18 June 2026", 4,
            listOf("https://images.unsplash.com/photo-1542838132-92c53300491e?q=80&w=300")
        ),
        Brochure(
            "b2", "lulu", "مهرجان المأكولات الطازجة وأسعار زمان", "Lulu Weekly Freshness Festival & Low Rates", "١٥ يونيو ٢٠٢٦", "15 June 2026", 6,
            listOf("https://images.unsplash.com/photo-1578916171728-46686eac8d58?q=80&w=300")
        ),
        Brochure(
            "b3", "nesto", "تخفيضات أسبوع التوفير في دبي والشارقة", "Nesto Dubai Smart Save Weekend", "١٦ يونيو ٢٠٢٦", "16 June 2026", 8,
            listOf("https://images.unsplash.com/photo-1534723452862-4c874018d66d?q=80&w=300")
        ),
        Brochure(
            "b4", "viva", "بروشور التوفير الجديد - كل شيء بأقل الأسعار", "Viva Fresh Low Cost Catalog", "١٩ يونيو ٢٠٢٦", "19 June 2026", 4,
            listOf("https://images.unsplash.com/photo-1601599561263-60a5e2618e69?q=80&w=300")
        ),
        Brochure(
            "b5", "sharafdg", "مهرجان الإلكترونيات السنوي للهواتف والكومبيوتر", "Sharaf DG Mega Tech Leaflet", "٢٥ يونيو ٢٠٢٦", "25 June 2026", 5,
            listOf("https://images.unsplash.com/photo-1601599561096-f87c95012489?q=80&w=300")
        ),
        Brochure(
            "b6", "unioncoop", "عروض السلة الاستهلاكية الكبرى لأعضاء تعاونية", "Union Coop Grand Basket Family Leaflet", "١٧ يونيو ٢٠٢٦", "17 June 2026", 6,
            listOf("https://images.unsplash.com/photo-1542838132-92c53300491e?q=80&w=300")
        )
    )

    // High Density Branches coordinates around major Emirates centers
    val BRANCHES = listOf(
        // Carrefour
        StoreBranch("carrefour", "كارفور - مول الإمارات دبي", "Carrefour - Mall of the Emirates", 25.1181, 55.2006, "دبي", "Dubai"),
        StoreBranch("carrefour", "كارفور - دبي مول دبي", "Carrefour - Dubai Mall Mall", 25.1972, 55.2744, "دبي", "Dubai"),
        StoreBranch("carrefour", "كارفور - مارينا مول أبوظبي", "Carrefour - Marina Mall AD", 24.4647, 54.3218, "أبوظبي", "Abu Dhabi"),
        StoreBranch("carrefour", "كارفور - سيتي سنتر الشارقة", "Carrefour - City Centre Sharjah", 25.3284, 55.3980, "الشارقة", "Sharjah"),
        StoreBranch("carrefour", "كارفور - سيتي سنتر عجمان", "Carrefour - City Centre Ajman", 25.4055, 55.4855, "عجمان", "Ajman"),

        // Lulu
        StoreBranch("lulu", "لولو هايبر ماركت - البرشاء دبي", "Lulu Hypermarket - Al Barsha Dubai", 25.1150, 55.2100, "دبي", "Dubai"),
        StoreBranch("lulu", "لولو هايبر ماركت - الخالدية أبوظبي", "Lulu - Al Khalidya Abu Dhabi", 24.4670, 54.3490, "أبوظبي", "Abu Dhabi"),
        StoreBranch("lulu", "لولو هايبر ماركت - البحيرة الشارقة", "Lulu Hypermarket - Al Buhaira", 25.3350, 55.3890, "الشارقة", "Sharjah"),
        StoreBranch("lulu", "لولو هايبر ماركت - الرميلة عجمان", "Lulu Hypermarket - Al Rumaila", 25.4120, 55.4410, "عجمان", "Ajman"),

        // Nesto
        StoreBranch("nesto", "نستو هايبر ماركت - ديرة دبي", "Nesto Hypermarket - Deira Dubai", 25.2630, 55.3110, "دبي", "Dubai"),
        StoreBranch("nesto", "نستو هايبر ماركت - المويحات عجمان", "Nesto Hypermarket - Al Mowaihat", 25.3850, 55.4920, "عجمان", "Ajman"),
        StoreBranch("nesto", "نستو هايبر ماركت - مصفح أبوظبي", "Nesto Hypermarket - Musaffah AD", 24.3410, 54.5120, "أبوظبي", "Abu Dhabi"),
        StoreBranch("nesto", "نستو هايبر ماركت - أبو شعارة الشارقة", "Nesto Hypermarket - Abu Shagara", 25.3390, 55.4020, "الشارقة", "Sharjah"),

        // Viva
        StoreBranch("viva", "فيفا هايبر ماركت - بر دبي دبي", "VIVA Supermarket - Bur Dubai", 25.2500, 55.2980, "دبي", "Dubai"),
        StoreBranch("viva", "فيفا هايبر ماركت - القاسمية الشارقة", "VIVA Supermarket - Al Qasimia", 25.3450, 55.3950, "الشارقة", "Sharjah"),
        StoreBranch("viva", "فيفا هايبر ماركت - الروضة عجمان", "VIVA Supermarket - Al Rawda", 25.3910, 55.4740, "عجمان", "Ajman"),

        // Sharaf DG
        StoreBranch("sharafdg", "شرف دي جي - تايمز سكوير دبي", "Sharaf DG - Times Square Dubai", 25.1380, 55.2210, "دبي", "Dubai"),
        StoreBranch("sharafdg", "شرف دي جي - أبوظبي مول", "Sharaf DG - Abu Dhabi Mall", 24.4960, 54.3850, "أبوظبي", "Abu Dhabi"),

        // Ikea
        StoreBranch("ikea", "إيكيا - جبل علي دبي", "Ikea - Jebel Ali Festival Plaza", 25.0250, 55.1280, "دبي", "Dubai"),
        StoreBranch("ikea", "إيكيا - جزيرة ياس أبوظبي", "Ikea - Yas Island Abu Dhabi", 24.4900, 54.6010, "أبوظبي", "Abu Dhabi"),

        // Unioncoop
        StoreBranch("unioncoop", "الاتحاد التعاونية - البرشاء دبي", "Union Coop - Al Barsha Dubai", 25.1110, 55.2250, "دبي", "Dubai"),
        StoreBranch("unioncoop", "الاتحاد التعاونية - العوير دبي", "Union Coop - Al Awir branch", 25.1720, 55.3950, "دبي", "Dubai")
    )

    // Underpinning search indices to emulate "البحث عن أي منتج وإظهار أرخص سعر متاح في الإمارات"
    val STATIC_COMPARE_INDEX = mapOf(
        "حليب" to listOf("Milk", "fresh milk", "Almarai milk"),
        "milk" to listOf("Milk", "fresh milk", "Almarai milk"),
        "أرز" to listOf("Rice", "basmati rice", "tilda rice"),
        "rice" to listOf("Rice", "basmati rice", "tilda rice"),
        "آيفون" to listOf("iPhone 15 Pro", "iPhone", "Apple mobile"),
        "iphone" to listOf("iPhone 15 Pro", "iPhone", "Apple mobile"),
        "شاشة" to listOf("LG Smart TV 55", "TV", "Television"),
        "tv" to listOf("LG Smart TV 55", "TV", "Television"),
        "زيت" to listOf("Vegetable Cooking Oil", "hayat oil", "frying oil"),
        "oil" to listOf("Vegetable Cooking Oil", "hayat oil", "frying oil"),
        "خلاط" to listOf("Philips Blender", "Blender", "kitchen mixer"),
        "blender" to listOf("Philips Blender", "Blender", "kitchen mixer"),
        "أثاث" to listOf("Ikea Sandsberg Table", "Table", "dinning desk"),
        "table" to listOf("Ikea Sandsberg Table", "Table", "dinning desk")
    )

    /**
     * Calculates distance using the Haversine formula
     */
    fun calculateHaversineDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Earth's radius in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    /**
     * Recalculates distances for all branches and returns the ones sorted by proximity
     */
    fun getBranchesSortedByDistance(userLat: Double, userLon: Double, filterStoreId: String? = null): List<StoreBranch> {
        val result = BRANCHES.filter { filterStoreId == null || it.storeId == filterStoreId }
            .map { branch ->
                val updated = branch.copy()
                updated.calculatedDistance = calculateHaversineDistance(userLat, userLon, branch.latitude, branch.longitude)
                updated
            }
        return result.sortedBy { it.calculatedDistance }
    }

    /**
     * Custom smart search comparative generator across the 14 Emirati stores to show cheapest available price
     */
    fun searchAndComparePrices(query: String): List<PriceComparisonResult> {
        if (query.trim().isEmpty()) return emptyList()

        val normalizedQuery = query.trim().lowercase()
        // Try to match a key index to output realistic relative shopping comparison data
        val matchedSubject = STATIC_COMPARE_INDEX.entries.firstOrNull { entry ->
            normalizedQuery.contains(entry.key) || entry.value.any { it.lowercase().contains(normalizedQuery) }
        }?.key ?: ""

        val subjectEn = when (matchedSubject) {
            "milk" -> "Almarai Fresh Milk 1 Gallon (3.8L)"
            "rice" -> "Tilda Pure Basmati Long Grain Rice 5kg"
            "iphone" -> "Apple iPhone 15 Pro 256GB (Local UAE warranty)"
            "tv" -> "LG Premium Smart WebOS TV 55-inch UHD 4K"
            "oil" -> "Hayat Premium Vegetable Frying Oil 1.5L"
            "blender" -> "Philips Core 2-Speed 1.5L Blender"
            "table" -> "Ikea Sandsberg Sandy Dining Table + 4 Chairs"
            else -> "${query.trim().replaceFirstChar { it.uppercase() }} (UAE Edition)"
        }

        val subjectAr = when (matchedSubject) {
            "milk" -> "طازج حليب المراعي كامل الدسم ١ جالون"
            "rice" -> "أرز تيلدا بسمتي هندي ممتاز حبة طويلة ٥ كجم"
            "iphone" -> "آبل آيفون ١٥ برو ٢٥٦ جيجابايت مع الضمان المحلي"
            "tv" -> "تلفزيون ذكي إل جي ٥٥ بوصة بدقة فور كي وتكنولوجيا ذكية"
            "oil" -> "زيت حياة نباتي صحي مكرر للطهي والقلي ١.٥ لتر"
            "blender" -> "خلاط كهربائي فيليبس سعة ١.٥ لتر سرعات متعددة"
            "table" -> "طاولة طعام إيكيا رملية أنيقة مع ٤ كراسي فخمة"
            else -> "منتج ${query.trim()} (إصدار ومواصفات الإمارات)"
        }

        // Generate comparative pricing across a subset of random stores from the 14 monitored stores
        val storesToInclude = when (matchedSubject) {
            "milk", "rice", "oil" -> listOf("carrefour", "lulu", "nesto", "viva", "unioncoop", "choithrams", "spinneys", "d2d")
            "iphone", "tv" -> listOf("amazon", "noon", "sharafdg", "carrefour", "lulu", "ansar")
            "table" -> listOf("ikea", "ansar", "safari", "d2d")
            else -> STORES.map { it.id }.shuffled().take(5)
        }

        val basePrice = when (matchedSubject) {
            "milk" -> 22.0
            "rice" -> 45.0
            "iphone" -> 3600.0
            "tv" -> 1500.0
            "oil" -> 11.5
            "blender" -> 140.0
            "table" -> 290.0
            else -> (25..800).random().toDouble()
        }

        val results = storesToInclude.mapIndexed { idx, storeId ->
            // Introduce realistic price spreads depending on store tiering
            val coefficient = when (storeId) {
                "viva", "d2d" -> 0.82 // Cheap discounters
                "nesto" -> 0.88 // Affordable
                "lulu", "unioncoop" -> 0.95 // Moderate
                "carrefour", "noon", "amazon" -> 1.0 // Base index
                "spinneys", "choithrams" -> 1.15 // High-end premium
                "sharafdg", "ikea" -> 1.05
                else -> 1.0
            }
            // Add slight deterministic variance so price comparison is consistent per store order
            val uniqueVariance = 1.0 - (idx * 0.02) + (storeId.hashCode() % 50) / 1000.0
            val comparisonPrice = (basePrice * coefficient * uniqueVariance)
            val roundedPrice = (comparisonPrice * 20).roundToInt() / 20.0 // Round to nearest 0.05 AED

            val isAvailable = (storeId.hashCode() % 10) < 9
            val statusEn = if (isAvailable) "In Stock" else "Out of Stock"
            val statusAr = if (isAvailable) "متوفر" else "غير متوفر"

            PriceComparisonResult(
                productName = subjectEn,
                storeId = storeId,
                price = roundedPrice,
                descriptionAr = subjectAr,
                descriptionEn = subjectEn,
                availabilityStatusAr = statusAr,
                availabilityStatusEn = statusEn
            )
        }

        // Rank who is the cheapest
        val availableOnes = results.filter { it.availabilityStatusEn == "In Stock" }
        if (availableOnes.isEmpty()) return results
        val lowestPrice = availableOnes.minOf { it.price }
        return results.map { item ->
            if (item.price == lowestPrice && item.availabilityStatusEn == "In Stock") {
                item.copy(isCheapest = true)
            } else {
                item
            }
        }.sortedBy { it.price }
    }
}
