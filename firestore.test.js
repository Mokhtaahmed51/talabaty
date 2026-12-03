const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const CUSTOMER_UID = "customer_sara";
const KITCHEN_UID = "kitchen_om_mariam";
const COURIER_UID = "courier_ahmed";
const STRANGER_UID = "stranger_999";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTime(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("kitchens").where("status", "==", "active").get());
  await assertFails(unauthDb.collection("dishes").where("available", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(CUSTOMER_UID).get());
});

test("User profile PII isolation and partial update", async () => {
  const saraDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const strangerDb = testEnv.authenticatedContext(STRANGER_UID).firestore();
  const now = pastTime();

  await assertSucceeds(
    saraDb.collection("users").doc(CUSTOMER_UID).set({
      userId: CUSTOMER_UID,
      name: "سارة أحمد",
      email: "sara@example.com",
      phone: "+201012345678",
      countryCode: "EG",
      countryName: "مصر",
      currencyCode: "ج.م",
      city: "القاهرة",
      district: "المعادي",
      address: "15 شارع 9، المعادي",
      activeRole: "customer",
      onboardingDone: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    saraDb.collection("users").doc(CUSTOMER_UID).update({
      activeRole: "kitchen",
      updatedAt: pastTime(1000),
    })
  );

  // Stranger cannot read or update Sara's PII
  await assertFails(strangerDb.collection("users").doc(CUSTOMER_UID).get());
  await assertFails(strangerDb.collection("users").doc(CUSTOMER_UID).update({ name: "Hacked" }));

  // Reject ghost field on create
  await assertFails(
    strangerDb.collection("users").doc(STRANGER_UID).set({
      userId: STRANGER_UID,
      name: "Test",
      countryCode: "EG",
      countryName: "مصر",
      currencyCode: "ج.م",
      city: "القاهرة",
      activeRole: "customer",
      onboardingDone: true,
      isAdmin: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Kitchen and Dish catalog: owner writes, verified cannot be spoofed, customer queries succeed", async () => {
  const kitchenDb = testEnv.authenticatedContext(KITCHEN_UID).firestore();
  const saraDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const now = pastTime();

  // Cannot self-verify on create
  await assertFails(
    kitchenDb.collection("kitchens").doc("k1").set({
      ownerId: KITCHEN_UID,
      name: "مطبخ أم مريم",
      description: "أكل بيتي بطعم اللمة",
      countryCode: "EG",
      city: "القاهرة",
      district: "المعادي",
      pickupArea: "23 شارع النصر",
      status: "active",
      open: true,
      verified: true,
      prepMinutesMin: 25,
      prepMinutesMax: 35,
      deliveryFee: 30,
      rating: 4.9,
      reviewCount: 128,
      imageKey: "hero_sofra",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    kitchenDb.collection("kitchens").doc("k1").set({
      ownerId: KITCHEN_UID,
      name: "مطبخ أم مريم",
      description: "أكل بيتي بطعم اللمة",
      countryCode: "EG",
      city: "القاهرة",
      district: "المعادي",
      pickupArea: "23 شارع النصر",
      status: "active",
      open: true,
      verified: false,
      prepMinutesMin: 25,
      prepMinutesMax: 35,
      deliveryFee: 30,
      rating: 4.9,
      reviewCount: 128,
      imageKey: "hero_sofra",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    kitchenDb.collection("dishes").doc("d1").set({
      kitchenId: "k1",
      kitchenName: "مطبخ أم مريم",
      ownerId: KITCHEN_UID,
      name: "ورق عنب بيتي",
      description: "ورق عنب طازج محشي أرز وخضرة",
      ingredients: "أرز مصري، زيت زيتون",
      allergens: "لا توجد مكونات مسببة للحساسية",
      category: "meals",
      price: 120,
      availableQuantity: 8,
      portionSize: "500 جم",
      prepMinutes: 30,
      available: true,
      imageKey: "wara_enab",
      rating: 4.9,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered queries matching rules succeed
  await assertSucceeds(saraDb.collection("kitchens").where("status", "==", "active").get());
  await assertSucceeds(saraDb.collection("dishes").where("available", "==", true).get());

  // Unfiltered top-level queries fail
  await assertFails(saraDb.collection("kitchens").get());
  await assertFails(saraDb.collection("dishes").get());

  // Customer cannot mutate another owner's dish
  await assertFails(saraDb.collection("dishes").doc("d1").update({ price: 1 }));
});

test("Multi-party Order lifecycle, chat messages, and terminal state lock", async () => {
  const kitchenDb = testEnv.authenticatedContext(KITCHEN_UID).firestore();
  const saraDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const courierDb = testEnv.authenticatedContext(COURIER_UID).firestore();
  const strangerDb = testEnv.authenticatedContext(STRANGER_UID).firestore();
  const now = pastTime(10000);

  await assertSucceeds(
    kitchenDb.collection("kitchens").doc("k1").set({
      ownerId: KITCHEN_UID,
      name: "مطبخ أم مريم",
      description: "أكل بيتي",
      countryCode: "EG",
      city: "القاهرة",
      district: "المعادي",
      pickupArea: "23 شارع النصر",
      status: "active",
      open: true,
      verified: false,
      prepMinutesMin: 25,
      prepMinutesMax: 35,
      deliveryFee: 30,
      rating: 4.9,
      reviewCount: 10,
      imageKey: "hero_sofra",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    saraDb.collection("orders").doc("ord1").set({
      orderNumber: "SF2048",
      customerId: CUSTOMER_UID,
      customerName: "سارة أحمد",
      customerPhone: "+201012345678",
      kitchenId: "k1",
      kitchenName: "مطبخ أم مريم",
      kitchenOwnerId: KITCHEN_UID,
      kitchenAddress: "23 شارع النصر، المعادي",
      items: [{ dishId: "d1", name: "ورق عنب بيتي", price: 120, quantity: 2, notes: "" }],
      deliveryAddress: "15 شارع 9، المعادي",
      district: "المعادي",
      paymentMethod: "cash",
      fulfillmentType: "delivery",
      subtotal: 240,
      deliveryFee: 30,
      serviceFee: 6,
      discount: 0,
      total: 276,
      status: "pending",
      dispatchOpen: false,
      handoverPin: "1284",
      courierProgress: 0,
      rated: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Kitchen accepts & opens dispatch
  await assertSucceeds(
    kitchenDb.collection("orders").doc("ord1").update({
      status: "preparing",
      dispatchOpen: true,
      updatedAt: pastTime(4000),
    })
  );

  // Courier claims open delivery job
  await assertSucceeds(
    courierDb.collection("orders").where("dispatchOpen", "==", true).get()
  );
  await assertSucceeds(
    courierDb.collection("orders").doc("ord1").update({
      courierId: COURIER_UID,
      courierName: "أحمد علي",
      courierPhone: "+201099887766",
      dispatchOpen: false,
      updatedAt: pastTime(3000),
    })
  );

  // Chat message by courier succeeds; stranger fails
  await assertSucceeds(
    courierDb.collection("orders").doc("ord1").collection("messages").doc("m1").set({
      orderId: "ord1",
      senderId: COURIER_UID,
      senderName: "أحمد علي",
      senderRole: "courier",
      text: "أنا في الطريق ليكي دلوقتي.",
      participantUids: [CUSTOMER_UID, KITCHEN_UID, COURIER_UID],
      createdAt: pastTime(2000),
    })
  );
  await assertFails(
    strangerDb.collection("orders").doc("ord1").collection("messages").doc("m2").set({
      orderId: "ord1",
      senderId: STRANGER_UID,
      senderName: "غريب",
      senderRole: "customer",
      text: "spam",
      participantUids: [STRANGER_UID],
      createdAt: pastTime(2000),
    })
  );

  // Courier delivers order
  await assertSucceeds(
    courierDb.collection("orders").doc("ord1").update({
      status: "delivered",
      courierProgress: 1.0,
      updatedAt: pastTime(1000),
    })
  );

  // Terminal state lock: kitchen cannot revert delivered order back to pending
  await assertFails(
    kitchenDb.collection("orders").doc("ord1").update({
      status: "pending",
      dispatchOpen: false,
      updatedAt: pastTime(500),
    })
  );

  // Customer can still mark delivered order as rated
  await assertSucceeds(
    saraDb.collection("orders").doc("ord1").update({
      rated: true,
      updatedAt: pastTime(200),
    })
  );
});

test("Favorites, Couriers, Reviews, and Payouts rules enforcement", async () => {
  const kitchenDb = testEnv.authenticatedContext(KITCHEN_UID).firestore();
  const saraDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const courierDb = testEnv.authenticatedContext(COURIER_UID).firestore();
  const strangerDb = testEnv.authenticatedContext(STRANGER_UID).firestore();
  const now = pastTime(10000);

  // Favorites: owner only
  await assertSucceeds(
    saraDb.collection("users").doc(CUSTOMER_UID).collection("favorites").doc("k1").set({
      kitchenId: "k1",
      kitchenName: "مطبخ أم مريم",
      createdAt: now,
    })
  );
  await assertFails(
    strangerDb.collection("users").doc(CUSTOMER_UID).collection("favorites").doc("k2").set({
      kitchenId: "k2",
      kitchenName: "اختراق",
      createdAt: now,
    })
  );

  // Courier profile: owner only, verified cannot be spoofed
  await assertFails(
    courierDb.collection("couriers").doc(COURIER_UID).set({
      userId: COURIER_UID,
      fullName: "أحمد علي",
      vehicleType: "motorcycle",
      workZone: "المعادي، القاهرة",
      online: true,
      verified: true,
      onTimePercent: 98,
      rating: 4.9,
      totalDeliveries: 0,
      walletBalance: 0,
      codToSettle: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    courierDb.collection("couriers").doc(COURIER_UID).set({
      userId: COURIER_UID,
      fullName: "أحمد علي",
      vehicleType: "motorcycle",
      workZone: "المعادي، القاهرة",
      online: true,
      verified: false,
      onTimePercent: 98,
      rating: 4.9,
      totalDeliveries: 0,
      walletBalance: 0,
      codToSettle: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(strangerDb.collection("couriers").doc(COURIER_UID).get());

  // Review creation requires valid existing order owned by authorId
  await assertSucceeds(
    kitchenDb.collection("kitchens").doc("k1").set({
      ownerId: KITCHEN_UID,
      name: "مطبخ أم مريم",
      description: "أكل بيتي",
      countryCode: "EG",
      city: "القاهرة",
      district: "المعادي",
      pickupArea: "23 شارع النصر",
      status: "active",
      open: true,
      verified: false,
      prepMinutesMin: 25,
      prepMinutesMax: 35,
      deliveryFee: 30,
      rating: 4.9,
      reviewCount: 10,
      imageKey: "hero_sofra",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    saraDb.collection("orders").doc("ord_rev").set({
      orderNumber: "SF5501",
      customerId: CUSTOMER_UID,
      customerName: "سارة أحمد",
      kitchenId: "k1",
      kitchenName: "مطبخ أم مريم",
      kitchenOwnerId: KITCHEN_UID,
      kitchenAddress: "23 شارع النصر",
      items: [{ dishId: "d1", name: "ورق عنب", price: 120, quantity: 1, notes: "" }],
      deliveryAddress: "15 شارع 9، المعادي",
      district: "المعادي",
      paymentMethod: "cash",
      fulfillmentType: "delivery",
      subtotal: 120,
      deliveryFee: 30,
      serviceFee: 3,
      discount: 0,
      total: 153,
      status: "pending",
      dispatchOpen: false,
      handoverPin: "1284",
      courierProgress: 0,
      rated: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    saraDb.collection("reviews").doc("rev1").set({
      kitchenId: "k1",
      orderId: "ord_rev",
      authorId: CUSTOMER_UID,
      authorName: "سارة أحمد",
      rating: 5,
      comment: "ممتاز ونظيف جداً",
      published: true,
      createdAt: now,
    })
  );
  await assertFails(
    strangerDb.collection("reviews").doc("rev2").set({
      kitchenId: "k1",
      orderId: "ord_rev",
      authorId: STRANGER_UID,
      authorName: "غريب",
      rating: 1,
      comment: "وهمي",
      published: true,
      createdAt: now,
    })
  );

  // Payouts: owner-only, status must be pending, immutable after create
  await assertSucceeds(
    courierDb.collection("payouts").doc("pay1").set({
      userId: COURIER_UID,
      role: "courier",
      amount: 150,
      method: "إنستاباي",
      status: "pending",
      createdAt: now,
    })
  );
  await assertFails(
    courierDb.collection("payouts").doc("pay1").update({ status: "completed" })
  );
  await assertFails(
    strangerDb.collection("payouts").where("userId", "==", COURIER_UID).get()
  );
});

test("Admin email verified vs non-admin/unverified escalation checks", async () => {
  const ADMIN_UID = "admin_mokhtar";
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "mokhtar51.ahmed51@gmail.com",
    email_verified: true,
  }).firestore();
  const unverifiedAdminDb = testEnv.authenticatedContext("unverified_admin", {
    email: "mokhtar51.ahmed51@gmail.com",
    email_verified: false,
  }).firestore();
  const customerDb = testEnv.authenticatedContext(CUSTOMER_UID, {
    email: "sara@gmail.com",
    email_verified: true,
  }).firestore();
  const kitchenDb = testEnv.authenticatedContext(KITCHEN_UID).firestore();
  const courierDb = testEnv.authenticatedContext(COURIER_UID).firestore();
  const now = pastTime(5000);

  // Regular customer or unverified email cannot escalate activeRole to admin
  await assertFails(
    customerDb.collection("users").doc(CUSTOMER_UID).set({
      userId: CUSTOMER_UID,
      name: "سارة",
      countryCode: "EG",
      countryName: "مصر",
      currencyCode: "ج.م",
      city: "القاهرة",
      activeRole: "admin",
      onboardingDone: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    unverifiedAdminDb.collection("users").doc("unverified_admin").set({
      userId: "unverified_admin",
      name: "غير موثق",
      countryCode: "EG",
      countryName: "مصر",
      currencyCode: "ج.م",
      city: "القاهرة",
      activeRole: "admin",
      onboardingDone: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Verified admin creates own admin profile
  await assertSucceeds(
    adminDb.collection("users").doc(ADMIN_UID).set({
      userId: ADMIN_UID,
      name: "أحمد مختار",
      email: "mokhtar51.ahmed51@gmail.com",
      countryCode: "EG",
      countryName: "مصر",
      currencyCode: "ج.م",
      city: "القاهرة",
      activeRole: "admin",
      onboardingDone: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Seed sample kitchen, courier, order, payout, and review
  await assertSucceeds(
    kitchenDb.collection("kitchens").doc("k_adm").set({
      ownerId: KITCHEN_UID,
      name: "مطبخ النور",
      description: "أكل بيتي",
      countryCode: "EG",
      city: "القاهرة",
      district: "المعادي",
      pickupArea: "شارع 9",
      status: "active",
      open: true,
      verified: false,
      prepMinutesMin: 25,
      prepMinutesMax: 35,
      deliveryFee: 25,
      rating: 4.8,
      reviewCount: 2,
      imageKey: "hero_sofra",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    courierDb.collection("couriers").doc(COURIER_UID).set({
      userId: COURIER_UID,
      fullName: "كابتن علي",
      vehicleType: "motorcycle",
      workZone: "المعادي",
      online: false,
      verified: false,
      onTimePercent: 98,
      rating: 4.9,
      totalDeliveries: 5,
      walletBalance: 200,
      codToSettle: 100,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    customerDb.collection("orders").doc("ord_adm").set({
      orderNumber: "SF9001",
      customerId: CUSTOMER_UID,
      customerName: "سارة",
      kitchenId: "k_adm",
      kitchenName: "مطبخ النور",
      kitchenOwnerId: KITCHEN_UID,
      kitchenAddress: "شارع 9",
      items: [{ dishId: "d1", name: "كشري", price: 60, quantity: 1, notes: "" }],
      deliveryAddress: "المعادي",
      district: "المعادي",
      paymentMethod: "cash",
      fulfillmentType: "delivery",
      subtotal: 60,
      deliveryFee: 25,
      serviceFee: 3,
      discount: 0,
      total: 88,
      status: "pending",
      dispatchOpen: false,
      handoverPin: "1122",
      courierProgress: 0.0,
      rated: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    courierDb.collection("payouts").doc("pay_adm").set({
      userId: COURIER_UID,
      role: "courier",
      amount: 200,
      method: "إنستاباي",
      status: "pending",
      createdAt: now,
    })
  );
  await assertSucceeds(
    customerDb.collection("reviews").doc("rev_adm").set({
      kitchenId: "k_adm",
      orderId: "ord_adm",
      authorId: CUSTOMER_UID,
      authorName: "سارة",
      rating: 5,
      comment: "رائع",
      published: true,
      createdAt: now,
    })
  );

  // Non-admin and unverified admin CANNOT list all users, payouts, or verify kitchens
  await assertFails(customerDb.collection("users").get());
  await assertFails(unverifiedAdminDb.collection("users").get());
  await assertFails(customerDb.collection("kitchens").doc("k_adm").update({ verified: true, updatedAt: pastTime(1000) }));
  await assertFails(unverifiedAdminDb.collection("payouts").doc("pay_adm").update({ status: "completed" }));

  // Verified admin can list all collections, verify kitchen/courier, approve payout, moderate review, override order & send admin chat
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(adminDb.collection("kitchens").get());
  await assertSucceeds(adminDb.collection("couriers").get());
  await assertSucceeds(adminDb.collection("orders").get());
  await assertSucceeds(adminDb.collection("payouts").get());
  await assertSucceeds(adminDb.collection("reviews").get());

  await assertSucceeds(adminDb.collection("kitchens").doc("k_adm").update({ verified: true, updatedAt: pastTime(1000) }));
  await assertSucceeds(adminDb.collection("couriers").doc(COURIER_UID).update({ verified: true, codToSettle: 0, updatedAt: pastTime(1000) }));
  await assertSucceeds(adminDb.collection("payouts").doc("pay_adm").update({ status: "completed" }));
  await assertSucceeds(adminDb.collection("reviews").doc("rev_adm").update({ published: false }));
  await assertSucceeds(adminDb.collection("orders").doc("ord_adm").update({ status: "cancelled", updatedAt: pastTime(500) }));
  await assertSucceeds(
    adminDb.collection("orders").doc("ord_adm").collection("messages").doc("adm_m1").set({
      orderId: "ord_adm",
      senderId: ADMIN_UID,
      senderName: "إدارة سفرة",
      senderRole: "admin",
      text: "تمت مراجعة الطلب من الإدارة.",
      participantUids: [CUSTOMER_UID, KITCHEN_UID, ADMIN_UID],
      createdAt: pastTime(400),
    })
  );

  // Admin can auto-provision own verified kitchen, starter dish, and verified courier profile directly
  await assertSucceeds(
    adminDb.collection("kitchens").doc(`admin_kitchen_${ADMIN_UID}`).set({
      ownerId: ADMIN_UID,
      name: "مطبخ سفرة الإداري",
      description: "مطبخ بيتي مُفعّل مباشرة لحساب الإدارة",
      countryCode: "EG",
      city: "القاهرة",
      district: "المعادي",
      pickupArea: "شارع النصر، المعادي",
      status: "active",
      open: true,
      verified: true,
      prepMinutesMin: 20,
      prepMinutesMax: 30,
      deliveryFee: 25,
      rating: 5.0,
      reviewCount: 0,
      imageKey: "hero_sofra",
      createdAt: pastTime(300),
      updatedAt: pastTime(300),
    })
  );
  await assertSucceeds(
    adminDb.collection("dishes").doc(`admin_dish_${ADMIN_UID}`).set({
      kitchenId: `admin_kitchen_${ADMIN_UID}`,
      kitchenName: "مطبخ سفرة الإداري",
      ownerId: ADMIN_UID,
      name: "طاجن سفرة المميز",
      description: "وجبة بيتي طازجة",
      ingredients: "أرز، لحم، خضار",
      allergens: "لا توجد مكونات مسببة للحساسية",
      category: "meals",
      price: 120,
      availableQuantity: 10,
      portionSize: "500 جم",
      prepMinutes: 25,
      available: true,
      imageKey: "wara_enab",
      rating: 5.0,
      createdAt: pastTime(200),
      updatedAt: pastTime(200),
    })
  );
  await assertSucceeds(
    adminDb.collection("couriers").doc(ADMIN_UID).set({
      userId: ADMIN_UID,
      fullName: "كابتن الإدارة",
      vehicleType: "motorcycle",
      workZone: "المعادي، القاهرة",
      online: true,
      verified: true,
      onTimePercent: 100,
      rating: 5.0,
      totalDeliveries: 0,
      walletBalance: 0,
      codToSettle: 0,
      createdAt: pastTime(200),
      updatedAt: pastTime(200),
    })
  );
});


