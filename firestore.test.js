const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_owner_1";
const BOB_UID = "bob_other_tenant_2";
const TENANT_A = "tenant_pressing_a";
const TENANT_B = "tenant_pressing_b";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

async function seedTenantMembership(uid, tenantId, roleId = "OWNER") {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const ts = new Date(Date.now() - 5000);
    await db.collection("tenants").doc(tenantId).set({
      ownerUid: uid,
      name: "Pressing Test " + tenantId,
      currency: "XOF",
      timezone: "Africa/Abidjan",
      status: "ACTIVE",
      catalogConfirmed: true,
      memberUids: [uid],
      createdBy: uid,
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("tenants").doc(tenantId).collection("memberships").doc(uid).set({
      tenantId,
      uid,
      displayName: "Alice Owner",
      roleId,
      active: true,
      memberUids: [uid],
      createdBy: uid,
      createdAt: ts,
      updatedAt: ts,
    });
  });
}

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("tenants").doc(TENANT_A).get());
  await assertFails(
    unauthDb.collection("tenants").doc(TENANT_A).collection("orders").where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Hacker",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Atomic tenant onboarding batch with getAfter membership succeeds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);
  const batch = aliceDb.batch();

  batch.set(aliceDb.collection("tenants").doc(TENANT_A), {
    ownerUid: ALICE_UID,
    name: "Pressing Étoile Abidjan",
    currency: "XOF",
    timezone: "Africa/Abidjan",
    taxRatePercent: 0,
    receiptPrefix: "PP-",
    defaultDelayHours: 48,
    status: "ACTIVE",
    catalogConfirmed: false,
    memberUids: [ALICE_UID],
    createdBy: ALICE_UID,
    createdAt: ts,
    updatedAt: ts,
  });

  batch.set(aliceDb.collection("tenants").doc(TENANT_A).collection("memberships").doc(ALICE_UID), {
    tenantId: TENANT_A,
    uid: ALICE_UID,
    displayName: "Alice",
    roleId: "OWNER",
    agencyIds: ["agency_1"],
    active: true,
    memberUids: [ALICE_UID],
    createdBy: ALICE_UID,
    createdAt: ts,
    updatedAt: ts,
  });

  batch.set(aliceDb.collection("tenants").doc(TENANT_A).collection("agencies").doc("agency_1"), {
    tenantId: TENANT_A,
    name: "Agence Plateau",
    address: "Plateau, Abidjan",
    phone: "+22507000000",
    openingHours: "08:00 - 19:00",
    active: true,
    memberUids: [ALICE_UID],
    createdBy: ALICE_UID,
    createdAt: ts,
    updatedAt: ts,
  });

  await assertSucceeds(batch.commit());
});

test("Cross-tenant isolation: Bob cannot read or write Tenant A orders or customers", async () => {
  await seedTenantMembership(ALICE_UID, TENANT_A, "OWNER");
  await seedTenantMembership(BOB_UID, TENANT_B, "OWNER");

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("tenants").doc(TENANT_A).collection("customers").doc("cust_1").set({
      tenantId: TENANT_A,
      agencyId: "agency_1",
      name: "Kouassi Yao",
      phonePrimary: "0707070707",
      customerType: "PARTICULIER",
      consentSms: true,
      consentWhatsapp: true,
      loyaltyPoints: 0,
      balanceDueXof: 0,
      claimsCount: 0,
      archived: false,
      memberUids: [ALICE_UID],
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob cannot get Alice's customer
  await assertFails(
    bobDb.collection("tenants").doc(TENANT_A).collection("customers").doc("cust_1").get()
  );

  // Bob cannot list Alice's customers even with Bob's UID filter or unfiltered
  await assertFails(
    bobDb.collection("tenants").doc(TENANT_A).collection("customers").get()
  );
  await assertFails(
    bobDb.collection("tenants").doc(TENANT_A).collection("customers").where("memberUids", "array-contains", ALICE_UID).get()
  );

  // Alice's memberUids-filtered query succeeds
  await assertSucceeds(
    aliceDb.collection("tenants").doc(TENANT_A).collection("customers").where("memberUids", "array-contains", ALICE_UID).get()
  );
});

test("Order & garment creation, partial update, shadow field rejection, and future timestamp rejection", async () => {
  await seedTenantMembership(ALICE_UID, TENANT_A, "OWNER");
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 3000);

  // Valid order (3 T-shirts 200 + 2 Jeans 250 = 1100, acompte 500, reste 600)
  await assertSucceeds(
    aliceDb.collection("tenants").doc(TENANT_A).collection("orders").doc("ord_1").set({
      tenantId: TENANT_A,
      agencyId: "agency_1",
      number: "PP-2026-0001",
      customerId: "cust_1",
      customerName: "Kouassi Yao",
      customerPhone: "0707070707",
      status: "VALIDEE",
      express: false,
      promisedAtEpochMs: Date.now() + 86400000,
      subtotalXof: 1100,
      discountXof: 0,
      taxXof: 0,
      deliveryFeeXof: 0,
      totalXof: 1100,
      paidXof: 500,
      balanceXof: 600,
      itemCount: 5,
      idempotencyKey: "idem_ord_1",
      memberUids: [ALICE_UID],
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject order with @DocumentId "id" field or negative balance
  await assertFails(
    aliceDb.collection("tenants").doc(TENANT_A).collection("orders").doc("ord_bad").set({
      id: "ord_bad",
      tenantId: TENANT_A,
      agencyId: "agency_1",
      number: "PP-2026-0002",
      customerId: "cust_1",
      customerName: "Kouassi Yao",
      status: "VALIDEE",
      totalXof: 1100,
      paidXof: 500,
      balanceXof: 600,
      itemCount: 5,
      memberUids: [ALICE_UID],
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("tenants").doc(TENANT_A).collection("orders").doc("ord_future").set({
      tenantId: TENANT_A,
      agencyId: "agency_1",
      number: "PP-2026-0003",
      customerId: "cust_1",
      customerName: "Kouassi Yao",
      status: "VALIDEE",
      totalXof: 1100,
      paidXof: 500,
      balanceXof: 600,
      itemCount: 5,
      memberUids: [ALICE_UID],
      createdBy: ALICE_UID,
      createdAt: new Date(Date.now() + 120000),
      updatedAt: new Date(Date.now() + 120000),
    })
  );

  // Partial update on order succeeds
  await assertSucceeds(
    aliceDb.collection("tenants").doc(TENANT_A).collection("orders").doc("ord_1").update({
      status: "EN_TRAITEMENT",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Shadow update mutating createdBy or tenantId fails
  await assertFails(
    aliceDb.collection("tenants").doc(TENANT_A).collection("orders").doc("ord_1").update({
      createdBy: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("SYSCOHADA journal entry requires balanced debit and credit and forbids deletion", async () => {
  await seedTenantMembership(ALICE_UID, TENANT_A, "ACCOUNTANT");
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  // Unbalanced entry must fail
  await assertFails(
    aliceDb.collection("tenants").doc(TENANT_A).collection("journalEntries").doc("je_bad").set({
      tenantId: TENANT_A,
      agencyId: "agency_1",
      journalType: "VENTES",
      reference: "VTE-001",
      periodKey: "2026-12",
      status: "VALIDE",
      totalDebitXof: 1100,
      totalCreditXof: 1000,
      linesSummary: ["411 Débit 1100", "706 Crédit 1000"],
      memberUids: [ALICE_UID],
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Balanced entry succeeds
  await assertSucceeds(
    aliceDb.collection("tenants").doc(TENANT_A).collection("journalEntries").doc("je_ok").set({
      tenantId: TENANT_A,
      agencyId: "agency_1",
      journalType: "VENTES",
      reference: "VTE-001",
      description: "Vente commande PP-2026-0001",
      periodKey: "2026-12",
      status: "VALIDE",
      totalDebitXof: 1100,
      totalCreditXof: 1100,
      linesSummary: ["411 Clients Débit 1100 XOF", "706 Prestations Crédit 1100 XOF"],
      memberUids: [ALICE_UID],
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Deletion must fail (immutable)
  await assertFails(
    aliceDb.collection("tenants").doc(TENANT_A).collection("journalEntries").doc("je_ok").delete()
  );
});

test("Default Super-Admin (lebest2london@gmail.com) manages 5000/8000 FCFA SaaS plans and all tenants while regular users cannot write plans", async () => {
  await seedTenantMembership(ALICE_UID, TENANT_A, "OWNER");
  const superAdminUid = "super_admin_lebest2london";
  const superAdminDb = testEnv
    .authenticatedContext(superAdminUid, { email: "lebest2london@gmail.com" })
    .firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@pressing.ci" }).firestore();
  const ts = new Date(Date.now() - 2000);

  const plan5000Payload = {
    code: "ESSENTIEL_5000",
    name: "Essentiel",
    monthlyPriceXof: 5000,
    billingCycle: "MENSUEL",
    description: "Gestion comptoir, vêtements, tarifs et caisse",
    maxAgencies: 1,
    maxStaff: 5,
    enabledFeatures: ["M01", "M02", "M03", "M04", "M05", "M06", "M07"],
    customFeatures: [],
    active: true,
    updatedBy: superAdminUid,
    createdAt: ts,
    updatedAt: ts,
  };

  const plan8000Payload = {
    code: "PRO_8000",
    name: "Pro Complet",
    monthlyPriceXof: 8000,
    billingCycle: "MENSUEL",
    description: "Gestion complète SaaS multi-agences, comptabilité, stocks et IA",
    maxAgencies: 10,
    maxStaff: 50,
    enabledFeatures: ["M01", "M02", "M03", "M04", "M05", "M06", "M07", "M08", "M09", "M10", "M11", "M12", "M13", "M14", "M15"],
    customFeatures: ["Programme Fidélité VIP"],
    active: true,
    updatedBy: superAdminUid,
    createdAt: ts,
    updatedAt: ts,
  };

  // Regular user cannot create a SaaS plan
  await assertFails(aliceDb.collection("saasPlans").doc("plan_5000").set(plan5000Payload));

  // Default Super-Admin creates 5 000 FCFA and 8 000 FCFA plans
  await assertSucceeds(superAdminDb.collection("saasPlans").doc("plan_5000").set(plan5000Payload));
  await assertSucceeds(superAdminDb.collection("saasPlans").doc("plan_8000").set(plan8000Payload));

  // Signed-in regular user can read SaaS plans
  await assertSucceeds(aliceDb.collection("saasPlans").get());

  // Super-Admin can toggle features and add custom feature on 5 000 FCFA plan
  await assertSucceeds(
    superAdminDb.collection("saasPlans").doc("plan_5000").update({
      enabledFeatures: ["M01", "M02", "M03", "M04", "M05", "M06", "M07", "M08"],
      customFeatures: ["SMS Rappel Retrait"],
      updatedBy: superAdminUid,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Regular user cannot modify a SaaS plan
  await assertFails(
    aliceDb.collection("saasPlans").doc("plan_5000").update({
      monthlyPriceXof: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Super-Admin can list and update any tenant's subscription plan and enabledModules
  await assertSucceeds(superAdminDb.collection("tenants").get());
  await assertSucceeds(
    superAdminDb.collection("tenants").doc(TENANT_A).update({
      subscriptionPlan: "ESSENTIEL_5000",
      status: "ACTIVE",
      enabledModules: ["M01", "M02", "M03", "M04", "M05", "M06", "M07"],
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

