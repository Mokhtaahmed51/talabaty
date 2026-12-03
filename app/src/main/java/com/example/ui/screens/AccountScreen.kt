package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.firebase.signOutUser
import com.example.data.model.FavoriteKitchen
import com.example.data.model.Kitchen
import com.example.data.model.UserProfile
import com.example.ui.components.SofraSecondaryButton
import com.example.ui.components.VerifiedBadge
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

@Composable
fun AccountScreen(
    userProfile: UserProfile?,
    hasKitchen: Boolean,
    hasCourierProfile: Boolean,
    favorites: List<FavoriteKitchen>,
    isAdminAccount: Boolean = false,
    onSwitchToAdmin: () -> Unit = {},
    onEditProfile: (String, String) -> Unit,
    onEditAddress: (String, String, String) -> Unit,
    onOpenCountryCityPicker: () -> Unit,
    onOpenKitchenFlow: () -> Unit,
    onOpenCourierFlow: () -> Unit,
    onOpenKitchenDetail: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showEditProfile by remember { mutableStateOf(false) }
    var showEditAddress by remember { mutableStateOf(false) }
    var showFavorites by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("حسابي", style = MaterialTheme.typography.headlineLarge, color = SofraInk)
        Text("أهلاً بك يا ${userProfile?.name ?: "ضيفنا"}", style = MaterialTheme.typography.bodySmall, color = SofraSlate)

        // Profile header card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = SofraCard),
            border = BorderStroke(1.dp, SofraSandDark)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = SofraOlive,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = userProfile?.name ?: "مستخدم سفرة",
                        style = MaterialTheme.typography.titleLarge,
                        color = SofraInk
                    )
                    if (!userProfile?.email.isNullOrBlank()) {
                        Text(userProfile!!.email, style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                    }
                    if (!userProfile?.phone.isNullOrBlank()) {
                        Text(userProfile!!.phone, style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                    }
                    Spacer(Modifier.height(6.dp))
                    VerifiedBadge("حساب موثق بجوجل")
                }
                IconButton(onClick = { showEditProfile = true }) {
                    Icon(Icons.Default.Edit, contentDescription = "تعديل البيانات", tint = SofraTerracotta)
                }
            }
        }

        // Settings group
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SofraCard),
            border = BorderStroke(1.dp, SofraSandDark)
        ) {
            Column {
                AccountMenuRow(
                    icon = Icons.Default.Public,
                    title = "البلد والمدينة",
                    subtitle = "${userProfile?.countryName ?: "مصر"} • ${userProfile?.city ?: "القاهرة"}، ${userProfile?.district ?: "المعادي"}",
                    onClick = onOpenCountryCityPicker
                )
                HorizontalDivider(color = SofraSandDark)
                AccountMenuRow(
                    icon = Icons.Default.LocationOn,
                    title = "عنوان التوصيل المحفوظ",
                    subtitle = userProfile?.address ?: "أضف عنوانك",
                    onClick = { showEditAddress = true }
                )
                HorizontalDivider(color = SofraSandDark)
                AccountMenuRow(
                    icon = Icons.Default.Favorite,
                    title = "المطابخ المفضلة",
                    subtitle = "${favorites.size} مطبخ محفوظ",
                    onClick = { showFavorites = true }
                )
                HorizontalDivider(color = SofraSandDark)
                AccountMenuRow(
                    icon = Icons.Default.HelpOutline,
                    title = "المساعدة والخصوصية",
                    subtitle = "تواصل معنا وسياسة حماية البيانات",
                    onClick = { showHelp = true }
                )
            }
        }

        // Role switch section
        Text("بدّل دورك على سفرة", style = MaterialTheme.typography.titleLarge, color = SofraInk)
        if (isAdminAccount) {
            Button(
                onClick = onSwitchToAdmin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("switch_to_admin_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SofraGold)
            ) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("العودة إلى لوحة الأدمن الشاملة", fontWeight = FontWeight.Bold)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onOpenKitchenFlow,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("switch_to_kitchen_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SofraOlive)
            ) {
                Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (hasKitchen) "متجري" else "افتح متجر", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onOpenCourierFlow,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("switch_to_courier_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SofraTerracotta)
            ) {
                Icon(Icons.Default.DeliveryDining, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (hasCourierProfile) "وضع المندوب" else "اشتغل بالتوصيل", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(6.dp))
        SofraSecondaryButton(
            text = "تسجيل الخروج",
            onClick = {
                signOutUser(credentialManager, scope)
            },
            borderColor = SofraError.copy(alpha = 0.4f),
            contentColor = SofraError,
            testTag = "sign_out_button"
        )
        Spacer(Modifier.height(16.dp))
    }

    if (showEditProfile) {
        var name by remember { mutableStateOf(userProfile?.name.orEmpty()) }
        var phone by remember { mutableStateOf(userProfile?.phone.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            containerColor = SofraCard,
            title = { Text("تعديل الملف الشخصي") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("الاسم") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("رقم الموبايل") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEditProfile(name, phone)
                        showEditProfile = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SofraTerracotta)
                ) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showEditProfile = false }) { Text("إلغاء") } }
        )
    }

    if (showEditAddress) {
        var city by remember { mutableStateOf(userProfile?.city ?: "القاهرة") }
        var district by remember { mutableStateOf(userProfile?.district ?: "المعادي") }
        var address by remember { mutableStateOf(userProfile?.address.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showEditAddress = false },
            containerColor = SofraCard,
            title = { Text("عنوان التوصيل") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("المدينة") }, singleLine = true)
                    OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text("الحي / المنطقة") }, singleLine = true)
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("العنوان بالتفصيل") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEditAddress(city, district, address)
                        showEditAddress = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SofraTerracotta)
                ) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showEditAddress = false }) { Text("إلغاء") } }
        )
    }

    if (showFavorites) {
        AlertDialog(
            onDismissRequest = { showFavorites = false },
            containerColor = SofraCard,
            title = { Text("المطابخ المفضلة") },
            text = {
                if (favorites.isEmpty()) {
                    Text("لم تقم بحفظ أي مطبخ في المفضلة بعد.", color = SofraSlate)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        favorites.forEach { fav ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SofraSand,
                                onClick = {
                                    showFavorites = false
                                    onOpenKitchenDetail(fav.kitchenId)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = fav.kitchenName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SofraInk,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showFavorites = false }) { Text("إغلاق") } }
        )
    }

    if (showHelp) {
        AlertDialog(
            onDismissRequest = { showHelp = false },
            containerColor = SofraCard,
            title = { Text("المساعدة والخصوصية") },
            text = {
                Text(
                    "تطبيق سفرة يربط بين الأسر المنتجة والعملاء ومناديب التوصيل المستقلين. جميع محادثاتك وبياناتك محمية ومربوطة بحسابك الشخصي ولا يتم مشاركة رقم هاتفك أو عنوانك إلا مع أطراف الطلب النشط فقط.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SofraInk
                )
            },
            confirmButton = { TextButton(onClick = { showHelp = false }) { Text("حسناً") } }
        )
    }
}

@Composable
private fun AccountMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(shape = CircleShape, color = SofraSand, modifier = Modifier.size(40.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = title, tint = SofraOlive, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = SofraInk)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SofraSlate)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = SofraSlate)
    }
}
