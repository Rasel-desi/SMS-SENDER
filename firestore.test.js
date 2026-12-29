const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-test";
const ALICE_UID = "alice_user_123";
const BOB_UID = "bob_user_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTimestamp(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

function validUserProfile(uid, ts = pastTimestamp(10000)) {
  return {
    userId: uid,
    displayName: "Md. Moniruzzaman Rasel",
    email: "rasel@example.com",
    defaultExtensionWebhookUrl: "https://example.com/api/otp",
    updateCheckUrl: "https://example.com/update.json",
    defaultCountryCode: "880",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validCloudRule(uid, ts = pastTimestamp(10000)) {
  return {
    userId: uid,
    ruleName: "bKash OTP Forward",
    targetName: "Office Link",
    targetPhone: "8801712345678",
    appType: "WHATSAPP",
    forwardToWhatsApp: false,
    forwardViaSms: false,
    forwardViaImo: false,
    forwardViaTelegram: false,
    forwardViaMessenger: false,
    forwardViaViber: false,
    forwardViaEmail: false,
    forwardViaWebhook: true,
    whatsAppPhone: "",
    smsPhone: "",
    imoPhone: "",
    telegramPhone: "",
    messengerTarget: "",
    viberPhone: "",
    targetEmail: "",
    targetWebhookUrl: "https://example.com/webhook",
    webhookPairingEnabled: true,
    webhookPairingNumber: "PAIR-101",
    webhookOnlyOtp: true,
    telegramHandle: "",
    senderFilter: "bKash",
    keywordFilter: "OTP",
    simSlotFilter: "SIM_1",
    includeSenderHeader: true,
    autoTapEnabled: true,
    enabled: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validExtensionProfile(uid, ts = pastTimestamp(10000)) {
  return {
    userId: uid,
    profileName: "Profile 1 - Chrome",
    pairingCode: "PAIR-101",
    webhookUrl: "https://example.com/ext/PAIR-101",
    simSlotFilter: "SIM_1",
    senderFilter: "bKash",
    keywordFilter: "OTP",
    onlyOtpMessages: true,
    enabled: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validWebhookEndpoint(uid, ts = pastTimestamp(10000)) {
  return {
    userId: uid,
    name: "Extension Webhook",
    url: "https://example.com/api/otp",
    simSlotFilter: "ALL",
    senderFilter: "",
    keywordFilter: "OTP",
    pairingEnabled: true,
    pairingNumber: "482910",
    onlyOtpMessages: true,
    enabled: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validCloudContact(uid, ts = pastTimestamp(10000)) {
  return {
    userId: uid,
    displayName: "Office Webhook",
    phoneDigits: "8801712345678",
    preferredPlatform: "WEBHOOK",
    appType: "WHATSAPP",
    email: "office@example.com",
    telegramHandle: "@officebot",
    messengerTarget: "",
    webhookUrl: "https://example.com/hook",
    note: "Primary endpoint",
    createdAt: ts,
    updatedAt: ts,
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID))
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("cloud_rules")
      .get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("extension_profiles")
      .doc("prof_1")
      .set(validExtensionProfile(ALICE_UID))
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("cloud_contacts")
      .get()
  );
});

test("User profile: owner can create, get, update mutable fields, and delete; cannot list all users or mutate createdAt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(profileRef.set(validUserProfile(ALICE_UID)));
  await assertSucceeds(profileRef.get());
  await assertFails(aliceDb.collection("users").get());

  await assertSucceeds(
    profileRef.update({
      displayName: "Updated Name",
      defaultExtensionWebhookUrl: "https://example.com/v2/otp",
      updatedAt: pastTimestamp(1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    profileRef.update({
      createdAt: pastTimestamp(500),
      updatedAt: pastTimestamp(500),
    })
  );

  // Reject ghost field
  await assertFails(
    profileRef.update({
      role: "admin",
      updatedAt: pastTimestamp(500),
    })
  );

  await assertSucceeds(profileRef.delete());
});

test("Cloud SMS rules: owner CRUD & list succeed; cross-user, ghost id, invalid enum, and future timestamps fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceRules = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("cloud_rules");

  // Empty list query succeeds without undefined existing() error
  await assertSucceeds(aliceRules.get());

  // Valid create
  await assertSucceeds(aliceRules.doc("rule_1").set(validCloudRule(ALICE_UID)));
  await assertSucceeds(aliceRules.doc("rule_1").get());
  await assertSucceeds(aliceRules.get());

  // Valid partial update
  await assertSucceeds(
    aliceRules.doc("rule_1").update({
      enabled: false,
      ruleName: "Updated Rule",
      updatedAt: pastTimestamp(1000),
    })
  );

  // Cross-user isolation
  const bobViewOfAlice = bobDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("cloud_rules");
  await assertFails(bobViewOfAlice.get());
  await assertFails(bobViewOfAlice.doc("rule_1").get());
  await assertFails(
    bobViewOfAlice.doc("rule_1").update({
      enabled: true,
      updatedAt: pastTimestamp(500),
    })
  );
  await assertFails(bobViewOfAlice.doc("rule_1").delete());

  // Reject extra `id` field (breaks @DocumentId)
  await assertFails(
    aliceRules.doc("rule_2").set({
      ...validCloudRule(ALICE_UID),
      id: "rule_2",
    })
  );

  // Reject invalid enum
  await assertFails(
    aliceRules.doc("rule_3").set({
      ...validCloudRule(ALICE_UID),
      simSlotFilter: "SIM_99",
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceRules.doc("rule_4").set({
      ...validCloudRule(ALICE_UID, new Date(Date.now() + 60000)),
    })
  );

  await assertSucceeds(aliceRules.doc("rule_1").delete());
});

test("Extension profiles & contacts: owner CRUD and cross-user isolation enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const aliceProfiles = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("extension_profiles");
  const aliceContacts = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("cloud_contacts");

  await assertSucceeds(
    aliceProfiles.doc("ext_1").set(validExtensionProfile(ALICE_UID))
  );
  await assertSucceeds(aliceProfiles.get());
  await assertSucceeds(
    aliceProfiles.doc("ext_1").update({
      pairingCode: "PAIR-202",
      onlyOtpMessages: false,
      updatedAt: pastTimestamp(1000),
    })
  );

  // Reject empty pairingCode
  await assertFails(
    aliceProfiles.doc("ext_bad").set({
      ...validExtensionProfile(ALICE_UID),
      pairingCode: "",
    })
  );

  // Valid contact create & update
  await assertSucceeds(
    aliceContacts.doc("contact_1").set(validCloudContact(ALICE_UID))
  );
  await assertSucceeds(aliceContacts.get());
  await assertSucceeds(
    aliceContacts.doc("contact_1").update({
      displayName: "Primary Server",
      preferredPlatform: "TELEGRAM",
      updatedAt: pastTimestamp(1000),
    })
  );

  // Reject invalid platform enum
  await assertFails(
    aliceContacts.doc("contact_bad").set({
      ...validCloudContact(ALICE_UID),
      preferredPlatform: "INVALID_APP",
    })
  );

  // Reject cross-user reads/writes
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("extension_profiles")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("cloud_contacts")
      .doc("contact_1")
      .get()
  );
});

test("Webhook endpoints: owner CRUD succeeds and cross-user/ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceWebhooks = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("webhook_endpoints");

  await assertSucceeds(aliceWebhooks.get());
  await assertSucceeds(
    aliceWebhooks.doc("webhook_1").set(validWebhookEndpoint(ALICE_UID))
  );
  await assertSucceeds(
    aliceWebhooks.doc("webhook_1").update({
      pairingNumber: "998877",
      onlyOtpMessages: false,
      updatedAt: pastTimestamp(1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceWebhooks.doc("webhook_bad").set({
      ...validWebhookEndpoint(ALICE_UID),
      secretToken: "nope",
    })
  );

  // Reject cross-user access
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("webhook_endpoints")
      .get()
  );

  await assertSucceeds(aliceWebhooks.doc("webhook_1").delete());
});

