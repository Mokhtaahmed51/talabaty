package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

object SofraConfig {
    const val ADMIN_EMAIL = "mokhtar51.ahmed51@gmail.com"
    fun isAdminEmail(email: String?): Boolean =
        !email.isNullOrBlank() && email.trim().equals(ADMIN_EMAIL, ignoreCase = true)
}

enum class UserRole(val key: String, val labelAr: String) {
    CUSTOMER("customer", "مشتري"),
    KITCHEN("kitchen", "مطبخ منزلي"),
    COURIER("courier", "مندوب مستقل"),
    ADMIN("admin", "مدير المنصة");

    companion object {
        fun fromKey(key: String?): UserRole =
            entries.firstOrNull { it.key == key } ?: CUSTOMER
    }
}

enum class DishCategory(val key: String, val labelAr: String) {
    MEALS("meals", "وجبات"),
    PASTRIES("pastries", "معجنات"),
    DESSERTS("desserts", "حلويات");

    companion object {
        fun fromKey(key: String?): DishCategory =
            entries.firstOrNull { it.key == key } ?: MEALS
    }
}

enum class OrderStatus(val key: String, val labelAr: String) {
    PENDING("pending", "بانتظار قبول المطبخ"),
    ACCEPTED("accepted", "تم قبول الطلب"),
    PREPARING("preparing", "جاري التحضير"),
    READY("ready", "جاهز للاستلام"),
    PICKED_UP("picked_up", "في الطريق إليك"),
    DELIVERED("delivered", "تم التوصيل"),
    CANCELLED("cancelled", "ملغي");

    companion object {
        fun fromKey(key: String?): OrderStatus =
            entries.firstOrNull { it.key == key } ?: PENDING
    }
}

enum class VehicleType(val key: String, val labelAr: String) {
    BICYCLE("bicycle", "دراجة"),
    MOTORCYCLE("motorcycle", "دراجة نارية"),
    CAR("car", "سيارة");

    companion object {
        fun fromKey(key: String?): VehicleType =
            entries.firstOrNull { it.key == key } ?: MOTORCYCLE
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val countryCode: String = "EG",
    val countryName: String = "مصر",
    val currencyCode: String = "ج.م",
    val city: String = "القاهرة",
    val district: String = "المعادي",
    val address: String = "15 شارع 9، الدور الثاني، المعادي",
    val activeRole: String = UserRole.CUSTOMER.key,
    val onboardingDone: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteKitchen(
    @DocumentId val id: String = "",
    val kitchenId: String = "",
    val kitchenName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Kitchen(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val description: String = "",
    val countryCode: String = "EG",
    val city: String = "القاهرة",
    val district: String = "المعادي",
    val pickupArea: String = "",
    val status: String = "active",
    val open: Boolean = true,
    val verified: Boolean = false,
    val prepMinutesMin: Long = 25L,
    val prepMinutesMax: Long = 35L,
    val deliveryFee: Double = 30.0,
    val rating: Double = 4.9,
    val reviewCount: Long = 0L,
    val imageKey: String = "hero_sofra",
    val imageUri: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Dish(
    @DocumentId val id: String = "",
    val kitchenId: String = "",
    val kitchenName: String = "",
    val ownerId: String = "",
    val name: String = "",
    val description: String = "",
    val ingredients: String = "",
    val allergens: String = "",
    val category: String = DishCategory.MEALS.key,
    val price: Double = 0.0,
    val availableQuantity: Long = 10L,
    val portionSize: String = "500 جم",
    val prepMinutes: Long = 30L,
    val available: Boolean = true,
    val imageKey: String = "wara_enab",
    val imageUri: String? = null,
    val rating: Double = 4.9,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrderItemLine(
    val dishId: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val quantity: Long = 1L,
    val notes: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "dishId" to dishId,
        "name" to name,
        "price" to price,
        "quantity" to quantity,
        "notes" to notes
    )
}

@Keep
@IgnoreExtraProperties
data class SofraOrder(
    @DocumentId val id: String = "",
    val orderNumber: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val kitchenId: String = "",
    val kitchenName: String = "",
    val kitchenOwnerId: String = "",
    val kitchenAddress: String = "",
    val courierId: String? = null,
    val courierName: String? = null,
    val courierPhone: String? = null,
    val items: List<Map<String, Any>> = emptyList(),
    val deliveryAddress: String = "",
    val district: String = "",
    val paymentMethod: String = "cash",
    val fulfillmentType: String = "delivery",
    val promoCode: String? = null,
    val subtotal: Double = 0.0,
    val deliveryFee: Double = 0.0,
    val serviceFee: Double = 0.0,
    val discount: Double = 0.0,
    val total: Double = 0.0,
    val courierNote: String? = null,
    val status: String = OrderStatus.PENDING.key,
    val dispatchOpen: Boolean = false,
    val handoverPin: String = "1284",
    val courierProgress: Double = 0.0,
    val rated: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedItems(): List<OrderItemLine> = items.map { map ->
        OrderItemLine(
            dishId = map["dishId"] as? String ?: "",
            name = map["name"] as? String ?: "",
            price = (map["price"] as? Number)?.toDouble() ?: 0.0,
            quantity = (map["quantity"] as? Number)?.toLong() ?: 1L,
            notes = map["notes"] as? String ?: ""
        )
    }

    fun participantIds(): List<String> = buildList {
        if (customerId.isNotBlank()) add(customerId)
        if (kitchenOwnerId.isNotBlank() && kitchenOwnerId !in this) add(kitchenOwnerId)
        val cId = courierId
        if (!cId.isNullOrBlank() && cId !in this) add(cId)
    }
}

@Keep
@IgnoreExtraProperties
data class OrderMessage(
    @DocumentId val id: String = "",
    val orderId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderRole: String = UserRole.CUSTOMER.key,
    val text: String = "",
    val participantUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CourierProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val vehicleType: String = VehicleType.MOTORCYCLE.key,
    val workZone: String = "المعادي، القاهرة",
    val online: Boolean = true,
    val verified: Boolean = false,
    val onTimePercent: Long = 98L,
    val rating: Double = 4.9,
    val totalDeliveries: Long = 0L,
    val walletBalance: Double = 0.0,
    val codToSettle: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class KitchenReview(
    @DocumentId val id: String = "",
    val kitchenId: String = "",
    val orderId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PayoutRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "kitchen",
    val amount: Double = 0.0,
    val method: String = "تحويل محفظة إلكترونية",
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class CartItem(
    val dish: Dish,
    val quantity: Int,
    val notes: String = ""
)

data class ArabCountry(
    val code: String,
    val nameAr: String,
    val currencyAr: String,
    val dialCode: String,
    val cities: List<String>
)

object SofraGeography {
    val countries: List<ArabCountry> = listOf(
        ArabCountry("EG", "مصر", "ج.م", "+20", listOf("القاهرة", "الجيزة", "الإسكندرية", "المنصورة", "طنطا", "الزقازيق", "بورسعيد", "الإسماعيلية", "دمياط", "السويس", "الفيوم", "المنيا", "أسيوط", "أسوان", "الأقصر", "الغردقة")),
        ArabCountry("SA", "السعودية", "ر.س", "+966", listOf("الرياض", "جدة", "الدمام", "مكة", "المدينة", "الخبر", "أبها")),
        ArabCountry("AE", "الإمارات", "د.إ", "+971", listOf("دبي", "أبوظبي", "الشارقة", "عجمان", "العين")),
        ArabCountry("JO", "الأردن", "د.أ", "+962", listOf("عمّان", "إربد", "الزرقاء", "العقبة")),
        ArabCountry("KW", "الكويت", "د.ك", "+965", listOf("مدينة الكويت", "حولي", "السالمية", "الفروانية")),
        ArabCountry("QA", "قطر", "ر.ق", "+974", listOf("الدوحة", "الوكرة", "الخور", "الريان")),
        ArabCountry("BH", "البحرين", "د.ب", "+973", listOf("المنامة", "المحرق", "الرفاع")),
        ArabCountry("OM", "عُمان", "ر.ع", "+968", listOf("مسقط", "صلالة", "صحار", "نزوى")),
        ArabCountry("LB", "لبنان", "ل.ل", "+961", listOf("بيروت", "طرابلس", "صيدا", "جونية")),
        ArabCountry("PS", "فلسطين", "ش.ج", "+970", listOf("القدس", "رام الله", "نابلس", "غزة", "الخليل")),
        ArabCountry("SY", "سوريا", "ل.س", "+963", listOf("دمشق", "حلب", "حمص", "اللاذقية")),
        ArabCountry("IQ", "العراق", "د.ع", "+964", listOf("بغداد", "أربيل", "البصرة", "النجف")),
        ArabCountry("MA", "المغرب", "د.م", "+212", listOf("الدار البيضاء", "الرباط", "مراكش", "فاس", "طنجة")),
        ArabCountry("TN", "تونس", "د.ت", "+216", listOf("تونس", "صفاقس", "سوسة")),
        ArabCountry("DZ", "الجزائر", "د.ج", "+213", listOf("الجزائر", "وهران", "قسنطينة")),
        ArabCountry("LY", "ليبيا", "د.ل", "+218", listOf("طرابلس", "بنغازي", "مصراتة")),
        ArabCountry("SD", "السودان", "ج.س", "+249", listOf("الخرطوم", "أم درمان", "بورتسودان")),
        ArabCountry("YE", "اليمن", "ر.ي", "+967", listOf("صنعاء", "عدن", "تعز")),
        ArabCountry("MR", "موريتانيا", "أ.م", "+222", listOf("نواكشوط", "نواذيبو")),
        ArabCountry("SO", "الصومال", "ش.ص", "+252", listOf("مقديشو", "هرجيسا")),
        ArabCountry("DJ", "جيبوتي", "ف.ج", "+253", listOf("جيبوتي")),
        ArabCountry("KM", "جزر القمر", "ف.ق", "+269", listOf("موروني"))
    )

    fun defaultDistrictsForCity(city: String): List<String> = when (city) {
        "القاهرة" -> listOf("المعادي", "مدينة نصر", "مصر الجديدة", "الزمالك", "التجمع الخامس", "شبرا")
        "الجيزة" -> listOf("المهندسين", "الدقي", "الشيخ زايد", "6 أكتوبر", "الهرم")
        "الإسكندرية" -> listOf("سموحة", "سيدي جابر", "ميامي", "محطة الرمل")
        "الرياض" -> listOf("العليا", "الملقا", "الياسمين", "النرجس")
        "جدة" -> listOf("الروضة", "الحمراء", "السلامة", "الشاطئ")
        "دبي" -> listOf("الجميرا", "البرشاء", "ديرة", "داون تاون")
        else -> listOf("وسط المدينة", "الحي الشمالي", "الحي الجنوبي")
    }
}
