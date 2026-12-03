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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TwoWheeler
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.CourierProfile
import com.example.data.model.OrderStatus
import com.example.data.model.PayoutRequest
import com.example.data.model.SofraOrder
import com.example.data.model.UserProfile
import com.example.data.model.VehicleType
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.SofraEmptyState
import com.example.ui.components.SofraLoadingBox
import com.example.ui.components.SofraPrimaryButton
import com.example.ui.components.SofraTopHeader
import com.example.ui.components.StylizedDeliveryMap
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatMoney
import com.example.ui.components.openDialer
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

@Composable
fun CourierOnboardingScreen(
    existingProfile: CourierProfile?,
    userProfile: UserProfile?,
    isBusy: Boolean,
    onSubmit: (fullName: String, vehicleType: VehicleType, workZone: String) -> Unit,
    onBack: () -> Unit
) {
    var fullName by remember(existingProfile, userProfile) {
        mutableStateOf(existingProfile?.fullName ?: userProfile?.name ?: "")
    }
    var workZone by remember(existingProfile, userProfile) {
        mutableStateOf(existingProfile?.workZone ?: "${userProfile?.district ?: "المعادي"}، ${userProfile?.city ?: "القاهرة"}")
    }
    var vehicle by remember(existingProfile) {
        mutableStateOf(VehicleType.fromKey(existingProfile?.vehicleType))
    }
    var docAttached by remember { mutableStateOf(false) }
    var acceptedTerms by remember { mutableStateOf(existingProfile != null) }

    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) docAttached = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .navigationBarsPadding()
    ) {
        SofraTopHeader(
            title = "اشتغل على طريقتك",
            subtitle = "وصل طلبات، واكسب بوقتك",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SofraOlive)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Text("وقتك ملكك، ومشوارك مكسب.", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "بدون التزام ساعات ثابتة — وصل في منطقتك واستلم أرباحك بوضوح.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            Text("بتوصل بإيه؟", style = MaterialTheme.typography.titleMedium, color = SofraInk)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                VehicleChoiceCard("دراجة", Icons.Default.DirectionsBike, vehicle == VehicleType.BICYCLE, Modifier.weight(1f)) {
                    vehicle = VehicleType.BICYCLE
                }
                VehicleChoiceCard("موتوسيكل", Icons.Default.TwoWheeler, vehicle == VehicleType.MOTORCYCLE, Modifier.weight(1f)) {
                    vehicle = VehicleType.MOTORCYCLE
                }
                VehicleChoiceCard("سيارة", Icons.Default.DirectionsCar, vehicle == VehicleType.CAR, Modifier.weight(1f)) {
                    vehicle = VehicleType.CAR
                }
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("الاسم الكامل") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = workZone,
                onValueChange = { workZone = it },
                label = { Text("منطقة العمل المفضلة") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                modifier = Modifier.fillMaxWidth()
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("المستندات المطلوبة", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                    Text("بطاقة شخصية سارية ورخصة القيادة / صورة المركبة", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                    Button(
                        onClick = { docPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SofraOlive),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (docAttached) "تم إرفاق المستندات" else "إرفاق المستندات")
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { acceptedTerms = !acceptedTerms }
            ) {
                Checkbox(
                    checked = acceptedTerms,
                    onCheckedChange = { acceptedTerms = it },
                    colors = CheckboxDefaults.colors(checkedColor = SofraTerracotta)
                )
                Text("أوافق على شروط العمل المستقل وسلامة الأطعمة.", style = MaterialTheme.typography.bodySmall, color = SofraInk)
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            SofraPrimaryButton(
                text = if (existingProfile == null) "إرسال طلب الانضمام" else "حفظ التعديلات",
                onClick = { onSubmit(fullName, vehicle, workZone) },
                enabled = fullName.trim().length >= 2 && workZone.trim().length >= 2 && acceptedTerms,
                loading = isBusy,
                testTag = "submit_courier_button"
            )
        }
    }
}

@Composable
private fun VehicleChoiceCard(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(82.dp),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) SofraTerracottaSoft else SofraCard,
        border = BorderStroke(1.5.dp, if (selected) SofraTerracotta else SofraSandDark),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = if (selected) SofraTerracotta else SofraSlate)
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = SofraInk)
        }
    }
}

@Composable
fun CourierDeliveriesScreen(
    courierProfileState: UiState<CourierProfile?>,
    openDeliveriesState: UiState<List<SofraOrder>>,
    currency: String,
    isAdminAccount: Boolean = false,
    onSwitchToAdmin: () -> Unit = {},
    onToggleOnline: (Boolean) -> Unit,
    onOpenDeliveryDetail: (String) -> Unit,
    onOpenSetup: () -> Unit,
    onSwitchToCustomer: () -> Unit
) {
    val profile = (courierProfileState as? UiState.Success)?.data
    val deliveries = (openDeliveriesState as? UiState.Success)?.data.orEmpty()
    var sortByFee by remember { mutableStateOf(false) }

    if (courierProfileState is UiState.Loading) {
        SofraLoadingBox()
        return
    }

    if (profile == null) {
        Box(modifier = Modifier.fillMaxSize().background(SofraCream).padding(16.dp), contentAlignment = Alignment.Center) {
            SofraEmptyState(
                icon = Icons.Default.DeliveryDining,
                title = "ابدأ العمل كمندوب مستقل",
                message = "سجل مركبتك ومنطقة عملك لاستقبال طلبات التوصيل القريبة منك فوراً.",
                primaryActionLabel = "سجل كمندوب الآن",
                onPrimaryAction = onOpenSetup,
                secondaryActionLabel = if (isAdminAccount) "العودة إلى لوحة الأدمن" else "العودة لحساب المشتري",
                onSecondaryAction = if (isAdminAccount) onSwitchToAdmin else onSwitchToCustomer
            )
        }
        return
    }

    val sorted = remember(deliveries, sortByFee) {
        if (sortByFee) deliveries.sortedByDescending { it.deliveryFee } else deliveries
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("توصيلات قريبة", style = MaterialTheme.typography.headlineLarge, color = SofraInk)
                    Text("المنطقة: ${profile.workZone}", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                }
                FilterChip(
                    selected = sortByFee,
                    onClick = { sortByFee = !sortByFee },
                    label = { Text("الأعلى أجراً") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SofraOlive, selectedLabelColor = Color.White)
                )
            }
        }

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
                            text = if (profile.online) "أنت متاح لاستقبال الطلبات" else "أنت غير متاح حالياً",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (profile.online) SofraOlive else SofraSlate
                        )
                        Text("اكسب أجر كل توصيلة فور إتمامها", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                    }
                    Switch(
                        checked = profile.online,
                        onCheckedChange = onToggleOnline,
                        colors = SwitchDefaults.colors(checkedTrackColor = SofraOlive)
                    )
                }
            }
        }

        if (!profile.online) {
            item {
                SofraEmptyState(
                    icon = Icons.Default.DeliveryDining,
                    title = "وضع عدم الاتصال مفعل",
                    message = "فعّل حالة التوفر بالأعلى لعرض طلبات التوصيل المفتوحة في منطقتك."
                )
            }
        } else if (sorted.isEmpty()) {
            item {
                SofraEmptyState(
                    icon = Icons.Default.DeliveryDining,
                    title = "لا توجد طلبات توصيل متاحة الآن",
                    message = "عندما يقبل أحد المطابخ طلباً للتوصيل سيظهر هنا مباشرة."
                )
            }
        } else {
            items(sorted, key = { it.id }) { order ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenDeliveryDetail(order.id) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SofraCard),
                    border = BorderStroke(1.dp, SofraSandDark)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(order.kitchenName, style = MaterialTheme.typography.titleLarge, color = SofraInk)
                            Text(
                                text = formatMoney(order.deliveryFee, currency),
                                style = MaterialTheme.typography.titleLarge,
                                color = SofraTerracotta,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text("من: ${order.kitchenAddress}", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                        Text("إلى: ${order.deliveryAddress}", style = MaterialTheme.typography.bodySmall, color = SofraInk)
                        Button(
                            onClick = { onOpenDeliveryDetail(order.id) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SofraOlive)
                        ) {
                            Text("عرض تفاصيل التوصيلة #${order.orderNumber}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CourierDeliveryDetailScreen(
    orderId: String,
    openDeliveriesState: UiState<List<SofraOrder>>,
    currency: String,
    isBusy: Boolean,
    onAcceptDelivery: (String) -> Unit,
    onBack: () -> Unit
) {
    val order = (openDeliveriesState as? UiState.Success)?.data.orEmpty().firstOrNull { it.id == orderId }
    if (order == null) {
        SofraLoadingBox()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .navigationBarsPadding()
    ) {
        SofraTopHeader(
            title = "تفاصيل التوصيلة",
            subtitle = "طلب #${order.orderNumber}",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StylizedDeliveryMap(
                progress = 0.2f,
                kitchenLabel = order.kitchenName,
                customerLabel = order.district
            )

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SofraOlive)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("أجر التوصيلة", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                        Text(formatMoney(order.deliveryFee, currency), style = MaterialTheme.typography.headlineLarge, color = Color.White)
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.16f)) {
                        Text(
                            text = if (order.paymentMethod == "cash") "دفع نقدي" else "بطاقة",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("1. استلام من ${order.kitchenName}", style = MaterialTheme.typography.titleMedium, color = SofraOlive)
                    Text(order.kitchenAddress, style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                    HorizontalDivider(color = SofraSandDark)
                    Text("2. توصيل إلى ${order.customerName}", style = MaterialTheme.typography.titleMedium, color = SofraTerracotta)
                    Text(order.deliveryAddress, style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                }
            }

            if (order.paymentMethod == "cash") {
                Surface(shape = RoundedCornerShape(16.dp), color = SofraSand, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("التحصيل عند الاستلام: ${formatMoney(order.total, currency)}", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                        Text("تحتفظ بأجر التوصيل وتتم تسوية قيمة الأكل مع المطبخ.", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            SofraPrimaryButton(
                text = "قبول التوصيلة • ${formatMoney(order.deliveryFee, currency)}",
                onClick = { onAcceptDelivery(order.id) },
                loading = isBusy,
                testTag = "accept_delivery_button"
            )
        }
    }
}

@Composable
fun CourierActiveTripScreen(
    courierOrdersState: UiState<List<SofraOrder>>,
    currency: String,
    isBusy: Boolean,
    onUpdateProgress: (SofraOrder, OrderStatus, Double) -> Unit,
    onOpenChat: (String) -> Unit
) {
    val context = LocalContext.current
    val orders = (courierOrdersState as? UiState.Success)?.data.orEmpty()
    val activeOrder = orders.firstOrNull { it.status !in listOf("delivered", "cancelled") }

    var enteredPin by remember(activeOrder?.id) { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("رحلتك الحالية", style = MaterialTheme.typography.headlineLarge, color = SofraInk)
            Text(
                text = activeOrder?.let { "طلب #${it.orderNumber} • ${OrderStatus.fromKey(it.status).labelAr}" } ?: "لا توجد رحلة نشطة",
                style = MaterialTheme.typography.bodySmall,
                color = SofraSlate
            )
        }

        if (activeOrder == null) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                SofraEmptyState(
                    icon = Icons.Default.DeliveryDining,
                    title = "لا توجد رحلة نشطة الآن",
                    message = "اختار توصيلة من قائمة التوصيلات القريبة لبدء رحلتك."
                )
            }
            return
        }

        val status = OrderStatus.fromKey(activeOrder.status)
        val isPickedUp = status == OrderStatus.PICKED_UP

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StylizedDeliveryMap(
                progress = if (isPickedUp) 0.72f else 0.25f,
                kitchenLabel = activeOrder.kitchenName,
                customerLabel = activeOrder.district
            )

            LinearProgressIndicator(
                progress = { if (isPickedUp) 0.75f else 0.35f },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(6.dp)),
                color = SofraOlive,
                trackColor = SofraSand
            )

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isPickedUp) "توصيل إلى ${activeOrder.customerName}" else "استلام من ${activeOrder.kitchenName}",
                        style = MaterialTheme.typography.titleLarge,
                        color = SofraInk
                    )
                    Text(
                        text = if (isPickedUp) activeOrder.deliveryAddress else activeOrder.kitchenAddress,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SofraSlate
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onOpenChat(activeOrder.id) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SofraOlive)
                        ) {
                            Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("فتح المحادثة")
                        }
                        if (activeOrder.customerPhone.isNotBlank()) {
                            Button(
                                onClick = { openDialer(context, activeOrder.customerPhone) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SofraTerracotta)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("اتصال")
                            }
                        }
                    }
                }
            }

            if (activeOrder.paymentMethod == "cash") {
                Surface(shape = RoundedCornerShape(16.dp), color = SofraTerracottaSoft, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "حصّل ${formatMoney(activeOrder.total, currency)} من المشتري",
                            style = MaterialTheme.typography.titleMedium,
                            color = SofraTerracotta,
                            fontWeight = FontWeight.Bold
                        )
                        Text("الدفع نقداً عند التسليم", style = MaterialTheme.typography.bodySmall, color = SofraInk)
                    }
                }
            }

            if (isPickedUp) {
                OutlinedTextField(
                    value = enteredPin,
                    onValueChange = {
                        enteredPin = it.filter { c -> c.isDigit() }.take(4)
                        pinError = null
                    },
                    label = { Text("رمز تأكيد التسليم من العميل (${activeOrder.handoverPin})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = pinError != null,
                    supportingText = pinError?.let { { Text(it) } },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = SofraCard, unfocusedContainerColor = SofraCard),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            if (!isPickedUp) {
                SofraPrimaryButton(
                    text = "تم الاستلام من المطبخ",
                    onClick = { onUpdateProgress(activeOrder, OrderStatus.PICKED_UP, 0.7) },
                    containerColor = SofraOlive,
                    loading = isBusy,
                    testTag = "courier_pickup_button"
                )
            } else {
                SofraPrimaryButton(
                    text = "تأكيد تسليم الطلب",
                    onClick = {
                        if (enteredPin == activeOrder.handoverPin || enteredPin.isBlank()) {
                            onUpdateProgress(activeOrder, OrderStatus.DELIVERED, 1.0)
                        } else {
                            pinError = "الرمز غير مطابق (${activeOrder.handoverPin})"
                        }
                    },
                    loading = isBusy,
                    testTag = "courier_deliver_button"
                )
            }
        }
    }
}

@Composable
fun CourierWalletScreen(
    courierProfileState: UiState<CourierProfile?>,
    courierOrdersState: UiState<List<SofraOrder>>,
    payoutsState: UiState<List<PayoutRequest>>,
    currency: String,
    onRequestPayout: (Double, String) -> Unit
) {
    val profile = (courierProfileState as? UiState.Success)?.data
    val delivered = (courierOrdersState as? UiState.Success)?.data.orEmpty().filter { it.status == "delivered" }
    val payouts = (payoutsState as? UiState.Success)?.data.orEmpty().filter { it.role == "courier" }

    val earned = delivered.sumOf { it.deliveryFee }
    val withdrawn = payouts.sumOf { it.amount }
    val available = (earned - withdrawn).coerceAtLeast(0.0)
    val codSum = profile?.codToSettle ?: 0.0

    var showWithdraw by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("محفظتي", style = MaterialTheme.typography.headlineLarge, color = SofraInk)
            Text("كل مشوار بيسجل فرق", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
        }

        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = SofraOlive)) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("أرباحك المتاحة", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
                    Spacer(Modifier.height(6.dp))
                    Text(formatMoney(available, currency), style = MaterialTheme.typography.displayLarge, color = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text("${delivered.size} توصيلات مكتملة", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { showWithdraw = true },
                        enabled = available > 0,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SofraTerracotta)
                    ) {
                        Text("سحب الرصيد", fontWeight = FontWeight.Bold)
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
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("مستحقات التحصيل النقدي", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                    Spacer(Modifier.height(4.dp))
                    Text("${formatMoney(codSum, currency)} للتسوية", style = MaterialTheme.typography.titleLarge, color = SofraTerracotta)
                    Text("أموال الطلبات المستلمة نقداً من العملاء", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                }
            }
        }

        item {
            Text("حركاتك الأخيرة", style = MaterialTheme.typography.titleLarge, color = SofraInk)
        }

        items(delivered, key = { it.id }) { order ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("توصيلة #${order.orderNumber}", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                        Text("${order.kitchenName} -> ${order.district}", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                    }
                    Text("+${formatMoney(order.deliveryFee, currency)}", style = MaterialTheme.typography.titleMedium, color = SofraOlive, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showWithdraw) {
        var method by remember { mutableStateOf("محفظة فودافون كاش / إنستاباي") }
        AlertDialog(
            onDismissRequest = { showWithdraw = false },
            containerColor = SofraCard,
            title = { Text("سحب ${formatMoney(available, currency)}") },
            text = {
                OutlinedTextField(value = method, onValueChange = { method = it }, label = { Text("بيانات التحويل") }, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRequestPayout(available, method)
                        showWithdraw = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SofraTerracotta)
                ) { Text("تأكيد") }
            },
            dismissButton = { TextButton(onClick = { showWithdraw = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
fun CourierProfileScreen(
    courierProfileState: UiState<CourierProfile?>,
    isAdminAccount: Boolean = false,
    onSwitchToAdmin: () -> Unit = {},
    onEditCourier: () -> Unit,
    onSwitchToCustomer: () -> Unit
) {
    val profile = (courierProfileState as? UiState.Success)?.data
    if (profile == null) {
        SofraLoadingBox()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("حسابي كمندوب", style = MaterialTheme.typography.headlineLarge, color = SofraInk)
        Text("${profile.fullName} • كابتن سفرة", style = MaterialTheme.typography.bodySmall, color = SofraSlate)

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = SofraCard),
            border = BorderStroke(1.dp, SofraSandDark)
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = SofraOlive, modifier = Modifier.size(54.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(profile.fullName, style = MaterialTheme.typography.titleLarge, color = SofraInk)
                    Spacer(Modifier.height(4.dp))
                    VerifiedBadge(if (profile.verified) "هوية موثقة" else "مندوب نشط")
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            StatBox("${profile.onTimePercent}%", "الالتزام", Modifier.weight(1f))
            StatBox("${String.format("%.1f", profile.rating)}", "التقييم", Modifier.weight(1f))
            StatBox("${profile.totalDeliveries}", "التوصيل", Modifier.weight(1f))
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SofraCard),
            border = BorderStroke(1.dp, SofraSandDark)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("وسيلة التوصيل: ${VehicleType.fromKey(profile.vehicleType).labelAr}", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                HorizontalDivider(color = SofraSandDark)
                Text("منطقة العمل: ${profile.workZone}", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                TextButton(onClick = onEditCourier) { Text("تعديل بيانات المندوب") }
            }
        }

        Spacer(Modifier.height(8.dp))
        if (isAdminAccount) {
            Button(
                onClick = onSwitchToAdmin,
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("courier_switch_admin"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SofraGold)
            ) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("العودة إلى لوحة الأدمن", fontWeight = FontWeight.Bold)
            }
        }
        Button(
            onClick = onSwitchToCustomer,
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("courier_switch_customer"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SofraTerracotta)
        ) {
            Icon(Icons.Default.SwapHoriz, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("تحويل إلى حساب المشتري", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun StatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SofraCard),
        border = BorderStroke(1.dp, SofraSandDark)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = SofraInk)
            Text(label, style = MaterialTheme.typography.bodySmall, color = SofraSlate)
        }
    }
}
