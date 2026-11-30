package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.firebase.OperationType
import com.example.core.firebase.handleFirestoreError
import com.example.data.model.CropPlan
import com.example.data.model.FarmAlert
import com.example.data.model.FarmerProfile
import com.example.data.model.IoTDevice
import com.example.data.model.IrrigationLog
import com.example.data.model.SensorSnapshot
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AgroFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeProfile(userId: String): Flow<FarmerProfile?> = flow {
        require(userId.isNotBlank()) { "userId cannot be blank" }
        val docRef = db.collection("users").document(userId)
        emitAll(
            docRef.snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(FarmerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, docRef.path, userId)
                    throw error
                }
        )
    }

    fun observeDevices(userId: String): Flow<List<IoTDevice>> = flow {
        require(userId.isNotBlank()) { "userId cannot be blank" }
        val colRef = db.collection("users").document(userId).collection("devices")
        emitAll(
            colRef.snapshots()
                .map { snap ->
                    snap.toObjects(IoTDevice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, colRef.path, userId)
                    throw error
                }
        )
    }

    fun observeIrrigationLogs(userId: String): Flow<List<IrrigationLog>> = flow {
        require(userId.isNotBlank()) { "userId cannot be blank" }
        val colRef = db.collection("users").document(userId).collection("irrigation_logs")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(30)
        emitAll(
            colRef.snapshots()
                .map { snap ->
                    snap.toObjects(IrrigationLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, "users/$userId/irrigation_logs", userId)
                    throw error
                }
        )
    }

    fun observeSensorSnapshots(userId: String): Flow<List<SensorSnapshot>> = flow {
        require(userId.isNotBlank()) { "userId cannot be blank" }
        val colRef = db.collection("users").document(userId).collection("sensor_snapshots")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(24)
        emitAll(
            colRef.snapshots()
                .map { snap ->
                    snap.toObjects(SensorSnapshot::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, "users/$userId/sensor_snapshots", userId)
                    throw error
                }
        )
    }

    fun observeAlerts(userId: String): Flow<List<FarmAlert>> = flow {
        require(userId.isNotBlank()) { "userId cannot be blank" }
        val colRef = db.collection("users").document(userId).collection("alerts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(40)
        emitAll(
            colRef.snapshots()
                .map { snap ->
                    snap.toObjects(FarmAlert::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, "users/$userId/alerts", userId)
                    throw error
                }
        )
    }

    fun observeCropPlans(userId: String): Flow<List<CropPlan>> = flow {
        require(userId.isNotBlank()) { "userId cannot be blank" }
        val colRef = db.collection("users").document(userId).collection("crop_plans")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(20)
        emitAll(
            colRef.snapshots()
                .map { snap ->
                    snap.toObjects(CropPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, "users/$userId/crop_plans", userId)
                    throw error
                }
        )
    }

    suspend fun ensureInitialUserWorkspace(
        preferredLanguageCode: String,
        displayName: String?,
        email: String?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userDoc = db.collection("users").document(uid)
            docPath = userDoc.path
            val snapshot = userDoc.get().await()
            if (!snapshot.exists()) {
                val initialProfile = FarmerProfile(
                    userId = uid,
                    farmerName = displayName?.takeIf { it.isNotBlank() } ?: "Farmer",
                    email = email,
                    preferredLanguage = preferredLanguageCode
                )
                userDoc.set(initialProfile.toCreateMap(uid)).await()
            }

            val devicesSnap = userDoc.collection("devices").limit(1).get().await()
            if (devicesSnap.isEmpty) {
                val defaults = listOf(
                    "pump_main" to IoTDevice(
                        name = "Main Borewell Pump",
                        deviceType = "WATER_PUMP",
                        loraNodeId = "LORA-NODE-01",
                        operatingMode = "AUTOMATIC",
                        desiredStateOn = false,
                        reportedStateOn = false,
                        connectionStatus = "DEMO",
                        powerWatts = 1490.0,
                        lastCommandNote = "Ready on LoRa channel"
                    ),
                    "valve_drip_north" to IoTDevice(
                        name = "Drip Valve - North Plot",
                        deviceType = "IRRIGATION_VALVE",
                        loraNodeId = "LORA-NODE-01",
                        operatingMode = "AUTOMATIC",
                        desiredStateOn = false,
                        reportedStateOn = false,
                        connectionStatus = "DEMO",
                        powerWatts = 24.0,
                        lastCommandNote = "Solenoid closed"
                    ),
                    "motor_sprinkler" to IoTDevice(
                        name = "Sprinkler Booster Motor",
                        deviceType = "SPRINKLER_MOTOR",
                        loraNodeId = "LORA-NODE-02",
                        operatingMode = "MANUAL",
                        desiredStateOn = false,
                        reportedStateOn = false,
                        connectionStatus = "DEMO",
                        powerWatts = 746.0,
                        lastCommandNote = "Standby"
                    ),
                    "relay_fertigation" to IoTDevice(
                        name = "Fertigation Dosing Relay",
                        deviceType = "FERTIGATION_RELAY",
                        loraNodeId = "LORA-NODE-02",
                        operatingMode = "MANUAL",
                        desiredStateOn = false,
                        reportedStateOn = false,
                        connectionStatus = "DEMO",
                        powerWatts = 45.0,
                        lastCommandNote = "Standby"
                    )
                )
                defaults.forEach { (docId, device) ->
                    userDoc.collection("devices").document(docId).set(device.toCreateMap(uid)).await()
                }
            }

            val alertsSnap = userDoc.collection("alerts").limit(1).get().await()
            if (alertsSnap.isEmpty) {
                val starterAlerts = listOf(
                    FarmAlert(
                        category = "SOIL_MOISTURE",
                        severity = "WARNING",
                        title = "Soil Moisture Check",
                        message = "Monitor root-zone moisture closely before midday heat. Smart irrigation evaluates rainfall before starting.",
                        acknowledged = false
                    ),
                    FarmAlert(
                        category = "FERTILIZER",
                        severity = "INFO",
                        title = "Crop Stage Nutrient Reminder",
                        message = "Review vegetative-stage organic & basal nutrient schedule in Seasonal Advice before applying inputs.",
                        acknowledged = false
                    ),
                    FarmAlert(
                        category = "WATER_LEVEL",
                        severity = "INFO",
                        title = "Storage Tank Telemetry",
                        message = "Configure your ESP32 LoRa Gateway URL in Settings for live tank float & ultrasonic alerts.",
                        acknowledged = false
                    )
                )
                starterAlerts.forEach { alert ->
                    userDoc.collection("alerts").document().set(alert.toCreateMap(uid)).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(profile: FarmerProfile): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val payload = mutableMapOf<String, Any>(
                "farmerName" to profile.farmerName.ifBlank { "Farmer" }.take(60),
                "farmName" to profile.farmName.ifBlank { "My Farm" }.take(80),
                "regionName" to profile.regionName.ifBlank { "Thanjavur, Tamil Nadu" }.take(80),
                "latitude" to profile.latitude.coerceIn(-90.0, 90.0),
                "longitude" to profile.longitude.coerceIn(-180.0, 180.0),
                "landAreaAcres" to profile.landAreaAcres.coerceIn(0.1, 10000.0),
                "soilType" to profile.soilType.ifBlank { "Alluvial" }.take(40),
                "primaryCrop" to profile.primaryCrop.ifBlank { "Paddy (Rice)" }.take(50),
                "growthStage" to profile.growthStage.ifBlank { "VEGETATIVE" }.take(30),
                "preferredLanguage" to profile.preferredLanguage.ifBlank { "en" }.take(10),
                "autoIrrigationEnabled" to profile.autoIrrigationEnabled,
                "soilMoistureThresholdPct" to profile.soilMoistureThresholdPct.coerceIn(5.0, 95.0),
                "lowBatteryAlertPct" to profile.lowBatteryAlertPct.coerceIn(5.0, 50.0),
                "alertsMoisture" to profile.alertsMoisture,
                "alertsWeather" to profile.alertsWeather,
                "alertsFertilizer" to profile.alertsFertilizer,
                "alertsSolar" to profile.alertsSolar,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            profile.phoneNumber?.let { payload["phoneNumber"] = it.take(20) }
            profile.gatewayUrl?.let { payload["gatewayUrl"] = it.take(200) }
            profile.loraNodeId?.let { payload["loraNodeId"] = it.take(64) }
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePreferredLanguage(languageCode: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "preferredLanguage" to languageCode.take(10),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateDeviceState(
        deviceId: String,
        desiredOn: Boolean,
        reportedOn: Boolean,
        operatingMode: String,
        connectionStatus: String,
        note: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/devices/$deviceId"
        return try {
            val uid = requireUserId()
            require(deviceId.isNotBlank()) { "deviceId cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("devices").document(deviceId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "desiredStateOn" to desiredOn,
                    "reportedStateOn" to reportedOn,
                    "operatingMode" to operatingMode,
                    "connectionStatus" to connectionStatus,
                    "lastCommandNote" to note.take(160),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addIrrigationLog(log: IrrigationLog): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/irrigation_logs"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("irrigation_logs").document()
            docPath = docRef.path
            docRef.set(log.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addSensorSnapshot(snapshot: SensorSnapshot): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sensor_snapshots"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("sensor_snapshots").document()
            docPath = docRef.path
            docRef.set(snapshot.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addAlert(alert: FarmAlert): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/alerts"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("alerts").document()
            docPath = docRef.path
            docRef.set(alert.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun acknowledgeAlert(alertId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/alerts/$alertId"
        return try {
            val uid = requireUserId()
            require(alertId.isNotBlank()) { "alertId cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("alerts").document(alertId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "acknowledged" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveCropPlan(plan: CropPlan): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/crop_plans"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("crop_plans").document()
            docPath = docRef.path
            docRef.set(plan.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    private fun logStreamError(
        error: Throwable,
        op: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exToLog = firestoreError ?: (error as? Exception)
        if (exToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exToLog, op, path)
        }
    }
}
