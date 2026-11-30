const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_farmer_1";
const BOB_UID = "bob_farmer_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

function buildValidProfile(uid, now) {
  return {
    userId: uid,
    farmerName: "Karthik Raja",
    email: "karthik@example.com",
    phoneNumber: "+919876543210",
    farmName: "Cauvery Delta Plot A",
    regionName: "Thanjavur, Tamil Nadu",
    latitude: 10.787,
    longitude: 79.1378,
    landAreaAcres: 4.5,
    soilType: "Alluvial",
    primaryCrop: "Paddy (Rice)",
    growthStage: "VEGETATIVE",
    preferredLanguage: "ta",
    gatewayUrl: "http://192.168.1.50/api/telemetry",
    loraNodeId: "LORA-NODE-01",
    autoIrrigationEnabled: true,
    soilMoistureThresholdPct: 38.0,
    lowBatteryAlertPct: 20.0,
    alertsMoisture: true,
    alertsWeather: true,
    alertsFertilizer: true,
    alertsSolar: true,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated user cannot read or write any user profile or subcollection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(buildValidProfile(ALICE_UID, now))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("devices").get()
  );
});

test("Farmer owner can create, read, and partially update own profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(buildValidProfile(ALICE_UID, now))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update of mutable settings
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "en",
      autoIrrigationEnabled: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject shadow ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation blocks Bob from reading or writing Alice's farm data", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(buildValidProfile(ALICE_UID, now))
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      farmerName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("devices").get()
  );
});

test("IoT devices, irrigation logs, sensor snapshots, alerts, and crop plans enforce parity and validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // Empty subcollection list works cleanly
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("devices").get()
  );

  // Create IoT device (NO 'id' field in payload)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("devices").doc("pump_main").set({
      userId: ALICE_UID,
      name: "Main Borewell Pump",
      deviceType: "WATER_PUMP",
      loraNodeId: "LORA-NODE-01",
      operatingMode: "MANUAL",
      desiredStateOn: false,
      reportedStateOn: false,
      connectionStatus: "DEMO",
      powerWatts: 1500.0,
      lastCommandNote: "Initialized",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Toggle pump via partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("devices").doc("pump_main").update({
      desiredStateOn: true,
      reportedStateOn: true,
      lastCommandNote: "Pump turned ON by farmer",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject @DocumentId 'id' inside payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("devices").doc("pump_bad").set({
      id: "pump_bad",
      userId: ALICE_UID,
      name: "Bad Pump",
      deviceType: "WATER_PUMP",
      loraNodeId: "LORA-NODE-01",
      operatingMode: "MANUAL",
      desiredStateOn: false,
      reportedStateOn: false,
      connectionStatus: "DEMO",
      powerWatts: 1500.0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Create IrrigationLog
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("irrigation_logs").doc("log_1").set({
      userId: ALICE_UID,
      cropName: "Paddy (Rice)",
      zoneName: "North Paddy Block",
      triggerSource: "AUTOMATIC",
      actionTaken: "STARTED",
      durationMinutes: 25,
      waterLiters: 1250.0,
      soilMoistureBeforePct: 28.5,
      reason: "Soil moisture below threshold and no rain forecast",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Create SensorSnapshot
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sensor_snapshots").doc("snap_1").set({
      userId: ALICE_UID,
      sourceType: "DEMO_SAMPLE",
      temperatureC: 31.2,
      humidityPct: 68.0,
      soilMoisturePct: 42.5,
      soilTempC: 27.4,
      rainfallMm: 2.4,
      pressureHpa: 1009.5,
      waterLevelPct: 74.0,
      waterFlowLpm: 18.5,
      lightLux: 54200.0,
      solarVoltageV: 18.4,
      solarCurrentA: 4.2,
      batteryVoltageV: 13.1,
      rssiDbm: -78,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Create & acknowledge FarmAlert
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("alerts").doc("alert_1").set({
      userId: ALICE_UID,
      category: "SOIL_MOISTURE",
      severity: "WARNING",
      title: "Low Soil Moisture",
      message: "Soil moisture dropped to 24%. Irrigation recommended.",
      acknowledged: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("alerts").doc("alert_1").update({
      acknowledged: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Create CropPlan
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("crop_plans").doc("plan_1").set({
      userId: ALICE_UID,
      cropName: "Groundnut",
      season: "UPCOMING",
      landAreaAcres: 4.5,
      expectedYieldPerAcreKg: 950.0,
      estimatedTotalProfitInr: 145000.0,
      confidenceScore: 0.86,
      notes: "Suitable for red loam with moderate irrigation",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Future tampered timestamp must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("alerts").doc("alert_bad_ts").set({
      userId: ALICE_UID,
      category: "WEATHER",
      severity: "INFO",
      title: "Future timestamp",
      message: "Should fail",
      acknowledged: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
