package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Dish
import com.example.data.model.DishCategory
import com.example.data.model.Kitchen
import com.example.data.model.OrderStatus
import com.example.data.model.PayoutRequest
import com.example.data.model.SofraOrder
import com.example.data.model.UserProfile
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.RatingPill
import com.example.ui.components.SofraEmptyState
import com.example.ui.components.SofraLoadingBox
import com.example.ui.components.SofraMediaImage
import com.example.ui.components.SofraPrimaryButton
import com.example.ui.components.SofraSecondaryButton
import com.example.ui.components.SofraTopHeader
import com.example.ui.components.formatMoney
import com.example.ui.components.openDialer
import com.example.ui.state.UiState
import com.example.ui.theme.SofraCard
import com.example.ui.theme.SofraCream
import com.example.ui.theme.SofraError
import com.example.ui.theme.SofraGold
import com.example.ui.theme.SofraInk
import com.example.ui.theme.SofraOlive
import com.example.ui.theme.SofraOliveSoft
import com.example.ui.theme.SofraSand
import com.example.ui.theme.SofraSandDark
import com.example.ui.theme.SofraSlate
import com.example.ui.theme.SofraTerracotta
import com.example.ui.theme.SofraTerracottaSoft

@Composable
fun KitchenOnboardingScreen(
    existingKitchen: Kitchen?,
    userProfile: UserProfile?,
    isBusy: Boolean,
    onSaveKitchen: (
        existingId: String?,
        name: String,
        description: String,
        city: String,
        district: String,
        pickupArea: String,
        deliveryFee: Double,
        imageUri: String?
    ) -> Unit,
    onBack: () -> Unit
) {
    var name by remember(existingKitchen) { mutableStateOf(existingKitchen?.name ?: "") }
    var description by remember(existingKitchen) { mutableStateOf(existingKitchen?.description ?: "") }
    var city by remember(existingKitchen, userProfile) {
        mutableStateOf(existingKitchen?.city ?: userProfile?.city ?: "القاهرة")
    }
    var district by remember(existingKitchen, userProfile) {
        mutableStateOf(existingKitchen?.district ?: userProfile?.district ?: "المعادي")
    }
    var pickupArea by remember(existingKitchen) { mutableStateOf(existingKitchen?.pickupArea ?: "") }
    var deliveryFeeStr by remember(existingKitchen) {
        mutableStateOf((existingKitchen?.deliveryFee ?: 30.0).toInt().toString())
    }
    var pickedPhotoUri by remember(existingKitchen) { mutableStateOf(existingKitchen?.imageUri) }
    var pickedDocName by remember { mutableStateOf<String?>(null) }
    var acceptedGuidelines by remember { mutableStateOf(existingKitchen != null) }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { pickedPhotoUri = it.toString() } }

    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { pickedDocName = "تم إرفاق مستند التحقق بنجاح" } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .navigationBarsPadding()
    ) {
        SofraTopHeader(
            title = if (existingKitchen == null) "افتح مطبخك" else "إعدادات المتجر",
            subtitle = "حوّل أكلك الحلو لشغل حقيقي",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 3-step bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StepBadge("1. بيانات المطبخ", true, Modifier.weight(1f))
                StepBadge("2. المستندات", pickedDocName != null, Modifier.weight(1f))
                StepBadge("3. النشر", acceptedGuidelines, Modifier.weight(1f))
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("اسم المتجر / المطبخ") },
                placeholder = { Text("مثال: مطبخ أم مريم") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("وصف المطبخ والأكلات المميزة") },
                placeholder = { Text("مثال: أكل مصري بيتي معمول بحب وطازة يومياً") },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("المدينة") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = district,
                    onValueChange = { district = it },
                    label = { Text("الحي") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = pickupArea,
                onValueChange = { pickupArea = it },
                label = { Text("عنوان استلام الطلبات للمندوب") },
                placeholder = { Text("مثال: 23 شارع النصر، المعادي") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = deliveryFeeStr,
                onValueChange = { deliveryFeeStr = it.filter { c -> c.isDigit() } },
                label = { Text("رسوم التوصيل الافتراضية (${userProfile?.currencyCode ?: "ج.م"})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                modifier = Modifier.fillMaxWidth()
            )

            // Photo picker for kitchen cover & safety documents
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("صورة المطبخ ومستندات الثقة والأمان", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                    Button(
                        onClick = {
                            bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SofraSand, contentColor = SofraInk),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (pickedPhotoUri == null) "اختيار صورة لغلاف المطبخ" else "تغيير صورة المطبخ")
                    }
                    Button(
                        onClick = {
                            docPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SofraOlive),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(pickedDocName ?: "إرفاق صورة الهوية / شهادة النظافة")
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { acceptedGuidelines = !acceptedGuidelines }
            ) {
                Checkbox(
                    checked = acceptedGuidelines,
                    onCheckedChange = { acceptedGuidelines = it },
                    colors = CheckboxDefaults.colors(checkedColor = SofraTerracotta)
                )
                Text(
                    text = "ألتزم بمعايير نظافة المطبخ المنزلي وذكر مكونات الحساسية بوضوح.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SofraInk
                )
            }
            Spacer(Modifier.height(10.dp))
        }

        Column(modifier = Modifier.padding(16.dp)) {
            SofraPrimaryButton(
                text = if (existingKitchen == null) "إرسال طلب فتح المتجر" else "حفظ تعديلات المتجر",
                onClick = {
                    val fee = deliveryFeeStr.toDoubleOrNull() ?: 30.0
                    onSaveKitchen(existingKitchen?.id, name, description, city, district, pickupArea, fee, pickedPhotoUri)
                },
                enabled = name.trim().length >= 2 && description.trim().length >= 2 && pickupArea.trim().length >= 2 && acceptedGuidelines,
                loading = isBusy,
                testTag = "submit_kitchen_button"
            )
        }
    }
}

@Composable
private fun StepBadge(title: String, active: Boolean, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (active) SofraOliveSoft else SofraSand
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) SofraOlive else SofraSlate,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun KitchenDashboardScreen(
    kitchenState: UiState<Kitchen?>,
    ordersState: UiState<List<SofraOrder>>,
    userProfile: UserProfile?,
    isAdminAccount: Boolean = false,
    onSwitchToAdmin: () -> Unit = {},
    onToggleOpen: (String, Boolean) -> Unit,
    onOpenOrderDetail: (String) -> Unit,
    onOpenAddDish: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenSetup: () -> Unit,
    onSwitchToCustomer: () -> Unit
) {
    val currency = userProfile?.currencyCode ?: "ج.م"
    val kitchen = (kitchenState as? UiState.Success)?.data
    val orders = (ordersState as? UiState.Success)?.data.orEmpty()

    if (kitchenState is UiState.Loading) {
        SofraLoadingBox()
        return
    }

    if (kitchen == null) {
        Box(modifier = Modifier.fillMaxSize().background(SofraCream).padding(16.dp), contentAlignment = Alignment.Center) {
            SofraEmptyState(
                icon = Icons.Default.Storefront,
                title = "افتح مطبخك المنزلي الآن",
                message = "سجل بيانات مطبخك وابدأ استقبال طلبات الأكل البيتي من جيرانك في منطقتك.",
                primaryActionLabel = "إعداد وفتح المطبخ",
                onPrimaryAction = onOpenSetup,
                secondaryActionLabel = if (isAdminAccount) "العودة إلى لوحة الأدمن" else "العودة لحساب المشتري",
                onSecondaryAction = if (isAdminAccount) onSwitchToAdmin else onSwitchToCustomer
            )
        }
        return
    }

    val needsAttention = orders.filter { it.status in listOf("pending", "accepted", "preparing", "ready") }
    val deliveredOrders = orders.filter { it.status == "delivered" }
    val netRevenue = deliveredOrders.sumOf { (it.subtotal - it.discount) * 0.90 }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("أهلاً، ${kitchen.name}", style = MaterialTheme.typography.headlineMedium, color = SofraInk)
                    Text("خلي سفرتك دايماً عامرة", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (isAdminAccount) {
                        Button(
                            onClick = onSwitchToAdmin,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SofraGold),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("kitchen_switch_admin")
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("الأدمن", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    OutlinedButton(
                        onClick = onSwitchToCustomer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("كمشتري", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Open / closed switch
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (kitchen.open) "متجرك مفتوح لاستقبال الطلبات" else "متجرك مغلق مؤقتاً",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (kitchen.open) SofraOlive else SofraSlate
                        )
                        Text("${kitchen.district}، ${kitchen.city}", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                    }
                    Switch(
                        checked = kitchen.open,
                        onCheckedChange = { onToggleOpen(kitchen.id, it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = SofraOlive)
                    )
                }
            }
        }

        // Stats row
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SofraOlive)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(formatMoney(netRevenue, currency), style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        Text("صافي المبيعات", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SofraCard),
                    border = BorderStroke(1.dp, SofraSandDark)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("${orders.size}", style = MaterialTheme.typography.headlineMedium, color = SofraInk)
                        Text("إجمالي الطلبات", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                    }
                }
            }
        }

        // Quick actions
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onOpenAddDish,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("dashboard_add_dish"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SofraTerracotta)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("أكلة جديدة")
                }
                OutlinedButton(
                    onClick = onOpenMenu,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("إدارة القائمة")
                }
            }
        }

        item {
            Text("طلبات محتاجة اهتمامك (${needsAttention.size})", style = MaterialTheme.typography.titleLarge, color = SofraInk)
        }

        if (needsAttention.isEmpty()) {
            item {
                SofraEmptyState(
                    icon = Icons.Default.ReceiptLong,
                    title = "لا توجد طلبات نشطة حالياً",
                    message = "تأكد أن متجرك مفتوح وأضف أكلاتك المميزة لتظهر للجيران."
                )
            }
        } else {
            items(needsAttention, key = { it.id }) { order ->
                KitchenOrderCard(order = order, currency = currency, onClick = { onOpenOrderDetail(order.id) })
            }
        }
    }
}

@Composable
fun KitchenOrdersListScreen(
    ordersState: UiState<List<SofraOrder>>,
    currency: String,
    onOpenOrderDetail: (String) -> Unit
) {
    val orders = (ordersState as? UiState.Success)?.data.orEmpty()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("طلبات المتجر", style = MaterialTheme.typography.headlineLarge, color = SofraInk)
            Text("تابع تجهيز الطلبات وتسليمها للمندوب", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (orders.isEmpty()) {
                item {
                    SofraEmptyState(
                        icon = Icons.Default.ReceiptLong,
                        title = "لا توجد طلبات بعد",
                        message = "ستظهر جميع طلبات الزبائن هنا فور إرسالها."
                    )
                }
            } else {
                items(orders, key = { it.id }) { order ->
                    KitchenOrderCard(order = order, currency = currency, onClick = { onOpenOrderDetail(order.id) })
                }
            }
        }
    }
}

@Composable
private fun KitchenOrderCard(order: SofraOrder, currency: String, onClick: () -> Unit) {
    val status = OrderStatus.fromKey(order.status)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SofraCard),
        border = BorderStroke(1.dp, SofraSandDark)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("طلب #${order.orderNumber} • ${order.customerName}", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                OrderStatusChip(status)
            }
            Text(
                text = order.parsedItems().joinToString("، ") { "${it.quantity}× ${it.name}" },
                style = MaterialTheme.typography.bodyMedium,
                color = SofraSlate
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(formatMoney(order.subtotal - order.discount, currency), style = MaterialTheme.typography.titleMedium, color = SofraTerracotta, fontWeight = FontWeight.Bold)
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SofraOlive)
                ) {
                    Text(if (status == OrderStatus.PENDING) "عرض وقبول الطلب" else "إدارة الطلب")
                }
            }
        }
    }
}

@Composable
fun KitchenMenuScreen(
    dishesState: UiState<List<Dish>>,
    currency: String,
    onAddDish: () -> Unit,
    onEditDish: (String) -> Unit,
    onToggleAvailable: (String, Boolean) -> Unit,
    onDeleteDish: (String) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val dishes = (dishesState as? UiState.Success)?.data.orEmpty()
    val filtered = remember(dishes, tab) {
        if (tab == 0) dishes.filter { it.available } else dishes.filter { !it.available }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("قائمة الأكلات", style = MaterialTheme.typography.headlineLarge, color = SofraInk)
            SofraPrimaryButton(
                text = "+ إضافة أكلة جديدة",
                onClick = onAddDish,
                testTag = "menu_add_dish_button"
            )
            Row(
                modifier = Modifier.fillMaxWidth().background(SofraSand, RoundedCornerShape(14.dp)).padding(4.dp)
            ) {
                TabPill("متاحة الآن (${dishes.count { it.available }})", tab == 0, { tab = 0 }, Modifier.weight(1f))
                TabPill("غير متاحة (${dishes.count { !it.available }})", tab == 1, { tab = 1 }, Modifier.weight(1f))
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    SofraEmptyState(
                        icon = Icons.Default.RestaurantMenu,
                        title = "لا توجد أكلات في هذا القسم",
                        message = "أضف أكلاتك البيتي بالصور والأسعار لتظهر للعملاء."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { dish ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SofraCard),
                        border = BorderStroke(1.dp, SofraSandDark)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SofraMediaImage(
                                    imageKey = dish.imageKey,
                                    imageUri = dish.imageUri,
                                    contentDescription = dish.name,
                                    modifier = Modifier.size(68.dp).clip(RoundedCornerShape(12.dp))
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(dish.name, style = MaterialTheme.typography.titleMedium, color = SofraInk)
                                    Text("${formatMoney(dish.price, currency)} • ${dish.portionSize}", style = MaterialTheme.typography.bodySmall, color = SofraTerracotta)
                                    Text("متاح للطلب: ${dish.availableQuantity}", style = MaterialTheme.typography.labelSmall, color = SofraSlate)
                                }
                                Switch(
                                    checked = dish.available,
                                    onCheckedChange = { onToggleAvailable(dish.id, it) },
                                    colors = SwitchDefaults.colors(checkedTrackColor = SofraOlive)
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = SofraSandDark)
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { onEditDish(dish.id) }) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("تعديل")
                                }
                                TextButton(
                                    onClick = { onDeleteDish(dish.id) },
                                    colors = ButtonDefaults.textButtonColors(contentColor = SofraError)
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("حذف")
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
fun AddEditDishScreen(
    existingDish: Dish?,
    kitchen: Kitchen?,
    currency: String,
    isBusy: Boolean,
    onSave: (
        existingDishId: String?,
        kitchen: Kitchen,
        name: String,
        description: String,
        ingredients: String,
        allergens: String,
        category: DishCategory,
        price: Double,
        qty: Long,
        portion: String,
        prepMinutes: Long,
        available: Boolean,
        imageKey: String,
        imageUri: String?
    ) -> Unit,
    onBack: () -> Unit
) {
    if (kitchen == null) {
        SofraLoadingBox()
        return
    }

    var name by remember(existingDish) { mutableStateOf(existingDish?.name ?: "") }
    var description by remember(existingDish) { mutableStateOf(existingDish?.description ?: "") }
    var ingredients by remember(existingDish) { mutableStateOf(existingDish?.ingredients ?: "") }
    var allergens by remember(existingDish) { mutableStateOf(existingDish?.allergens ?: "لا توجد مكونات مسببة للحساسية") }
    var category by remember(existingDish) { mutableStateOf(DishCategory.fromKey(existingDish?.category)) }
    var priceStr by remember(existingDish) { mutableStateOf(existingDish?.price?.toInt()?.toString() ?: "120") }
    var qtyStr by remember(existingDish) { mutableStateOf(existingDish?.availableQuantity?.toString() ?: "8") }
    var portion by remember(existingDish) { mutableStateOf(existingDish?.portionSize ?: "500 جم") }
    var prepStr by remember(existingDish) { mutableStateOf(existingDish?.prepMinutes?.toString() ?: "30") }
    var available by remember(existingDish) { mutableStateOf(existingDish?.available ?: true) }
    var imageKey by remember(existingDish) { mutableStateOf(existingDish?.imageKey ?: "wara_enab") }
    var imageUri by remember(existingDish) { mutableStateOf(existingDish?.imageUri) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { imageUri = it.toString() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .navigationBarsPadding()
    ) {
        SofraTopHeader(
            title = if (existingDish == null) "إضافة أكلة جديدة" else "تعديل الأكلة",
            subtitle = "ورّي الناس أحلى ما عندك",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
            ) {
                SofraMediaImage(
                    imageKey = imageKey,
                    imageUri = imageUri,
                    contentDescription = "صورة الأكلة",
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = "اضغط لتغيير الصورة من المعرض",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val presets = listOf(
                    "wara_enab" to "ورق عنب",
                    "fatayer_spinach" to "فطائر",
                    "chicken_meal" to "وجبة دجاج",
                    "hero_sofra" to "سفرة كاملة"
                )
                items(presets) { (key, label) ->
                    FilterChip(
                        selected = imageKey == key && imageUri == null,
                        onClick = {
                            imageKey = key
                            imageUri = null
                        },
                        label = { Text(label) }
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("اسم الأكلة") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("الوصف") },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = ingredients,
                onValueChange = { ingredients = it },
                label = { Text("المكونات الرئيسية") },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DishCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.labelAr) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SofraOlive, selectedLabelColor = Color.White)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it.filter { c -> c.isDigit() } },
                    label = { Text("السعر ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = qtyStr,
                    onValueChange = { qtyStr = it.filter { c -> c.isDigit() } },
                    label = { Text("الكمية المتاحة") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = portion,
                    onValueChange = { portion = it },
                    label = { Text("حجم الحصة") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = prepStr,
                    onValueChange = { prepStr = it.filter { c -> c.isDigit() } },
                    label = { Text("وقت التحضير (دقيقة)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = allergens,
                onValueChange = { allergens = it },
                label = { Text("مسببات الحساسية") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("متاحة للطلب الآن", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                Switch(
                    checked = available,
                    onCheckedChange = { available = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = SofraOlive)
                )
            }
            Spacer(Modifier.height(10.dp))
        }

        Column(modifier = Modifier.padding(16.dp)) {
            SofraPrimaryButton(
                text = "حفظ ونشر الأكلة",
                onClick = {
                    onSave(
                        existingDish?.id,
                        kitchen,
                        name,
                        description,
                        ingredients,
                        allergens,
                        category,
                        priceStr.toDoubleOrNull() ?: 100.0,
                        qtyStr.toLongOrNull() ?: 5L,
                        portion,
                        prepStr.toLongOrNull() ?: 30L,
                        available,
                        imageKey,
                        imageUri
                    )
                },
                enabled = name.trim().length >= 2 && description.trim().length >= 2,
                loading = isBusy,
                testTag = "save_dish_button"
            )
        }
    }
}

@Composable
fun KitchenOrderDetailScreen(
    orderId: String,
    ordersState: UiState<List<SofraOrder>>,
    currency: String,
    isBusy: Boolean,
    onAdvanceStatus: (SofraOrder, OrderStatus) -> Unit,
    onOpenChat: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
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
            title = "طلب #${order.orderNumber}",
            subtitle = "${order.customerName} • ${if (order.fulfillmentType == "pickup") "استلام من المطبخ" else "توصيل"}",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SofraTerracottaSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(status.labelAr, style = MaterialTheme.typography.titleMedium, color = SofraTerracotta, fontWeight = FontWeight.Bold)
                    Text(formatMoney(order.subtotal - order.discount, currency), style = MaterialTheme.typography.titleMedium, color = SofraInk)
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("تفاصيل الأكلات", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                    order.parsedItems().forEach { line ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${line.quantity} × ${line.name}", style = MaterialTheme.typography.bodyMedium, color = SofraInk)
                            Text(formatMoney(line.price * line.quantity, currency), style = MaterialTheme.typography.bodyMedium, color = SofraSlate)
                        }
                        if (line.notes.isNotBlank()) {
                            Text("ملاحظة: ${line.notes}", style = MaterialTheme.typography.bodySmall, color = SofraTerracotta)
                        }
                    }
                }
            }

            // Handover PIN
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (order.fulfillmentType == "pickup") "رمز تسليم الطلب للزبون" else "رمز تسليم الطلب للمندوب",
                        style = MaterialTheme.typography.bodySmall,
                        color = SofraSlate
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = order.handoverPin.toCharArray().joinToString("   "),
                        style = MaterialTheme.typography.headlineLarge,
                        color = SofraInk,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Courier / Customer contact
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onOpenChat(order.id) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SofraOlive)
                ) {
                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("مراسلة")
                }
                val phone = order.courierPhone ?: order.customerPhone
                if (phone.isNotBlank()) {
                    Button(
                        onClick = { openDialer(context, phone) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SofraTerracotta)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("اتصال")
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when (status) {
                OrderStatus.PENDING -> {
                    SofraPrimaryButton(
                        text = "قبول وبدء التحضير",
                        onClick = { onAdvanceStatus(order, OrderStatus.PREPARING) },
                        containerColor = SofraOlive,
                        loading = isBusy,
                        testTag = "kitchen_accept_order"
                    )
                    SofraSecondaryButton(
                        text = "رفض / إلغاء الطلب",
                        onClick = { onAdvanceStatus(order, OrderStatus.CANCELLED) },
                        borderColor = SofraError.copy(alpha = 0.4f),
                        contentColor = SofraError
                    )
                }
                OrderStatus.ACCEPTED, OrderStatus.PREPARING -> {
                    SofraPrimaryButton(
                        text = "تأكيد جاهزية الطلب",
                        onClick = { onAdvanceStatus(order, OrderStatus.READY) },
                        loading = isBusy,
                        testTag = "kitchen_ready_order"
                    )
                }
                OrderStatus.READY -> {
                    if (order.fulfillmentType == "pickup") {
                        SofraPrimaryButton(
                            text = "تم التسليم للزبون",
                            onClick = { onAdvanceStatus(order, OrderStatus.DELIVERED) },
                            containerColor = SofraOlive,
                            loading = isBusy
                        )
                    } else {
                        SofraPrimaryButton(
                            text = "تم التسليم للمندوب",
                            onClick = { onAdvanceStatus(order, OrderStatus.PICKED_UP) },
                            containerColor = SofraOlive,
                            loading = isBusy
                        )
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
fun KitchenEarningsScreen(
    kitchenState: UiState<Kitchen?>,
    ordersState: UiState<List<SofraOrder>>,
    payoutsState: UiState<List<PayoutRequest>>,
    currency: String,
    onRequestPayout: (Double, String) -> Unit
) {
    val kitchen = (kitchenState as? UiState.Success)?.data
    val orders = (ordersState as? UiState.Success)?.data.orEmpty().filter { it.status == "delivered" }
    val payouts = (payoutsState as? UiState.Success)?.data.orEmpty().filter { it.role == "kitchen" }

    val gross = orders.sumOf { (it.subtotal - it.discount).coerceAtLeast(0.0) }
    val fee = gross * 0.10
    val net = gross - fee
    val withdrawn = payouts.sumOf { it.amount }
    val availableBalance = (net - withdrawn).coerceAtLeast(0.0)

    var showWithdrawDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("أرباح المتجر", style = MaterialTheme.typography.headlineLarge, color = SofraInk)
            Text(kitchen?.name ?: "مطبخك المنزلي", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
        }

        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SofraOlive)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("الرصيد المتاح للسحب", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = formatMoney(availableBalance, currency),
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { showWithdrawDialog = true },
                        enabled = availableBalance > 0,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SofraTerracotta)
                    ) {
                        Text("طلب سحب الأرباح", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ملخص الأرباح", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                    EarningsRow("إجمالي مبيعات الأكل", formatMoney(gross, currency))
                    EarningsRow("عمولة المنصة (10%)", "-${formatMoney(fee, currency)}")
                    HorizontalDivider(color = SofraSandDark)
                    EarningsRow("صافي أرباحك", formatMoney(net, currency), bold = true)
                }
            }
        }

        item {
            Text("آخر الحركات", style = MaterialTheme.typography.titleLarge, color = SofraInk)
        }

        if (orders.isEmpty() && payouts.isEmpty()) {
            item {
                Text("ستظهر أرباح الطلبات المكتملة وطلبات السحب هنا.", style = MaterialTheme.typography.bodyMedium, color = SofraSlate)
            }
        } else {
            items(orders, key = { it.id }) { order ->
                val orderNet = (order.subtotal - order.discount) * 0.90
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SofraCard),
                    border = BorderStroke(1.dp, SofraSandDark)
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("طلب #${order.orderNumber}", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                            Text("مكتمل • ${order.customerName}", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                        }
                        Text("+${formatMoney(orderNet, currency)}", style = MaterialTheme.typography.titleMedium, color = SofraOlive, fontWeight = FontWeight.Bold)
                    }
                }
            }
            items(payouts, key = { it.id }) { payout ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SofraSand)
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("طلب سحب أرباح", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                            Text("${payout.method} • قيد المراجعة", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                        }
                        Text("-${formatMoney(payout.amount, currency)}", style = MaterialTheme.typography.titleMedium, color = SofraTerracotta)
                    }
                }
            }
        }
    }

    if (showWithdrawDialog) {
        var method by remember { mutableStateOf("تحويل محفظة إلكترونية / إنستاباي") }
        AlertDialog(
            onDismissRequest = { showWithdrawDialog = false },
            containerColor = SofraCard,
            title = { Text("سحب ${formatMoney(availableBalance, currency)}") },
            text = {
                OutlinedTextField(
                    value = method,
                    onValueChange = { method = it },
                    label = { Text("طريقة التحويل أو رقم المحفظة") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRequestPayout(availableBalance, method)
                        showWithdrawDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SofraTerracotta)
                ) { Text("تأكيد السحب") }
            },
            dismissButton = { TextButton(onClick = { showWithdrawDialog = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun EarningsRow(label: String, value: String, bold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium, color = SofraSlate)
        Text(value, style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium, color = SofraInk, fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium)
    }
}
