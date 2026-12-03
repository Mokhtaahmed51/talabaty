package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.SofraRepository
import com.example.data.model.ArabCountry
import com.example.data.model.CartItem
import com.example.data.model.CourierProfile
import com.example.data.model.Dish
import com.example.data.model.DishCategory
import com.example.data.model.FavoriteKitchen
import com.example.data.model.Kitchen
import com.example.data.model.KitchenReview
import com.example.data.model.OrderItemLine
import com.example.data.model.OrderMessage
import com.example.data.model.OrderStatus
import com.example.data.model.PayoutRequest
import com.example.data.model.SofraConfig
import com.example.data.model.SofraGeography
import com.example.data.model.SofraOrder
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VehicleType
import com.example.ui.state.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingDraft(
    val country: ArabCountry = SofraGeography.countries.first(),
    val city: String = "القاهرة",
    val district: String = "المعادي",
    val role: UserRole = UserRole.CUSTOMER,
    val phone: String = ""
)

data class CartState(
    val kitchen: Kitchen? = null,
    val items: List<CartItem> = emptyList(),
    val promoCode: String = "",
    val promoApplied: Boolean = false,
    val fulfillmentType: String = "delivery",
    val paymentMethod: String = "cash",
    val courierNote: String = ""
) {
    val itemCount: Int get() = items.sumOf { it.quantity }
    val subtotal: Double get() = items.sumOf { it.dish.price * it.quantity }
    val deliveryFee: Double
        get() = if (items.isEmpty() || fulfillmentType == "pickup") 0.0 else (kitchen?.deliveryFee ?: 30.0)
    val serviceFee: Double
        get() = if (items.isEmpty()) 0.0 else (subtotal * 0.025).coerceIn(3.0, 25.0)
    val discount: Double
        get() = if (!promoApplied || items.isEmpty()) 0.0 else when (promoCode.trim().uppercase()) {
            "SOFRA10" -> (subtotal * 0.10)
            "SOFRA20" -> 20.0.coerceAtMost(subtotal)
            else -> 0.0
        }
    val total: Double
        get() = (subtotal + deliveryFee + serviceFee - discount).coerceAtLeast(0.0)
}

@OptIn(ExperimentalCoroutinesApi::class)
class SofraViewModel(
    private val repository: SofraRepository,
    val currentUserId: String,
    private val authDisplayName: String,
    private val authEmail: String,
    initialDraft: OnboardingDraft
) : ViewModel() {

    private companion object {
        const val TAG = "SofraVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "حدث خطأ أثناء تحميل $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiState("الملف الشخصي")

    val favoritesState: StateFlow<UiState<List<FavoriteKitchen>>> =
        repository.observeFavorites(currentUserId).toUiState("المفضلة")

    val activeKitchensState: StateFlow<UiState<List<Kitchen>>> =
        repository.observeActiveKitchens(currentUserId).toUiState("المطابخ")

    val myKitchenState: StateFlow<UiState<Kitchen?>> =
        repository.observeMyKitchen(currentUserId).toUiState("مطبخي")

    val availableDishesState: StateFlow<UiState<List<Dish>>> =
        repository.observeAvailableDishes(currentUserId).toUiState("الأكلات")

    val myDishesState: StateFlow<UiState<List<Dish>>> =
        repository.observeMyDishes(currentUserId).toUiState("قائمة أكلاتي")

    val customerOrdersState: StateFlow<UiState<List<SofraOrder>>> =
        repository.observeCustomerOrders(currentUserId).toUiState("طلباتي")

    val kitchenOrdersState: StateFlow<UiState<List<SofraOrder>>> =
        repository.observeKitchenOrders(currentUserId).toUiState("طلبات المتجر")

    val openDeliveriesState: StateFlow<UiState<List<SofraOrder>>> =
        repository.observeOpenDeliveries(currentUserId).toUiState("التوصيلات المتاحة")

    val courierOrdersState: StateFlow<UiState<List<SofraOrder>>> =
        repository.observeCourierOrders(currentUserId).toUiState("رحلات التوصيل")

    val courierProfileState: StateFlow<UiState<CourierProfile?>> =
        repository.observeCourierProfile(currentUserId).toUiState("حساب المندوب")

    val reviewsState: StateFlow<UiState<List<KitchenReview>>> =
        repository.observePublishedReviews(currentUserId).toUiState("التقييمات")

    val payoutsState: StateFlow<UiState<List<PayoutRequest>>> =
        repository.observeMyPayouts(currentUserId).toUiState("السحوبات")

    val isAdminAccount: Boolean = SofraConfig.isAdminEmail(authEmail)

    val adminUsersState: StateFlow<UiState<List<UserProfile>>> =
        if (isAdminAccount) repository.observeAllUsersAsAdmin(currentUserId).toUiState("المستخدمين")
        else MutableStateFlow(UiState.Success(emptyList()))

    val adminKitchensState: StateFlow<UiState<List<Kitchen>>> =
        if (isAdminAccount) repository.observeAllKitchensAsAdmin(currentUserId).toUiState("كل المطابخ")
        else MutableStateFlow(UiState.Success(emptyList()))

    val adminDishesState: StateFlow<UiState<List<Dish>>> =
        if (isAdminAccount) repository.observeAllDishesAsAdmin(currentUserId).toUiState("كل الأكلات")
        else MutableStateFlow(UiState.Success(emptyList()))

    val adminOrdersState: StateFlow<UiState<List<SofraOrder>>> =
        if (isAdminAccount) repository.observeAllOrdersAsAdmin(currentUserId).toUiState("كل الطلبات")
        else MutableStateFlow(UiState.Success(emptyList()))

    val adminCouriersState: StateFlow<UiState<List<CourierProfile>>> =
        if (isAdminAccount) repository.observeAllCouriersAsAdmin(currentUserId).toUiState("كل المناديب")
        else MutableStateFlow(UiState.Success(emptyList()))

    val adminReviewsState: StateFlow<UiState<List<KitchenReview>>> =
        if (isAdminAccount) repository.observeAllReviewsAsAdmin(currentUserId).toUiState("كل التقييمات")
        else MutableStateFlow(UiState.Success(emptyList()))

    val adminPayoutsState: StateFlow<UiState<List<PayoutRequest>>> =
        if (isAdminAccount) repository.observeAllPayoutsAsAdmin(currentUserId).toUiState("كل السحوبات")
        else MutableStateFlow(UiState.Success(emptyList()))

    private val _activeChatOrderId = MutableStateFlow<String?>(null)
    val chatMessagesState: StateFlow<UiState<List<OrderMessage>>> =
        _activeChatOrderId.flatMapLatest { orderId ->
            if (orderId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repository.observeOrderMessages(orderId, currentUserId, isAdmin = isAdminAccount)
            }
        }.toUiState("المحادثة")

    private val _cart = MutableStateFlow(CartState())
    val cart: StateFlow<CartState> = _cart.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private var profileInitialized = false
    private var adminSessionDefaulted = false

    init {
        viewModelScope.launch {
            userProfileState.collect { state ->
                if (!profileInitialized && state is UiState.Success && state.data == null) {
                    profileInitialized = true
                    adminSessionDefaulted = true
                    val startRole = if (isAdminAccount) UserRole.ADMIN else initialDraft.role
                    repository.saveUserProfile(
                        name = authDisplayName.ifBlank { if (isAdminAccount) "مدير سفرة" else "سارة أحمد" },
                        email = authEmail,
                        phone = initialDraft.phone,
                        countryCode = initialDraft.country.code,
                        countryName = initialDraft.country.nameAr,
                        currencyCode = initialDraft.country.currencyAr,
                        city = initialDraft.city,
                        district = initialDraft.district,
                        address = "15 شارع 9، الدور الثاني، ${initialDraft.district}",
                        activeRole = startRole,
                        onboardingDone = true
                    )
                } else if (state is UiState.Success && state.data != null) {
                    profileInitialized = true
                    if (isAdminAccount && !adminSessionDefaulted) {
                        adminSessionDefaulted = true
                        if (state.data.activeRole != UserRole.ADMIN.key) {
                            repository.updateActiveRole(UserRole.ADMIN)
                        }
                    }
                }
            }
        }
    }

    fun setActiveChatOrder(orderId: String?) {
        _activeChatOrderId.value = orderId
    }

    fun notifyMessage(msg: String) {
        _toastMessage.tryEmit(msg)
    }

    // --- Cart Operations ---

    fun addToCart(dish: Dish, kitchen: Kitchen, quantity: Int = 1, notes: String = "") {
        _cart.update { current ->
            val resetForDifferentKitchen = current.kitchen != null && current.kitchen.id != kitchen.id
            val baseItems = if (resetForDifferentKitchen) emptyList() else current.items
            val existingIdx = baseItems.indexOfFirst { it.dish.id == dish.id && it.notes == notes }
            val updatedItems = if (existingIdx >= 0) {
                baseItems.mapIndexed { idx, item ->
                    if (idx == existingIdx) item.copy(quantity = (item.quantity + quantity).coerceAtMost(20))
                    else item
                }
            } else {
                baseItems + CartItem(dish = dish, quantity = quantity.coerceIn(1, 20), notes = notes)
            }
            if (resetForDifferentKitchen) {
                notifyMessage("تم تحديث السلة لتشمل طلبات من ${kitchen.name}")
            } else {
                notifyMessage("تمت إضافة ${dish.name} إلى السلة")
            }
            current.copy(kitchen = kitchen, items = updatedItems)
        }
    }

    fun updateCartItemQuantity(dishId: String, notes: String, delta: Int) {
        _cart.update { current ->
            val updated = current.items.mapNotNull { item ->
                if (item.dish.id == dishId && item.notes == notes) {
                    val nextQty = item.quantity + delta
                    if (nextQty <= 0) null else item.copy(quantity = nextQty.coerceAtMost(20))
                } else item
            }
            current.copy(
                kitchen = if (updated.isEmpty()) null else current.kitchen,
                items = updated
            )
        }
    }

    fun applyPromoCode(code: String) {
        val clean = code.trim().uppercase()
        if (clean == "SOFRA10" || clean == "SOFRA20") {
            _cart.update { it.copy(promoCode = clean, promoApplied = true) }
            notifyMessage("تم تفعيل كود الخصم $clean")
        } else {
            _cart.update { it.copy(promoCode = clean, promoApplied = false) }
            notifyMessage("كود الخصم غير صالح (جرب SOFRA10 أو SOFRA20)")
        }
    }

    fun setCheckoutFulfillment(type: String) {
        _cart.update { it.copy(fulfillmentType = type) }
    }

    fun setCheckoutPayment(method: String) {
        _cart.update { it.copy(paymentMethod = method) }
    }

    fun setCourierNote(note: String) {
        _cart.update { it.copy(courierNote = note) }
    }

    fun clearCart() {
        _cart.value = CartState()
    }

    // --- Profile & Role ---

    fun switchRole(role: UserRole) {
        if (role == UserRole.ADMIN && !isAdminAccount) return
        viewModelScope.launch {
            _isBusy.value = true
            val profile = (userProfileState.value as? UiState.Success)?.data
            if (isAdminAccount) {
                when (role) {
                    UserRole.KITCHEN -> {
                        if ((myKitchenState.value as? UiState.Success)?.data == null) {
                            repository.ensureAdminKitchenExists(
                                ownerName = profile?.name ?: authDisplayName,
                                countryCode = profile?.countryCode ?: "EG",
                                city = profile?.city ?: "القاهرة",
                                district = profile?.district ?: "المعادي"
                            )
                        }
                    }
                    UserRole.COURIER -> {
                        if ((courierProfileState.value as? UiState.Success)?.data == null) {
                            val city = profile?.city?.ifBlank { "القاهرة" } ?: "القاهرة"
                            val district = profile?.district?.ifBlank { "المعادي" } ?: "المعادي"
                            repository.ensureAdminCourierExists(
                                fullName = profile?.name ?: authDisplayName,
                                workZone = "$district، $city"
                            )
                        }
                    }
                    else -> Unit
                }
            }
            val res = repository.updateActiveRole(role)
            _isBusy.value = false
            res.onSuccess {
                val label = when (role) {
                    UserRole.ADMIN -> "لوحة تحكم الأدمن"
                    UserRole.CUSTOMER -> "وضع الزبون"
                    UserRole.KITCHEN -> "وضع صاحب المطعم"
                    UserRole.COURIER -> "وضع موصل الطلبات"
                }
                notifyMessage("تم الدخول إلى $label")
            }.onFailure { notifyMessage(it.localizedMessage ?: "تعذر تغيير الدور") }
        }
    }

    fun updateCountryAndCity(country: ArabCountry, city: String, district: String) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveUserProfile(
                name = profile.name,
                email = profile.email,
                phone = profile.phone,
                countryCode = country.code,
                countryName = country.nameAr,
                currencyCode = country.currencyAr,
                city = city,
                district = district,
                address = profile.address,
                activeRole = UserRole.fromKey(profile.activeRole),
                onboardingDone = true
            )
            _isBusy.value = false
            res.onSuccess { notifyMessage("تم تحديث الموقع إلى $district، $city") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر التحديث") }
        }
    }

    fun updateAddress(city: String, district: String, address: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateUserAddress(city, district, address)
            _isBusy.value = false
            res.onSuccess { notifyMessage("تم حفظ عنوان التوصيل") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر حفظ العنوان") }
        }
    }

    fun updateProfileDetails(name: String, phone: String) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveUserProfile(
                name = name,
                email = profile.email,
                phone = phone,
                countryCode = profile.countryCode,
                countryName = profile.countryName,
                currencyCode = profile.currencyCode,
                city = profile.city,
                district = profile.district,
                address = profile.address,
                activeRole = UserRole.fromKey(profile.activeRole),
                onboardingDone = true
            )
            _isBusy.value = false
            res.onSuccess { notifyMessage("تم تحديث بياناتك") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر التحديث") }
        }
    }

    fun toggleFavorite(kitchen: Kitchen, isFav: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(kitchen, isFav)
                .onSuccess {
                    notifyMessage(if (isFav) "تمت الإزالة من المفضلة" else "تمت الإضافة إلى المفضلة")
                }
        }
    }

    // --- Ordering ---

    fun placeCurrentOrder(deliveryAddress: String, onOrderPlaced: (String) -> Unit) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: UserProfile(
            userId = currentUserId,
            name = authDisplayName.ifBlank { "عميل سفرة" }
        )
        val cartSnap = _cart.value
        val kitchen = cartSnap.kitchen ?: return
        if (cartSnap.items.isEmpty()) return

        viewModelScope.launch {
            _isBusy.value = true
            val lines = cartSnap.items.map {
                OrderItemLine(
                    dishId = it.dish.id,
                    name = it.dish.name,
                    price = it.dish.price,
                    quantity = it.quantity.toLong(),
                    notes = it.notes
                )
            }
            val res = repository.placeOrder(
                customer = profile,
                kitchen = kitchen,
                items = lines,
                deliveryAddress = deliveryAddress,
                paymentMethod = cartSnap.paymentMethod,
                fulfillmentType = cartSnap.fulfillmentType,
                promoCode = if (cartSnap.promoApplied) cartSnap.promoCode else null,
                subtotal = cartSnap.subtotal,
                deliveryFee = cartSnap.deliveryFee,
                serviceFee = cartSnap.serviceFee,
                discount = cartSnap.discount,
                total = cartSnap.total,
                courierNote = cartSnap.courierNote
            )
            _isBusy.value = false
            res.onSuccess { orderId ->
                clearCart()
                notifyMessage("تم إرسال طلبك للمطبخ بنجاح!")
                onOrderPlaced(orderId)
            }.onFailure {
                notifyMessage(it.localizedMessage ?: "تعذر إرسال الطلب")
            }
        }
    }

    fun reorderPastOrder(order: SofraOrder, kitchens: List<Kitchen>, dishes: List<Dish>, onReady: () -> Unit) {
        val kitchen = kitchens.firstOrNull { it.id == order.kitchenId }
        if (kitchen == null) {
            notifyMessage("المطبخ غير متاح حالياً")
            return
        }
        val lines = order.parsedItems()
        val matched = lines.mapNotNull { line ->
            val dish = dishes.firstOrNull { it.id == line.dishId }
                ?: Dish(
                    id = line.dishId.ifBlank { "item_${line.name.hashCode()}" },
                    kitchenId = kitchen.id,
                    kitchenName = kitchen.name,
                    ownerId = kitchen.ownerId,
                    name = line.name,
                    description = "إعادة طلب من ${kitchen.name}",
                    price = line.price,
                    available = true
                )
            CartItem(dish = dish, quantity = line.quantity.toInt().coerceAtLeast(1), notes = line.notes)
        }
        if (matched.isNotEmpty()) {
            _cart.value = CartState(kitchen = kitchen, items = matched)
            notifyMessage("تمت إضافة الطلب السابق إلى السلة")
            onReady()
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.cancelOrderByCustomer(orderId)
                .onSuccess { notifyMessage("تم إلغاء الطلب") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر إلغاء الطلب") }
            _isBusy.value = false
        }
    }

    fun switchOrderToSelfPickup(order: SofraOrder) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.switchOrderToSelfPickup(order)
                .onSuccess { notifyMessage("تم تحويل الطلب إلى استلام من المطبخ") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر التحويل للاستلام") }
            _isBusy.value = false
        }
    }

    fun submitReview(order: SofraOrder, rating: Int, comment: String) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        val author = profile?.name?.ifBlank { authDisplayName } ?: authDisplayName.ifBlank { "عميل سفرة" }
        viewModelScope.launch {
            _isBusy.value = true
            repository.submitKitchenReview(order, author, rating, comment)
                .onSuccess { notifyMessage("شكراً لتقييمك!") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر إرسال التقييم") }
            _isBusy.value = false
        }
    }

    fun sendChatMessage(order: SofraOrder, text: String) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        val senderName = profile?.name?.ifBlank { authDisplayName } ?: authDisplayName.ifBlank { "مستخدم سفرة" }
        val role = UserRole.fromKey(profile?.activeRole)
        viewModelScope.launch {
            repository.sendOrderMessage(order, senderName, role, text)
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر إرسال الرسالة") }
        }
    }

    // --- Kitchen Owner Actions ---

    fun saveKitchenProfile(
        existingKitchenId: String?,
        name: String,
        description: String,
        city: String,
        district: String,
        pickupArea: String,
        deliveryFee: Double,
        imageUri: String?,
        onDone: () -> Unit
    ) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        val countryCode = profile?.countryCode ?: "EG"
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createOrUpdateKitchen(
                existingKitchenId = existingKitchenId,
                name = name,
                description = description,
                countryCode = countryCode,
                city = city,
                district = district,
                pickupArea = pickupArea,
                deliveryFee = deliveryFee,
                imageUri = imageUri
            )
            if (res.isSuccess) {
                repository.updateActiveRole(UserRole.KITCHEN)
                notifyMessage("تم حفظ بيانات مطبخك بنجاح!")
                onDone()
            } else {
                notifyMessage(res.exceptionOrNull()?.localizedMessage ?: "تعذر حفظ المطبخ")
            }
            _isBusy.value = false
        }
    }

    fun toggleKitchenOpen(kitchenId: String, open: Boolean) {
        viewModelScope.launch {
            repository.toggleKitchenOpen(kitchenId, open)
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر تحديث حالة المتجر") }
        }
    }

    fun saveDish(
        existingDishId: String?,
        kitchen: Kitchen,
        name: String,
        description: String,
        ingredients: String,
        allergens: String,
        category: DishCategory,
        price: Double,
        availableQuantity: Long,
        portionSize: String,
        prepMinutes: Long,
        available: Boolean,
        imageKey: String,
        imageUri: String?,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveDish(
                existingDishId = existingDishId,
                kitchen = kitchen,
                name = name,
                description = description,
                ingredients = ingredients,
                allergens = allergens,
                category = category,
                price = price,
                availableQuantity = availableQuantity,
                portionSize = portionSize,
                prepMinutes = prepMinutes,
                available = available,
                imageKey = imageKey,
                imageUri = imageUri
            )
            _isBusy.value = false
            res.onSuccess {
                notifyMessage("تم حفظ الأكلة ونشرها بنجاح")
                onDone()
            }.onFailure {
                notifyMessage(it.localizedMessage ?: "تعذر حفظ الأكلة")
            }
        }
    }

    fun toggleDishAvailability(dishId: String, available: Boolean) {
        viewModelScope.launch {
            repository.toggleDishAvailability(dishId, available)
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر تحديث توفر الأكلة") }
        }
    }

    fun deleteDish(dishId: String) {
        viewModelScope.launch {
            repository.deleteDish(dishId)
                .onSuccess { notifyMessage("تم حذف الأكلة") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر حذف الأكلة") }
        }
    }

    fun advanceOrderByKitchen(order: SofraOrder, nextStatus: OrderStatus) {
        viewModelScope.launch {
            _isBusy.value = true
            val shouldOpenDispatch = order.fulfillmentType == "delivery" &&
                order.courierId.isNullOrBlank() &&
                (nextStatus == OrderStatus.ACCEPTED || nextStatus == OrderStatus.PREPARING || nextStatus == OrderStatus.READY)
            repository.updateOrderStatusByKitchen(order, nextStatus, shouldOpenDispatch)
                .onSuccess { notifyMessage("تم تحديث حالة الطلب: ${nextStatus.labelAr}") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر تحديث الطلب") }
            _isBusy.value = false
        }
    }

    // --- Courier Actions ---

    fun saveCourierRegistration(
        fullName: String,
        vehicleType: VehicleType,
        workZone: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveCourierProfile(fullName, vehicleType, workZone)
            if (res.isSuccess) {
                repository.updateActiveRole(UserRole.COURIER)
                notifyMessage("أهلاً بك كابتن! حساب المندوب جاهز الآن")
                onDone()
            } else {
                notifyMessage(res.exceptionOrNull()?.localizedMessage ?: "تعذر التسجيل")
            }
            _isBusy.value = false
        }
    }

    fun toggleCourierOnline(online: Boolean) {
        viewModelScope.launch {
            repository.toggleCourierOnline(online)
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر تحديث حالة التوفر") }
        }
    }

    fun claimDelivery(orderId: String, onClaimed: () -> Unit) {
        val courier = (courierProfileState.value as? UiState.Success)?.data
        val user = (userProfileState.value as? UiState.Success)?.data
        val name = courier?.fullName?.ifBlank { user?.name } ?: authDisplayName.ifBlank { "أحمد علي" }
        val phone = user?.phone ?: ""
        viewModelScope.launch {
            _isBusy.value = true
            repository.claimDeliveryByCourier(orderId, name, phone)
                .onSuccess {
                    notifyMessage("تم قبول التوصيلة! توجه إلى المطبخ للاستلام")
                    onClaimed()
                }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر قبول التوصيلة") }
            _isBusy.value = false
        }
    }

    fun updateTripProgress(order: SofraOrder, nextStatus: OrderStatus, progress: Double) {
        val courier = (courierProfileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateDeliveryProgressByCourier(order, nextStatus, progress, courier)
                .onSuccess {
                    val msg = if (nextStatus == OrderStatus.DELIVERED) "تم تسليم الطلب وإضافة الأجر لمحفظتك" else "تم تأكيد استلام الطلب من المطبخ"
                    notifyMessage(msg)
                }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر تحديث الرحلة") }
            _isBusy.value = false
        }
    }

    fun requestPayout(role: UserRole, amount: Double, method: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.requestPayout(role, amount, method)
                .onSuccess { notifyMessage("تم إرسال طلب سحب الأرباح بنجاح") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر طلب السحب") }
            _isBusy.value = false
        }
    }

    fun seedStarterNeighborhood() {
        val profile = (userProfileState.value as? UiState.Success)?.data
        val city = profile?.city?.ifBlank { "القاهرة" } ?: "القاهرة"
        val district = profile?.district?.ifBlank { "المعادي" } ?: "المعادي"
        val country = profile?.countryCode ?: "EG"
        viewModelScope.launch {
            _isBusy.value = true
            repository.seedStarterCatalog(city, district, country)
                .onSuccess { notifyMessage("تمت إضافة مطابخ الحي وأكلاتها الحقيقية بنجاح!") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر إضافة البيانات") }
            _isBusy.value = false
        }
    }

    // --- Admin Actions ---

    fun adminToggleKitchenVerified(kitchenId: String, verified: Boolean) {
        if (!isAdminAccount) return
        viewModelScope.launch {
            repository.adminSetKitchenVerified(kitchenId, verified)
                .onSuccess { notifyMessage(if (verified) "تم توثيق المطبخ بنجاح" else "تم إلغاء توثيق المطبخ") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر تحديث التوثيق") }
        }
    }

    fun adminToggleKitchenStatus(kitchenId: String, active: Boolean, open: Boolean) {
        if (!isAdminAccount) return
        viewModelScope.launch {
            repository.adminSetKitchenStatus(kitchenId, if (active) "active" else "paused", open)
                .onSuccess { notifyMessage(if (active) "تم تفعيل المطبخ" else "تم إيقاف المطبخ مؤقتاً") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر تحديث حالة المطبخ") }
        }
    }

    fun adminDeleteKitchen(kitchenId: String) {
        if (!isAdminAccount) return
        viewModelScope.launch {
            repository.adminDeleteKitchen(kitchenId)
                .onSuccess { notifyMessage("تم حذف المطبخ") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر حذف المطبخ") }
        }
    }

    fun adminToggleCourierVerified(courierId: String, verified: Boolean) {
        if (!isAdminAccount) return
        viewModelScope.launch {
            repository.adminSetCourierVerified(courierId, verified)
                .onSuccess { notifyMessage(if (verified) "تم توثيق المندوب" else "تم إلغاء توثيق المندوب") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر تحديث حالة المندوب") }
        }
    }

    fun adminToggleCourierOnline(courierId: String, online: Boolean) {
        if (!isAdminAccount) return
        viewModelScope.launch {
            repository.adminSetCourierOnline(courierId, online)
                .onSuccess { notifyMessage(if (online) "تم تفعيل اتصال المندوب" else "تم إيقاف اتصال المندوب") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر تحديث اتصال المندوب") }
        }
    }

    fun adminSettleCourierCod(courierId: String) {
        if (!isAdminAccount) return
        viewModelScope.launch {
            repository.adminSettleCourierCod(courierId)
                .onSuccess { notifyMessage("تمت تسوية التحصيل النقدي للمندوب") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر تسوية الحساب") }
        }
    }

    fun adminUpdateOrderStatus(orderId: String, nextStatus: OrderStatus, dispatchOpen: Boolean) {
        if (!isAdminAccount) return
        val progress = when (nextStatus) {
            OrderStatus.PENDING -> 0.1
            OrderStatus.ACCEPTED -> 0.25
            OrderStatus.PREPARING -> 0.45
            OrderStatus.READY -> 0.6
            OrderStatus.PICKED_UP -> 0.78
            OrderStatus.DELIVERED -> 1.0
            OrderStatus.CANCELLED -> 0.0
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminUpdateOrderStatus(orderId, nextStatus, dispatchOpen, progress)
                .onSuccess { notifyMessage("تم تحديث الطلب إدارياً: ${nextStatus.labelAr}") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر تحديث الطلب") }
            _isBusy.value = false
        }
    }

    fun adminUpdatePayoutStatus(payoutId: String, status: String) {
        if (!isAdminAccount) return
        viewModelScope.launch {
            repository.adminUpdatePayoutStatus(payoutId, status)
                .onSuccess {
                    notifyMessage(if (status == "completed") "تم اعتماد وصرف السحب" else "تم رفض طلب السحب")
                }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر تحديث طلب السحب") }
        }
    }

    fun adminToggleReviewPublished(reviewId: String, published: Boolean) {
        if (!isAdminAccount) return
        viewModelScope.launch {
            repository.adminSetReviewPublished(reviewId, published)
                .onSuccess { notifyMessage(if (published) "تم نشر التقييم" else "تم إخفاء التقييم") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر تحديث التقييم") }
        }
    }

    fun adminDeleteReview(reviewId: String) {
        if (!isAdminAccount) return
        viewModelScope.launch {
            repository.adminDeleteReview(reviewId)
                .onSuccess { notifyMessage("تم حذف التقييم") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر حذف التقييم") }
        }
    }

    fun adminDeleteUser(userId: String) {
        if (!isAdminAccount || userId == currentUserId) return
        viewModelScope.launch {
            repository.adminDeleteUser(userId)
                .onSuccess { notifyMessage("تم حذف حساب المستخدم من القائمة") }
                .onFailure { notifyMessage(it.localizedMessage ?: "تعذر حذف المستخدم") }
        }
    }
}
