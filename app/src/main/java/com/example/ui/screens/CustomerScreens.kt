package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Dish
import com.example.data.model.DishCategory
import com.example.data.model.FavoriteKitchen
import com.example.data.model.Kitchen
import com.example.data.model.KitchenReview
import com.example.data.model.UserProfile
import com.example.ui.components.RatingPill
import com.example.ui.components.SofraEmptyState
import com.example.ui.components.SofraLoadingBox
import com.example.ui.components.SofraMediaImage
import com.example.ui.components.SofraPrimaryButton
import com.example.ui.components.SofraTopHeader
import com.example.ui.components.StickyCartBar
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatMoney
import com.example.ui.state.UiState
import com.example.ui.theme.SofraCard
import com.example.ui.theme.SofraCream
import com.example.ui.theme.SofraGold
import com.example.ui.theme.SofraInk
import com.example.ui.theme.SofraOlive
import com.example.ui.theme.SofraOliveSoft
import com.example.ui.theme.SofraSand
import com.example.ui.theme.SofraSandDark
import com.example.ui.theme.SofraSlate
import com.example.ui.theme.SofraTerracotta
import com.example.ui.theme.SofraTerracottaSoft
import com.example.viewmodel.CartState

@Composable
fun CustomerHomeScreen(
    userProfile: UserProfile?,
    kitchensState: UiState<List<Kitchen>>,
    dishesState: UiState<List<Dish>>,
    cart: CartState,
    onOpenDiscover: (String?) -> Unit,
    onOpenKitchen: (String) -> Unit,
    onOpenDish: (String) -> Unit,
    onQuickAddDish: (Dish, Kitchen) -> Unit,
    onOpenCart: () -> Unit,
    onOpenLocationPicker: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenKitchenSetup: () -> Unit,
    onSeedStarterData: () -> Unit
) {
    val currency = userProfile?.currencyCode ?: "ج.م"
    val firstName = userProfile?.name?.split(" ")?.firstOrNull()?.ifBlank { "بك" } ?: "بك"
    val locationLabel = "${userProfile?.district ?: "المعادي"}، ${userProfile?.city ?: "القاهرة"}"
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    val kitchens = (kitchensState as? UiState.Success)?.data.orEmpty()
    val dishes = (dishesState as? UiState.Success)?.data.orEmpty()
    val filteredDishes = remember(dishes, selectedCategory) {
        if (selectedCategory == null) dishes
        else dishes.filter { it.category == selectedCategory }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = if (cart.itemCount > 0) 92.dp else 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenLocationPicker)
                    ) {
                        Text(
                            text = "صباح الخير، يا $firstName",
                            style = MaterialTheme.typography.headlineMedium,
                            color = SofraInk
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = SofraTerracotta,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "التوصيل إلى $locationLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = SofraSlate
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (cart.itemCount > 0) {
                            Surface(
                                shape = CircleShape,
                                color = SofraTerracottaSoft,
                                border = BorderStroke(1.dp, SofraTerracotta.copy(alpha = 0.4f)),
                                onClick = onOpenCart,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.ShoppingBag, contentDescription = "السلة", tint = SofraTerracotta)
                                }
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = SofraCard,
                            border = BorderStroke(1.dp, SofraSandDark),
                            onClick = onOpenOrders,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.NotificationsNone, contentDescription = "الطلبات", tint = SofraInk)
                            }
                        }
                    }
                }
            }

            // Search bar trigger
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_bar"),
                    shape = RoundedCornerShape(16.dp),
                    color = SofraCard,
                    border = BorderStroke(1.dp, SofraSandDark),
                    onClick = { onOpenDiscover(null) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = SofraSlate)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "نفسك في إيه النهارده؟ (ورق عنب، فطائر...)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SofraSlate
                        )
                    }
                }
            }

            // Hero Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SofraOlive)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "أكل البيت...\nبمزاج البيت.",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "وصفات طازجة مطبوخة بحب من مطابخ جيرانك.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { onOpenDiscover(null) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SofraTerracotta,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text("شوف المطابخ", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        SofraMediaImage(
                            imageKey = "hero_sofra",
                            imageUri = null,
                            contentDescription = "سفرة بيتي",
                            modifier = Modifier
                                .size(110.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                    }
                }
            }

            // Category Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        CategoryFilterChip(
                            label = "الكل",
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null }
                        )
                    }
                    items(DishCategory.entries) { cat ->
                        CategoryFilterChip(
                            label = cat.labelAr,
                            selected = selectedCategory == cat.key,
                            onClick = { selectedCategory = cat.key }
                        )
                    }
                }
            }

            if (kitchensState is UiState.Loading || dishesState is UiState.Loading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                        SofraLoadingBox()
                    }
                }
            } else if (kitchens.isEmpty()) {
                item {
                    SofraEmptyState(
                        icon = Icons.Default.Restaurant,
                        title = "لسه مفيش مطابخ في منطقتك",
                        message = "تقدر تبدأ بفتح مطبخك المنزلي الآن أو إضافة مطابخ الحي المبدئية لتجربة الطلب والتوصيل فوراً.",
                        primaryActionLabel = "إضافة مطابخ الحي للتجربة",
                        onPrimaryAction = onSeedStarterData,
                        secondaryActionLabel = "افتح مطبخك الآن",
                        onSecondaryAction = onOpenKitchenSetup
                    )
                }
            } else {
                // Featured Kitchens Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "مطابخ تستاهل التجربة",
                            style = MaterialTheme.typography.titleLarge,
                            color = SofraInk
                        )
                        Text(
                            text = "عرض الكل",
                            style = MaterialTheme.typography.labelLarge,
                            color = SofraTerracotta,
                            modifier = Modifier.clickable { onOpenDiscover(null) }
                        )
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(kitchens, key = { it.id }) { kitchen ->
                            FeaturedKitchenCard(
                                kitchen = kitchen,
                                currency = currency,
                                onClick = { onOpenKitchen(kitchen.id) }
                            )
                        }
                    }
                }

                // Dishes section
                item {
                    Text(
                        text = "أكلات طازجة الآن",
                        style = MaterialTheme.typography.titleLarge,
                        color = SofraInk
                    )
                }

                if (filteredDishes.isEmpty()) {
                    item {
                        Text(
                            text = "لا توجد أكلات في هذا التصنيف حالياً.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SofraSlate
                        )
                    }
                } else {
                    items(filteredDishes, key = { it.id }) { dish ->
                        val dishKitchen = kitchens.firstOrNull { it.id == dish.kitchenId }
                        DishListCard(
                            dish = dish,
                            currency = currency,
                            onClick = { onOpenDish(dish.id) },
                            onQuickAdd = {
                                if (dishKitchen != null) onQuickAddDish(dish, dishKitchen)
                            }
                        )
                    }
                }
            }
        }

        if (cart.itemCount > 0) {
            StickyCartBar(
                itemCount = cart.itemCount,
                totalFormatted = formatMoney(cart.total, currency),
                onClick = onOpenCart,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge
            )
        },
        shape = RoundedCornerShape(14.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = SofraOlive,
            selectedLabelColor = Color.White,
            containerColor = SofraCard,
            labelColor = SofraInk
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = SofraSandDark,
            selectedBorderColor = SofraOlive
        )
    )
}

@Composable
private fun FeaturedKitchenCard(
    kitchen: Kitchen,
    currency: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(220.dp)
            .clickable(onClick = onClick)
            .testTag("kitchen_card_${kitchen.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SofraCard),
        border = BorderStroke(1.dp, SofraSandDark)
    ) {
        Column {
            Box(modifier = Modifier.height(124.dp).fillMaxWidth()) {
                SofraMediaImage(
                    imageKey = kitchen.imageKey,
                    imageUri = kitchen.imageUri,
                    contentDescription = kitchen.name,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = if (kitchen.open) SofraOlive.copy(alpha = 0.9f) else SofraSlate.copy(alpha = 0.9f)
                ) {
                    Text(
                        text = if (kitchen.open) "مفتوح الآن" else "مغلق مؤقتاً",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = kitchen.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = SofraInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = kitchen.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = SofraSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RatingPill(rating = kitchen.rating)
                    Text(
                        text = "${kitchen.prepMinutesMin}-${kitchen.prepMinutesMax} د • ${formatMoney(kitchen.deliveryFee, currency)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SofraSlate
                    )
                }
            }
        }
    }
}

@Composable
fun DishListCard(
    dish: Dish,
    currency: String,
    onClick: () -> Unit,
    onQuickAdd: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("dish_card_${dish.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SofraCard),
        border = BorderStroke(1.dp, SofraSandDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SofraMediaImage(
                imageKey = dish.imageKey,
                imageUri = dish.imageUri,
                contentDescription = dish.name,
                modifier = Modifier
                    .size(86.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dish.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = SofraInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = dish.kitchenName,
                    style = MaterialTheme.typography.bodySmall,
                    color = SofraSlate,
                    maxLines = 1
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = SofraGold, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("${String.format("%.1f", dish.rating)}", style = MaterialTheme.typography.labelSmall, color = SofraInk)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.AccessTime, contentDescription = null, tint = SofraSlate, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("${dish.prepMinutes} دقيقة", style = MaterialTheme.typography.labelSmall, color = SofraSlate)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = formatMoney(dish.price, currency),
                    style = MaterialTheme.typography.titleMedium,
                    color = SofraTerracotta,
                    fontWeight = FontWeight.Bold
                )
            }
            Surface(
                shape = CircleShape,
                color = SofraTerracotta,
                modifier = Modifier
                    .size(40.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("quick_add_${dish.id}"),
                onClick = onQuickAdd
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Add, contentDescription = "إضافة للسلة", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun DiscoverScreen(
    initialQuery: String?,
    userProfile: UserProfile?,
    kitchensState: UiState<List<Kitchen>>,
    dishesState: UiState<List<Dish>>,
    cart: CartState,
    onOpenDish: (String) -> Unit,
    onQuickAddDish: (Dish, Kitchen) -> Unit,
    onOpenCart: () -> Unit,
    onBack: () -> Unit
) {
    val currency = userProfile?.currencyCode ?: "ج.م"
    val district = userProfile?.district ?: "المعادي"
    var query by remember { mutableStateOf(initialQuery.orEmpty()) }
    var sortMode by remember { mutableStateOf("nearest") } // nearest, rating, price

    val kitchens = (kitchensState as? UiState.Success)?.data.orEmpty()
    val dishes = (dishesState as? UiState.Success)?.data.orEmpty()

    val results = remember(dishes, query, sortMode) {
        val q = query.trim()
        val matched = if (q.isBlank()) dishes
        else dishes.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.kitchenName.contains(q, ignoreCase = true) ||
                it.description.contains(q, ignoreCase = true)
        }
        when (sortMode) {
            "rating" -> matched.sortedByDescending { it.rating }
            "price" -> matched.sortedBy { it.price }
            else -> matched
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(SofraCream)) {
        Column(modifier = Modifier.fillMaxSize()) {
            SofraTopHeader(
                title = "اكتشف على ذوقك",
                subtitle = "أكلات معمولة بحب حواليك",
                onBack = onBack
            )

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث عن أكلة أو مطبخ...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SofraCard,
                    unfocusedContainerColor = SofraCard,
                    focusedBorderColor = SofraTerracotta,
                    unfocusedBorderColor = SofraSandDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryFilterChip("الأقرب", sortMode == "nearest") { sortMode = "nearest" }
                CategoryFilterChip("الأعلى تقييماً", sortMode == "rating") { sortMode = "rating" }
                CategoryFilterChip("الأقل سعراً", sortMode == "price") { sortMode = "price" }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = "${results.size} نتيجة في $district",
                style = MaterialTheme.typography.titleMedium,
                color = SofraInk,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 10.dp,
                    bottom = if (cart.itemCount > 0) 92.dp else 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (results.isEmpty()) {
                    item {
                        SofraEmptyState(
                            icon = Icons.Default.Search,
                            title = "لا توجد نتائج مطابقة",
                            message = "جرّب كلمة بحث أخرى مثل ورق عنب أو فطائر."
                        )
                    }
                } else {
                    items(results, key = { it.id }) { dish ->
                        val dishKitchen = kitchens.firstOrNull { it.id == dish.kitchenId }
                        DishListCard(
                            dish = dish,
                            currency = currency,
                            onClick = { onOpenDish(dish.id) },
                            onQuickAdd = { if (dishKitchen != null) onQuickAddDish(dish, dishKitchen) }
                        )
                    }
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SofraSand,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "التوصيل مع مندوب مستقل من منطقتك",
                                style = MaterialTheme.typography.bodySmall,
                                color = SofraOlive,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        if (cart.itemCount > 0) {
            StickyCartBar(
                itemCount = cart.itemCount,
                totalFormatted = formatMoney(cart.total, currency),
                onClick = onOpenCart,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
fun KitchenDetailScreen(
    kitchenId: String,
    userProfile: UserProfile?,
    kitchensState: UiState<List<Kitchen>>,
    dishesState: UiState<List<Dish>>,
    reviewsState: UiState<List<KitchenReview>>,
    favorites: List<FavoriteKitchen>,
    cart: CartState,
    onToggleFavorite: (Kitchen, Boolean) -> Unit,
    onOpenDish: (String) -> Unit,
    onQuickAddDish: (Dish, Kitchen) -> Unit,
    onOpenCart: () -> Unit,
    onBack: () -> Unit
) {
    val currency = userProfile?.currencyCode ?: "ج.م"
    val kitchens = (kitchensState as? UiState.Success)?.data.orEmpty()
    val kitchen = kitchens.firstOrNull { it.id == kitchenId }
    val dishes = (dishesState as? UiState.Success)?.data.orEmpty().filter { it.kitchenId == kitchenId }
    val reviews = (reviewsState as? UiState.Success)?.data.orEmpty().filter { it.kitchenId == kitchenId }
    val isFav = favorites.any { it.kitchenId == kitchenId }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    if (kitchen == null) {
        SofraLoadingBox()
        return
    }

    val filteredDishes = remember(dishes, selectedCategory) {
        if (selectedCategory == null) dishes else dishes.filter { it.category == selectedCategory }
    }

    Box(modifier = Modifier.fillMaxSize().background(SofraCream)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = if (cart.itemCount > 0) 92.dp else 24.dp)
        ) {
            item {
                Box(modifier = Modifier.fillMaxWidth().height(230.dp)) {
                    SofraMediaImage(
                        imageKey = kitchen.imageKey,
                        imageUri = kitchen.imageUri,
                        contentDescription = kitchen.name,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Black.copy(0.35f), Color.Transparent)))
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SofraCard,
                            onClick = onBack,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = SofraInk)
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = SofraCard,
                            onClick = { onToggleFavorite(kitchen, isFav) },
                            modifier = Modifier.size(44.dp).testTag("favorite_kitchen_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "المفضلة",
                                    tint = if (isFav) SofraTerracotta else SofraInk
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VerifiedBadge(if (kitchen.verified) "مطبخ موثق" else "مطبخ جيرة نشط")
                        RatingPill(
                            rating = if (reviews.isNotEmpty()) reviews.map { it.rating }.average() else kitchen.rating,
                            reviewCount = (kitchen.reviewCount + reviews.size).coerceAtLeast(reviews.size.toLong())
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(kitchen.name, style = MaterialTheme.typography.headlineMedium, color = SofraInk)
                    Text(kitchen.description, style = MaterialTheme.typography.bodyMedium, color = SofraSlate)
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SofraOliveSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${if (kitchen.open) "مفتوح الآن" else "مغلق حالياً"} • تجهيز ${kitchen.prepMinutesMin}-${kitchen.prepMinutesMax} دقيقة • التوصيل ${formatMoney(kitchen.deliveryFee, currency)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = SofraOlive,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            CategoryFilterChip("الكل هنا", selectedCategory == null) { selectedCategory = null }
                        }
                        items(DishCategory.entries) { cat ->
                            CategoryFilterChip(cat.labelAr, selectedCategory == cat.key) { selectedCategory = cat.key }
                        }
                    }
                }
            }

            items(filteredDishes, key = { it.id }) { dish ->
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    DishListCard(
                        dish = dish,
                        currency = currency,
                        onClick = { onOpenDish(dish.id) },
                        onQuickAdd = { onQuickAddDish(dish, kitchen) }
                    )
                }
            }

            if (reviews.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("آراء الجيران", style = MaterialTheme.typography.titleLarge, color = SofraInk)
                        Spacer(Modifier.height(8.dp))
                        reviews.take(5).forEach { rev ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = SofraCard),
                                border = BorderStroke(1.dp, SofraSandDark)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(rev.authorName, style = MaterialTheme.typography.titleMedium, color = SofraInk)
                                        RatingPill(rating = rev.rating.toDouble())
                                    }
                                    if (rev.comment.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(rev.comment, style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (cart.itemCount > 0) {
            StickyCartBar(
                itemCount = cart.itemCount,
                totalFormatted = formatMoney(cart.total, currency),
                onClick = onOpenCart,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            )
        }
    }
}

@Composable
fun DishDetailScreen(
    dishId: String,
    userProfile: UserProfile?,
    kitchensState: UiState<List<Kitchen>>,
    dishesState: UiState<List<Dish>>,
    onAddToCart: (Dish, Kitchen, Int, String) -> Unit,
    onBack: () -> Unit
) {
    val currency = userProfile?.currencyCode ?: "ج.م"
    val dish = (dishesState as? UiState.Success)?.data.orEmpty().firstOrNull { it.id == dishId }
    val kitchen = (kitchensState as? UiState.Success)?.data.orEmpty().firstOrNull { it.id == dish?.kitchenId }

    if (dish == null || kitchen == null) {
        SofraLoadingBox()
        return
    }

    var quantity by remember { mutableIntStateOf(1) }
    var notes by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .navigationBarsPadding()
    ) {
        SofraTopHeader(
            title = dish.name,
            subtitle = "من ${dish.kitchenName}",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            SofraMediaImage(
                imageKey = dish.imageKey,
                imageUri = dish.imageUri,
                contentDescription = dish.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(22.dp))
            )
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(dish.name, style = MaterialTheme.typography.headlineMedium, color = SofraInk)
                Text(
                    text = formatMoney(dish.price, currency),
                    style = MaterialTheme.typography.titleLarge,
                    color = SofraTerracotta,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "حجم الحصة: ${dish.portionSize} • تجهيز ${dish.prepMinutes} دقيقة • متبقي ${dish.availableQuantity}",
                style = MaterialTheme.typography.bodySmall,
                color = SofraSlate
            )
            Spacer(Modifier.height(12.dp))
            Text(dish.description, style = MaterialTheme.typography.bodyLarge, color = SofraInk)

            if (dish.ingredients.isNotBlank() || dish.allergens.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SofraSand,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        if (dish.ingredients.isNotBlank()) {
                            Text(
                                text = "المكونات: ${dish.ingredients}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SofraInk
                            )
                        }
                        if (dish.allergens.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "ملاحظات الحساسية: ${dish.allergens}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SofraOlive
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("ملاحظات للمطبخ", style = MaterialTheme.typography.titleMedium, color = SofraInk)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                placeholder = { Text("مثال: ليمون زيادة أو بدون شطة") },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SofraCard,
                    unfocusedContainerColor = SofraCard,
                    focusedBorderColor = SofraTerracotta,
                    unfocusedBorderColor = SofraSandDark
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
        }

        // Bottom Add Bar
        Surface(
            color = SofraCard,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SofraSand,
                    border = BorderStroke(1.dp, SofraSandDark)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (quantity > 1) quantity-- }) {
                            Icon(Icons.Default.Remove, contentDescription = "إنقاص الكمية", tint = SofraInk)
                        }
                        Text(
                            text = quantity.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            color = SofraInk,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        IconButton(onClick = { if (quantity < 20) quantity++ }) {
                            Icon(Icons.Default.Add, contentDescription = "زيادة الكمية", tint = SofraInk)
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Box(modifier = Modifier.weight(1f)) {
                    SofraPrimaryButton(
                        text = "أضف للسلة • ${formatMoney(dish.price * quantity, currency)}",
                        onClick = {
                            onAddToCart(dish, kitchen, quantity, notes)
                            onBack()
                        },
                        testTag = "add_to_cart_button"
                    )
                }
            }
        }
    }
}
