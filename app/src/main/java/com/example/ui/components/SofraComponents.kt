package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.DeliveryDining
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.OrderStatus
import com.example.data.model.UserRole
import com.example.ui.theme.SofraCard
import com.example.ui.theme.SofraCream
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
import kotlin.math.roundToInt

@DrawableRes
fun drawableForImageKey(imageKey: String): Int = when (imageKey) {
    "wara_enab" -> R.drawable.img_wara_enab
    "fatayer_spinach" -> R.drawable.img_fatayer_spinach
    "chicken_meal" -> R.drawable.img_chicken_meal
    else -> R.drawable.img_hero_sofra
}

@Composable
fun SofraMediaImage(
    imageKey: String,
    imageUri: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val fallback = drawableForImageKey(imageKey)
    if (!imageUri.isNullOrBlank()) {
        AsyncImage(
            model = imageUri,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            placeholder = painterResource(fallback),
            error = painterResource(fallback)
        )
    } else {
        Image(
            painter = painterResource(fallback),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

fun formatMoney(amount: Double, currency: String = "ج.م"): String {
    val rounded = if (amount % 1.0 == 0.0) amount.roundToInt().toString()
    else String.format("%.2f", amount)
    return "$rounded $currency"
}

fun openDialer(context: Context, phone: String) {
    if (phone.isBlank()) return
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
    runCatching { context.startActivity(intent) }
}

@Composable
fun SofraTopHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Surface(
                modifier = Modifier
                    .size(44.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("header_back_button"),
                shape = CircleShape,
                color = SofraCard,
                border = BorderStroke(1.dp, SofraSandDark),
                onClick = onBack
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = SofraInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = SofraInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SofraSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun SofraPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    containerColor: Color = SofraTerracotta,
    testTag: String = "primary_button"
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White,
            disabledContainerColor = SofraSandDark,
            disabledContentColor = SofraSlate
        ),
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color.White,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SofraSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    borderColor: Color = SofraSandDark,
    contentColor: Color = SofraInk,
    testTag: String = "secondary_button"
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun RatingPill(rating: Double, reviewCount: Long? = null) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SofraGoldSoft
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "تقييم",
                tint = SofraGold,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = if (reviewCount != null && reviewCount > 0) {
                    "${String.format("%.1f", rating)} ($reviewCount)"
                } else {
                    String.format("%.1f", rating)
                },
                style = MaterialTheme.typography.labelMedium,
                color = SofraInk,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun VerifiedBadge(label: String = "مطبخ موثق") {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SofraOliveSoft
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Verified,
                contentDescription = label,
                tint = SofraOlive,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SofraOlive,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun OrderStatusChip(status: OrderStatus) {
    val (bg, fg) = when (status) {
        OrderStatus.PENDING -> SofraGoldSoft to SofraGold
        OrderStatus.ACCEPTED, OrderStatus.PREPARING -> SofraTerracottaSoft to SofraTerracotta
        OrderStatus.READY, OrderStatus.PICKED_UP, OrderStatus.DELIVERED -> SofraOliveSoft to SofraOlive
        OrderStatus.CANCELLED -> Color(0xFFFCEBE9) to Color(0xFFC63D2F)
    }
    Surface(shape = RoundedCornerShape(12.dp), color = bg) {
        Text(
            text = status.labelAr,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun StylizedDeliveryMap(
    progress: Float,
    kitchenLabel: String,
    customerLabel: String,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(targetValue = progress.coerceIn(0f, 1f), label = "route")

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEEE8DC)),
        border = BorderStroke(1.dp, SofraSandDark)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Green park block
                drawRoundRect(
                    color = Color(0xFFD6E5D8),
                    topLeft = Offset(w * 0.08f, h * 0.14f),
                    size = Size(w * 0.24f, h * 0.34f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = Color(0xFFE3DACB),
                    topLeft = Offset(w * 0.66f, h * 0.56f),
                    size = Size(w * 0.24f, h * 0.30f),
                    cornerRadius = CornerRadius(14f, 14f)
                )

                // Neighborhood roads
                val roadColor = Color(0xFFFAF7F2)
                drawLine(roadColor, Offset(0f, h * 0.32f), Offset(w, h * 0.28f), strokeWidth = 22f)
                drawLine(roadColor, Offset(0f, h * 0.72f), Offset(w, h * 0.68f), strokeWidth = 24f)
                drawLine(roadColor, Offset(w * 0.32f, 0f), Offset(w * 0.38f, h), strokeWidth = 20f)
                drawLine(roadColor, Offset(w * 0.74f, 0f), Offset(w * 0.68f, h), strokeWidth = 20f)

                val start = Offset(w * 0.22f, h * 0.72f)
                val ctrl = Offset(w * 0.48f, h * 0.22f)
                val end = Offset(w * 0.78f, h * 0.32f)

                // Dashed route line
                val routePath = Path().apply {
                    moveTo(start.x, start.y)
                    quadraticTo(ctrl.x, ctrl.y, end.x, end.y)
                }
                drawPath(
                    path = routePath,
                    color = SofraTerracotta.copy(alpha = 0.4f),
                    style = Stroke(
                        width = 8f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                    )
                )

                // Active courier position on quadratic bezier
                val t = animatedProgress
                val inv = 1f - t
                val courierPos = Offset(
                    inv * inv * start.x + 2 * inv * t * ctrl.x + t * t * end.x,
                    inv * inv * start.y + 2 * inv * t * ctrl.y + t * t * end.y
                )

                // Kitchen pin
                drawCircle(SofraOlive, radius = 16f, center = start)
                drawCircle(Color.White, radius = 6f, center = start)

                // Customer home pin
                drawCircle(SofraTerracotta, radius = 16f, center = end)
                drawCircle(Color.White, radius = 6f, center = end)

                // Courier marker
                drawCircle(SofraGold.copy(alpha = 0.28f), radius = 26f, center = courierPos)
                drawCircle(SofraInk, radius = 14f, center = courierPos)
                drawCircle(Color.White, radius = 5f, center = courierPos)
            }

            // Labels overlay
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
                shape = RoundedCornerShape(12.dp),
                color = SofraOlive.copy(alpha = 0.92f)
            ) {
                Text(
                    text = "استلام: $kitchenLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                shape = RoundedCornerShape(12.dp),
                color = SofraTerracotta.copy(alpha = 0.92f)
            ) {
                Text(
                    text = "توصيل: $customerLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

fun navTabsForRole(role: UserRole): List<NavTabItem> = when (role) {
    UserRole.CUSTOMER -> listOf(
        NavTabItem("customer_home", "الرئيسية", Icons.Filled.Home, Icons.Outlined.Home),
        NavTabItem("customer_discover", "اكتشف", Icons.Filled.Explore, Icons.Outlined.Explore),
        NavTabItem("customer_orders", "طلباتي", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
        NavTabItem("account", "حسابي", Icons.Filled.Person, Icons.Outlined.Person)
    )
    UserRole.KITCHEN -> listOf(
        NavTabItem("kitchen_dashboard", "المتجر", Icons.Filled.Storefront, Icons.Outlined.Storefront),
        NavTabItem("kitchen_menu", "الأكلات", Icons.Filled.RestaurantMenu, Icons.Outlined.RestaurantMenu),
        NavTabItem("kitchen_orders", "الطلبات", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
        NavTabItem("kitchen_earnings", "الأرباح", Icons.Filled.Wallet, Icons.Outlined.AccountBalanceWallet)
    )
    UserRole.COURIER -> listOf(
        NavTabItem("courier_deliveries", "الطلبات", Icons.Filled.DeliveryDining, Icons.Outlined.DeliveryDining),
        NavTabItem("courier_trip", "رحلتي", Icons.Filled.Inventory2, Icons.AutoMirrored.Outlined.ReceiptLong),
        NavTabItem("courier_wallet", "المحفظة", Icons.Filled.Wallet, Icons.Outlined.AccountBalanceWallet),
        NavTabItem("courier_profile", "حسابي", Icons.Filled.Person, Icons.Outlined.Person)
    )
    UserRole.ADMIN -> listOf(
        NavTabItem("admin_overview", "الإدارة", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings),
        NavTabItem("admin_operations", "الطلبات", Icons.AutoMirrored.Filled.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong),
        NavTabItem("admin_partners", "الشركاء", Icons.Filled.Groups, Icons.Outlined.Groups),
        NavTabItem("admin_finance", "المالية", Icons.Filled.Wallet, Icons.Outlined.AccountBalanceWallet)
    )
}

@Composable
fun AdminQuickRoleBar(
    activeRole: UserRole,
    isBusy: Boolean,
    onSwitchRole: (UserRole) -> Unit
) {
    val roles = listOf(
        Triple(UserRole.ADMIN, "أدمن", Icons.Filled.AdminPanelSettings),
        Triple(UserRole.CUSTOMER, "زبون", Icons.Filled.ShoppingBag),
        Triple(UserRole.KITCHEN, "مطعم", Icons.Filled.Storefront),
        Triple(UserRole.COURIER, "موصل", Icons.Filled.DeliveryDining)
    )
    Surface(
        color = SofraCard,
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                roles.forEach { (role, label, icon) ->
                    val selected = activeRole == role
                    Surface(
                        onClick = { if (!selected && !isBusy) onSwitchRole(role) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_quick_role_${role.key}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) SofraOlive else SofraSand,
                        border = if (selected) null else BorderStroke(1.dp, SofraSandDark)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (selected) Color.White else SofraInk,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else SofraInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = SofraSandDark)
        }
    }
}

@Composable
fun SofraBottomBar(
    tabs: List<NavTabItem>,
    currentRoute: String,
    onSelect: (String) -> Unit
) {
    Surface(
        color = SofraCard,
        tonalElevation = 4.dp,
        shadowElevation = 8.dp
    ) {
        NavigationBar(
            containerColor = SofraCard,
            windowInsets = WindowInsets.navigationBars,
            tonalElevation = 0.dp
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(tab.route) },
                    modifier = Modifier.testTag("nav_${tab.route}"),
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SofraTerracotta,
                        selectedTextColor = SofraTerracotta,
                        indicatorColor = SofraTerracottaSoft,
                        unselectedIconColor = SofraSlate,
                        unselectedTextColor = SofraSlate
                    )
                )
            }
        }
    }
}

@Composable
fun SofraEmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    primaryActionLabel: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SofraCard),
        border = BorderStroke(1.dp, SofraSandDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = SofraSand
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = SofraTerracotta,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = SofraInk,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = SofraSlate,
                textAlign = TextAlign.Center
            )
            if (primaryActionLabel != null && onPrimaryAction != null) {
                Spacer(Modifier.height(18.dp))
                SofraPrimaryButton(
                    text = primaryActionLabel,
                    onClick = onPrimaryAction,
                    testTag = "empty_primary_action"
                )
            }
            if (secondaryActionLabel != null && onSecondaryAction != null) {
                Spacer(Modifier.height(10.dp))
                SofraSecondaryButton(
                    text = secondaryActionLabel,
                    onClick = onSecondaryAction,
                    testTag = "empty_secondary_action"
                )
            }
        }
    }
}

@Composable
fun SofraLoadingBox(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SofraCream),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = SofraTerracotta)
            Spacer(Modifier.height(12.dp))
            Text(
                text = "جاري التحميل...",
                style = MaterialTheme.typography.bodyMedium,
                color = SofraSlate
            )
        }
    }
}

@Composable
fun StickyCartBar(
    itemCount: Int,
    totalFormatted: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .clickable(onClick = onClick)
            .testTag("sticky_cart_bar"),
        shape = RoundedCornerShape(18.dp),
        color = SofraTerracotta,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = itemCount.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "عرض السلة",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = totalFormatted,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
