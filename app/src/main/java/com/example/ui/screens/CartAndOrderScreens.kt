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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import com.example.data.model.OrderStatus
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
import com.example.ui.components.StylizedDeliveryMap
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
import com.example.viewmodel.CartState

@Composable
fun CartScreen(
    cart: CartState,
    currency: String,
    onUpdateQuantity: (String, String, Int) -> Unit,
    onApplyPromo: (String) -> Unit,
    onProceedToCheckout: () -> Unit,
    onBack: () -> Unit
) {
    var promoInput by remember(cart.promoCode) { mutableStateOf(cart.promoCode) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .navigationBarsPadding()
    ) {
        SofraTopHeader(
            title = "سلتك الحلوة",
            subtitle = "وجبتك قربت توصلك",
            onBack = onBack
        )

        if (cart.items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                SofraEmptyState(
                    icon = Icons.Default.ShoppingCart,
                    title = "سلتك فاضية حالياً",
                    message = "اختار أكلتك المفضلة من مطابخ الجيران وأضفها للسلة.",
                    primaryActionLabel = "تصفح المطابخ",
                    onPrimaryAction = onBack
                )
            }
            return
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            cart.kitchen?.let { kitchen ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SofraSand,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Storefront, contentDescription = null, tint = SofraOlive)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("من ${kitchen.name}", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                            Text("تجهيز ${kitchen.prepMinutesMin}-${kitchen.prepMinutesMax} دقيقة", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                        }
                    }
                }
            }

            cart.items.forEach { line ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SofraCard),
                    border = BorderStroke(1.dp, SofraSandDark)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SofraMediaImage(
                            imageKey = line.dish.imageKey,
                            imageUri = line.dish.imageUri,
                            contentDescription = line.dish.name,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(line.dish.name, style = MaterialTheme.typography.titleMedium, color = SofraInk)
                            if (line.notes.isNotBlank()) {
                                Text("ملاحظة: ${line.notes}", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                            }
                            Text(
                                text = formatMoney(line.dish.price * line.quantity, currency),
                                style = MaterialTheme.typography.labelLarge,
                                color = SofraTerracotta,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onUpdateQuantity(line.dish.id, line.notes, -1) }) {
                                Icon(Icons.Default.Remove, contentDescription = "إنقاص")
                            }
                            Text("${line.quantity}", style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = { onUpdateQuantity(line.dish.id, line.notes, 1) }) {
                                Icon(Icons.Default.Add, contentDescription = "زيادة")
                            }
                        }
                    }
                }
            }

            // Promo code
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("عندك كود خصم؟", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = promoInput,
                            onValueChange = { promoInput = it },
                            placeholder = { Text("جرب SOFRA10") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { onApplyPromo(promoInput) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SofraOlive)
                        ) {
                            Text("تفعيل")
                        }
                    }
                }
            }

            // Summary
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ملخص الطلب", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                    SummaryLine("المجموع الفرعي", formatMoney(cart.subtotal, currency))
                    SummaryLine("أجر المندوب", formatMoney(cart.deliveryFee, currency))
                    SummaryLine("رسوم الخدمة", formatMoney(cart.serviceFee, currency))
                    if (cart.discount > 0) {
                        SummaryLine("الخصم", "-${formatMoney(cart.discount, currency)}", valueColor = SofraOlive)
                    }
                    HorizontalDivider(color = SofraSandDark)
                    SummaryLine("الإجمالي", formatMoney(cart.total, currency), bold = true, valueColor = SofraTerracotta)
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        Column(modifier = Modifier.padding(16.dp)) {
            SofraPrimaryButton(
                text = "متابعة للدفع • ${formatMoney(cart.total, currency)}",
                onClick = onProceedToCheckout,
                testTag = "proceed_checkout_button"
            )
        }
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: Color = SofraInk
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (bold) SofraInk else SofraSlate
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = valueColor,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
fun CheckoutScreen(
    cart: CartState,
    userProfile: UserProfile?,
    isBusy: Boolean,
    onSetFulfillment: (String) -> Unit,
    onSetPayment: (String) -> Unit,
    onSetCourierNote: (String) -> Unit,
    onConfirmOrder: (String) -> Unit,
    onBack: () -> Unit
) {
    val currency = userProfile?.currencyCode ?: "ج.م"
    var address by remember(userProfile?.address) {
        mutableStateOf(userProfile?.address?.ifBlank { "15 شارع 9، الدور الثاني، المعادي" } ?: "15 شارع 9، المعادي")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .navigationBarsPadding()
    ) {
        SofraTopHeader(
            title = "تأكيد الطلب",
            subtitle = "راجع التفاصيل قبل التأكيد",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Fulfillment toggle
            Text("طريقة الاستلام", style = MaterialTheme.typography.titleMedium, color = SofraInk)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SelectableOptionCard(
                    title = "توصيل لباب البيت",
                    subtitle = formatMoney(cart.kitchen?.deliveryFee ?: 30.0, currency),
                    icon = Icons.Default.DeliveryDining,
                    selected = cart.fulfillmentType == "delivery",
                    onClick = { onSetFulfillment("delivery") },
                    modifier = Modifier.weight(1f)
                )
                SelectableOptionCard(
                    title = "استلام من المطبخ",
                    subtitle = "مجاناً",
                    icon = Icons.Default.Storefront,
                    selected = cart.fulfillmentType == "pickup",
                    onClick = { onSetFulfillment("pickup") },
                    modifier = Modifier.weight(1f)
                )
            }

            if (cart.fulfillmentType == "delivery") {
                Text("عنوان التوصيل", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = SofraTerracotta) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SofraCard,
                        unfocusedContainerColor = SofraCard
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Payment method
            Text("طريقة الدفع", style = MaterialTheme.typography.titleMedium, color = SofraInk)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSetPayment("cash") }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = cart.paymentMethod == "cash",
                            onClick = { onSetPayment("cash") },
                            colors = RadioButtonDefaults.colors(selectedColor = SofraTerracotta)
                        )
                        Icon(Icons.Default.Payments, contentDescription = null, tint = SofraOlive)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("الدفع عند الاستلام", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                            Text("ادفع نقداً للمندوب أو المطبخ عند الاستلام", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                        }
                    }
                    HorizontalDivider(color = SofraSandDark)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSetPayment("card") }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = cart.paymentMethod == "card",
                            onClick = { onSetPayment("card") },
                            colors = RadioButtonDefaults.colors(selectedColor = SofraTerracotta)
                        )
                        Icon(Icons.Default.CreditCard, contentDescription = null, tint = SofraSlate)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("بطاقة بنكية عند الاستلام", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                            Text("الدفع عبر جهاز المندوب أو المحفظة البنكية", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                        }
                    }
                }
            }

            Text("ملاحظات للمندوب", style = MaterialTheme.typography.titleMedium, color = SofraInk)
            OutlinedTextField(
                value = cart.courierNote,
                onValueChange = onSetCourierNote,
                placeholder = { Text("مثال: رن الجرس أو اتصل عند الوصول") },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SofraCard,
                    unfocusedContainerColor = SofraCard
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SofraSand,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("الإجمالي شامل الرسوم", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                    Text(
                        text = formatMoney(cart.total, currency),
                        style = MaterialTheme.typography.titleLarge,
                        color = SofraTerracotta,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        Column(modifier = Modifier.padding(16.dp)) {
            SofraPrimaryButton(
                text = "تأكيد الطلب • ${formatMoney(cart.total, currency)}",
                onClick = { onConfirmOrder(address) },
                loading = isBusy,
                testTag = "confirm_order_button"
            )
        }
    }
}

@Composable
private fun SelectableOptionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) SofraTerracottaSoft else SofraCard,
        border = BorderStroke(1.5.dp, if (selected) SofraTerracotta else SofraSandDark),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(icon, contentDescription = title, tint = if (selected) SofraTerracotta else SofraSlate)
            Spacer(Modifier.height(6.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, color = SofraInk)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = SofraSlate)
        }
    }
}

@Composable
fun OrderTrackingScreen(
    orderId: String,
    ordersState: UiState<List<SofraOrder>>,
    currency: String,
    onOpenChat: (String) -> Unit,
    onSwitchToSelfPickup: (SofraOrder) -> Unit,
    onCancelOrder: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val orders = (ordersState as? UiState.Success)?.data.orEmpty()
    val order = orders.firstOrNull { it.id == orderId }

    if (order == null) {
        SofraLoadingBox()
        return
    }

    val status = OrderStatus.fromKey(order.status)

    // Show waiting screen if delivery order has no courier yet and isn't delivered/cancelled
    if (order.fulfillmentType == "delivery" &&
        order.courierId.isNullOrBlank() &&
        status != OrderStatus.DELIVERED &&
        status != OrderStatus.CANCELLED
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SofraCream)
                .navigationBarsPadding()
        ) {
            SofraTopHeader(
                title = "بندور لك على مندوب",
                subtitle = "طلب #${order.orderNumber} • بنحاول نتفق على الطلب",
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SofraCard),
                    border = BorderStroke(1.dp, SofraSandDark)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        OrderStatusChip(status)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (status == OrderStatus.PENDING) "طلبك وصل ${order.kitchenName}" else "الطلب اتقبل، والخير جاي.",
                            style = MaterialTheme.typography.headlineMedium,
                            color = SofraInk
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (order.dispatchOpen) "بنعرض التوصيلة على أقرب مناديب منطقتك الآن..." else "بمجرد تأكيد المطبخ هيتم توجيه أقرب مندوب للاستلام.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SofraSlate
                        )
                        Spacer(Modifier.height(16.dp))
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                            color = SofraTerracotta,
                            trackColor = SofraSand
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SofraCard),
                    border = BorderStroke(1.dp, SofraSandDark)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("الاستلام بنفسك؟", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                        Text(
                            "تقدر تستلم الطلب من ${order.kitchenAddress} وتوفر رسوم التوصيل.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SofraSlate
                        )
                        Spacer(Modifier.height(12.dp))
                        SofraPrimaryButton(
                            text = "اختيار استلام من المطبخ",
                            onClick = { onSwitchToSelfPickup(order) },
                            containerColor = SofraOlive,
                            testTag = "switch_pickup_button"
                        )
                    }
                }

                SofraSecondaryButton(
                    text = "مراسلة المطبخ",
                    onClick = { onOpenChat(order.id) },
                    testTag = "chat_kitchen_button"
                )

                if (status == OrderStatus.PENDING || status == OrderStatus.ACCEPTED) {
                    SofraSecondaryButton(
                        text = "إلغاء الطلب",
                        onClick = { onCancelOrder(order.id) },
                        borderColor = SofraError.copy(alpha = 0.4f),
                        contentColor = SofraError,
                        testTag = "cancel_order_button"
                    )
                }
            }
        }
        return
    }

    val progressFloat = when (status) {
        OrderStatus.PENDING -> 0.15f
        OrderStatus.ACCEPTED -> 0.3f
        OrderStatus.PREPARING -> 0.5f
        OrderStatus.READY -> 0.65f
        OrderStatus.PICKED_UP -> order.courierProgress.toFloat().coerceIn(0.65f, 0.95f)
        OrderStatus.DELIVERED -> 1f
        OrderStatus.CANCELLED -> 0f
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .navigationBarsPadding()
    ) {
        SofraTopHeader(
            title = if (status == OrderStatus.DELIVERED) "تم توصيل طلبك" else "طلبك في الطريق",
            subtitle = "رقم الطلب #${order.orderNumber}",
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
                progress = progressFloat,
                kitchenLabel = order.kitchenName,
                customerLabel = order.district
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = when (status) {
                            OrderStatus.DELIVERED -> "بالهنا والشفا!"
                            OrderStatus.CANCELLED -> "تم إلغاء الطلب"
                            OrderStatus.PICKED_UP -> "8 دقائق للوصول"
                            else -> "20-30 دقيقة"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = SofraInk
                    )
                    Spacer(Modifier.height(6.dp))
                    OrderStatusChip(status)
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { progressFloat },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(6.dp)),
                        color = SofraOlive,
                        trackColor = SofraSand
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(shape = RoundedCornerShape(12.dp), color = SofraSand) {
                        Text(
                            text = "رمز تأكيد الاستلام: ${order.handoverPin}",
                            style = MaterialTheme.typography.titleMedium,
                            color = SofraInk,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Courier or Kitchen card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = SofraOliveSoft,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (order.courierId != null) Icons.Default.LocalShipping else Icons.Default.Storefront,
                                    contentDescription = null,
                                    tint = SofraOlive
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = order.courierName ?: order.kitchenName,
                                style = MaterialTheme.typography.titleMedium,
                                color = SofraInk
                            )
                            Text(
                                text = if (order.courierId != null) "مندوب مستقل • موثق" else "استلام مباشر من المطبخ",
                                style = MaterialTheme.typography.bodySmall,
                                color = SofraSlate
                            )
                        }
                        RatingPill(4.9)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onOpenChat(order.id) },
                            modifier = Modifier.weight(1f).testTag("tracking_chat_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SofraOlive)
                        ) {
                            Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("محادثة")
                        }
                        if (!order.courierPhone.isNullOrBlank()) {
                            Button(
                                onClick = { openDialer(context, order.courierPhone) },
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
            }

            // Order items summary
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("تفاصيل الطلب (${order.kitchenName})", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                    order.parsedItems().forEach { line ->
                        SummaryLine("${line.quantity} × ${line.name}", formatMoney(line.price * line.quantity, currency))
                    }
                    HorizontalDivider(color = SofraSandDark)
                    SummaryLine("الإجمالي", formatMoney(order.total, currency), bold = true, valueColor = SofraTerracotta)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun MyOrdersScreen(
    ordersState: UiState<List<SofraOrder>>,
    currency: String,
    onTrackOrder: (String) -> Unit,
    onOpenChat: (String) -> Unit,
    onReorder: (SofraOrder) -> Unit,
    onSubmitReview: (SofraOrder, Int, String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: الحالية, 1: السابقة
    var reviewTarget by remember { mutableStateOf<SofraOrder?>(null) }

    val allOrders = (ordersState as? UiState.Success)?.data.orEmpty()
    val activeOrders = remember(allOrders) {
        allOrders.filter { it.status !in listOf("delivered", "cancelled") }
    }
    val pastOrders = remember(allOrders) {
        allOrders.filter { it.status in listOf("delivered", "cancelled") }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("طلباتي", style = MaterialTheme.typography.headlineLarge, color = SofraInk)
            Text("كل سفرة ليها حكاية", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SofraSand, RoundedCornerShape(14.dp))
                    .padding(4.dp)
            ) {
                TabPill(
                    label = "الحالية (${activeOrders.size})",
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.weight(1f)
                )
                TabPill(
                    label = "السابقة (${pastOrders.size})",
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (ordersState is UiState.Loading) {
            SofraLoadingBox()
            return
        }

        val displayed = if (selectedTab == 0) activeOrders else pastOrders
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (displayed.isEmpty()) {
                item {
                    SofraEmptyState(
                        icon = Icons.Default.ReceiptLong,
                        title = if (selectedTab == 0) "لا توجد طلبات حالية" else "سجل الطلبات السابقة فارغ",
                        message = "عند إتمام أي طلب من مطابخ الجيران سيظهر هنا لمتابعته لحظة بلحظة."
                    )
                }
            } else {
                items(displayed, key = { it.id }) { order ->
                    val st = OrderStatus.fromKey(order.status)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SofraCard),
                        border = BorderStroke(1.dp, SofraSandDark)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("طلب #${order.orderNumber}", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                                OrderStatusChip(st)
                            }
                            Text(
                                text = "${order.kitchenName} • ${order.parsedItems().joinToString("، ") { "${it.quantity}× ${it.name}" }}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SofraSlate
                            )
                            Text(
                                text = formatMoney(order.total, currency),
                                style = MaterialTheme.typography.titleMedium,
                                color = SofraTerracotta,
                                fontWeight = FontWeight.Bold
                            )
                            if (selectedTab == 0) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onTrackOrder(order.id) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SofraTerracotta)
                                    ) {
                                        Text("تتبع الطلب")
                                    }
                                    Button(
                                        onClick = { onOpenChat(order.id) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SofraOlive)
                                    ) {
                                        Icon(Icons.Default.ChatBubbleOutline, contentDescription = "محادثة", modifier = Modifier.size(18.dp))
                                    }
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onReorder(order) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SofraOlive)
                                    ) {
                                        Text("اطلب مرة تانية")
                                    }
                                    if (st == OrderStatus.DELIVERED && !order.rated) {
                                        Button(
                                            onClick = { reviewTarget = order },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = SofraTerracotta)
                                        ) {
                                            Text("قيّم تجربتك")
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

    reviewTarget?.let { target ->
        RateOrderDialog(
            kitchenName = target.kitchenName,
            onDismiss = { reviewTarget = null },
            onSubmit = { stars, comment ->
                onSubmitReview(target, stars, comment)
                reviewTarget = null
            }
        )
    }
}

@Composable
fun TabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(11.dp),
        color = if (selected) SofraOlive else Color.Transparent,
        onClick = onClick
    ) {
        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else SofraSlate,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun RateOrderDialog(
    kitchenName: String,
    onDismiss: () -> Unit,
    onSubmit: (Int, String) -> Unit
) {
    var stars by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SofraCard,
        title = { Text("قيّم تجربتك مع $kitchenName", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { value ->
                        IconButton(onClick = { stars = value }) {
                            Icon(
                                imageVector = if (value <= stars) Icons.Default.Star else Icons.Outlined.StarBorder,
                                contentDescription = "$value نجوم",
                                tint = SofraGold,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    placeholder = { Text("اكتب رأيك في الأكل والتوصيل...") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(stars, comment) },
                colors = ButtonDefaults.buttonColors(containerColor = SofraTerracotta)
            ) {
                Text("إرسال التقييم")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
