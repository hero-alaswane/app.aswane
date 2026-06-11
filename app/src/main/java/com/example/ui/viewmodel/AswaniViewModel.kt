package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiClient
import com.example.data.local.AswaniDatabase
import com.example.data.local.FavoriteOfferEntity
import com.example.data.local.ShoppingListProductEntity
import com.example.data.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AppNotification(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val bodyAr: String,
    val bodyEn: String,
    val timestamp: Long = System.currentTimeMillis(),
    var isNew: Boolean = true
)

data class ChatMessage(
    val id: String,
    val content: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class AiConsultationState(
    val isLoading: Boolean = false,
    val result: String? = null,
    val chatHistory: List<ChatMessage> = emptyList(),
    val error: String? = null
)

class AswaniViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AswaniDatabase.getDatabase(application)
    private val favoriteDao = db.favoriteOfferDao()
    private val shoppingDao = db.shoppingListProductDao()

    // --- State: Language & Localization ---
    private val _isArabic = MutableStateFlow(true)
    val isArabic: StateFlow<Boolean> = _isArabic.asStateFlow()

    // Selected simulated location (Ref: MarketData.LOCATIONS)
    private val _currentLocation = MutableStateFlow(MarketData.LOCATIONS[0])
    val currentLocation: StateFlow<SimulatedLocation> = _currentLocation.asStateFlow()

    // --- State: App Navigation Tabs ---
    // Tabs: 0 -> Home/Offers, 1 -> Catalogues, 2 -> Search/Compare, 3 -> AI Buying Expert, 4 -> Favorites & Shopping List
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    // --- State: Home Filtering ---
    private val _selectedCategory = MutableStateFlow<MarketCategory?>(null)
    val selectedCategory: StateFlow<MarketCategory?> = _selectedCategory.asStateFlow()

    private val _selectedStoreId = MutableStateFlow<String?>(null)
    val selectedStoreId: StateFlow<String?> = _selectedStoreId.asStateFlow()

    // --- State: Search & Price Comparison ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _comparisonResults = MutableStateFlow<List<PriceComparisonResult>>(emptyList())
    val comparisonResults: StateFlow<List<PriceComparisonResult>> = _comparisonResults.asStateFlow()

    // --- State: AI Assistant ---
    private val _aiState = MutableStateFlow(AiConsultationState())
    val aiState: StateFlow<AiConsultationState> = _aiState.asStateFlow()

    // --- State: Simulation Alerts (Push Notifications) ---
    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    private val _latestActiveNotification = MutableStateFlow<AppNotification?>(null)
    val latestActiveNotification: StateFlow<AppNotification?> = _latestActiveNotification.asStateFlow()

    // --- State: Room Flow integration ---
    val favoriteOffers: StateFlow<List<FavoriteOfferEntity>> = favoriteDao.getAllFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shoppingList: StateFlow<List<ShoppingListProductEntity>> = shoppingDao.getShoppingList()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Enact automatic mock push alerts to simulate real-time notification arrivals!
        startPeriodicNotificationSimulation()
        
        // Add default welcome message from Al Aswani AI
        val welcomeMsgAr = "أهلاً بك في ذكاء الأَسْوانِي المالي! بقوة الذكاء الاصطناعي، اطلب مني أي نصيحة أو مقارنة لأوفر لك المال في أسواق الإمارات الآن. ما الذي تبحث عنه؟"
        val welcomeMsgEn = "Welcome to Al Aswani Smart Buyer! Powered by AI, ask me any retail advice, market trends, or store comparisons across the UAE to save your cash instantly. How can I help?"
        _aiState.value = _aiState.value.copy(
            chatHistory = listOf(
                ChatMessage("welcome_ai", welcomeMsgAr, isUser = false)
            )
        )
    }

    // --- Actions: Language Toggle ---
    fun toggleLanguage() {
        val nextLangIsAr = !_isArabic.value
        _isArabic.value = nextLangIsAr
        
        // Update welcome message language translation dynamically
        val welcomeId = "welcome_ai"
        val updatedHistory = _aiState.value.chatHistory.map { msg ->
            if (msg.id == welcomeId) {
                if (nextLangIsAr) {
                    msg.copy(content = "أهلاً بك في ذكاء الأَسْوانِي المالي! بقوة الذكاء الاصطناعي، اطلب مني أي نصيحة أو مقارنة لأوفر لك المال في أسواق الإمارات الآن. ما الذي تبحث عنه؟")
                } else {
                    msg.copy(content = "Welcome to Al Aswani Smart Buyer! Powered by AI, ask me any retail advice, market trends, or store comparisons across the UAE to save your cash instantly. How can I help?")
                }
            } else {
                msg
            }
        }
        _aiState.value = _aiState.value.copy(chatHistory = updatedHistory)
    }

    // --- Actions: Geographic Location Selector ---
    fun selectLocation(location: SimulatedLocation) {
        _currentLocation.value = location
        // Push a lovely simulated alert that distances were updated successfully
        triggerNotification(
            titleAr = "تم تحديث الموقع الجغرافي",
            titleEn = "Location Configuration Updated",
            bodyAr = "تم رصد موقعك في ${location.nameAr}. تم إعادة حساب أقرب الفروع لك.",
            bodyEn = "Detected coordinate at ${location.nameEn}. Nearest stores recalculated."
        )
    }

    // --- Actions: Set Tab ---
    fun selectTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    // --- Actions: Categorization & Store Filter ---
    fun toggleCategory(category: MarketCategory) {
        if (_selectedCategory.value == category) {
            _selectedCategory.value = null
        } else {
            _selectedCategory.value = category
        }
    }

    fun toggleStoreFilter(storeId: String) {
        if (_selectedStoreId.value == storeId) {
            _selectedStoreId.value = null
        } else {
            _selectedStoreId.value = storeId
        }
    }

    fun clearFilters() {
        _selectedCategory.value = null
        _selectedStoreId.value = null
    }

    // --- Actions: Price Comparison Search ---
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.trim().length >= 2) {
            _comparisonResults.value = MarketData.searchAndComparePrices(query)
        } else {
            _comparisonResults.value = emptyList()
        }
    }

    // --- Actions: Save Favorites (Room CRUD) ---
    fun toggleFavorite(offer: ProductOffer) {
        viewModelScope.launch {
            val isFav = favoriteOffers.value.any { it.id == offer.id }
            if (isFav) {
                favoriteDao.deleteFavoriteById(offer.id)
            } else {
                favoriteDao.insertFavorite(
                    FavoriteOfferEntity(
                        id = offer.id,
                        title = if (_isArabic.value) offer.titleAr else offer.titleEn,
                        store = offer.storeId,
                        category = offer.category.id,
                        originalPrice = offer.originalPrice,
                        discountedPrice = offer.discountedPrice,
                        discountPercentage = offer.discountPercentage,
                        validUntil = offer.validUntil,
                        imageUrl = offer.imageUrl
                    )
                )
                triggerNotification(
                    titleAr = "تمت الإضافة للمفضلة ❤️",
                    titleEn = "Added to Favorites ❤️",
                    bodyAr = "تم حفظ '${offer.titleAr}' لسهولة الوصول إليها لاحقاً.",
                    bodyEn = "Saved '${offer.titleEn}' to locate offline easily."
                )
            }
        }
    }

    fun removeFavorite(favId: String) {
        viewModelScope.launch {
            favoriteDao.deleteFavoriteById(favId)
        }
    }

    // --- Actions: Price Shopping List (Room CRUD) ---
    fun addShoppingItem(name: String, store: String, price: Double) {
        viewModelScope.launch {
            shoppingDao.insertProduct(
                ShoppingListProductEntity(
                    name = name,
                    store = store,
                    price = price
                )
            )
            triggerNotification(
                titleAr = "تم التخطيط للشراء 🗒️",
                titleEn = "Shopping Item Saved 🗒️",
                bodyAr = "تمت إضافة '$name' إلى قائمة مقارنة الأسعار الخاصة بك.",
                bodyEn = "Added '$name' to your price comparison checklist."
            )
        }
    }

    fun toggleShoppingItem(name: String, isCompleted: Boolean) {
        viewModelScope.launch {
            shoppingDao.toggleChecked(name, isCompleted)
        }
    }

    fun deleteShoppingItem(item: ShoppingListProductEntity) {
        viewModelScope.launch {
            shoppingDao.deleteProduct(item)
        }
    }

    fun clearShoppingList() {
        viewModelScope.launch {
            shoppingDao.clearAll()
        }
    }

    // --- Actions: AI Chat Consulting (Gemini Integrator) ---
    fun sendAiConsultation(userMessage: String) {
        if (userMessage.isBlank()) return

        val userChatMsg = ChatMessage(java.util.UUID.randomUUID().toString(), userMessage, isUser = true)
        val currentHistory = _aiState.value.chatHistory + userChatMsg
        
        _aiState.value = _aiState.value.copy(
            isLoading = true,
            chatHistory = currentHistory,
            error = null
        )

        viewModelScope.launch {
            try {
                val responseText = GeminiClient.getShoppingAdvice(userMessage, _isArabic.value)
                val assistantChatMsg = ChatMessage(
                    java.util.UUID.randomUUID().toString(),
                    responseText,
                    isUser = false
                )
                _aiState.value = _aiState.value.copy(
                    isLoading = false,
                    chatHistory = currentHistory + assistantChatMsg
                )
                
                // Alert user AI gave sound response
                triggerNotification(
                    titleAr = "تحليل الأسواني جاهز آلان! 🤖",
                    titleEn = "Al Aswani Market Analysis Ready! 🤖",
                    bodyAr = "توصية ذكية جديدة بخصوص استفسارك الأخير.",
                    bodyEn = "New AI recommendation compiled about your shopping route."
                )

            } catch (e: Exception) {
                _aiState.value = _aiState.value.copy(
                    isLoading = false,
                    error = e.localizedMessage
                )
            }
        }
    }

    fun clearAiState() {
        val welcomeMsg = if (_isArabic.value) {
            "أهلاً بك في ذكاء الأَسْوانِي المالي! بقوة الذكاء الاصطناعي، اطلب مني أي نصيحة أو مقارنة لأوفر لك المال في أسواق الإمارات الآن. ما الذي تبحث عنه؟"
        } else {
            "Welcome to Al Aswani Smart Buyer! Powered by AI, ask me any retail advice, market trends, or store comparisons across the UAE to save your cash instantly. How can I help?"
        }
        _aiState.value = AiConsultationState(
            chatHistory = listOf(ChatMessage("welcome_ai", welcomeMsg, isUser = false))
        )
    }

    // --- Push Notifications Simulation Mechanism ---
    fun triggerNotification(titleAr: String, titleEn: String, bodyAr: String, bodyEn: String) {
        val alert = AppNotification(
            id = java.util.UUID.randomUUID().toString(),
            titleAr = titleAr,
            titleEn = titleEn,
            bodyAr = bodyAr,
            bodyEn = bodyEn
        )
        val updated = listOf(alert) + _notifications.value
        _notifications.value = updated.take(30) // cap size
        _latestActiveNotification.value = alert
        
        viewModelScope.launch {
            // Dismiss active slide banner after 4.5 seconds
            delay(4500)
            if (_latestActiveNotification.value?.id == alert.id) {
                _latestActiveNotification.value = null
            }
        }
    }

    fun clearNotificationBanner() {
        _latestActiveNotification.value = null
    }

    fun markNotificationsAsRead() {
        val updated = _notifications.value.map { it.isNew = false; it }
        _notifications.value = updated
    }

    private fun startPeriodicNotificationSimulation() {
        viewModelScope.launch {
            // Delay first simulated push notification for 25 seconds
            delay(25000)
            val templates = listOf(
                Triple(
                    "عاجل من ايكيا الامارات 🇸🇪",
                    "Ikea Summer Drops 🇸🇪",
                    Pair("بدأ مهرجان تصفية الأثاث السنوي بتخفيضات تصل لـ ٥٠٪ في دبي وأبوظبي!", "Ikea clearance catalogs are OUT inside Jebel Ali & Abu Dhabi up to 50% discount!")
                ),
                Triple(
                    "سعر مجنون من لولو هايبرماركت 🥬",
                    "LuLu Fresh Price Drops 🥬",
                    Pair("كيلو اللحوم الهندية الفاخرة الطازجة انخفضت لـ ٢٢.٩٩ درهم فقط لفترة محدودة.", "Premium fresh Indian beef cuts reduced to just 22.99 AED per kg until Sunday.")
                ),
                Triple(
                    "خصومات نون الصاروخية ⚡",
                    "Noon Super Express Deals ⚡",
                    Pair("قسيمة خصم إضافية بقيمة ١٠٠ درهم على أجهزة التلفزيون الذكية اليوم فقط بكود (SAVE).", "Extra 100 AED discount on smart TVs today only with checkout code (SAVE).")
                ),
                Triple(
                    "كوبونات نستو دبي وعجمان 🎟️",
                    "Nesto Special Tickets 🎟️",
                    Pair("مهرجان عروض الـ ١٠، ٢٠، ٣٠ درهم يعود في عطلة نهاية الأسبوع لجميع المستهلكين.", "Nesto legendary 10, 20, 30 AED event is back for the weekend throughout all hypermarkets.")
                ),
                Triple(
                    "شجاعة فيفا سوبر ماركت 🏪",
                    "VIVA Brand Bargains 🏪",
                    Pair("طرح شوكولاتة البندق البلجيكية الفاخرة بـ ٥.٤٥ درهم فقط - خصم ٤٠٪ للكرتون.", "Belgian hazelnut chocolate tubs landed for 5.45 AED - save 40% vs other brands.")
                )
            )

            var i = 0
            while (true) {
                val current = templates[i % templates.size]
                triggerNotification(
                    titleAr = current.first,
                    titleEn = current.second,
                    bodyAr = current.third.first,
                    bodyEn = current.third.second
                )
                i++
                // Triggers an exciting simulated push notification every 50 seconds to keep the viewport active!
                delay(50000)
            }
        }
    }
}
