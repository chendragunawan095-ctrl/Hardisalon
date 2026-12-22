const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const OWNER_UID = "hardi_owner_1";
const OTHER_UID = "other_user_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTs(ms = 5000) {
  return new Date(Date.now() - ms);
}

function ownerPayload(uid, overrides = {}) {
  const ts = pastTs(10000);
  return {
    userId: uid,
    salonName: "Hardi Salon",
    ownerName: "Hardi",
    initialNote: "Buku kas internal salon",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function txPayload(uid, overrides = {}) {
  const ts = pastTs(10000);
  return {
    userId: uid,
    type: "MASUK",
    category: "JASA_RAMBUT",
    title: "Potong & Blow Ibu Sari",
    amount: 150000,
    paymentMethod: "QRIS",
    dateIso: "2026-12-21",
    timeText: "10:15",
    personName: "Nadia",
    notes: "Rambut panjang",
    receiptCode: "HS-261221-1015",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function assetPayload(uid, overrides = {}) {
  const ts = pastTs(10000);
  return {
    userId: uid,
    name: "Hair Dryer Profesional",
    category: "PERALATAN_RAMBUT",
    purchaseDateIso: "2026-01-15",
    purchasePrice: 1200000,
    quantity: 3,
    usefulLifeMonths: 36,
    condition: "BAIK",
    fundingSource: "MODAL_AWAL",
    notes: "Garansi 2 tahun",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function capitalPayload(uid, overrides = {}) {
  const ts = pastTs(10000);
  return {
    userId: uid,
    type: "MODAL_AWAL",
    title: "Modal Pembukaan Salon",
    amount: 50000000,
    paymentMethod: "TRANSFER",
    dateIso: "2026-01-01",
    notes: "Setoran awal ke rekening salon",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function staffPayload(uid, overrides = {}) {
  const ts = pastTs(10000);
  return {
    userId: uid,
    name: "Rina",
    role: "Stylist Senior",
    monthlySalary: 3500000,
    dailyMealAllowance: 25000,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function servicePayload(uid, overrides = {}) {
  const ts = pastTs(10000);
  return {
    userId: uid,
    name: "Potong Rambut Pria",
    segment: "PRIA",
    category: "JASA_RAMBUT",
    price: 45000,
    durationMinutes: 30,
    availableHours: "09:00-21:00",
    notes: "Termasuk rapikan samping",
    active: true,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are blocked from all Hardi Salon finance collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const root = unauth.collection("users").doc(OWNER_UID);
  await assertFails(root.get());
  await assertFails(root.set(ownerPayload(OWNER_UID)));
  await assertFails(root.collection("transactions").get());
  await assertFails(root.collection("assets").get());
  await assertFails(root.collection("capitals").get());
  await assertFails(root.collection("staff").get());
  await assertFails(root.collection("services").get());
});

test("Cross-user reads and writes are strictly denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const root = db.collection("users").doc(OTHER_UID);
    await root.set(ownerPayload(OTHER_UID));
    await root.collection("transactions").doc("t1").set(txPayload(OTHER_UID));
    await root.collection("assets").doc("a1").set(assetPayload(OTHER_UID));
    await root.collection("capitals").doc("c1").set(capitalPayload(OTHER_UID));
    await root.collection("staff").doc("s1").set(staffPayload(OTHER_UID));
    await root.collection("services").doc("sv1").set(servicePayload(OTHER_UID));
  });

  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const otherRoot = ownerDb.collection("users").doc(OTHER_UID);
  await assertFails(otherRoot.get());
  await assertFails(otherRoot.collection("transactions").get());
  await assertFails(otherRoot.collection("transactions").doc("t1").delete());
  await assertFails(otherRoot.collection("assets").get());
  await assertFails(otherRoot.collection("capitals").get());
  await assertFails(otherRoot.collection("staff").get());
  await assertFails(otherRoot.collection("services").get());
  await assertFails(otherRoot.collection("services").doc("sv1").delete());
});

test("Owner can manage profile, transactions, category mismatch rejected, receiptCode immutable", async () => {
  const db = testEnv.authenticatedContext(OWNER_UID).firestore();
  const root = db.collection("users").doc(OWNER_UID);

  await assertSucceeds(root.set(ownerPayload(OWNER_UID)));
  await assertFails(db.collection("users").get());

  // Valid income & expense
  const txIn = root.collection("transactions").doc("tx_in_1");
  const txOut = root.collection("transactions").doc("tx_out_1");
  await assertSucceeds(txIn.set(txPayload(OWNER_UID)));
  await assertSucceeds(
    txOut.set(
      txPayload(OWNER_UID, {
        type: "KELUAR",
        category: "UANG_MAKAN",
        title: "Makan siang 3 karyawan",
        amount: 75000,
        paymentMethod: "TUNAI",
        receiptCode: "HS-OUT-01",
      })
    )
  );
  await assertSucceeds(root.collection("transactions").get());

  // Valid update
  await assertSucceeds(
    txIn.update({
      amount: 175000,
      notes: "Termasuk vitamin",
      updatedAt: pastTs(1000),
    })
  );

  // Reject mismatched type/category (MASUK with GAJI_KARYAWAN)
  await assertFails(
    root.collection("transactions").doc("bad_cat").set(
      txPayload(OWNER_UID, { type: "MASUK", category: "GAJI_KARYAWAN" })
    )
  );

  // Reject mutating receiptCode
  await assertFails(
    txIn.update({
      receiptCode: "TAMPERED",
      updatedAt: pastTs(500),
    })
  );

  // Reject extra @DocumentId 'id' field
  await assertFails(
    root.collection("transactions").doc("bad_id").set(txPayload(OWNER_UID, { id: "bad_id" }))
  );

  // Reject future timestamp
  await assertFails(
    root.collection("transactions").doc("bad_ts").set(
      txPayload(OWNER_UID, { updatedAt: new Date(Date.now() + 60000) })
    )
  );
});

test("Owner can manage assets, capitals, and staff with bounds enforced", async () => {
  const db = testEnv.authenticatedContext(OWNER_UID).firestore();
  const root = db.collection("users").doc(OWNER_UID);

  // Assets
  const assetRef = root.collection("assets").doc("asset_1");
  await assertSucceeds(assetRef.set(assetPayload(OWNER_UID)));
  await assertSucceeds(root.collection("assets").get());
  await assertSucceeds(
    assetRef.update({ condition: "PERLU_SERVIS", updatedAt: pastTs(1000) })
  );
  await assertFails(
    root.collection("assets").doc("asset_bad").set(assetPayload(OWNER_UID, { quantity: 0 }))
  );

  // Capitals
  const capRef = root.collection("capitals").doc("cap_1");
  await assertSucceeds(capRef.set(capitalPayload(OWNER_UID)));
  await assertSucceeds(
    root.collection("capitals").doc("cap_prive").set(
      capitalPayload(OWNER_UID, { type: "PRIVE", title: "Penarikan pemilik", amount: 2000000 })
    )
  );
  await assertSucceeds(root.collection("capitals").get());
  await assertFails(
    root.collection("capitals").doc("cap_bad").set(capitalPayload(OWNER_UID, { amount: 0 }))
  );

  // Staff
  const staffRef = root.collection("staff").doc("stf_1");
  await assertSucceeds(staffRef.set(staffPayload(OWNER_UID)));
  await assertSucceeds(root.collection("staff").get());
  await assertSucceeds(
    staffRef.update({ monthlySalary: 3800000, updatedAt: pastTs(500) })
  );
  await assertSucceeds(staffRef.delete());
});

test("Owner can manage salon services catalog with segment, income category, price, and duration validation", async () => {
  const db = testEnv.authenticatedContext(OWNER_UID).firestore();
  const root = db.collection("users").doc(OWNER_UID);

  const svcRef = root.collection("services").doc("svc_cut_men");
  await assertSucceeds(svcRef.set(servicePayload(OWNER_UID)));
  await assertSucceeds(root.collection("services").get());
  await assertSucceeds(
    svcRef.update({
      price: 50000,
      durationMinutes: 40,
      active: false,
      updatedAt: pastTs(1000),
    })
  );

  // Reject invalid segment
  await assertFails(
    root.collection("services").doc("svc_bad_seg").set(
      servicePayload(OWNER_UID, { segment: "HEWAN" })
    )
  );

  // Reject expense category on a service
  await assertFails(
    root.collection("services").doc("svc_bad_cat").set(
      servicePayload(OWNER_UID, { category: "GAJI_KARYAWAN" })
    )
  );

  // Reject invalid duration (< 5 min or > 600 min)
  await assertFails(
    root.collection("services").doc("svc_bad_dur").set(
      servicePayload(OWNER_UID, { durationMinutes: 2 })
    )
  );

  // Reject negative price
  await assertFails(
    root.collection("services").doc("svc_bad_price").set(
      servicePayload(OWNER_UID, { price: -1000 })
    )
  );

  await assertSucceeds(svcRef.delete());
});

test("Owner can manage supplies, bills, advances, attendance, closings, customers, targets, and commissions", async () => {
  const db = testEnv.authenticatedContext(OWNER_UID).firestore();
  const root = db.collection("users").doc(OWNER_UID);
  const ts = pastTs(10000);

  // Profile targets
  await assertSucceeds(root.set(ownerPayload(OWNER_UID, { dailyTarget: 1500000, monthlyTarget: 35000000 })));
  await assertSucceeds(root.update({ dailyTarget: 2000000, updatedAt: pastTs(1000) }));

  // Staff commissionPercent
  await assertSucceeds(root.collection("staff").doc("stf_c").set(staffPayload(OWNER_UID, { commissionPercent: 15 })));
  await assertFails(root.collection("staff").doc("stf_bad").set(staffPayload(OWNER_UID, { commissionPercent: 150 })));

  // Supplies
  const supRef = root.collection("supplies").doc("sup_1");
  await assertSucceeds(supRef.set({
    userId: OWNER_UID,
    name: "Cat Rambut Matrix 6N",
    category: "PEWARNA",
    unit: "tube",
    currentStock: 5,
    minStock: 3,
    unitCost: 65000,
    notes: "Stok utama",
    createdAt: ts,
    updatedAt: ts,
  }));
  await assertSucceeds(supRef.update({ currentStock: 2, updatedAt: pastTs(1000) }));

  // Bills
  const billRef = root.collection("bills").doc("bill_1");
  await assertSucceeds(billRef.set({
    userId: OWNER_UID,
    name: "Listrik PLN Salon",
    category: "UTILITAS_SEWA",
    amount: 850000,
    dueDay: 20,
    lastPaidMonthIso: "2026-12",
    createdAt: ts,
    updatedAt: ts,
  }));
  await assertFails(root.collection("bills").doc("bill_bad").set({
    userId: OWNER_UID,
    name: "Bad due day",
    category: "UTILITAS_SEWA",
    amount: 1000,
    dueDay: 40,
    createdAt: ts,
    updatedAt: ts,
  }));

  // Advances (Kasbon)
  await assertSucceeds(root.collection("advances").doc("adv_1").set({
    userId: OWNER_UID,
    staffId: "stf_c",
    staffName: "Rina",
    amount: 300000,
    dateIso: "2026-12-10",
    status: "BELUM_LUNAS",
    notes: "Keperluan mendadak",
    createdAt: ts,
    updatedAt: ts,
  }));

  // Attendance
  await assertSucceeds(root.collection("attendance").doc("att_stf_c_2026-12-21").set({
    userId: OWNER_UID,
    staffId: "stf_c",
    staffName: "Rina",
    dateIso: "2026-12-21",
    status: "HADIR",
    createdAt: ts,
    updatedAt: ts,
  }));

  // Cash Closing
  await assertSucceeds(root.collection("closings").doc("2026-12-21").set({
    userId: OWNER_UID,
    dateIso: "2026-12-21",
    openingCash: 500000,
    systemCashIn: 1200000,
    systemCashOut: 200000,
    expectedCash: 1500000,
    countedCash: 1495000,
    discrepancy: -5000,
    systemQris: 450000,
    systemTransfer: 300000,
    notes: "Selisih kembalian kecil",
    createdAt: ts,
    updatedAt: ts,
  }));

  // Customer CRM
  await assertSucceeds(root.collection("customers").doc("cust_1").set({
    userId: OWNER_UID,
    name: "Ibu Sari",
    phone: "08123456789",
    hairColorFormula: "Ash Brown 7.1 + Oxidant 6% (1:1)",
    preferences: "Tidak suka terlalu panas saat blow",
    lastVisitDateIso: "2026-12-21",
    visitCount: 4,
    createdAt: ts,
    updatedAt: ts,
  }));

  // Unauth and cross-user denied on new collections
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(OWNER_UID).collection("supplies").get());
  await assertFails(unauth.collection("users").doc(OWNER_UID).collection("closings").get());
  await assertFails(unauth.collection("users").doc(OWNER_UID).collection("customers").get());
});
