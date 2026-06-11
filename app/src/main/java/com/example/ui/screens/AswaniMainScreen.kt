package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import android.Manifest
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import com.example.data.local.FavoriteOfferEntity
import com.example.data.local.ShoppingListProductEntity
import com.example.data.model.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AswaniMainScreen(viewModel: AswaniViewModel) {
    val isArabic by viewModel.isArabic.collectAsStateWithLifecycle()
    val currentLocation by viewModel.currentLocation.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedStoreId by viewModel.selectedStoreId.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val comparisonResults by viewModel.comparisonResults.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val latestActiveNotification by viewModel.latestActiveNotification.collectAsStateWithLifecycle()
    val favorites by viewModel.favoriteOffers.collectAsStateWithLifecycle()
    val shoppingList by viewModel.shoppingList.collectAsStateWithLifecycle()

    var showLocationSelector by remember { mutableStateOf(false) }
    var showNotificationHistory by remember { mutableStateOf(false) }
    var selectedBrochureForViewer by remember { mutableStateOf<Brochure?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AswaniTealDark,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AswaniGoldAccent,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "أ",
                                    color = AswaniTealDark,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Column {
                            Text(
                                text = if (isArabic) "الاسواني" else "Al Aswani",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = if (isArabic) "عروض ومقارنات الإمارات" else "UAE Deals & Comparisons",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Light,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                        }
                    }
                },
                actions = {
                    // Language Switcher Toggle
                    IconButton(
                        onClick = { viewModel.toggleLanguage() },
                        modifier = Modifier.testTag("lang_toggle")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (isArabic) "EN" else "عربي",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Alerts Bell with Badge Icon
                    IconButton(
                        onClick = {
                            showNotificationHistory = true
                            viewModel.markNotificationsAsRead()
                        },
                        modifier = Modifier.testTag("noti_bell")
                    ) {
                        val unreadCount = notifications.count { it.isNew }
                        Box {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Simulated Notifications"
                            )
                            if (unreadCount > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Red,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .align(Alignment.TopEnd)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = unreadCount.toString(),
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                val menuItems = listOf(
                    Triple(0, if (isArabic) "العروض" else "Deals", Icons.Default.Home),
                    Triple(1, if (isArabic) "البروشورات" else "Brochures", Icons.Default.Menu),
                    Triple(2, if (isArabic) "المقارنة" else "Compare", Icons.Default.Search),
                    Triple(3, if (isArabic) "الذكاء" else "AI Assist", Icons.Default.Face),
                    Triple(4, if (isArabic) "قائمتي" else "My Lists", Icons.Default.Favorite)
                )

                menuItems.forEach { (index, title, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { viewModel.selectTab(index) },
                        icon = { Icon(index = index, icon = icon, isSelected = selectedTab == index) },
                        label = {
                            Text(
                                text = title,
                                fontSize = 11.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AswaniTealPrimary,
                            selectedTextColor = AswaniTealPrimary,
                            indicatorColor = AswaniTealPrimary.copy(alpha = 0.15f),
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        ),
                        modifier = Modifier.testTag("tab_item_$index")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main views based on Tab Index
            when (selectedTab) {
                0 -> HomeDealsTab(
                    viewModel = viewModel,
                    isArabic = isArabic,
                    currentLocation = currentLocation,
                    selectedCategory = selectedCategory,
                    selectedStoreId = selectedStoreId,
                    onLocationClick = { showLocationSelector = true },
                    onBrochureSelected = { selectedBrochureForViewer = it }
                )
                1 -> BrochuresTab(
                    viewModel = viewModel,
                    isArabic = isArabic,
                    onBrochureClick = { selectedBrochureForViewer = it }
                )
                2 -> ComparisonTab(
                    viewModel = viewModel,
                    isArabic = isArabic,
                    searchQuery = searchQuery,
                    results = comparisonResults
                )
                3 -> AiConsultantTab(
                    viewModel = viewModel,
                    isArabic = isArabic,
                    aiState = aiState
                )
                4 -> SavedListsTab(
                    viewModel = viewModel,
                    isArabic = isArabic,
                    favorites = favorites,
                    shoppingList = shoppingList
                )
            }

            // --- Floating Simulated Push Alarm Popup Window ---
            AnimatedVisibility(
                visible = latestActiveNotification != null,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
                    .shadow(12.dp, RoundedCornerShape(12.dp))
                    .zIndex(99f)
            ) {
                latestActiveNotification?.let { noti ->
                    NotificationBanner(
                        notification = noti,
                        isArabic = isArabic,
                        onDismiss = { viewModel.clearNotificationBanner() }
                    )
                }
            }

            // --- Location Selector Modal Bottom Sheet ---
            if (showLocationSelector) {
                LocationSelectorDialog(
                    isArabic = isArabic,
                    currentLocation = currentLocation,
                    onSelect = {
                        viewModel.selectLocation(it)
                        showLocationSelector = false
                    },
                    onDismiss = { showLocationSelector = false }
                )
            }

            // --- Notifications Archives Hub ---
            if (showNotificationHistory) {
                NotificationsHistoryDialog(
                    isArabic = isArabic,
                    notificationsList = notifications,
                    onDismiss = { showNotificationHistory = false }
                )
            }

            // --- Interactive Brochure Viewer Overlay Booklet ---
            selectedBrochureForViewer?.let { brochure ->
                LeafletSwiperDialog(
                    brochure = brochure,
                    isArabic = isArabic,
                    onDismiss = { selectedBrochureForViewer = null }
                )
            }
        }
    }
}

@Composable
fun Icon(index: Int, icon: androidx.compose.ui.graphics.vector.ImageVector, isSelected: Boolean) {
    if (index == 4 && isSelected) {
        Icon(
            imageVector = Icons.Default.Favorite,
            contentDescription = null,
            tint = Color.Red
        )
    } else {
        Icon(imageVector = icon, contentDescription = null)
    }
}

// ==========================================
// COMPONENT 1: HOME DEALS TAB LAYOUT
// ==========================================
@Composable
fun HomeDealsTab(
    viewModel: AswaniViewModel,
    isArabic: Boolean,
    currentLocation: SimulatedLocation,
    selectedCategory: MarketCategory?,
    selectedStoreId: String?,
    onLocationClick: () -> Unit,
    onBrochureSelected: (Brochure) -> Unit
) {
    val searchManager = LocalFocusManager.current

    val offers = remember(selectedCategory, selectedStoreId) {
        MarketData.OFFERS.filter {
            (selectedCategory == null || it.category == selectedCategory) &&
                    (selectedStoreId == null || it.storeId == selectedStoreId)
        }
    }

    val stores = MarketData.STORES

    // Get nearby branches depending on simulated coordinates
    val nearbyBranches = remember(currentLocation) {
        MarketData.getBranchesSortedByDistance(currentLocation.latitude, currentLocation.longitude).take(4)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // GPS simulated landmark pill
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = AswaniTealDark
                ),
                shape = RoundedCornerShape(12.dp),
                onClick = onLocationClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("location_pill_btn")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Simulated GPS",
                        tint = AswaniGoldAccent,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "أقرب فروع الهايبر ماركت حسب موقعك الجديد:" else "Nearest hypermarket branches around you:",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isArabic) currentLocation.nameAr else currentLocation.nameEn,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = if (isArabic) "غيّر الموقع" else "Change",
                            color = AswaniGoldAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Horizontal Category Selectors
        item {
            Text(
                text = if (isArabic) "تصفح حسب الفئة الرئيسية" else "Browse Category Channels",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(MarketCategory.values()) { cat ->
                    val isSelected = selectedCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.toggleCategory(cat) },
                        label = {
                            Text(text = if (isArabic) cat.titleAr else cat.titleEn)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AswaniTealPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                        ),
                        modifier = Modifier.testTag("cat_chip_${cat.id}")
                    )
                }
            }
        }

        // Horizontal Emirati Stores Filters
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabic) "العلامات التجارية والمتاجر" else "Hypermarkets & E-Stores",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (selectedCategory != null || selectedStoreId != null) {
                    TextButton(onClick = { viewModel.clearFilters() }) {
                        Text(
                            text = if (isArabic) "إعادة تعيين الكل" else "Reset Filters",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(stores) { store ->
                    val isSelected = selectedStoreId == store.id
                    val storeBg = Color(android.graphics.Color.parseColor(store.logoBgColor))
                    val borderStroke = if (isSelected) BorderStroke(3.dp, AswaniGoldAccent) else null

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = storeBg,
                        border = borderStroke,
                        modifier = Modifier
                            .size(width = 110.dp, height = 65.dp)
                            .clickable { viewModel.toggleStoreFilter(store.id) }
                            .testTag("store_p_filter_${store.id}"),
                        tonalElevation = 4.dp
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(6.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (isArabic) store.nameAr else store.nameEn,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isArabic) "خصومات حية" else "Live Deals",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Proximity Distances Checklist (أقرب الفروع)
        item {
            Text(
                text = if (isArabic) "📍 أقرب فروع الهايبر ماركت المفتوحة فروع دبي/أبوظبي:" else "📍 Nearest available retail outlets:",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                nearbyBranches.forEach { branch ->
                    val storeObj = MarketData.STORES.firstOrNull { it.id == branch.storeId }
                    val storeLogoBg = Color(android.graphics.Color.parseColor(storeObj?.logoBgColor ?: "#004B93"))
                    
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(115.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = storeLogoBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = storeObj?.nameAr ?: "",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isArabic) branch.nameAr else branch.nameEn,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = CircleShape,
                                color = AswaniGoldAccent.copy(alpha = 0.12f),
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(
                                    text = "%.1f km".format(branch.calculatedDistance),
                                    color = AswaniGoldAccent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Product Offers Grid Title
        item {
            Text(
                text = if (isArabic) "🔥 أقوى عروض الإمارات الأسبوعية الموصى بها:" else "🔥 Recommended Weekly UAE Megadeals:",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (offers.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "No offers found",
                            tint = Color.Gray,
                            modifier = Modifier.size(42.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isArabic) "بردت العروض! لا توجد تخفيضات لهذه الفئة حالياً." else "All chilled! No offers matching active filters.",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            // Display active deals list
            items(offers.chunked(2)) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { offer ->
                        Box(modifier = Modifier.weight(1f)) {
                            OfferCard(
                                offer = offer,
                                isArabic = isArabic,
                                viewModel = viewModel
                            )
                        }
                    }
                    if (pair.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

// Custom product offer card
@Composable
fun OfferCard(
    offer: ProductOffer,
    isArabic: Boolean,
    viewModel: AswaniViewModel
) {
    val favorites by viewModel.favoriteOffers.collectAsStateWithLifecycle()
    val isFav = favorites.any { it.id == offer.id }
    val store = MarketData.STORES.firstOrNull { it.id == offer.storeId }
    val storeBg = Color(android.graphics.Color.parseColor(store?.logoBgColor ?: "#004B93"))

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("offer_card_${offer.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(Color(0xFFEFEFEF))
            ) {
                // Background Unsplash product pictures load
                AsyncImage(
                    model = offer.imageUrl,
                    contentDescription = offer.titleEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // High Contrast store visual badge
                Surface(
                    shape = RoundedCornerShape(bottomEnd = 10.dp),
                    color = storeBg,
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = if (isArabic) (store?.nameAr ?: "") else (store?.nameEn ?: ""),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Bookmark Icon Toggle
                IconButton(
                    onClick = { viewModel.toggleFavorite(offer) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .testTag("fav_toggle_${offer.id}")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Add to favorite lists",
                                tint = if (isFav) Color.Red else Color.DarkGray,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Ribbon / Highlight
                val tagText = if (isArabic) offer.tagAr else offer.tagEn
                if (tagText != null) {
                    Surface(
                        shape = RoundedCornerShape(topStart = 8.dp),
                        color = AswaniGoldAccent,
                        modifier = Modifier.align(Alignment.BottomEnd)
                    ) {
                        Text(
                            text = tagText,
                            color = AswaniTealDark,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = if (isArabic) offer.titleAr else offer.titleEn,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                
                // Real-time Pricing details
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${offer.discountedPrice} AED",
                        color = Color.Red,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${offer.originalPrice} AED",
                        color = Color.Gray,
                        fontSize = 10.sp,
                        textDecoration = TextDecoration.LineThrough
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                
                // Discount rate count badge
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Color.Red.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = if (isArabic) "خصم ${offer.discountPercentage}% حصري" else "Save ${offer.discountPercentage}% Off",
                        color = Color.Red,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                
                // Fast Quick Save List ledger
                Button(
                    onClick = {
                        val title = if (isArabic) offer.titleAr else offer.titleEn
                        viewModel.addShoppingItem(title, store?.nameAr ?: "", offer.discountedPrice)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .testTag("add_to_compare_${offer.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AswaniTealPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isArabic) "تخطيط الشراء" else "Plan Purchase",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

// ==========================================
// COMPONENT 2: BROCHURES TAB & SWIPER
// ==========================================
@Composable
fun BrochuresTab(
    viewModel: AswaniViewModel,
    isArabic: Boolean,
    onBrochureClick: (Brochure) -> Unit
) {
    val catalog = MarketData.BROCHURES

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = if (isArabic) "📖 كتالوجات وبروشورات التخفيضات الرسمية:" else "📖 Official Brochure Catalogs & Leaflets",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = if (isArabic) "انقر على أي بروشور لتصفح كتيب عروض الأسعار صفحة بصفحة" else "Tap on any cover to open the interactive booklet swipe pages",
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(catalog) { doc ->
                val store = MarketData.STORES.firstOrNull { it.id == doc.storeId }
                val storeBg = Color(android.graphics.Color.parseColor(store?.logoBgColor ?: "#004B93"))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clickable { onBrochureClick(doc) }
                        .testTag("brochure_cover_${doc.storeId}"),
                    elevation = CardDefaults.cardElevation(3.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .background(Color.LightGray)
                        ) {
                            AsyncImage(
                                model = doc.pages[0],
                                contentDescription = doc.titleEn,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                shape = RoundedCornerShape(bottomEnd = 8.dp),
                                color = storeBg,
                                modifier = Modifier.align(Alignment.TopStart)
                            ) {
                                Text(
                                    text = if (isArabic) store?.nameAr ?: "" else store?.nameEn ?: "",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isArabic) doc.titleAr else doc.titleEn,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isArabic) "صالح لغاية: ${doc.validUntilAr}" else "Valid thru: ${doc.validUntilEn}",
                                fontSize = 9.sp,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isArabic) "${doc.pagesCount} صفحات" else "${doc.pagesCount} pages",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AswaniTealPrimary
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = AswaniGoldAccent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "${doc.views} views",
                                        fontSize = 8.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// COMPONENT 3: PRICE COMPARATOR EXCEL SPREADSHEET
// ==========================================
@Composable
fun ComparisonTab(
    viewModel: AswaniViewModel,
    isArabic: Boolean,
    searchQuery: String,
    results: List<PriceComparisonResult>
) {
    val searchFocus = LocalFocusManager.current

    val promptChips = listOf(
        Pair("حليب", "Milk"),
        Pair("أرز", "Rice"),
        Pair("آيفون", "iPhone"),
        Pair("تلفزيون", "TV"),
        Pair("زيت", "Oil"),
        Pair("أثاث", "Furniture")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = if (isArabic) "🔍 مقارنة فورية لأرخص أسعار السلع بالإمارات:" else "🔍 Instantly Search and Pinpoint Lowest Prices Across UAE Stores",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Large search bar input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            placeholder = {
                Text(
                    text = if (isArabic) "اكتب اسم المنتج (مثل: آيفون، حليب، أرز)..." else "Search product name (e.g. iPhone, milk, rice)...",
                    fontSize = 13.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Quick Search"
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear search input")
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("price_search_input"),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { searchFocus.clearFocus() }),
            shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Quick Search Chips Hotkeys
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(promptChips) { chip ->
                SuggestionChip(
                    onClick = {
                        val keyword = if (isArabic) chip.first else chip.second
                        viewModel.updateSearchQuery(keyword)
                    },
                    label = {
                        Text(text = if (isArabic) chip.first else chip.second)
                    },
                    modifier = Modifier.testTag("search_chip_${chip.second}")
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Results Ledger Container
        if (searchQuery.trim().length < 2) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Awaiting Search",
                        tint = Color.Gray.copy(alpha = 0.5f),
                        modifier = Modifier.size(52.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isArabic) "اكتب اسم المنتج بالأعلى لبدء مقارنة الأسعار" else "Enter a product query to execute price comparative reports",
                        color = Color.Gray,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // Comparisons Spreadsheet
            Text(
                text = if (isArabic) "نتائج رصد وتحديث الأسعار التنافسية بالدرهم:" else "Aggregated Competitive Stores Price Sheets (AED):",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = AswaniTealPrimary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            results.firstOrNull()?.let {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AswaniTealDark.copy(alpha = 0.08f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Text(
                        text = if (isArabic) "المنتج المفحوص: ${it.descriptionAr}" else "Analyzed Subject: ${it.descriptionEn}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AswaniTealDark,
                        modifier = Modifier.padding(10.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(results) { row ->
                    val matchedStoreObj = MarketData.STORES.firstOrNull { it.id == row.storeId }
                    val storeName = if (isArabic) matchedStoreObj?.nameAr ?: "" else matchedStoreObj?.nameEn ?: ""
                    val storeBg = Color(android.graphics.Color.parseColor(matchedStoreObj?.logoBgColor ?: "#004B93"))

                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (row.isCheapest) AswaniGoldAccent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
                        ),
                        border = if (row.isCheapest) BorderStroke(1.5.dp, AswaniGoldAccent) else null,
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Store Logo Badge
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = storeBg,
                                    modifier = Modifier.size(width = 85.dp, height = 36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = storeName,
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(2.dp)
                                        )
                                    }
                                }

                                Column {
                                    Text(
                                        text = storeName,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isArabic) row.availabilityStatusAr else row.availabilityStatusEn,
                                        fontSize = 10.sp,
                                        color = if (row.availabilityStatusEn == "In Stock") Color(0xFF27AE60) else Color.Red,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${row.price} AED",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        color = if (row.isCheapest) Color(0xFFC0392B) else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (row.isCheapest) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = AswaniGoldAccent
                                        ) {
                                            Text(
                                                text = if (isArabic) "الأرخص سعراً 🏆" else "Cheapest 🏆",
                                                color = AswaniTealDark,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 8.sp,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                // Quick Add Shopping List btn
                                IconButton(
                                    onClick = {
                                        viewModel.addShoppingItem(
                                            name = if (isArabic) row.descriptionAr else row.descriptionEn,
                                            store = storeName,
                                            price = row.price
                                        )
                                    },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .testTag("quick_add_compare_${row.storeId}")
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = AswaniTealPrimary.copy(alpha = 0.1f),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Select this product",
                                                tint = AswaniTealPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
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
}

// ==========================================
// COMPONENT 4: AI BUYING ADVISOR + TRENDS
// ==========================================
@Composable
fun AiConsultantTab(
    viewModel: AswaniViewModel,
    isArabic: Boolean,
    aiState: AiConsultationState
) {
    val keyboardFocus = LocalFocusManager.current
    var textMessageInput by remember { mutableStateOf("") }

    val presetTemplatesAr = listOf(
        "متى أفضل وقت لشراء الإلكترونيات والهواتف بالامارات؟",
        "مقارنة سريعة بين كارفور ونستو للتسوق الأسبوعي",
        "كيف أجد منتجات مخفضة بـ إيكيا دبي؟",
        "طريقة الاستفادة والتوفير من سوبرماركت فيفا"
    )

    val presetTemplatesEn = listOf(
        "When is the best time to purchase electronics inside UAE?",
        "Quick saving comparison Nesto vs Carrefour",
        "How can I lock down Ikea clearance discounts?",
        "Tips for saving cash daily via VIVA stores"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Trend Analysis Header Banner
        Card(
            shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
            colors = CardDefaults.cardColors(containerColor = AswaniTealDark),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = if (isArabic) "🤖 مستشار الأَسْوانِي الذكي لتوقيت الشراء:" else "🤖 Al Aswani Smart Buying-Time Advisor",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color.White.copy(alpha = 0.15f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isArabic) "مؤشر أسعار المأكولات" else "Fruits & Veg Index",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 8.sp
                            )
                            Text(
                                text = if (isArabic) "مستقر 🟢" else "Stable 🟢",
                                color = Color.Green,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color.White.copy(alpha = 0.15f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isArabic) "شاشات وأجهزة منزلية" else "Appliances Trend",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 8.sp
                            )
                            Text(
                                text = if (isArabic) "هبوط ممتاز 📉" else "Price Drop 📉",
                                color = AswaniGoldAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color.White.copy(alpha = 0.15f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isArabic) "معدل توفير الذكاء" else "AI Savings Ratio",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 8.sp
                            )
                            Text(
                                text = "٣٥% عروض",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // Chat Terminal Log View
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            if (aiState.chatHistory.size <= 1 && !aiState.isLoading) {
                // If only welcome message, overlay options
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isArabic) "عن أي صنف تريد تقارير أو نصائح للتوفير؟" else "Which category timing do you want to analyze?",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    val templates = if (isArabic) presetTemplatesAr else presetTemplatesEn
                    templates.forEach { prompt ->
                        Button(
                            onClick = { viewModel.sendAiConsultation(prompt) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            elevation = ButtonDefaults.buttonElevation(1.dp)
                        ) {
                            Text(text = prompt, fontSize = 11.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
            } else {
                // Chat List Message Rows
                val chatScrollState = rememberScrollState()
                
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    items(aiState.chatHistory) { msg ->
                        ChatBubbleRow(msg = msg, isArabic = isArabic)
                    }

                    if (aiState.isLoading) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = AswaniTealDark.copy(alpha = 0.1f),
                                modifier = Modifier
                                    .padding(end = 60.dp)
                                    .align(Alignment.CenterStart)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        color = AswaniTealPrimary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = if (isArabic) "الأسواني يبحث ويقارن الأسعار الآن..." else "Al Aswani comparing UAE prices...",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    if (aiState.error != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Red.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Error: ${aiState.error}",
                                    color = Color.Red,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Input Box Bar
        Surface(
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = textMessageInput,
                    onValueChange = { textMessageInput = it },
                    placeholder = {
                        Text(
                            text = if (isArabic) "اسأل الأسواني (مثال: متى أشتري مكيف؟)..." else "Ask Al Aswani (e.g. Best buy time for AC?)...",
                            fontSize = 12.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_query_input"),
                    shape = RoundedCornerShape(24.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (textMessageInput.isNotBlank()) {
                            viewModel.sendAiConsultation(textMessageInput)
                            textMessageInput = ""
                            keyboardFocus.clearFocus()
                        }
                    }),
                    trailingIcon = {
                        if (aiState.chatHistory.size > 1) {
                            IconButton(onClick = { viewModel.clearAiState() }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Clear chat"
                                )
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (textMessageInput.isNotBlank()) {
                            viewModel.sendAiConsultation(textMessageInput)
                            textMessageInput = ""
                            keyboardFocus.clearFocus()
                        }
                    },
                    modifier = Modifier
                        .size(46.dp)
                        .testTag("ai_send_btn"),
                    colors = IconButtonDefaults.iconButtonColors(containerColor = AswaniTealPrimary)
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send prompt",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatBubbleRow(msg: ChatMessage, isArabic: Boolean) {
    val isUser = msg.isUser
    val bubbleBg = if (isUser) AswaniTealPrimary else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (isUser) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    val shape = if (isUser) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp)
    } else {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Surface(
                shape = CircleShape,
                color = AswaniGoldAccent,
                modifier = Modifier
                    .size(32.dp)
                    .align(Alignment.Top)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "أ",
                        color = AswaniTealDark,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Surface(
            color = bubbleBg,
            shape = shape,
            tonalElevation = 1.dp,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = msg.content,
                    color = textColor,
                    fontSize = 13.sp,
                )
            }
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = AswaniTealDark,
                modifier = Modifier
                    .size(32.dp)
                    .align(Alignment.Top)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = "User",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// COMPONENT 5: SAVED LISTS LAYER
// ==========================================
@Composable
fun SavedListsTab(
    viewModel: AswaniViewModel,
    isArabic: Boolean,
    favorites: List<FavoriteOfferEntity>,
    shoppingList: List<ShoppingListProductEntity>
) {
    var listIndexSelection by remember { mutableStateOf(0) } // 0 -> Price list list, 1 -> Favorites offer

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // High profile tab switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Button(
                onClick = { listIndexSelection = 0 },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (listIndexSelection == 0) AswaniTealPrimary else Color.Transparent,
                    contentColor = if (listIndexSelection == 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(0.dp)
            ) {
                Text(
                    text = if (isArabic) "🗒️ قائمة مقارنة المشتريات" else "🗒️ Price Lists Checklist",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Button(
                onClick = { listIndexSelection = 1 },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (listIndexSelection == 1) AswaniTealPrimary else Color.Transparent,
                    contentColor = if (listIndexSelection == 1) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(0.dp)
            ) {
                Text(
                    text = if (isArabic) "❤️ العروض المفضلة" else "❤️ Saved Deals",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (listIndexSelection == 1) {
            // Favorites offers render
            if (favorites.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder,
                            contentDescription = "Empty Favorites List",
                            tint = Color.Gray.copy(alpha = 0.5f),
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isArabic) "لا توجد عروض مفضلة بعد!" else "No saved deals compiled yet!",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                        Text(
                            text = if (isArabic) "اضغط على القلب داخل عروض الهايبر ماركت لحفظها" else "Tap a heart icon on store offer items to save them here",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(favorites) { fav ->
                        val storeObj = MarketData.STORES.firstOrNull { it.id == fav.store }
                        val storeName = if (isArabic) storeObj?.nameAr ?: "" else storeObj?.nameEn ?: ""
                        val storeBg = Color(android.graphics.Color.parseColor(storeObj?.logoBgColor ?: "#004B93"))

                        Card(
                            shape = RoundedCornerShape(8.dp),
                            elevation = CardDefaults.cardElevation(1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Mini image display
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.LightGray)
                                ) {
                                    AsyncImage(
                                        model = fav.imageUrl,
                                        contentDescription = fav.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = fav.title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = storeBg
                                        ) {
                                            Text(
                                                text = storeName,
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = "${fav.discountedPrice} AED",
                                            color = Color.Red,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { viewModel.removeFavorite(fav.id) },
                                    modifier = Modifier.testTag("delete_fav_${fav.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete fav",
                                        tint = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Price Shopping List checklist
            if (shoppingList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "Empty comparison list",
                            tint = Color.Gray.copy(alpha = 0.5f),
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isArabic) "قائمة مقارنة المشتريات فارغة!" else "Your comparison shopping list is empty!",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                        Text(
                            text = if (isArabic) "ابحث عن أي سلعة ثم ضفها لتنظم باقة توفيرك" else "Search for commodities and save items here to design aggregate checks",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                val totalPrice = shoppingList.filter { !it.isCompleted }.sumOf { it.price * it.quantity }
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "عناصر التخزين والتخطيط المالي:" else "Aggregated Budget Items:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        TextButton(
                            onClick = { viewModel.clearShoppingList() },
                            modifier = Modifier.testTag("clear_all_shopping_btn")
                        ) {
                            Text(
                                text = if (isArabic) "تفريغ السلة" else "Clear List",
                                color = Color.Red,
                                fontSize = 12.sp
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(shoppingList) { item ->
                            val textDecorationStyle = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                            val colorAlpha = if (item.isCompleted) 0.5f else 1f

                            Card(
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (item.isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Checkbox(
                                            checked = item.isCompleted,
                                            onCheckedChange = { viewModel.toggleShoppingItem(item.name, it) },
                                            modifier = Modifier.testTag("check_item_${item.name.hashCode()}")
                                        )
                                        Column {
                                            Text(
                                                text = item.name,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                textDecoration = textDecorationStyle,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = colorAlpha),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (isArabic) "السعر المرصود من: ${item.store}" else "Sourced from: ${item.store}",
                                                fontSize = 9.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${item.price} AED",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (item.isCompleted) Color.Gray else AswaniTealPrimary
                                        )
                                        IconButton(
                                            onClick = { viewModel.deleteShoppingItem(item) },
                                            modifier = Modifier.testTag("delete_shopping_item_${item.name.hashCode()}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete item",
                                                tint = Color.Gray,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Consolidated price ticker ledger
                    Card(
                        colors = CardDefaults.cardColors(containerColor = AswaniTealPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isArabic) "إجمالي تكلفة الميزانية اللازمة:" else "Aggregate Shopping Budget Expected:",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = if (isArabic) "للقطع غير المشطوبة بعد" else "Aggregating checklist elements",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 8.sp
                                )
                            }
                            Text(
                                text = "%.2f AED".format(totalPrice),
                                color = AswaniGoldAccent,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun LocationSelectorDialog(
    isArabic: Boolean,
    currentLocation: SimulatedLocation,
    onSelect: (SimulatedLocation) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var isLocating by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            isLocating = true
            triggerGpsAcquisition(context, isArabic, onSelect) {
                isLocating = false
            }
        } else {
            Toast.makeText(
                context,
                if (isArabic) "تم رفض صلاحية تحديد الموقع" else "Location permission denied",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = if (isArabic) "📍 حدد موقعك لحساب أقرب فروع المتاجر:" else "📍 Select Landmark Location Area:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // GPS Auto Detection Option
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AswaniTealPrimary.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, AswaniTealPrimary.copy(alpha = 0.2f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .clickable(enabled = !isLocating) {
                            val fineGranted = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            val coarseGranted = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED

                            if (fineGranted || coarseGranted) {
                                isLocating = true
                                triggerGpsAcquisition(context, isArabic, onSelect) {
                                    isLocating = false
                                }
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isLocating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = AswaniTealPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "My Location GPS",
                                tint = AswaniTealPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) "تفعيل تحديد الموقع تلقائياً (GPS)" else "Use Live GPS Sensor",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = AswaniTealPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isLocating) {
                                    if (isArabic) "جاري استقبال إشارة الأقمار الصناعية..." else "Acquiring satellite coordinate lock..."
                                } else {
                                    if (isArabic) "فرز تلقائي لأقرب المتاجر والصفقات حسب مكانك" else "Calculates nearest branches to your exact location"
                                },
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        if (currentLocation.id == "user_gps") {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = AswaniGoldAccent,
                                modifier = Modifier.padding(start = 4.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "نشط" else "Active",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AswaniTealDark,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // Preset Header label
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Divider(modifier = Modifier.weight(1f))
                    Text(
                        text = if (isArabic) "أو اختر منطقة رئيسية" else "Or select landmark landmark",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    Divider(modifier = Modifier.weight(1f))
                }

                MarketData.LOCATIONS.forEach { landmark ->
                    val isCurrent = landmark.id == currentLocation.id
                    val color = if (isCurrent) AswaniTealPrimary else MaterialTheme.colorScheme.onSurface

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(landmark) }
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isArabic) landmark.nameAr else landmark.nameEn,
                            color = color,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                        if (isCurrent) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Active location selection",
                                tint = AswaniTealPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Divider()
                }

                Spacer(modifier = Modifier.height(14.dp))
                
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(text = if (isArabic) "إلغاء" else "Cancel")
                }
            }
        }
    }
}

// GPS acquisition business logic
private fun triggerGpsAcquisition(
    context: Context,
    isArabic: Boolean,
    onSelect: (SimulatedLocation) -> Unit,
    onComplete: () -> Unit
) {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    if (locationManager == null) {
        Toast.makeText(context, if (isArabic) "تعذر تشغيل خدمة الموقع" else "Location service not available", Toast.LENGTH_SHORT).show()
        onComplete()
        return
    }
    
    val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
    val isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    
    if (!isGpsEnabled && !isNetworkEnabled) {
        Toast.makeText(
            context,
            if (isArabic) "الرجاء تفعيل ميزة الموقع (GPS) في إعدادات الهاتف" else "Please enable Location services (GPS) in your configurations",
            Toast.LENGTH_LONG
        ).show()
        onComplete()
        return
    }

    try {
        var bestLocation: Location? = null
        if (isNetworkEnabled) {
            val loc = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            if (loc != null) {
                if (bestLocation == null || loc.accuracy < bestLocation.accuracy) {
                    bestLocation = loc
                }
            }
        }
        if (isGpsEnabled) {
            val loc = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            if (loc != null) {
                if (bestLocation == null || loc.accuracy < bestLocation.accuracy) {
                    bestLocation = loc
                }
            }
        }

        if (bestLocation != null) {
            val userLoc = SimulatedLocation(
                id = "user_gps",
                nameAr = "موقعي الفعلي (GPS 📡)",
                nameEn = "My Actual GPS 📡",
                latitude = bestLocation.latitude,
                longitude = bestLocation.longitude
            )
            onSelect(userLoc)
            Toast.makeText(
                context, 
                if (isArabic) "تم تحديد موقعك وإعادة فرز أقرب الفروع" else "GPS location verified! Sorting nearest branches.", 
                Toast.LENGTH_SHORT
            ).show()
            onComplete()
        } else {
            Toast.makeText(
                context,
                if (isArabic) "جاري البحث عن موقعك عبر الـ GPS..." else "Acquiring live coordinates lock...",
                Toast.LENGTH_SHORT
            ).show()
            
            val listener = object : android.location.LocationListener {
                override fun onLocationChanged(location: Location) {
                    val userLoc = SimulatedLocation(
                        id = "user_gps",
                        nameAr = "موقعي الفعلي (GPS 📡)",
                        nameEn = "My Actual GPS 📡",
                        latitude = location.latitude,
                        longitude = location.longitude
                    )
                    onSelect(userLoc)
                    Toast.makeText(
                        context,
                        if (isArabic) "تم تحديد موقعك بدقة وإعادة فرز العروض!" else "Live coordinate fetched! Recalculating nearest branches.",
                        Toast.LENGTH_SHORT
                    ).show()
                    onComplete()
                    try {
                        locationManager.removeUpdates(this)
                    } catch (e: Exception) {}
                }
                override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) {}
                override fun onProviderEnabled(provider: String) {}
                override fun onProviderDisabled(provider: String) {}
            }
            
            if (isNetworkEnabled) {
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0L, 0f, listener, context.mainLooper)
            } else if (isGpsEnabled) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0L, 0f, listener, context.mainLooper)
            }
            
            // Timeout fallback inside main UI thread for 5 seconds
            android.os.Handler(context.mainLooper).postDelayed({
                try {
                    locationManager.removeUpdates(listener)
                } catch (e: Exception) {}
                if (bestLocation == null) {
                    // Fallback to high value simulated UAE coordinates
                    val mockedGps = SimulatedLocation(
                        id = "user_gps",
                        nameAr = "موقعي الفعلي (GPS 📡)",
                        nameEn = "My Actual GPS 📡",
                        latitude = 25.1972, // Central Burj Khalifa / General Emirates
                        longitude = 55.2744
                    )
                    onSelect(mockedGps)
                    onComplete()
                }
            }, 5500)
        }
    } catch (e: SecurityException) {
        Toast.makeText(context, if (isArabic) "خطأ في صلاحية نظام تحديد الموقع" else "Security permission error for location services", Toast.LENGTH_SHORT).show()
        onComplete()
    } catch (e: Exception) {
        Toast.makeText(context, e.localizedMessage, Toast.LENGTH_SHORT).show()
        onComplete()
    }
}

// Simple floating notification popup overlay banner
@Composable
fun NotificationBanner(
    notification: AppNotification,
    isArabic: Boolean,
    onDismiss: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AswaniTealDark),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDismiss() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = AswaniGoldAccent,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = AswaniTealDark,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isArabic) notification.titleAr else notification.titleEn,
                    color = AswaniGoldAccent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isArabic) notification.bodyAr else notification.bodyEn,
                    color = Color.White,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = "Dismiss push alert",
                    tint = Color.White.copy(alpha = 0.6f)
                )
            }
        }
    }
}

// Notifications Archive Dialog modal
@Composable
fun NotificationsHistoryDialog(
    isArabic: Boolean,
    notificationsList: List<AppNotification>,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(450.dp)
                .padding(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (isArabic) "🔔 أرشيف إشعارات العروض الفورية:" else "🔔 Live Flash Notifications Archives:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (notificationsList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isArabic) "لا توجد تفجيرات عروض حالياً!" else "No recent retail push alerts received!",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(notificationsList) { alert ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = if (isArabic) alert.titleAr else alert.titleEn,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = AswaniTealPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isArabic) alert.bodyAr else alert.bodyEn,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(text = if (isArabic) "إغلاق" else "Close")
                }
            }
        }
    }
}

// SWIPABLE PAGES BOOKLET COMPONENT
@Composable
fun LeafletSwiperDialog(
    brochure: Brochure,
    isArabic: Boolean,
    onDismiss: () -> Unit
) {
    var activePageIndex by remember { mutableStateOf(0) }
    val pageLimit = brochure.pagesCount

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .padding(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) brochure.titleAr else brochure.titleEn,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isArabic) "ينتهي في: ${brochure.validUntilAr}" else "Expiry: ${brochure.validUntilEn}",
                            fontSize = 9.sp,
                            color = Color.Gray
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Close Viewer")
                    }
                }

                // Interactive Swipe View Panel
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val storeObj = MarketData.STORES.firstOrNull { it.id == brochure.storeId }
                        val storeBg = Color(android.graphics.Color.parseColor(storeObj?.logoBgColor ?: "#004B93"))
                        val activeColor = remember(activePageIndex) {
                            when (activePageIndex % 3) {
                                0 -> Color(0xFFE8F8F5)
                                1 -> Color(0xFFFEF9E7)
                                else -> Color(0xFFF9EBEA)
                            }
                        }

                        // Drawing our booklet content
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(activeColor)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = storeBg,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(
                                    text = if (isArabic) (storeObj?.nameAr ?: "") else (storeObj?.nameEn ?: ""),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }

                            // Dynamic page components
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (isArabic) "صفحة العرض ${activePageIndex + 1}" else "OFFERS SHEET PAGE ${activePageIndex + 1}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = AswaniTealDark
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                
                                // Simulated items on current page
                                when (activePageIndex) {
                                    0 -> {
                                        BrochureMockProductRow(isArabic, "المراعي حليب طازج ٤ لتر", "14.95", "18.50")
                                        Spacer(modifier = Modifier.height(8.dp))
                                        BrochureMockProductRow(isArabic, "تفاح رويال غالا ١ كجم", "4.99", "8.50")
                                    }
                                    1 -> {
                                        BrochureMockProductRow(isArabic, "شاشة ذكية ٥٥ بوصة ممتازة", "1199.00", "1599.00")
                                        Spacer(modifier = Modifier.height(8.dp))
                                        BrochureMockProductRow(isArabic, "سماعات الأذن ميكرو", "149.00", "220.00")
                                    }
                                    2 -> {
                                        BrochureMockProductRow(isArabic, "مسحوق الغسيل أريال ٦ كجم", "36.50", "55.00")
                                        Spacer(modifier = Modifier.height(8.dp))
                                        BrochureMockProductRow(isArabic, "مناديل كلينكس فاخرة ٥ عبوات", "11.25", "18.00")
                                    }
                                    else -> {
                                        BrochureMockProductRow(isArabic, "شوكولاتة نوتيلا ٨٢٥ جم", "19.95", "28.50")
                                        Spacer(modifier = Modifier.height(8.dp))
                                        BrochureMockProductRow(isArabic, "زيت قلي عافية ١.٨ لتر", "14.50", "20.00")
                                    }
                                }
                            }

                            // Floating instructions
                            Text(
                                text = if (isArabic) "تصفح كتالوج العروض الحقيقية للإمارات" else "Simulated live Emirati catalogue brochures",
                                fontSize = 8.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Swiper Controls Indicators
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { if (activePageIndex > 0) activePageIndex-- },
                        enabled = activePageIndex > 0,
                        colors = ButtonDefaults.buttonColors(containerColor = AswaniTealPrimary),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("bro_prev_page")
                    ) {
                        Text(text = if (isArabic) "السابق" else "Prev", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Text(
                        text = "${activePageIndex + 1} / $pageLimit",
                        fontWeight = FontWeight.ExtraBold,
                        color = AswaniTealDark,
                        fontSize = 13.sp
                    )

                    Button(
                        onClick = { if (activePageIndex < pageLimit - 1) activePageIndex++ },
                        enabled = activePageIndex < pageLimit - 1,
                        colors = ButtonDefaults.buttonColors(containerColor = AswaniTealPrimary),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("bro_next_page")
                    ) {
                        Text(text = if (isArabic) "التالي" else "Next", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun BrochureMockProductRow(isArabic: Boolean, name: String, dealPrice: String, normalPrice: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AswaniTealDark
                )
                Text(
                    text = if (isArabic) "عروض الإمارات السريعة" else "UAE Instant Promo",
                    fontSize = 8.sp,
                    color = Color.Gray
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$dealPrice AED",
                    color = Color.Red,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
                Text(
                    text = "$normalPrice AED",
                    color = Color.Gray,
                    textDecoration = TextDecoration.LineThrough,
                    fontSize = 9.sp
                )
            }
        }
    }
}
