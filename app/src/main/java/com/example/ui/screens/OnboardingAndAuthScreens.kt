package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.model.ArabCountry
import com.example.data.model.SofraGeography
import com.example.data.model.UserRole
import com.example.ui.components.SofraPrimaryButton
import com.example.ui.components.SofraTopHeader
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
import com.example.viewmodel.OnboardingDraft
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun OnboardingAuthFlow(
    draft: OnboardingDraft,
    onDraftChange: (OnboardingDraft) -> Unit,
    onAuthenticated: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var step by remember { mutableIntStateOf(0) } // 0: Welcome, 1: Country, 2: City, 3: Role + Google Sign-In
    var checkingAutoSignIn by remember { mutableStateOf(true) }
    var authError by remember { mutableStateOf<String?>(null) }
    var isSigningIn by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                checkingAutoSignIn = false
                onAuthenticated()
            },
            onUnauthenticated = {
                checkingAutoSignIn = false
            },
            scope = scope
        )
    }

    if (step > 0) {
        BackHandler {
            authError = null
            step -= 1
        }
    }

    if (checkingAutoSignIn) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SofraCream),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(R.drawable.ic_sofra_logo),
                    contentDescription = "شعار سفرة",
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(22.dp))
                )
                Spacer(Modifier.height(16.dp))
                CircularProgressIndicator(color = SofraTerracotta)
            }
        }
        return
    }

    when (step) {
        0 -> WelcomeScreen(
            onStart = { step = 1 },
            onQuickSignIn = { step = 3 }
        )
        1 -> CountrySelectorScreen(
            selectedCountry = draft.country,
            onSelectCountry = { country ->
                onDraftChange(
                    draft.copy(
                        country = country,
                        city = country.cities.firstOrNull() ?: "القاهرة",
                        district = SofraGeography.defaultDistrictsForCity(country.cities.firstOrNull() ?: "القاهرة").first()
                    )
                )
            },
            onBack = { step = 0 },
            onContinue = { step = 2 }
        )
        2 -> CitySelectorScreen(
            country = draft.country,
            selectedCity = draft.city,
            selectedDistrict = draft.district,
            onSelectCityDistrict = { city, district ->
                onDraftChange(draft.copy(city = city, district = district))
            },
            onBack = { step = 1 },
            onConfirm = { step = 3 }
        )
        3 -> RoleAndGoogleAuthScreen(
            draft = draft,
            onDraftChange = onDraftChange,
            isSigningIn = isSigningIn,
            authError = authError,
            onBack = { step = 2 },
            onGoogleSignInClick = {
                isSigningIn = true
                authError = null
                onGoogleSignInClicked(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = {
                        isSigningIn = false
                        onAuthenticated()
                    },
                    onAuthError = { msg ->
                        isSigningIn = false
                        authError = msg
                    },
                    scope = scope,
                    onAuthCancelled = {
                        isSigningIn = false
                    }
                )
            }
        )
    }
}

@Composable
private fun WelcomeScreen(
    onStart: () -> Unit,
    onQuickSignIn: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(12.dp))
        Text(
            text = "سفرة",
            style = MaterialTheme.typography.displayLarge,
            color = SofraInk
        )
        Text(
            text = "أكل بيتي بلمسة جيرة",
            style = MaterialTheme.typography.bodyMedium,
            color = SofraSlate
        )
        Spacer(Modifier.height(22.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(26.dp))
        ) {
            Image(
                painter = painterResource(R.drawable.img_hero_sofra),
                contentDescription = "سفرة أكل بيتي",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f))
                        )
                    )
            )
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp),
                shape = RoundedCornerShape(14.dp),
                color = SofraCream.copy(alpha = 0.94f)
            ) {
                Text(
                    text = "من قلب البيت ليك",
                    style = MaterialTheme.typography.labelLarge,
                    color = SofraOlive,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(Modifier.height(26.dp))
        Text(
            text = "طعم البيت،\nلحد باب البيت.",
            style = MaterialTheme.typography.headlineLarge,
            color = SofraInk,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "اطلب من مطابخ جيرانك، افتح متجرك، أو وصّل الطلبات في وقتك.",
            style = MaterialTheme.typography.bodyLarge,
            color = SofraSlate,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            RoleTagChip("مشتري")
            RoleTagChip("مطبخ منزلي")
            RoleTagChip("مندوب مستقل")
        }

        Spacer(Modifier.weight(1f, fill = false))
        Spacer(Modifier.height(28.dp))

        SofraPrimaryButton(
            text = "يلا نبدأ",
            onClick = onStart,
            testTag = "welcome_start_button"
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "أكل معمول بحب، وفرصة لكل بيت.",
            style = MaterialTheme.typography.bodySmall,
            color = SofraSlate
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "لديك حساب بالفعل؟ سجّل الدخول بحساب جوجل",
            style = MaterialTheme.typography.labelLarge,
            color = SofraTerracotta,
            modifier = Modifier
                .clickable(onClick = onQuickSignIn)
                .padding(8.dp)
                .testTag("welcome_signin_link")
        )
    }
}

@Composable
private fun RoleTagChip(label: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SofraSand,
        border = BorderStroke(1.dp, SofraSandDark)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = SofraInk,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
fun CountrySelectorScreen(
    selectedCountry: ArabCountry,
    onSelectCountry: (ArabCountry) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) SofraGeography.countries
        else SofraGeography.countries.filter { it.nameAr.contains(query.trim()) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .navigationBarsPadding()
    ) {
        SofraTopHeader(
            title = "اختار بلدك",
            subtitle = "سفرة بتجمعنا في الوطن العربي",
            onBack = onBack
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("ابحث عن بلدك") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث") },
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

        Spacer(Modifier.height(12.dp))
        Text(
            text = "22 بلد عربي، وسفرة واحدة",
            style = MaterialTheme.typography.labelLarge,
            color = SofraSlate,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(8.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.code }) { country ->
                val selected = country.code == selectedCountry.code
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("country_${country.code}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) SofraOlive else SofraCard,
                    border = BorderStroke(1.dp, if (selected) SofraOlive else SofraSandDark),
                    onClick = { onSelectCountry(country) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = country.nameAr,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected) Color.White else SofraInk
                        )
                        Text(
                            text = country.currencyAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) Color.White.copy(alpha = 0.8f) else SofraSlate
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SofraCream)
                .padding(16.dp)
        ) {
            Text(
                text = "تختلف الأكلات والعملة حسب البلد اللي تختاره.",
                style = MaterialTheme.typography.bodySmall,
                color = SofraSlate,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            SofraPrimaryButton(
                text = "متابعة مع ${selectedCountry.nameAr}",
                onClick = onContinue,
                testTag = "confirm_country_button"
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CitySelectorScreen(
    country: ArabCountry,
    selectedCity: String,
    selectedDistrict: String,
    onSelectCityDistrict: (String, String) -> Unit,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var districtText by remember(selectedCity) { mutableStateOf(selectedDistrict) }
    var locating by remember { mutableStateOf(false) }
    var locationMessage by remember { mutableStateOf<String?>(null) }

    val filteredCities = remember(query, country) {
        if (query.isBlank()) country.cities
        else country.cities.filter { it.contains(query.trim()) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            locating = true
            scope.launch {
                val detected = detectCityWithLocation(context, country)
                locating = false
                if (detected != null) {
                    districtText = detected.second
                    onSelectCityDistrict(detected.first, detected.second)
                    locationMessage = "تم تحديد موقعك: ${detected.second}، ${detected.first}"
                } else {
                    locationMessage = "تعذر تحديد الموقع تلقائياً، اختر مدينتك من القائمة"
                }
            }
        } else {
            locationMessage = "يمكنك اختيار المدينة يدوياً في أي وقت"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .navigationBarsPadding()
    ) {
        SofraTopHeader(
            title = "إنت في أي مدينة؟",
            subtitle = "${country.nameAr} • اختار مكان التوصيل",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث عن مدينة أو محافظة") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SofraCard,
                    unfocusedContainerColor = SofraCard,
                    focusedBorderColor = SofraTerracotta,
                    unfocusedBorderColor = SofraSandDark
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !locating) {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            locating = true
                            scope.launch {
                                val detected = detectCityWithLocation(context, country)
                                locating = false
                                if (detected != null) {
                                    districtText = detected.second
                                    onSelectCityDistrict(detected.first, detected.second)
                                    locationMessage = "تم تحديد موقعك: ${detected.second}، ${detected.first}"
                                } else {
                                    locationMessage = "تعذر تحديد الموقع تلقائياً، اختر مدينتك من القائمة"
                                }
                            }
                        } else {
                            permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                    }
                    .testTag("use_current_location_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SofraCard),
                border = BorderStroke(1.dp, SofraSandDark)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SofraOliveSoft,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (locating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = SofraOlive,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Default.MyLocation, contentDescription = null, tint = SofraOlive)
                            }
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("استخدم موقعي الحالي", style = MaterialTheme.typography.titleMedium, color = SofraInk)
                        Text("لتحديد أقرب المطابخ ومناديب التوصيل", style = MaterialTheme.typography.bodySmall, color = SofraSlate)
                    }
                }
            }

            if (!locationMessage.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = locationMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = SofraOlive
                )
            }

            Spacer(Modifier.height(16.dp))
            Text("مدن في ${country.nameAr}", style = MaterialTheme.typography.titleMedium, color = SofraInk)
            Spacer(Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filteredCities.forEach { city ->
                    val selected = city == selectedCity
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) SofraOlive else SofraCard,
                        border = BorderStroke(1.dp, if (selected) SofraOlive else SofraSandDark),
                        onClick = {
                            val defaultDistrict = SofraGeography.defaultDistrictsForCity(city).first()
                            districtText = defaultDistrict
                            onSelectCityDistrict(city, defaultDistrict)
                        }
                    ) {
                        Text(
                            text = city,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else SofraInk,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text("الحي / المنطقة", style = MaterialTheme.typography.titleMedium, color = SofraInk)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = districtText,
                onValueChange = {
                    districtText = it
                    onSelectCityDistrict(selectedCity, it.ifBlank { "وسط المدينة" })
                },
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = SofraTerracotta) },
                placeholder = { Text("مثال: المعادي، مدينة نصر...") },
                singleLine = true,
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

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            SofraPrimaryButton(
                text = "تأكيد المدينة",
                onClick = onConfirm,
                testTag = "confirm_city_button"
            )
        }
    }
}

@SuppressLint("MissingPermission")
private suspend fun detectCityWithLocation(context: Context, country: ArabCountry): Pair<String, String>? {
    return try {
        val client = LocationServices.getFusedLocationProviderClient(context)
        val location = client.lastLocation.await() ?: return null
        withContext(Dispatchers.IO) {
            @Suppress("DEPRECATION")
            val addresses = Geocoder(context, Locale("ar")).getFromLocation(location.latitude, location.longitude, 1)
            val addr = addresses?.firstOrNull()
            val locality = addr?.locality ?: addr?.adminArea
            val sub = addr?.subLocality ?: addr?.thoroughfare
            val matchedCity = country.cities.firstOrNull { city ->
                locality != null && (locality.contains(city) || city.contains(locality))
            } ?: locality ?: country.cities.first()
            val district = sub ?: SofraGeography.defaultDistrictsForCity(matchedCity).first()
            matchedCity to district
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun RoleAndGoogleAuthScreen(
    draft: OnboardingDraft,
    onDraftChange: (OnboardingDraft) -> Unit,
    isSigningIn: Boolean,
    authError: String?,
    onBack: () -> Unit,
    onGoogleSignInClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .navigationBarsPadding()
    ) {
        SofraTopHeader(
            title = "مكانك على سفرة",
            subtitle = "حساب واحد، وفرص أكبر",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Text("حابب تبدأ إزاي؟", style = MaterialTheme.typography.titleLarge, color = SofraInk)
            Text(
                "تقدر تبدّل بين الأدوار من حسابك في أي وقت",
                style = MaterialTheme.typography.bodySmall,
                color = SofraSlate
            )
            Spacer(Modifier.height(12.dp))

            RoleSelectionCard(
                title = "عايز أطلب أكل",
                subtitle = "اكتشف مطابخ بيتية قريبة منك",
                icon = Icons.Default.ShoppingBag,
                selected = draft.role == UserRole.CUSTOMER,
                onClick = { onDraftChange(draft.copy(role = UserRole.CUSTOMER)) }
            )
            Spacer(Modifier.height(10.dp))
            RoleSelectionCard(
                title = "عندي أكل أبيعه",
                subtitle = "افتح متجرك واستقبل طلبات الجيران",
                icon = Icons.Default.Storefront,
                selected = draft.role == UserRole.KITCHEN,
                onClick = { onDraftChange(draft.copy(role = UserRole.KITCHEN)) }
            )
            Spacer(Modifier.height(10.dp))
            RoleSelectionCard(
                title = "عايز أوصّل طلبات",
                subtitle = "اشتغل بوقتك واكسب من كل مشوار",
                icon = Icons.Default.DeliveryDining,
                selected = draft.role == UserRole.COURIER,
                onClick = { onDraftChange(draft.copy(role = UserRole.COURIER)) }
            )

            Spacer(Modifier.height(18.dp))
            Text("رقم الموبايل للتواصل عند التوصيل", style = MaterialTheme.typography.titleMedium, color = SofraInk)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = draft.phone,
                onValueChange = { onDraftChange(draft.copy(phone = it)) },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = SofraSlate) },
                prefix = { Text("${draft.country.dialCode} ") },
                placeholder = { Text("10 1234 5678") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SofraCard,
                    unfocusedContainerColor = SofraCard,
                    focusedBorderColor = SofraTerracotta,
                    unfocusedBorderColor = SofraSandDark
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "سيتم ربط حسابك وتأمينه عبر تسجيل الدخول بحساب جوجل لحماية طلباتك وبياناتك.",
                style = MaterialTheme.typography.bodySmall,
                color = SofraSlate
            )

            if (!authError.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = authError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onGoogleSignInClick,
                enabled = !isSigningIn,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SofraTerracotta,
                    contentColor = Color.White
                )
            ) {
                if (isSigningIn) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text(
                        text = "المتابعة بحساب Google (Sign in with Google)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "بالمتابعة أنت توافق على شروط الاستخدام وسياسة الخصوصية.",
                style = MaterialTheme.typography.labelSmall,
                color = SofraSlate,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun RoleSelectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("role_card_${title}"),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) SofraTerracottaSoft else SofraCard,
        border = BorderStroke(1.5.dp, if (selected) SofraTerracotta else SofraSandDark),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (selected) SofraTerracotta else SofraSand,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (selected) Color.White else SofraInk,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = SofraInk)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = SofraSlate)
            }
            if (selected) {
                Surface(shape = CircleShape, color = SofraTerracotta, modifier = Modifier.size(26.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Check, contentDescription = "محدد", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
