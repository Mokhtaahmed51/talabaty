package com.example.data.firebase

import android.content.Context
import com.example.R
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
import com.example.data.model.SofraOrder
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VehicleType
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class SofraRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب جوجل أولاً.")

    private fun <T> Flow<T>.logFirestoreErrors(
        uid: String,
        op: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    // --- Real-time Observers ---

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    fun observeFavorites(uid: String): Flow<List<FavoriteKitchen>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$uid/favorites"
        emitAll(
            db.collection("users").document(uid).collection("favorites")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FavoriteKitchen::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeActiveKitchens(uid: String): Flow<List<Kitchen>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "kitchens"
        emitAll(
            db.collection("kitchens")
                .whereEqualTo("status", "active")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Kitchen::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.rating }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeMyKitchen(uid: String): Flow<Kitchen?> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "kitchens"
        emitAll(
            db.collection("kitchens")
                .whereEqualTo("ownerId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Kitchen::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .firstOrNull()
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeAvailableDishes(uid: String): Flow<List<Dish>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "dishes"
        emitAll(
            db.collection("dishes")
                .whereEqualTo("available", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Dish::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeMyDishes(uid: String): Flow<List<Dish>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "dishes"
        emitAll(
            db.collection("dishes")
                .whereEqualTo("ownerId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Dish::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeCustomerOrders(uid: String): Flow<List<SofraOrder>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "orders"
        emitAll(
            db.collection("orders")
                .whereEqualTo("customerId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SofraOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeKitchenOrders(uid: String): Flow<List<SofraOrder>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "orders"
        emitAll(
            db.collection("orders")
                .whereEqualTo("kitchenOwnerId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SofraOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeOpenDeliveries(uid: String): Flow<List<SofraOrder>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "orders"
        emitAll(
            db.collection("orders")
                .whereEqualTo("dispatchOpen", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SofraOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeCourierOrders(uid: String): Flow<List<SofraOrder>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "orders"
        emitAll(
            db.collection("orders")
                .whereEqualTo("courierId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SofraOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeCourierProfile(uid: String): Flow<CourierProfile?> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "couriers/$uid"
        emitAll(
            db.collection("couriers").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(CourierProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    fun observeOrderMessages(orderId: String, uid: String, isAdmin: Boolean = false): Flow<List<OrderMessage>> = flow {
        require(orderId.isNotBlank()) { "Order ID must not be blank" }
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "orders/$orderId/messages"
        val query = if (isAdmin) {
            db.collection("orders").document(orderId).collection("messages")
        } else {
            db.collection("orders").document(orderId).collection("messages")
                .whereArrayContains("participantUids", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(OrderMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observePublishedReviews(uid: String): Flow<List<KitchenReview>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "reviews"
        emitAll(
            db.collection("reviews")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(KitchenReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeMyPayouts(uid: String): Flow<List<PayoutRequest>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "payouts"
        emitAll(
            db.collection("payouts")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PayoutRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    // --- User Profile Mutations ---

    suspend fun saveUserProfile(
        name: String,
        email: String,
        phone: String,
        countryCode: String,
        countryName: String,
        currencyCode: String,
        city: String,
        district: String,
        address: String,
        activeRole: UserRole,
        onboardingDone: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val path = "users/$uid"
        return try {
            val safeName = name.trim().ifBlank { "مستخدم سفرة" }.take(80)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mapOf(
                    "name" to safeName,
                    "email" to email.trim().take(120),
                    "phone" to phone.trim().take(30),
                    "countryCode" to countryCode.take(8),
                    "countryName" to countryName.take(40),
                    "currencyCode" to currencyCode.take(12),
                    "city" to city.trim().ifBlank { "القاهرة" }.take(50),
                    "district" to district.trim().take(60),
                    "address" to address.trim().take(160),
                    "activeRole" to activeRole.key,
                    "onboardingDone" to onboardingDone,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "name" to safeName,
                    "email" to email.trim().take(120),
                    "phone" to phone.trim().take(30),
                    "countryCode" to countryCode.take(8),
                    "countryName" to countryName.take(40),
                    "currencyCode" to currencyCode.take(12),
                    "city" to city.trim().ifBlank { "القاهرة" }.take(50),
                    "district" to district.trim().take(60),
                    "address" to address.trim().take(160),
                    "activeRole" to activeRole.key,
                    "onboardingDone" to onboardingDone,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateActiveRole(role: UserRole): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "activeRole" to role.key,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserAddress(city: String, district: String, address: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "city" to city.trim().ifBlank { "القاهرة" }.take(50),
                    "district" to district.trim().take(60),
                    "address" to address.trim().take(160),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(kitchen: Kitchen, isCurrentlyFavorite: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val path = "users/$uid/favorites/${kitchen.id}"
        return try {
            val ref = db.collection("users").document(uid).collection("favorites").document(kitchen.id)
            if (isCurrentlyFavorite) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "kitchenId" to kitchen.id,
                        "kitchenName" to kitchen.name.take(80),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Kitchen & Dish Mutations ---

    suspend fun createOrUpdateKitchen(
        existingKitchenId: String?,
        name: String,
        description: String,
        countryCode: String,
        city: String,
        district: String,
        pickupArea: String,
        deliveryFee: Double,
        imageUri: String?
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        return try {
            val safeName = name.trim().take(80)
            val safeDesc = description.trim().take(240)
            val safePickup = pickupArea.trim().take(160)
            require(safeName.length >= 2) { "اسم المطبخ يجب أن يكون حرفين على الأقل" }
            require(safeDesc.length >= 2) { "وصف المطبخ مطلوب" }
            require(safePickup.length >= 2) { "عنوان الاستلام مطلوب" }

            if (!existingKitchenId.isNullOrBlank()) {
                val path = "kitchens/$existingKitchenId"
                val updates = mutableMapOf<String, Any?>(
                    "name" to safeName,
                    "description" to safeDesc,
                    "city" to city.trim().take(50),
                    "district" to district.trim().take(60),
                    "pickupArea" to safePickup,
                    "deliveryFee" to deliveryFee.coerceIn(0.0, 200.0),
                    "imageUri" to imageUri?.take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                @Suppress("UNCHECKED_CAST")
                db.collection("kitchens").document(existingKitchenId)
                    .update(updates as Map<String, Any>).await()
                Result.success(existingKitchenId)
            } else {
                val docRef = db.collection("kitchens").document()
                val payload = mutableMapOf<String, Any?>(
                    "ownerId" to uid,
                    "name" to safeName,
                    "description" to safeDesc,
                    "countryCode" to countryCode.take(8),
                    "city" to city.trim().ifBlank { "القاهرة" }.take(50),
                    "district" to district.trim().ifBlank { "المعادي" }.take(60),
                    "pickupArea" to safePickup,
                    "status" to "active",
                    "open" to true,
                    "verified" to false,
                    "prepMinutesMin" to 25L,
                    "prepMinutesMax" to 35L,
                    "deliveryFee" to deliveryFee.coerceIn(0.0, 200.0),
                    "rating" to 4.9,
                    "reviewCount" to 0L,
                    "imageKey" to "hero_sofra",
                    "imageUri" to imageUri?.take(300),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
                Result.success(docRef.id)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "kitchens")
            Result.failure(e)
        }
    }

    suspend fun toggleKitchenOpen(kitchenId: String, open: Boolean): Result<Unit> {
        val path = "kitchens/$kitchenId"
        return try {
            requireUserId()
            db.collection("kitchens").document(kitchenId).update(
                mapOf(
                    "open" to open,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveDish(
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
        imageUri: String?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        return try {
            val safeName = name.trim().take(80)
            val safeDesc = description.trim().take(300)
            require(safeName.length >= 2) { "اسم الأكلة يجب أن يكون حرفين على الأقل" }
            require(safeDesc.length >= 2) { "وصف الأكلة مطلوب" }
            val safePrice = price.coerceIn(1.0, 5000.0)
            val safeQty = availableQuantity.coerceIn(0L, 500L)
            val safePrep = prepMinutes.coerceIn(5L, 180L)
            val safePortion = portionSize.trim().ifBlank { "وجبة فردية" }.take(40)

            if (!existingDishId.isNullOrBlank()) {
                val updates = mutableMapOf<String, Any?>(
                    "name" to safeName,
                    "description" to safeDesc,
                    "ingredients" to ingredients.trim().take(200),
                    "allergens" to allergens.trim().take(120),
                    "category" to category.key,
                    "price" to safePrice,
                    "availableQuantity" to safeQty,
                    "portionSize" to safePortion,
                    "prepMinutes" to safePrep,
                    "available" to available,
                    "imageKey" to imageKey.take(60),
                    "imageUri" to imageUri?.take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                @Suppress("UNCHECKED_CAST")
                db.collection("dishes").document(existingDishId)
                    .update(updates as Map<String, Any>).await()
            } else {
                val docRef = db.collection("dishes").document()
                val payload = mutableMapOf<String, Any?>(
                    "kitchenId" to kitchen.id,
                    "kitchenName" to kitchen.name.take(80),
                    "ownerId" to uid,
                    "name" to safeName,
                    "description" to safeDesc,
                    "ingredients" to ingredients.trim().take(200),
                    "allergens" to allergens.trim().take(120),
                    "category" to category.key,
                    "price" to safePrice,
                    "availableQuantity" to safeQty,
                    "portionSize" to safePortion,
                    "prepMinutes" to safePrep,
                    "available" to available,
                    "imageKey" to imageKey.take(60),
                    "imageUri" to imageUri?.take(300),
                    "rating" to 4.9,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "dishes")
            Result.failure(e)
        }
    }

    suspend fun toggleDishAvailability(dishId: String, available: Boolean): Result<Unit> {
        val path = "dishes/$dishId"
        return try {
            requireUserId()
            db.collection("dishes").document(dishId).update(
                mapOf(
                    "available" to available,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDish(dishId: String): Result<Unit> {
        val path = "dishes/$dishId"
        return try {
            requireUserId()
            db.collection("dishes").document(dishId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Orders Lifecycle ---

    suspend fun placeOrder(
        customer: UserProfile,
        kitchen: Kitchen,
        items: List<OrderItemLine>,
        deliveryAddress: String,
        paymentMethod: String,
        fulfillmentType: String,
        promoCode: String?,
        subtotal: Double,
        deliveryFee: Double,
        serviceFee: Double,
        discount: Double,
        total: Double,
        courierNote: String?
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        return try {
            require(items.isNotEmpty()) { "السلة فارغة" }
            val docRef = db.collection("orders").document()
            val orderNum = "SF${Random.nextInt(1000, 9999)}"
            val pin = Random.nextInt(1000, 9999).toString()

            val payload = mutableMapOf<String, Any?>(
                "orderNumber" to orderNum,
                "customerId" to uid,
                "customerName" to customer.name.ifBlank { "عميل سفرة" }.take(80),
                "customerPhone" to customer.phone.take(30),
                "kitchenId" to kitchen.id,
                "kitchenName" to kitchen.name.take(80),
                "kitchenOwnerId" to kitchen.ownerId,
                "kitchenAddress" to "${kitchen.pickupArea}، ${kitchen.district}".take(160),
                "items" to items.take(20).map { it.toMap() },
                "deliveryAddress" to deliveryAddress.trim()
                    .ifBlank { customer.address.trim() }
                    .ifBlank { "${customer.district}، ${customer.city}".trim('،', ' ') }
                    .ifBlank { "المعادي، القاهرة" }
                    .take(160),
                "district" to customer.district.ifBlank { kitchen.district }.take(60),
                "paymentMethod" to if (paymentMethod == "card") "card" else "cash",
                "fulfillmentType" to if (fulfillmentType == "pickup") "pickup" else "delivery",
                "promoCode" to promoCode?.takeIf { it.isNotBlank() }?.take(24),
                "subtotal" to subtotal,
                "deliveryFee" to deliveryFee,
                "serviceFee" to serviceFee,
                "discount" to discount,
                "total" to total,
                "courierNote" to courierNote?.takeIf { it.isNotBlank() }?.take(200),
                "status" to OrderStatus.PENDING.key,
                "dispatchOpen" to false,
                "handoverPin" to pin,
                "courierProgress" to 0.0,
                "rated" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "orders")
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatusByKitchen(
        order: SofraOrder,
        newStatus: OrderStatus,
        openDispatch: Boolean
    ): Result<Unit> {
        val path = "orders/${order.id}"
        return try {
            requireUserId()
            db.collection("orders").document(order.id).update(
                mapOf(
                    "status" to newStatus.key,
                    "dispatchOpen" to openDispatch,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelOrderByCustomer(orderId: String): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            db.collection("orders").document(orderId).update(
                mapOf(
                    "status" to OrderStatus.CANCELLED.key,
                    "dispatchOpen" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun switchOrderToSelfPickup(order: SofraOrder): Result<Unit> {
        val path = "orders/${order.id}"
        return try {
            requireUserId()
            val newTotal = (order.subtotal + order.serviceFee - order.discount).coerceAtLeast(0.0)
            db.collection("orders").document(order.id).update(
                mapOf(
                    "fulfillmentType" to "pickup",
                    "dispatchOpen" to false,
                    "deliveryFee" to 0.0,
                    "total" to newTotal,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimDeliveryByCourier(
        orderId: String,
        courierName: String,
        courierPhone: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val path = "orders/$orderId"
        return try {
            val updates = mutableMapOf<String, Any?>(
                "courierId" to uid,
                "courierName" to courierName.trim().ifBlank { "مندوب سفرة" }.take(80),
                "courierPhone" to courierPhone.trim().takeIf { it.isNotBlank() }?.take(30),
                "dispatchOpen" to false,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            @Suppress("UNCHECKED_CAST")
            db.collection("orders").document(orderId)
                .update(updates as Map<String, Any>).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDeliveryProgressByCourier(
        order: SofraOrder,
        newStatus: OrderStatus,
        progress: Double,
        courierProfile: CourierProfile?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val path = "orders/${order.id}"
        return try {
            db.collection("orders").document(order.id).update(
                mapOf(
                    "status" to newStatus.key,
                    "courierProgress" to progress.coerceIn(0.0, 1.0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (newStatus == OrderStatus.DELIVERED && courierProfile != null) {
                val addedCod = if (order.paymentMethod == "cash") (order.total - order.deliveryFee).coerceAtLeast(0.0) else 0.0
                db.collection("couriers").document(uid).update(
                    mapOf(
                        "totalDeliveries" to courierProfile.totalDeliveries + 1L,
                        "walletBalance" to courierProfile.walletBalance + order.deliveryFee,
                        "codToSettle" to courierProfile.codToSettle + addedCod,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Chat Messages ---

    suspend fun sendOrderMessage(
        order: SofraOrder,
        senderName: String,
        senderRole: UserRole,
        text: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val path = "orders/${order.id}/messages"
        return try {
            val clean = text.trim().take(500)
            require(clean.isNotEmpty()) { "الرسالة فارغة" }
            val participants = (order.participantIds() + uid).distinct().take(4)
            db.collection("orders").document(order.id).collection("messages").document().set(
                mapOf(
                    "orderId" to order.id,
                    "senderId" to uid,
                    "senderName" to senderName.trim().ifBlank { "مستخدم سفرة" }.take(80),
                    "senderRole" to senderRole.key,
                    "text" to clean,
                    "participantUids" to participants,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Reviews ---

    suspend fun submitKitchenReview(
        order: SofraOrder,
        authorName: String,
        rating: Int,
        comment: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        return try {
            val batch = db.batch()
            val reviewRef = db.collection("reviews").document()
            batch.set(
                reviewRef,
                mapOf(
                    "kitchenId" to order.kitchenId,
                    "orderId" to order.id,
                    "authorId" to uid,
                    "authorName" to authorName.trim().ifBlank { "عميل سفرة" }.take(80),
                    "rating" to rating.coerceIn(1, 5).toLong(),
                    "comment" to comment.trim().take(300),
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            val orderRef = db.collection("orders").document(order.id)
            batch.update(
                orderRef,
                mapOf(
                    "rated" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "reviews")
            Result.failure(e)
        }
    }

    // --- Courier Profile & Payouts ---

    suspend fun saveCourierProfile(
        fullName: String,
        vehicleType: VehicleType,
        workZone: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val path = "couriers/$uid"
        return try {
            val docRef = db.collection("couriers").document(uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "fullName" to fullName.trim().ifBlank { "مندوب سفرة" }.take(80),
                        "vehicleType" to vehicleType.key,
                        "workZone" to workZone.trim().ifBlank { "المعادي، القاهرة" }.take(80),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "fullName" to fullName.trim().ifBlank { "مندوب سفرة" }.take(80),
                        "vehicleType" to vehicleType.key,
                        "workZone" to workZone.trim().ifBlank { "المعادي، القاهرة" }.take(80),
                        "online" to true,
                        "verified" to false,
                        "onTimePercent" to 98L,
                        "rating" to 4.9,
                        "totalDeliveries" to 0L,
                        "walletBalance" to 0.0,
                        "codToSettle" to 0.0,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleCourierOnline(online: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val path = "couriers/$uid"
        return try {
            db.collection("couriers").document(uid).update(
                mapOf(
                    "online" to online,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun ensureAdminKitchenExists(
        ownerName: String,
        countryCode: String,
        city: String,
        district: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        return try {
            val existing = db.collection("kitchens")
                .whereEqualTo("ownerId", uid)
                .limit(1)
                .get()
                .await()
            if (!existing.isEmpty) {
                return Result.success(Unit)
            }
            val safeCity = city.trim().ifBlank { "القاهرة" }.take(50)
            val safeDistrict = district.trim().ifBlank { "المعادي" }.take(60)
            val kitchenId = "admin_kitchen_$uid".take(48)
            val kitchenName = "مطبخ ${ownerName.trim().ifBlank { "سفرة الإداري" }}".take(80)
            val kitchenRef = db.collection("kitchens").document(kitchenId)
            kitchenRef.set(
                mapOf(
                    "ownerId" to uid,
                    "name" to kitchenName,
                    "description" to "مطبخ بيتي مُفعّل مباشرة لحساب الإدارة لاستعراض وإدارة الطلبات والأكلات.",
                    "countryCode" to countryCode.take(8).ifBlank { "EG" },
                    "city" to safeCity,
                    "district" to safeDistrict,
                    "pickupArea" to "شارع النصر، $safeDistrict",
                    "status" to "active",
                    "open" to true,
                    "verified" to true,
                    "prepMinutesMin" to 20L,
                    "prepMinutesMax" to 30L,
                    "deliveryFee" to 25.0,
                    "rating" to 5.0,
                    "reviewCount" to 0L,
                    "imageKey" to "hero_sofra",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val dishId = "admin_dish_$uid".take(48)
            db.collection("dishes").document(dishId).set(
                mapOf(
                    "kitchenId" to kitchenId,
                    "kitchenName" to kitchenName,
                    "ownerId" to uid,
                    "name" to "طاجن سفرة المميز",
                    "description" to "وجبة بيتي طازجة مضافة تلقائياً لتشغيل قائمة المطبخ فوراً.",
                    "ingredients" to "أرز، لحم، خضار طازج، توابل عربية",
                    "allergens" to "لا توجد مكونات مسببة للحساسية",
                    "category" to DishCategory.MEALS.key,
                    "price" to 120.0,
                    "availableQuantity" to 10L,
                    "portionSize" to "500 جم",
                    "prepMinutes" to 25L,
                    "available" to true,
                    "imageKey" to "wara_enab",
                    "rating" to 5.0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "kitchens")
            Result.failure(e)
        }
    }

    suspend fun ensureAdminCourierExists(
        fullName: String,
        workZone: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val path = "couriers/$uid"
        return try {
            val docRef = db.collection("couriers").document(uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                return Result.success(Unit)
            }
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "fullName" to fullName.trim().ifBlank { "كابتن الإدارة" }.take(80),
                    "vehicleType" to VehicleType.MOTORCYCLE.key,
                    "workZone" to workZone.trim().ifBlank { "المعادي، القاهرة" }.take(80),
                    "online" to true,
                    "verified" to true,
                    "onTimePercent" to 100L,
                    "rating" to 5.0,
                    "totalDeliveries" to 0L,
                    "walletBalance" to 0.0,
                    "codToSettle" to 0.0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun requestPayout(role: UserRole, amount: Double, method: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        return try {
            require(amount > 0.0) { "المبلغ يجب أن يكون أكبر من صفر" }
            db.collection("payouts").document().set(
                mapOf(
                    "userId" to uid,
                    "role" to if (role == UserRole.COURIER) "courier" else "kitchen",
                    "amount" to amount,
                    "method" to method.trim().ifBlank { "محفظة إلكترونية" }.take(60),
                    "status" to "pending",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "payouts")
            Result.failure(e)
        }
    }

    /**
     * Explicit user-triggered starter catalog creation when the neighborhood marketplace is empty,
     * populating real Firestore documents for testing and immediate discovery.
     */
    suspend fun seedStarterCatalog(city: String, district: String, countryCode: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        return try {
            val k1Ref = db.collection("kitchens").document("starter_om_mariam_$uid".take(48))
            val k2Ref = db.collection("kitchens").document("starter_yasmine_oven_$uid".take(48))

            val batch = db.batch()
            batch.set(
                k1Ref,
                mapOf(
                    "ownerId" to uid,
                    "name" to "مطبخ أم مريم",
                    "description" to "أكل بيتي بطعم اللمة — محاشي وطواجن طازجة يومياً",
                    "countryCode" to countryCode,
                    "city" to city,
                    "district" to district,
                    "pickupArea" to "23 شارع النصر، $district",
                    "status" to "active",
                    "open" to true,
                    "verified" to false,
                    "prepMinutesMin" to 25L,
                    "prepMinutesMax" to 35L,
                    "deliveryFee" to 30.0,
                    "rating" to 4.9,
                    "reviewCount" to 128L,
                    "imageKey" to "hero_sofra",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                k2Ref,
                mapOf(
                    "ownerId" to uid,
                    "name" to "فرن ياسمين",
                    "description" to "معجنات وفطائر مخبوزة في البيت بزيت الزيتون والزعتر",
                    "countryCode" to countryCode,
                    "city" to city,
                    "district" to district,
                    "pickupArea" to "8 شارع الحرية، $district",
                    "status" to "active",
                    "open" to true,
                    "verified" to false,
                    "prepMinutesMin" to 20L,
                    "prepMinutesMax" to 30L,
                    "deliveryFee" to 25.0,
                    "rating" to 4.8,
                    "reviewCount" to 94L,
                    "imageKey" to "fatayer_spinach",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            val starterDishes = listOf(
                Triple("starter_d1_$uid".take(48), k1Ref.id, "مطبخ أم مريم") to mapOf(
                    "name" to "ورق عنب بيتي",
                    "description" to "ورق عنب طازج محشي أرز مصري وخضرة، مطهو على نار هادئة بزيت الزيتون والليمون",
                    "ingredients" to "أرز مصري، ورق عنب، بقدونس، شبت، زيت زيتون، ليمون",
                    "allergens" to "لا توجد مكونات مسببة للحساسية",
                    "category" to DishCategory.MEALS.key,
                    "price" to 120.0,
                    "availableQuantity" to 8L,
                    "portionSize" to "500 جم",
                    "prepMinutes" to 30L,
                    "imageKey" to "wara_enab",
                    "rating" to 4.9
                ),
                Triple("starter_d2_$uid".take(48), k1Ref.id, "مطبخ أم مريم") to mapOf(
                    "name" to "وجبة فراخ وأرز متبل",
                    "description" to "فراخ مشوية بتتبيلة البيت مع أرز بسمتي بالزعفران واللوز المحمص",
                    "ingredients" to "دجاج طازج، أرز بسمتي، زعفران، لوز، بهارات عربية",
                    "allergens" to "يحتوي على مكسرات (لوز)",
                    "category" to DishCategory.MEALS.key,
                    "price" to 165.0,
                    "availableQuantity" to 5L,
                    "portionSize" to "وجبة كاملة",
                    "prepMinutes" to 40L,
                    "imageKey" to "chicken_meal",
                    "rating" to 4.9
                ),
                Triple("starter_d3_$uid".take(48), k2Ref.id, "فرن ياسمين") to mapOf(
                    "name" to "فطائر سبانخ وجبنة",
                    "description" to "عجينة بيتية هشة محشوة سبانخ طازجة وجبنة فيتا مع رشة سمسم وحبة البركة",
                    "ingredients" to "دقيق قمح، سبانخ، جبنة بيضاء، زيت زيتون، سمسم",
                    "allergens" to "جلوتين، ألبان، سمسم",
                    "category" to DishCategory.PASTRIES.key,
                    "price" to 85.0,
                    "availableQuantity" to 12L,
                    "portionSize" to "6 قطع",
                    "prepMinutes" to 25L,
                    "imageKey" to "fatayer_spinach",
                    "rating" to 4.8
                ),
                Triple("starter_d4_$uid".take(48), k1Ref.id, "مطبخ أم مريم") to mapOf(
                    "name" to "ورق عنب بالليمون ودبس الرمان",
                    "description" to "ورق عنب بارد بدبس الرمان وعصير الليمون الطازج",
                    "ingredients" to "ورق عنب، أرز، دبس رمان، نعناع، زيت زيتون",
                    "allergens" to "لا توجد مكونات مسببة للحساسية",
                    "category" to DishCategory.MEALS.key,
                    "price" to 110.0,
                    "availableQuantity" to 10L,
                    "portionSize" to "450 جم",
                    "prepMinutes" to 25L,
                    "imageKey" to "wara_enab",
                    "rating" to 4.8
                )
            )

            for ((meta, fields) in starterDishes) {
                val (dishId, kitchenId, kitchenName) = meta
                val dishRef = db.collection("dishes").document(dishId)
                batch.set(
                    dishRef,
                    fields + mapOf(
                        "kitchenId" to kitchenId,
                        "kitchenName" to kitchenName,
                        "ownerId" to uid,
                        "available" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "kitchens")
            Result.failure(e)
        }
    }

    // --- Admin Observers & Full Platform Management ---

    fun observeAllUsersAsAdmin(uid: String): Flow<List<UserProfile>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, "users")
        )
    }

    fun observeAllKitchensAsAdmin(uid: String): Flow<List<Kitchen>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        emitAll(
            db.collection("kitchens")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Kitchen::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, "kitchens")
        )
    }

    fun observeAllDishesAsAdmin(uid: String): Flow<List<Dish>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        emitAll(
            db.collection("dishes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Dish::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, "dishes")
        )
    }

    fun observeAllOrdersAsAdmin(uid: String): Flow<List<SofraOrder>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        emitAll(
            db.collection("orders")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SofraOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, "orders")
        )
    }

    fun observeAllCouriersAsAdmin(uid: String): Flow<List<CourierProfile>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        emitAll(
            db.collection("couriers")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CourierProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, "couriers")
        )
    }

    fun observeAllReviewsAsAdmin(uid: String): Flow<List<KitchenReview>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        emitAll(
            db.collection("reviews")
                .snapshots()
                .map { snap ->
                    snap.toObjects(KitchenReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, "reviews")
        )
    }

    fun observeAllPayoutsAsAdmin(uid: String): Flow<List<PayoutRequest>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        emitAll(
            db.collection("payouts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PayoutRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, "payouts")
        )
    }

    suspend fun adminSetKitchenVerified(kitchenId: String, verified: Boolean): Result<Unit> {
        val path = "kitchens/$kitchenId"
        return try {
            requireUserId()
            db.collection("kitchens").document(kitchenId).update(
                mapOf(
                    "verified" to verified,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetKitchenStatus(kitchenId: String, status: String, open: Boolean): Result<Unit> {
        val path = "kitchens/$kitchenId"
        return try {
            requireUserId()
            db.collection("kitchens").document(kitchenId).update(
                mapOf(
                    "status" to if (status == "paused") "paused" else "active",
                    "open" to open,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteKitchen(kitchenId: String): Result<Unit> {
        val path = "kitchens/$kitchenId"
        return try {
            requireUserId()
            db.collection("kitchens").document(kitchenId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetCourierVerified(courierId: String, verified: Boolean): Result<Unit> {
        val path = "couriers/$courierId"
        return try {
            requireUserId()
            db.collection("couriers").document(courierId).update(
                mapOf(
                    "verified" to verified,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetCourierOnline(courierId: String, online: Boolean): Result<Unit> {
        val path = "couriers/$courierId"
        return try {
            requireUserId()
            db.collection("couriers").document(courierId).update(
                mapOf(
                    "online" to online,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSettleCourierCod(courierId: String): Result<Unit> {
        val path = "couriers/$courierId"
        return try {
            requireUserId()
            db.collection("couriers").document(courierId).update(
                mapOf(
                    "codToSettle" to 0.0,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateOrderStatus(
        orderId: String,
        newStatus: OrderStatus,
        dispatchOpen: Boolean,
        progress: Double
    ): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            db.collection("orders").document(orderId).update(
                mapOf(
                    "status" to newStatus.key,
                    "dispatchOpen" to dispatchOpen,
                    "courierProgress" to progress.coerceIn(0.0, 1.0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdatePayoutStatus(payoutId: String, status: String): Result<Unit> {
        val path = "payouts/$payoutId"
        return try {
            requireUserId()
            val safeStatus = when (status) {
                "completed", "rejected" -> status
                else -> "pending"
            }
            db.collection("payouts").document(payoutId).update(
                mapOf("status" to safeStatus)
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetReviewPublished(reviewId: String, published: Boolean): Result<Unit> {
        val path = "reviews/$reviewId"
        return try {
            requireUserId()
            db.collection("reviews").document(reviewId).update(
                mapOf("published" to published)
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteReview(reviewId: String): Result<Unit> {
        val path = "reviews/$reviewId"
        return try {
            requireUserId()
            db.collection("reviews").document(reviewId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteUser(userId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireUserId()
            db.collection("users").document(userId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
