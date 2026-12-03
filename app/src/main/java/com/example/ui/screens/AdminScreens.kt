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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.firebase.signOutUser
import com.example.data.model.CourierProfile
import com.example.data.model.Dish
import com.example.data.model.Kitchen
import com.example.data.model.KitchenReview
import com.example.data.model.OrderStatus
import com.example.data.model.PayoutRequest
import com.example.data.model.SofraOrder
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VehicleType
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.RatingPill
import com.example.ui.components.SofraEmptyState
import com.example.ui.components.SofraLoadingBox
import com.example.ui.components.SofraMediaImage
import com.example.ui.components.SofraPrimaryButton
import com.example.ui.components.SofraSecondaryButton
import com.example.ui.components.SofraTopHeader
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatMoney
import com.example.ui.state.UiState
import com.example.ui.theme.SofraCard
import com.example.ui.theme.SofraCream
import com.example.ui.theme.SofraError
import com.example.ui.theme.SofraGold
import com.example.ui.theme.SofraGoldSoft
import com.example.ui.theme.SofraInk
import com.example.ui.theme.SofraOlive
import com.example.ui.theme.SofraOliveSoft
import com.example.ui.theme.SofraSand
import com.example.ui.theme.SofraSandDark
import com.example.ui.theme.SofraSlate
import com.example.ui.theme.SofraTerracotta
import com.example.ui.theme.SofraTerracottaSoft

@Composable
fun AdminOverviewScreen(
    adminEmail: String,
    currency: String,
    usersState: UiState<List<UserProfile>>,
    kitchensState: UiState<List<Kitchen>>,
    dishesState: UiState<List<Dish>>,
    ordersState: UiState<List<SofraOrder>>,
    couriersState: UiState<List<CourierProfile>>,
    payoutsState: UiState<List<PayoutRequest>>,
    reviewsState: UiState<List<KitchenReview>>,
    onSwitchRole: (UserRole) -> Unit,
    onOpenOrderDetail: (String) -> Unit,
    onOpenPartnersTab: () -> Unit,
    onOpenFinanceTab: () -> Unit,
    onVerifyKitchen: (String, Boolean) -> Unit,
    onVerifyCourier: (String, Boolean) -> Unit,
    onApprovePayout: (String, String) -> Unit,
    onSeedStarterData: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val users = (usersState as? UiState.Success)?.data.orEmpty()
    val kitchens = (kitchensState as? UiState.Success)?.data.orEmpty()
    val dishes = (dishesState as? UiState.Success)?.data.orEmpty()
    val orders = (ordersState as? UiState.Success)?.data.orEmpty()
    val couriers = (couriersState as? UiState.Success)?.data.orEmpty()
    val payouts = (payoutsState as? UiState.Success)?.data.orEmpty()
    val reviews = (reviewsState as? UiState.Success)?.data.orEmpty()

    val deliveredOrders = orders.filter { it.status == OrderStatus.DELIVERED.key }
    val activeOrders = orders.filter { it.status !in listOf(OrderStatus.DELIVERED.key, OrderStatus.CANCELLED.key) }
    val gmv = deliveredOrders.sumOf { it.total }
    val platformCommission = deliveredOrders.sumOf { (it.subtotal - it.discount).coerceAtLeast(0.0) * 0.10 }
    val pendingPayouts = payouts.filter { it.status == "pending" }
    val unverifiedKitchens = kitchens.filter { !it.verified }
    val unverifiedCouriers = couriers.filter { !it.verified }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SofraOlive)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.18f),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = Color.White)
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("مركز تحكم سفرة", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                                Text(adminEmail, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SofraGold
                        ) {
                            Text(
                                text = "أدمن",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("إجمالي المبيعات المكتملة", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                            Text(formatMoney(gmv, currency), style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("عمولة المنصة (10%)", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                            Text(formatMoney(platformCommission, currency), style = MaterialTheme.typography.headlineMedium, color = SofraGoldSoft)
                        }
                    }
                }
            }
        }

        // KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    AdminKpiCard("المستخدمون", "${users.size}", Icons.Default.Groups, SofraOlive, Modifier.weight(1f))
                    AdminKpiCard("المطابخ", "${kitchens.size} (${kitchens.count { it.verified }} موثق)", Icons.Default.Storefront, SofraTerracotta, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    AdminKpiCard("المناديب", "${couriers.size} (${couriers.count { it.online }} متصل)", Icons.Default.DeliveryDining, SofraOlive, Modifier.weight(1f))
                    AdminKpiCard("الطلبات", "${orders.size} (${activeOrders.size} نشط)", Icons.Default.ShoppingBag, SofraGold, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    AdminKpiCard("الأكلات المنشورة", "${dishes.size}", Icons.Default.Restaurant, SofraTerracotta, Modifier.weight(1f))
                    AdminKpiCard("سحوبات / تقييمات", "${pendingPayouts.size} معلق • ${reviews.size} تقييم", Icons.Default.Payments, SofraOlive, Modifier.weight(1f))
                }
            }
        }

        // Instant Role Switcher for Testing/Previewing Any Side
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("الدخول المباشر لأي وضع في التطبيق", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onSwitchRole(UserRole.CUSTOMER) },
                            modifier = Modifier.weight(1f).testTag("admin_preview_customer"),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("زبون", style = MaterialTheme.typography.labelMedium, maxLines = 1) }
                        OutlinedButton(
                            onClick = { onSwitchRole(UserRole.KITCHEN) },
                            modifier = Modifier.weight(1f).testTag("admin_preview_kitchen"),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("صاحب مطعم", style = MaterialTheme.typography.labelMedium, maxLines = 1) }
                        OutlinedButton(
                            onClick = { onSwitchRole(UserRole.COURIER) },
                            modifier = Modifier.weight(1f).testTag("admin_preview_courier"),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("موصل طلبات", style = MaterialTheme.typography.labelMedium, maxLines = 1) }
                    }
                }
            }
        }

        // Pending Approvals & Quick Moderation
        if (pendingPayouts.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("طلبات سحب بانتظار الاعتماد (${pendingPayouts.size})", style = MaterialTheme.typography.titleLarge, color = SofraInk)
                    Text("عرض الكل", style = MaterialTheme.typography.labelLarge, color = SofraTerracotta, modifier = Modifier.clickable(onClick = onOpenFinanceTab))
                }
            }
            items(pendingPayouts.take(3), key = { "payout_${it.id}" }) { payout ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SofraCard),
                    border = BorderStroke(1.dp, SofraSandDark)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${if (payout.role == "courier") "مندوب" else "مطبخ"} • ${formatMoney(payout.amount, currency)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = SofraInk
                            )
                            Text(payout.method, style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = { onApprovePayout(payout.id, "completed") },
                                colors = ButtonDefaults.buttonColors(containerColor = SofraOlive),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) { Text("اعتماد") }
                            OutlinedButton(
                                onClick = { onApprovePayout(payout.id, "rejected") },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) { Text("رفض", color = SofraError) }
                        }
                    }
                }
            }
        }

        if (unverifiedKitchens.isNotEmpty() || unverifiedCouriers.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("شركاء بانتظار التوثيق", style = MaterialTheme.typography.titleLarge, color = SofraInk)
                    Text("إدارة الشركاء", style = MaterialTheme.typography.labelLarge, color = SofraTerracotta, modifier = Modifier.clickable(onClick = onOpenPartnersTab))
                }
            }
            items(unverifiedKitchens.take(3), key = { "uk_${it.id}" }) { k ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SofraCard),
                    border = BorderStroke(1.dp, SofraSandDark)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("مطبخ: ${k.name}", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                            Text("${k.district}، ${k.city}", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                        }
                        Button(
                            onClick = { onVerifyKitchen(k.id, true) },
                            colors = ButtonDefaults.buttonColors(containerColor = SofraOlive),
                            shape = RoundedCornerShape(10.dp)
                        ) { Text("توثيق") }
                    }
                }
            }
            items(unverifiedCouriers.take(3), key = { "uc_${it.userId}" }) { c ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SofraCard),
                    border = BorderStroke(1.dp, SofraSandDark)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("مندوب: ${c.fullName}", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                            Text("${VehicleType.fromKey(c.vehicleType).labelAr} • ${c.workZone}", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                        }
                        Button(
                            onClick = { onVerifyCourier(c.userId, true) },
                            colors = ButtonDefaults.buttonColors(containerColor = SofraOlive),
                            shape = RoundedCornerShape(10.dp)
                        ) { Text("توثيق") }
                    }
                }
            }
        }

        // Active Orders Watchlist
        if (activeOrders.isNotEmpty()) {
            item {
                Text("طلبات نشطة الآن (${activeOrders.size})", style = MaterialTheme.typography.titleLarge, color = SofraInk)
            }
            items(activeOrders.take(4), key = { "ao_${it.id}" }) { ord ->
                AdminOrderSummaryCard(order = ord, currency = currency, onClick = { onOpenOrderDetail(ord.id) })
            }
        }

        if (kitchens.isEmpty()) {
            item {
                SofraEmptyState(
                    icon = Icons.Default.Storefront,
                    title = "قاعدة البيانات فارغة حالياً",
                    message = "يمكنك إنشاء مطابخ وأكلات مبدئية بضغطة واحدة لتجربة جميع أقسام المنصة فوراً.",
                    primaryActionLabel = "إضافة مطابخ وأكلات مبدئية",
                    onPrimaryAction = onSeedStarterData
                )
            }
        } else {
            item {
                SofraSecondaryButton(
                    text = "إضافة مطابخ وأكلات تجريبية إضافية",
                    onClick = onSeedStarterData,
                    testTag = "admin_seed_data_button"
                )
            }
        }

        item {
            SofraSecondaryButton(
                text = "تسجيل الخروج من حساب الأدمن",
                onClick = { signOutUser(credentialManager, scope) },
                borderColor = SofraError.copy(alpha = 0.4f),
                contentColor = SofraError,
                testTag = "admin_sign_out_button"
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SofraCard),
        border = BorderStroke(1.dp, SofraSandDark)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = SofraInk, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun AdminOperationsScreen(
    ordersState: UiState<List<SofraOrder>>,
    currency: String,
    onOpenOrderDetail: (String) -> Unit
) {
    val orders = (ordersState as? UiState.Success)?.data.orEmpty()
    var filter by remember { mutableStateOf("all") } // all, active, delivered, cancelled
    var query by remember { mutableStateOf("") }

    val filtered = remember(orders, filter, query) {
        val byTab = when (filter) {
            "active" -> orders.filter { it.status !in listOf("delivered", "cancelled") }
            "delivered" -> orders.filter { it.status == "delivered" }
            "cancelled" -> orders.filter { it.status == "cancelled" }
            else -> orders
        }
        val q = query.trim()
        if (q.isBlank()) byTab
        else byTab.filter {
            it.orderNumber.contains(q, ignoreCase = true) ||
                it.customerName.contains(q, ignoreCase = true) ||
                it.kitchenName.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("إدارة الطلبات (${orders.size})", style = MaterialTheme.typography.headlineLarge, color = SofraInk)
            Text("مراقبة وتحديث أي طلب في المنصة", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("بحث برقم الطلب أو العميل أو المطبخ") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { AdminFilterChip("الكل (${orders.size})", filter == "all") { filter = "all" } }
                item { AdminFilterChip("نشطة", filter == "active") { filter = "active" } }
                item { AdminFilterChip("مكتملة", filter == "delivered") { filter = "delivered" } }
                item { AdminFilterChip("ملغاة", filter == "cancelled") { filter = "cancelled" } }
            }
        }

        if (ordersState is UiState.Loading) {
            SofraLoadingBox()
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    SofraEmptyState(
                        icon = Icons.Default.ShoppingBag,
                        title = "لا توجد طلبات مطابقة",
                        message = "ستظهر جميع طلبات العملاء والمطابخ هنا لمتابعتها والتحكم بها."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { order ->
                    AdminOrderSummaryCard(order = order, currency = currency, onClick = { onOpenOrderDetail(order.id) })
                }
            }
        }
    }
}

@Composable
private fun AdminOrderSummaryCard(
    order: SofraOrder,
    currency: String,
    onClick: () -> Unit
) {
    val status = OrderStatus.fromKey(order.status)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("admin_order_${order.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SofraCard),
        border = BorderStroke(1.dp, SofraSandDark)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("طلب #${order.orderNumber}", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                OrderStatusChip(status)
            }
            Text("${order.customerName}  <-  ${order.kitchenName}", style = MaterialTheme.typography.bodyMedium, color = SofraInk)
            Text(
                text = "المندوب: ${order.courierName ?: if (order.fulfillmentType == "pickup") "استلام ذاتي" else "غير معين"} • ${order.district}",
                style = MaterialTheme.typography.bodySmall,
                color = SofraSlate
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(formatMoney(order.total, currency), style = MaterialTheme.typography.titleMedium, color = SofraTerracotta, fontWeight = FontWeight.Bold)
                Text("إدارة وتفاصيل ->", style = MaterialTheme.typography.labelLarge, color = SofraOlive)
            }
        }
    }
}

@Composable
fun AdminOrderDetailScreen(
    orderId: String,
    ordersState: UiState<List<SofraOrder>>,
    currency: String,
    isBusy: Boolean,
    onUpdateOrderStatus: (String, OrderStatus, Boolean) -> Unit,
    onOpenChat: (String) -> Unit,
    onBack: () -> Unit
) {
    val order = (ordersState as? UiState.Success)?.data.orEmpty().firstOrNull { it.id == orderId }
    if (order == null) {
        SofraLoadingBox()
        return
    }
    val status = OrderStatus.fromKey(order.status)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .navigationBarsPadding()
    ) {
        SofraTopHeader(
            title = "إدارة طلب #${order.orderNumber}",
            subtitle = "${order.customerName} • ${order.kitchenName}",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("الحالة الحالية", style = MaterialTheme.typography.titleMedium)
                        OrderStatusChip(status)
                    }
                    Text("المشتري: ${order.customerName} (${order.customerPhone.ifBlank { "بدون هاتف" }})", style = MaterialTheme.typography.bodySmall, color = SofraInk)
                    Text("عنوان التوصيل: ${order.deliveryAddress}", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                    Text("المطبخ: ${order.kitchenName} • ${order.kitchenAddress}", style = MaterialTheme.typography.bodySmall, color = SofraInk)
                    Text("المندوب: ${order.courierName ?: "غير معين"} • رمز الاستلام: ${order.handoverPin}", style = MaterialTheme.typography.bodySmall, color = SofraOlive)
                    HorizontalDivider(color = SofraSandDark)
                    order.parsedItems().forEach { line ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${line.quantity} × ${line.name}", style = MaterialTheme.typography.bodySmall)
                            Text(formatMoney(line.price * line.quantity, currency), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    HorizontalDivider(color = SofraSandDark)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("الإجمالي", style = MaterialTheme.typography.titleMedium)
                        Text(formatMoney(order.total, currency), style = MaterialTheme.typography.titleMedium, color = SofraTerracotta, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Button(
                onClick = { onOpenChat(order.id) },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_open_order_chat"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SofraOlive)
            ) {
                Icon(Icons.Default.ChatBubbleOutline, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("دخول محادثة الطلب كمدير للمتابعة")
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("تغيير الحالة إدارياً", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("عرض الطلب للمناديب (Dispatch)", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = order.dispatchOpen,
                            enabled = !isBusy,
                            onCheckedChange = { open -> onUpdateOrderStatus(order.id, status, open) },
                            colors = SwitchDefaults.colors(checkedTrackColor = SofraOlive)
                        )
                    }

                    OrderStatus.entries.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { targetStatus ->
                                val isCurrent = status == targetStatus
                                OutlinedButton(
                                    onClick = {
                                        val keepDispatch = order.dispatchOpen && targetStatus in listOf(OrderStatus.ACCEPTED, OrderStatus.PREPARING, OrderStatus.READY)
                                        onUpdateOrderStatus(order.id, targetStatus, keepDispatch)
                                    },
                                    enabled = !isBusy && !isCurrent,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = if (isCurrent) ButtonDefaults.outlinedButtonColors(containerColor = SofraTerracottaSoft) else ButtonDefaults.outlinedButtonColors()
                                ) {
                                    Text(targetStatus.labelAr, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun AdminPartnersScreen(
    currency: String,
    currentAdminUid: String,
    kitchensState: UiState<List<Kitchen>>,
    dishesState: UiState<List<Dish>>,
    couriersState: UiState<List<CourierProfile>>,
    usersState: UiState<List<UserProfile>>,
    onVerifyKitchen: (String, Boolean) -> Unit,
    onToggleKitchenStatus: (String, Boolean, Boolean) -> Unit,
    onDeleteKitchen: (String) -> Unit,
    onToggleDishAvailable: (String, Boolean) -> Unit,
    onDeleteDish: (String) -> Unit,
    onVerifyCourier: (String, Boolean) -> Unit,
    onToggleCourierOnline: (String, Boolean) -> Unit,
    onSettleCourierCod: (String) -> Unit,
    onDeleteUser: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: المطابخ, 1: الأكلات, 2: المناديب, 3: المستخدمون
    var search by remember { mutableStateOf("") }

    val kitchens = (kitchensState as? UiState.Success)?.data.orEmpty()
    val dishes = (dishesState as? UiState.Success)?.data.orEmpty()
    val couriers = (couriersState as? UiState.Success)?.data.orEmpty()
    val users = (usersState as? UiState.Success)?.data.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("إدارة الشركاء والمستخدمين", style = MaterialTheme.typography.headlineLarge, color = SofraInk)
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("بحث بالاسم أو المدينة أو البريد...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { AdminFilterChip("المطابخ (${kitchens.size})", selectedTab == 0) { selectedTab = 0 } }
                item { AdminFilterChip("الأكلات (${dishes.size})", selectedTab == 1) { selectedTab = 1 } }
                item { AdminFilterChip("المناديب (${couriers.size})", selectedTab == 2) { selectedTab = 2 } }
                item { AdminFilterChip("المستخدمون (${users.size})", selectedTab == 3) { selectedTab = 3 } }
            }
        }

        val q = search.trim()
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    val list = if (q.isBlank()) kitchens else kitchens.filter { it.name.contains(q, true) || it.city.contains(q, true) }
                    if (list.isEmpty()) {
                        item { SofraEmptyState(Icons.Default.Storefront, "لا توجد مطابخ", "لم يتم تسجيل مطابخ مطابقة بعد.") }
                    } else {
                        items(list, key = { it.id }) { k ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = SofraCard),
                                border = BorderStroke(1.dp, SofraSandDark)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        SofraMediaImage(
                                            imageKey = k.imageKey,
                                            imageUri = k.imageUri,
                                            contentDescription = k.name,
                                            modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp))
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(k.name, style = MaterialTheme.typography.titleMedium, color = SofraInk)
                                            Text("${k.district}، ${k.city} • توصيل ${formatMoney(k.deliveryFee, currency)}", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                VerifiedBadge(if (k.verified) "موثق" else "غير موثق")
                                                Surface(shape = RoundedCornerShape(10.dp), color = if (k.status == "active") SofraOliveSoft else SofraTerracottaSoft) {
                                                    Text(
                                                        text = if (k.status == "active") "نشط" else "موقوف",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (k.status == "active") SofraOlive else SofraTerracotta,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                        IconButton(onClick = { onDeleteKitchen(k.id) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "حذف المطبخ", tint = SofraError)
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onVerifyKitchen(k.id, !k.verified) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = if (k.verified) SofraSlate else SofraOlive)
                                        ) { Text(if (k.verified) "إلغاء التوثيق" else "توثيق المطبخ") }
                                        OutlinedButton(
                                            onClick = {
                                                val nextActive = k.status != "active"
                                                onToggleKitchenStatus(k.id, nextActive, nextActive)
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) { Text(if (k.status == "active") "إيقاف مؤقت" else "تفعيل المطبخ") }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    val list = if (q.isBlank()) dishes else dishes.filter { it.name.contains(q, true) || it.kitchenName.contains(q, true) }
                    if (list.isEmpty()) {
                        item { SofraEmptyState(Icons.Default.Restaurant, "لا توجد أكلات", "لا توجد أكلات مطابقة للبحث.") }
                    } else {
                        items(list, key = { it.id }) { d ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = SofraCard),
                                border = BorderStroke(1.dp, SofraSandDark)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    SofraMediaImage(
                                        imageKey = d.imageKey,
                                        imageUri = d.imageUri,
                                        contentDescription = d.name,
                                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp))
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(d.name, style = MaterialTheme.typography.titleMedium, color = SofraInk)
                                        Text("${d.kitchenName} • ${formatMoney(d.price, currency)}", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                                    }
                                    Switch(
                                        checked = d.available,
                                        onCheckedChange = { onToggleDishAvailable(d.id, it) },
                                        colors = SwitchDefaults.colors(checkedTrackColor = SofraOlive)
                                    )
                                    IconButton(onClick = { onDeleteDish(d.id) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "حذف الأكلة", tint = SofraError)
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    val list = if (q.isBlank()) couriers else couriers.filter { it.fullName.contains(q, true) || it.workZone.contains(q, true) }
                    if (list.isEmpty()) {
                        item { SofraEmptyState(Icons.Default.DeliveryDining, "لا يوجد مناديب", "لا يوجد مناديب مسجلون حالياً.") }
                    } else {
                        items(list, key = { it.userId }) { c ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = SofraCard),
                                border = BorderStroke(1.dp, SofraSandDark)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column {
                                            Text(c.fullName, style = MaterialTheme.typography.titleMedium, color = SofraInk)
                                            Text("${VehicleType.fromKey(c.vehicleType).labelAr} • ${c.workZone} • ${c.totalDeliveries} توصيلة", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                                        }
                                        VerifiedBadge(if (c.verified) "موثق" else "بانتظار التوثيق")
                                    }
                                    Text(
                                        text = "المحفظة: ${formatMoney(c.walletBalance, currency)} • تحصيل للتسوية: ${formatMoney(c.codToSettle, currency)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SofraTerracotta
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onVerifyCourier(c.userId, !c.verified) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = if (c.verified) SofraSlate else SofraOlive)
                                        ) { Text(if (c.verified) "إلغاء توثيق" else "توثيق") }
                                        OutlinedButton(
                                            onClick = { onToggleCourierOnline(c.userId, !c.online) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) { Text(if (c.online) "إيقاف الاتصال" else "تفعيل الاتصال") }
                                    }
                                    if (c.codToSettle > 0.0) {
                                        SofraSecondaryButton(
                                            text = "تسوية التحصيل النقدي (${formatMoney(c.codToSettle, currency)})",
                                            onClick = { onSettleCourierCod(c.userId) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    val list = if (q.isBlank()) users else users.filter { it.name.contains(q, true) || it.email.contains(q, true) || it.city.contains(q, true) }
                    if (list.isEmpty()) {
                        item { SofraEmptyState(Icons.Default.Groups, "لا يوجد مستخدمون", "لا توجد حسابات مطابقة.") }
                    } else {
                        items(list, key = { it.userId }) { u ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = SofraCard),
                                border = BorderStroke(1.dp, SofraSandDark)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(u.name, style = MaterialTheme.typography.titleMedium, color = SofraInk)
                                        if (u.email.isNotBlank()) {
                                            Text(u.email, style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                                        }
                                        Text(
                                            text = "${UserRole.fromKey(u.activeRole).labelAr} • ${u.countryName} (${u.city})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SofraOlive
                                        )
                                    }
                                    if (u.userId != currentAdminUid) {
                                        IconButton(onClick = { onDeleteUser(u.userId) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "حذف الحساب", tint = SofraError)
                                        }
                                    } else {
                                        Surface(shape = RoundedCornerShape(10.dp), color = SofraGoldSoft) {
                                            Text("أنت", style = MaterialTheme.typography.labelSmall, color = SofraGold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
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

@Composable
fun AdminFinanceScreen(
    currency: String,
    payoutsState: UiState<List<PayoutRequest>>,
    reviewsState: UiState<List<KitchenReview>>,
    onUpdatePayoutStatus: (String, String) -> Unit,
    onToggleReviewPublished: (String, Boolean) -> Unit,
    onDeleteReview: (String) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) } // 0: طلبات السحب, 1: التقييمات
    val payouts = (payoutsState as? UiState.Success)?.data.orEmpty()
    val reviews = (reviewsState as? UiState.Success)?.data.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("المالية والرقابة", style = MaterialTheme.typography.headlineLarge, color = SofraInk)
            Row(modifier = Modifier.fillMaxWidth().background(SofraSand, RoundedCornerShape(14.dp)).padding(4.dp)) {
                TabPill("طلبات السحب (${payouts.size})", tab == 0, { tab = 0 }, Modifier.weight(1f))
                TabPill("التقييمات (${reviews.size})", tab == 1, { tab = 1 }, Modifier.weight(1f))
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (tab == 0) {
                if (payouts.isEmpty()) {
                    item {
                        SofraEmptyState(
                            icon = Icons.Default.Payments,
                            title = "لا توجد طلبات سحب",
                            message = "عند طلب أي مطبخ أو مندوب سحب أرباحه سيظهر هنا للمراجعة والاعتماد."
                        )
                    }
                } else {
                    items(payouts, key = { it.id }) { payout ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = SofraCard),
                            border = BorderStroke(1.dp, SofraSandDark)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(
                                        text = "${if (payout.role == "courier") "مندوب" else "مطبخ"} • ${formatMoney(payout.amount, currency)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SofraInk
                                    )
                                    val statusLabel = when (payout.status) {
                                        "completed" -> "تم الصرف"
                                        "rejected" -> "مرفوض"
                                        else -> "قيد المراجعة"
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = when (payout.status) {
                                            "completed" -> SofraOliveSoft
                                            "rejected" -> SofraTerracottaSoft
                                            else -> SofraGoldSoft
                                        }
                                    ) {
                                        Text(statusLabel, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                    }
                                }
                                Text("وسيلة التحويل: ${payout.method}", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                                if (payout.status == "pending") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onUpdatePayoutStatus(payout.id, "completed") },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = SofraOlive)
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("تأكيد الصرف")
                                        }
                                        OutlinedButton(
                                            onClick = { onUpdatePayoutStatus(payout.id, "rejected") },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = null, tint = SofraError, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("رفض", color = SofraError)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (reviews.isEmpty()) {
                    item {
                        SofraEmptyState(
                            icon = Icons.Default.Star,
                            title = "لا توجد تقييمات بعد",
                            message = "ستظهر جميع تقييمات العملاء للمطابخ هنا لإدارتها."
                        )
                    }
                } else {
                    items(reviews, key = { it.id }) { rev ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = SofraCard),
                            border = BorderStroke(1.dp, SofraSandDark)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(rev.authorName, style = MaterialTheme.typography.titleMedium, color = SofraInk)
                                    RatingPill(rev.rating.toDouble())
                                }
                                if (rev.comment.isNotBlank()) {
                                    Text(rev.comment, style = MaterialTheme.typography.bodyMedium, color = SofraSlate)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    IconButton(onClick = { onToggleReviewPublished(rev.id, !rev.published) }) {
                                        Icon(
                                            imageVector = if (rev.published) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = if (rev.published) "إخفاء" else "نشر",
                                            tint = SofraOlive
                                        )
                                    }
                                    IconButton(onClick = { onDeleteReview(rev.id) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = SofraError)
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

@Composable
private fun AdminFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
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
