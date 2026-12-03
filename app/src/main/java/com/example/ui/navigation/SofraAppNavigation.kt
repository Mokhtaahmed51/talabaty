package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.firebase.signOutUser
import com.example.data.model.ArabCountry
import com.example.data.model.SofraConfig
import com.example.data.model.SofraGeography
import com.example.data.model.UserRole
import com.example.ui.components.AdminQuickRoleBar
import com.example.ui.components.SofraBottomBar
import com.example.ui.components.SofraEmptyState
import com.example.ui.components.SofraLoadingBox
import com.example.ui.components.navTabsForRole
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AddEditDishScreen
import com.example.ui.screens.AdminFinanceScreen
import com.example.ui.screens.AdminOperationsScreen
import com.example.ui.screens.AdminOrderDetailScreen
import com.example.ui.screens.AdminOverviewScreen
import com.example.ui.screens.AdminPartnersScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.CitySelectorScreen
import com.example.ui.screens.CountrySelectorScreen
import com.example.ui.screens.CourierActiveTripScreen
import com.example.ui.screens.CourierDeliveriesScreen
import com.example.ui.screens.CourierDeliveryDetailScreen
import com.example.ui.screens.CourierOnboardingScreen
import com.example.ui.screens.CourierProfileScreen
import com.example.ui.screens.CourierWalletScreen
import com.example.ui.screens.CustomerHomeScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.DishDetailScreen
import com.example.ui.screens.KitchenDashboardScreen
import com.example.ui.screens.KitchenDetailScreen
import com.example.ui.screens.KitchenEarningsScreen
import com.example.ui.screens.KitchenMenuScreen
import com.example.ui.screens.KitchenOnboardingScreen
import com.example.ui.screens.KitchenOrderDetailScreen
import com.example.ui.screens.KitchenOrdersListScreen
import com.example.ui.screens.MyOrdersScreen
import com.example.ui.screens.OrderChatScreen
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.state.UiState
import com.example.ui.theme.SofraCream
import com.example.ui.theme.SofraOlive
import com.example.viewmodel.SofraViewModel

@Composable
fun SofraMainShell(vm: SofraViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val userProfileState by vm.userProfileState.collectAsStateWithLifecycle()
    val favoritesState by vm.favoritesState.collectAsStateWithLifecycle()
    val activeKitchensState by vm.activeKitchensState.collectAsStateWithLifecycle()
    val myKitchenState by vm.myKitchenState.collectAsStateWithLifecycle()
    val availableDishesState by vm.availableDishesState.collectAsStateWithLifecycle()
    val myDishesState by vm.myDishesState.collectAsStateWithLifecycle()
    val customerOrdersState by vm.customerOrdersState.collectAsStateWithLifecycle()
    val kitchenOrdersState by vm.kitchenOrdersState.collectAsStateWithLifecycle()
    val openDeliveriesState by vm.openDeliveriesState.collectAsStateWithLifecycle()
    val courierOrdersState by vm.courierOrdersState.collectAsStateWithLifecycle()
    val courierProfileState by vm.courierProfileState.collectAsStateWithLifecycle()
    val reviewsState by vm.reviewsState.collectAsStateWithLifecycle()
    val payoutsState by vm.payoutsState.collectAsStateWithLifecycle()
    val chatMessagesState by vm.chatMessagesState.collectAsStateWithLifecycle()
    val adminUsersState by vm.adminUsersState.collectAsStateWithLifecycle()
    val adminKitchensState by vm.adminKitchensState.collectAsStateWithLifecycle()
    val adminDishesState by vm.adminDishesState.collectAsStateWithLifecycle()
    val adminOrdersState by vm.adminOrdersState.collectAsStateWithLifecycle()
    val adminCouriersState by vm.adminCouriersState.collectAsStateWithLifecycle()
    val adminReviewsState by vm.adminReviewsState.collectAsStateWithLifecycle()
    val adminPayoutsState by vm.adminPayoutsState.collectAsStateWithLifecycle()
    val cart by vm.cart.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(vm) {
        vm.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    when (val profState = userProfileState) {
        is UiState.Loading -> {
            SofraLoadingBox()
            return
        }
        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                SofraEmptyState(
                    icon = Icons.Default.CloudOff,
                    title = "تعذر تحميل بيانات الحساب",
                    message = profState.message,
                    primaryActionLabel = "تسجيل الخروج والمحاولة مجدداً",
                    onPrimaryAction = { signOutUser(credentialManager, scope) }
                )
            }
            return
        }
        is UiState.Success -> {
            if (profState.data == null) {
                SofraLoadingBox()
                return
            }
        }
    }

    val userProfile = (userProfileState as UiState.Success).data!!
    val activeRole = if (userProfile.activeRole == UserRole.ADMIN.key && !vm.isAdminAccount) {
        UserRole.CUSTOMER
    } else {
        UserRole.fromKey(userProfile.activeRole)
    }
    val currency = userProfile.currencyCode.ifBlank { "ج.م" }
    val favorites = (favoritesState as? UiState.Success)?.data.orEmpty()
    val myKitchen = (myKitchenState as? UiState.Success)?.data
    val courierProfile = (courierProfileState as? UiState.Success)?.data

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ""

    val startRoute = remember {
        when (activeRole) {
            UserRole.CUSTOMER -> "customer_home"
            UserRole.KITCHEN -> "kitchen_dashboard"
            UserRole.COURIER -> "courier_deliveries"
            UserRole.ADMIN -> "admin_overview"
        }
    }

    // Keep top-level navigation aligned when activeRole changes
    var lastHandledRole by remember { mutableStateOf(activeRole) }
    LaunchedEffect(activeRole) {
        if (activeRole != lastHandledRole) {
            lastHandledRole = activeRole
            val target = when (activeRole) {
                UserRole.CUSTOMER -> "customer_home"
                UserRole.KITCHEN -> "kitchen_dashboard"
                UserRole.COURIER -> "courier_deliveries"
                UserRole.ADMIN -> "admin_overview"
            }
            navController.navigate(target) {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val activeTabs = remember(activeRole) { navTabsForRole(activeRole) }
    val showBottomBar = currentRoute in activeTabs.map { it.route }

    // Editable location state when changing country/city from Account or Home header
    var editCountry by remember(userProfile.countryCode) {
        mutableStateOf(
            SofraGeography.countries.firstOrNull { it.code == userProfile.countryCode }
                ?: SofraGeography.countries.first()
        )
    }
    var editCity by remember(userProfile.city) { mutableStateOf(userProfile.city.ifBlank { "القاهرة" }) }
    var editDistrict by remember(userProfile.district) { mutableStateOf(userProfile.district.ifBlank { "المعادي" }) }

    Scaffold(
        containerColor = SofraCream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            if (vm.isAdminAccount && showBottomBar) {
                AdminQuickRoleBar(
                    activeRole = activeRole,
                    isBusy = isBusy,
                    onSwitchRole = { role -> vm.switchRole(role) }
                )
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = SofraOlive,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                SofraBottomBar(
                    tabs = activeTabs,
                    currentRoute = currentRoute,
                    onSelect = { route ->
                        navController.navigate(route) {
                            popUpTo(activeTabs.first().route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startRoute,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            // ================= CUSTOMER ROUTES =================
            composable("customer_home") {
                CustomerHomeScreen(
                    userProfile = userProfile,
                    kitchensState = activeKitchensState,
                    dishesState = availableDishesState,
                    cart = cart,
                    onOpenDiscover = { query ->
                        val encoded = query.orEmpty()
                        navController.navigate("customer_discover?query=$encoded")
                    },
                    onOpenKitchen = { kitchenId ->
                        navController.navigate("customer_kitchen/$kitchenId")
                    },
                    onOpenDish = { dishId ->
                        navController.navigate("customer_dish/$dishId")
                    },
                    onQuickAddDish = { dish, kitchen ->
                        vm.addToCart(dish, kitchen, 1, "")
                    },
                    onOpenCart = {
                        navController.navigate("customer_cart")
                    },
                    onOpenLocationPicker = {
                        navController.navigate("location_country")
                    },
                    onOpenOrders = {
                        navController.navigate("customer_orders") {
                            popUpTo("customer_home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenKitchenSetup = {
                        navController.navigate("kitchen_onboarding")
                    },
                    onSeedStarterData = {
                        vm.seedStarterNeighborhood()
                    }
                )
            }

            composable(
                route = "customer_discover?query={query}",
                arguments = listOf(navArgument("query") {
                    type = NavType.StringType
                    defaultValue = ""
                })
            ) { entry ->
                val initialQuery = entry.arguments?.getString("query").orEmpty()
                DiscoverScreen(
                    initialQuery = initialQuery,
                    userProfile = userProfile,
                    kitchensState = activeKitchensState,
                    dishesState = availableDishesState,
                    cart = cart,
                    onOpenDish = { dishId -> navController.navigate("customer_dish/$dishId") },
                    onQuickAddDish = { dish, kitchen -> vm.addToCart(dish, kitchen, 1, "") },
                    onOpenCart = { navController.navigate("customer_cart") },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("customer_discover") {
                DiscoverScreen(
                    initialQuery = null,
                    userProfile = userProfile,
                    kitchensState = activeKitchensState,
                    dishesState = availableDishesState,
                    cart = cart,
                    onOpenDish = { dishId -> navController.navigate("customer_dish/$dishId") },
                    onQuickAddDish = { dish, kitchen -> vm.addToCart(dish, kitchen, 1, "") },
                    onOpenCart = { navController.navigate("customer_cart") },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = "customer_kitchen/{kitchenId}",
                arguments = listOf(navArgument("kitchenId") { type = NavType.StringType })
            ) { entry ->
                val kitchenId = entry.arguments?.getString("kitchenId").orEmpty()
                KitchenDetailScreen(
                    kitchenId = kitchenId,
                    userProfile = userProfile,
                    kitchensState = activeKitchensState,
                    dishesState = availableDishesState,
                    reviewsState = reviewsState,
                    favorites = favorites,
                    cart = cart,
                    onToggleFavorite = { kitchen, isFav -> vm.toggleFavorite(kitchen, isFav) },
                    onOpenDish = { dishId -> navController.navigate("customer_dish/$dishId") },
                    onQuickAddDish = { dish, kitchen -> vm.addToCart(dish, kitchen, 1, "") },
                    onOpenCart = { navController.navigate("customer_cart") },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = "customer_dish/{dishId}",
                arguments = listOf(navArgument("dishId") { type = NavType.StringType })
            ) { entry ->
                val dishId = entry.arguments?.getString("dishId").orEmpty()
                DishDetailScreen(
                    dishId = dishId,
                    userProfile = userProfile,
                    kitchensState = activeKitchensState,
                    dishesState = availableDishesState,
                    onAddToCart = { dish, kitchen, qty, notes ->
                        vm.addToCart(dish, kitchen, qty, notes)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("customer_cart") {
                CartScreen(
                    cart = cart,
                    currency = currency,
                    onUpdateQuantity = { dishId, notes, delta ->
                        vm.updateCartItemQuantity(dishId, notes, delta)
                    },
                    onApplyPromo = { code -> vm.applyPromoCode(code) },
                    onProceedToCheckout = { navController.navigate("customer_checkout") },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("customer_checkout") {
                CheckoutScreen(
                    cart = cart,
                    userProfile = userProfile,
                    isBusy = isBusy,
                    onSetFulfillment = { vm.setCheckoutFulfillment(it) },
                    onSetPayment = { vm.setCheckoutPayment(it) },
                    onSetCourierNote = { vm.setCourierNote(it) },
                    onConfirmOrder = { address ->
                        vm.placeCurrentOrder(address) { orderId ->
                            navController.navigate("customer_tracking/$orderId") {
                                popUpTo("customer_home") { saveState = false }
                                launchSingleTop = true
                            }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = "customer_tracking/{orderId}",
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { entry ->
                val orderId = entry.arguments?.getString("orderId").orEmpty()
                OrderTrackingScreen(
                    orderId = orderId,
                    ordersState = customerOrdersState,
                    currency = currency,
                    onOpenChat = { id -> navController.navigate("order_chat/$id") },
                    onSwitchToSelfPickup = { order -> vm.switchOrderToSelfPickup(order) },
                    onCancelOrder = { id ->
                        vm.cancelOrder(id)
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("customer_orders") {
                val kitchens = (activeKitchensState as? UiState.Success)?.data.orEmpty()
                val dishes = (availableDishesState as? UiState.Success)?.data.orEmpty()
                MyOrdersScreen(
                    ordersState = customerOrdersState,
                    currency = currency,
                    onTrackOrder = { id -> navController.navigate("customer_tracking/$id") },
                    onOpenChat = { id -> navController.navigate("order_chat/$id") },
                    onReorder = { order ->
                        vm.reorderPastOrder(order, kitchens, dishes) {
                            navController.navigate("customer_cart")
                        }
                    },
                    onSubmitReview = { order, stars, comment ->
                        vm.submitReview(order, stars, comment)
                    }
                )
            }

            composable("account") {
                AccountScreen(
                    userProfile = userProfile,
                    hasKitchen = myKitchen != null,
                    hasCourierProfile = courierProfile != null,
                    favorites = favorites,
                    isAdminAccount = vm.isAdminAccount,
                    onSwitchToAdmin = { vm.switchRole(UserRole.ADMIN) },
                    onEditProfile = { name, phone -> vm.updateProfileDetails(name, phone) },
                    onEditAddress = { city, district, address -> vm.updateAddress(city, district, address) },
                    onOpenCountryCityPicker = { navController.navigate("location_country") },
                    onOpenKitchenFlow = {
                        if (myKitchen == null) {
                            navController.navigate("kitchen_onboarding")
                        } else {
                            vm.switchRole(UserRole.KITCHEN)
                        }
                    },
                    onOpenCourierFlow = {
                        if (courierProfile == null) {
                            navController.navigate("courier_onboarding")
                        } else {
                            vm.switchRole(UserRole.COURIER)
                        }
                    },
                    onOpenKitchenDetail = { kitchenId ->
                        navController.navigate("customer_kitchen/$kitchenId")
                    }
                )
            }

            // ================= LOCATION PICKER ROUTES =================
            composable("location_country") {
                CountrySelectorScreen(
                    selectedCountry = editCountry,
                    onSelectCountry = { country: ArabCountry ->
                        editCountry = country
                        val firstCity = country.cities.firstOrNull() ?: "القاهرة"
                        editCity = firstCity
                        editDistrict = SofraGeography.defaultDistrictsForCity(firstCity).first()
                    },
                    onBack = { navController.popBackStack() },
                    onContinue = { navController.navigate("location_city") }
                )
            }

            composable("location_city") {
                CitySelectorScreen(
                    country = editCountry,
                    selectedCity = editCity,
                    selectedDistrict = editDistrict,
                    onSelectCityDistrict = { city, district ->
                        editCity = city
                        editDistrict = district
                    },
                    onBack = { navController.popBackStack() },
                    onConfirm = {
                        vm.updateCountryAndCity(editCountry, editCity, editDistrict)
                        navController.popBackStack("location_country", inclusive = true)
                    }
                )
            }

            // ================= KITCHEN ROUTES =================
            composable("kitchen_onboarding") {
                KitchenOnboardingScreen(
                    existingKitchen = myKitchen,
                    userProfile = userProfile,
                    isBusy = isBusy,
                    onSaveKitchen = { existingId, name, desc, city, district, pickupArea, fee, imageUri ->
                        vm.saveKitchenProfile(
                            existingKitchenId = existingId,
                            name = name,
                            description = desc,
                            city = city,
                            district = district,
                            pickupArea = pickupArea,
                            deliveryFee = fee,
                            imageUri = imageUri
                        ) {
                            lastHandledRole = UserRole.KITCHEN
                            navController.navigate("kitchen_dashboard") {
                                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("kitchen_dashboard") {
                KitchenDashboardScreen(
                    kitchenState = myKitchenState,
                    ordersState = kitchenOrdersState,
                    userProfile = userProfile,
                    isAdminAccount = vm.isAdminAccount,
                    onSwitchToAdmin = { vm.switchRole(UserRole.ADMIN) },
                    onToggleOpen = { id, open -> vm.toggleKitchenOpen(id, open) },
                    onOpenOrderDetail = { id -> navController.navigate("kitchen_order_detail/$id") },
                    onOpenAddDish = { navController.navigate("kitchen_dish_editor") },
                    onOpenMenu = {
                        navController.navigate("kitchen_menu") {
                            popUpTo("kitchen_dashboard") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenSetup = { navController.navigate("kitchen_onboarding") },
                    onSwitchToCustomer = { vm.switchRole(UserRole.CUSTOMER) }
                )
            }

            composable("kitchen_menu") {
                KitchenMenuScreen(
                    dishesState = myDishesState,
                    currency = currency,
                    onAddDish = { navController.navigate("kitchen_dish_editor") },
                    onEditDish = { dishId -> navController.navigate("kitchen_dish_editor?dishId=$dishId") },
                    onToggleAvailable = { id, avail -> vm.toggleDishAvailability(id, avail) },
                    onDeleteDish = { id -> vm.deleteDish(id) }
                )
            }

            composable(
                route = "kitchen_dish_editor?dishId={dishId}",
                arguments = listOf(navArgument("dishId") {
                    type = NavType.StringType
                    defaultValue = ""
                })
            ) { entry ->
                val dishId = entry.arguments?.getString("dishId").orEmpty()
                val existingDish = (myDishesState as? UiState.Success)?.data.orEmpty()
                    .firstOrNull { it.id == dishId }
                AddEditDishScreen(
                    existingDish = existingDish,
                    kitchen = myKitchen,
                    currency = currency,
                    isBusy = isBusy,
                    onSave = { id, kitchen, name, desc, ingredients, allergens, cat, price, qty, portion, prep, avail, imgKey, imgUri ->
                        vm.saveDish(
                            existingDishId = id,
                            kitchen = kitchen,
                            name = name,
                            description = desc,
                            ingredients = ingredients,
                            allergens = allergens,
                            category = cat,
                            price = price,
                            availableQuantity = qty,
                            portionSize = portion,
                            prepMinutes = prep,
                            available = avail,
                            imageKey = imgKey,
                            imageUri = imgUri
                        ) {
                            navController.popBackStack()
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("kitchen_orders") {
                KitchenOrdersListScreen(
                    ordersState = kitchenOrdersState,
                    currency = currency,
                    onOpenOrderDetail = { id -> navController.navigate("kitchen_order_detail/$id") }
                )
            }

            composable(
                route = "kitchen_order_detail/{orderId}",
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { entry ->
                val orderId = entry.arguments?.getString("orderId").orEmpty()
                KitchenOrderDetailScreen(
                    orderId = orderId,
                    ordersState = kitchenOrdersState,
                    currency = currency,
                    isBusy = isBusy,
                    onAdvanceStatus = { order, nextStatus ->
                        vm.advanceOrderByKitchen(order, nextStatus)
                    },
                    onOpenChat = { id -> navController.navigate("order_chat/$id") },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("kitchen_earnings") {
                KitchenEarningsScreen(
                    kitchenState = myKitchenState,
                    ordersState = kitchenOrdersState,
                    payoutsState = payoutsState,
                    currency = currency,
                    onRequestPayout = { amount, method ->
                        vm.requestPayout(UserRole.KITCHEN, amount, method)
                    }
                )
            }

            // ================= COURIER ROUTES =================
            composable("courier_onboarding") {
                CourierOnboardingScreen(
                    existingProfile = courierProfile,
                    userProfile = userProfile,
                    isBusy = isBusy,
                    onSubmit = { fullName, vehicleType, workZone ->
                        vm.saveCourierRegistration(fullName, vehicleType, workZone) {
                            lastHandledRole = UserRole.COURIER
                            navController.navigate("courier_deliveries") {
                                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("courier_deliveries") {
                CourierDeliveriesScreen(
                    courierProfileState = courierProfileState,
                    openDeliveriesState = openDeliveriesState,
                    currency = currency,
                    isAdminAccount = vm.isAdminAccount,
                    onSwitchToAdmin = { vm.switchRole(UserRole.ADMIN) },
                    onToggleOnline = { online -> vm.toggleCourierOnline(online) },
                    onOpenDeliveryDetail = { id -> navController.navigate("courier_delivery_detail/$id") },
                    onOpenSetup = { navController.navigate("courier_onboarding") },
                    onSwitchToCustomer = { vm.switchRole(UserRole.CUSTOMER) }
                )
            }

            composable(
                route = "courier_delivery_detail/{orderId}",
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { entry ->
                val orderId = entry.arguments?.getString("orderId").orEmpty()
                CourierDeliveryDetailScreen(
                    orderId = orderId,
                    openDeliveriesState = openDeliveriesState,
                    currency = currency,
                    isBusy = isBusy,
                    onAcceptDelivery = { id ->
                        vm.claimDelivery(id) {
                            navController.navigate("courier_trip") {
                                popUpTo("courier_deliveries") { saveState = true }
                                launchSingleTop = true
                            }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("courier_trip") {
                CourierActiveTripScreen(
                    courierOrdersState = courierOrdersState,
                    currency = currency,
                    isBusy = isBusy,
                    onUpdateProgress = { order, nextStatus, progress ->
                        vm.updateTripProgress(order, nextStatus, progress)
                    },
                    onOpenChat = { id -> navController.navigate("order_chat/$id") }
                )
            }

            composable("courier_wallet") {
                CourierWalletScreen(
                    courierProfileState = courierProfileState,
                    courierOrdersState = courierOrdersState,
                    payoutsState = payoutsState,
                    currency = currency,
                    onRequestPayout = { amount, method ->
                        vm.requestPayout(UserRole.COURIER, amount, method)
                    }
                )
            }

            composable("courier_profile") {
                CourierProfileScreen(
                    courierProfileState = courierProfileState,
                    isAdminAccount = vm.isAdminAccount,
                    onSwitchToAdmin = { vm.switchRole(UserRole.ADMIN) },
                    onEditCourier = { navController.navigate("courier_onboarding") },
                    onSwitchToCustomer = { vm.switchRole(UserRole.CUSTOMER) }
                )
            }

            // ================= ADMIN ROUTES =================
            composable("admin_overview") {
                AdminOverviewScreen(
                    adminEmail = userProfile.email.ifBlank { SofraConfig.ADMIN_EMAIL },
                    currency = currency,
                    usersState = adminUsersState,
                    kitchensState = adminKitchensState,
                    dishesState = adminDishesState,
                    ordersState = adminOrdersState,
                    couriersState = adminCouriersState,
                    payoutsState = adminPayoutsState,
                    reviewsState = adminReviewsState,
                    onSwitchRole = { role -> vm.switchRole(role) },
                    onOpenOrderDetail = { id -> navController.navigate("admin_order_detail/$id") },
                    onOpenPartnersTab = {
                        navController.navigate("admin_partners") {
                            popUpTo("admin_overview") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenFinanceTab = {
                        navController.navigate("admin_finance") {
                            popUpTo("admin_overview") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onVerifyKitchen = { id, verified -> vm.adminToggleKitchenVerified(id, verified) },
                    onVerifyCourier = { id, verified -> vm.adminToggleCourierVerified(id, verified) },
                    onApprovePayout = { id, status -> vm.adminUpdatePayoutStatus(id, status) },
                    onSeedStarterData = { vm.seedStarterNeighborhood() }
                )
            }

            composable("admin_operations") {
                AdminOperationsScreen(
                    ordersState = adminOrdersState,
                    currency = currency,
                    onOpenOrderDetail = { id -> navController.navigate("admin_order_detail/$id") }
                )
            }

            composable(
                route = "admin_order_detail/{orderId}",
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { entry ->
                val orderId = entry.arguments?.getString("orderId").orEmpty()
                AdminOrderDetailScreen(
                    orderId = orderId,
                    ordersState = adminOrdersState,
                    currency = currency,
                    isBusy = isBusy,
                    onUpdateOrderStatus = { id, status, dispatchOpen ->
                        vm.adminUpdateOrderStatus(id, status, dispatchOpen)
                    },
                    onOpenChat = { id -> navController.navigate("order_chat/$id") },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("admin_partners") {
                AdminPartnersScreen(
                    currency = currency,
                    currentAdminUid = vm.currentUserId,
                    kitchensState = adminKitchensState,
                    dishesState = adminDishesState,
                    couriersState = adminCouriersState,
                    usersState = adminUsersState,
                    onVerifyKitchen = { id, verified -> vm.adminToggleKitchenVerified(id, verified) },
                    onToggleKitchenStatus = { id, active, open -> vm.adminToggleKitchenStatus(id, active, open) },
                    onDeleteKitchen = { id -> vm.adminDeleteKitchen(id) },
                    onToggleDishAvailable = { id, avail -> vm.toggleDishAvailability(id, avail) },
                    onDeleteDish = { id -> vm.deleteDish(id) },
                    onVerifyCourier = { id, verified -> vm.adminToggleCourierVerified(id, verified) },
                    onToggleCourierOnline = { id, online -> vm.adminToggleCourierOnline(id, online) },
                    onSettleCourierCod = { id -> vm.adminSettleCourierCod(id) },
                    onDeleteUser = { id -> vm.adminDeleteUser(id) }
                )
            }

            composable("admin_finance") {
                AdminFinanceScreen(
                    currency = currency,
                    payoutsState = adminPayoutsState,
                    reviewsState = adminReviewsState,
                    onUpdatePayoutStatus = { id, status -> vm.adminUpdatePayoutStatus(id, status) },
                    onToggleReviewPublished = { id, pub -> vm.adminToggleReviewPublished(id, pub) },
                    onDeleteReview = { id -> vm.adminDeleteReview(id) }
                )
            }

            // ================= SHARED ORDER CHAT =================
            composable(
                route = "order_chat/{orderId}",
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { entry ->
                val orderId = entry.arguments?.getString("orderId").orEmpty()
                DisposableEffect(orderId) {
                    vm.setActiveChatOrder(orderId)
                    onDispose { vm.setActiveChatOrder(null) }
                }

                val allOrders = (customerOrdersState as? UiState.Success)?.data.orEmpty() +
                    (kitchenOrdersState as? UiState.Success)?.data.orEmpty() +
                    (courierOrdersState as? UiState.Success)?.data.orEmpty() +
                    (adminOrdersState as? UiState.Success)?.data.orEmpty()
                val order = allOrders.firstOrNull { it.id == orderId }

                OrderChatScreen(
                    order = order,
                    currentUserId = vm.currentUserId,
                    messagesState = chatMessagesState,
                    onSendMessage = { targetOrder, text ->
                        vm.sendChatMessage(targetOrder, text)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
