package com.example.data

import android.util.Log
import com.example.model.EmergencyContact
import com.example.model.EvVehicle
import com.example.model.UserAccount
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions

class FirestoreRepository {

    private val db: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Throwable) {
            Log.w("FirestoreRepository", "FirebaseFirestore initialization notice: ${e.message}")
            null
        }
    }

    private var profileListener: ListenerRegistration? = null
    private var vehicleListener: ListenerRegistration? = null

    // Save or update UserAccount in Firestore collection "users"
    fun saveUserProfile(
        user: UserAccount,
        onComplete: (Boolean, String?) -> Unit
    ) {
        val firestore = db
        if (firestore == null) {
            onComplete(false, "Firestore service unavailable")
            return
        }

        val emergencyContactsList = user.emergencyContacts.map { contact ->
            mapOf(
                "id" to contact.id,
                "name" to contact.name,
                "relationship" to contact.relationship,
                "phone" to contact.phone,
                "isPrimary" to contact.isPrimary
            )
        }

        val userMap = hashMapOf<String, Any>(
            "id" to user.id,
            "name" to user.name,
            "email" to user.email,
            "phone" to user.phone,
            "evModelName" to user.evModelName,
            "batteryCapacityKwh" to user.batteryCapacityKwh,
            "profileAvatarUrl" to user.profileAvatarUrl,
            "bloodGroup" to user.bloodGroup,
            "medicalNotes" to user.medicalNotes,
            "savedStationIds" to user.savedStationIds,
            "emergencyContacts" to emergencyContactsList,
            "updatedAt" to System.currentTimeMillis()
        )

        firestore.collection("users").document(user.id)
            .set(userMap, SetOptions.merge())
            .addOnSuccessListener {
                Log.d("FirestoreRepository", "User profile saved successfully for ${user.id}")
                onComplete(true, null)
            }
            .addOnFailureListener { e ->
                Log.e("FirestoreRepository", "Error saving user profile", e)
                onComplete(false, e.localizedMessage ?: "Failed to save profile to Firestore")
            }
    }

    // Fetch UserAccount from Firestore document
    fun fetchUserProfile(
        userId: String,
        onResult: (UserAccount?, String?) -> Unit
    ) {
        val firestore = db
        if (firestore == null) {
            onResult(null, "Firestore service unavailable")
            return
        }

        firestore.collection("users").document(userId)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val user = mapDocumentToUserAccount(doc.id, doc.data)
                    onResult(user, null)
                } else {
                    onResult(null, "No document found for user ID: $userId")
                }
            }
            .addOnFailureListener { e ->
                Log.e("FirestoreRepository", "Error fetching user profile", e)
                onResult(null, e.localizedMessage ?: "Failed to fetch profile")
            }
    }

    // Real-time listener for user profile changes
    fun observeUserProfile(
        userId: String,
        onUpdate: (UserAccount) -> Unit
    ) {
        profileListener?.remove()
        val firestore = db ?: return

        profileListener = firestore.collection("users").document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreRepository", "Listen failed for user $userId", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val user = mapDocumentToUserAccount(snapshot.id, snapshot.data)
                    if (user != null) {
                        onUpdate(user)
                    }
                }
            }
    }

    // Save EvVehicle details in Firestore collection "vehicles"
    fun saveVehicleDetails(
        userId: String,
        vehicle: EvVehicle,
        onComplete: (Boolean, String?) -> Unit
    ) {
        val firestore = db
        if (firestore == null) {
            onComplete(false, "Firestore service unavailable")
            return
        }

        val vehicleMap = hashMapOf<String, Any>(
            "batteryPercent" to vehicle.batteryPercent,
            "estimatedRangeKm" to vehicle.estimatedRangeKm,
            "maxRangeKm" to vehicle.maxRangeKm,
            "batteryTempC" to vehicle.batteryTempC,
            "voltageV" to vehicle.voltageV,
            "sohPercent" to vehicle.sohPercent,
            "cellBalanceOk" to vehicle.cellBalanceOk,
            "tpmsFrontBar" to vehicle.tpmsFrontBar,
            "tpmsRearBar" to vehicle.tpmsRearBar,
            "motorTempC" to vehicle.motorTempC,
            "isCharging" to vehicle.isCharging,
            "currentSpeedKmh" to vehicle.currentSpeedKmh,
            "odometerKm" to vehicle.odometerKm,
            "isRiding" to vehicle.isRiding,
            "currentDriveMode" to vehicle.currentDriveMode,
            "updatedAt" to System.currentTimeMillis()
        )

        firestore.collection("vehicles").document(userId)
            .set(vehicleMap, SetOptions.merge())
            .addOnSuccessListener {
                Log.d("FirestoreRepository", "Vehicle details saved for user $userId")
                onComplete(true, null)
            }
            .addOnFailureListener { e ->
                Log.e("FirestoreRepository", "Error saving vehicle details", e)
                onComplete(false, e.localizedMessage ?: "Failed to save vehicle details")
            }
    }

    // Fetch EvVehicle details from Firestore document
    fun fetchVehicleDetails(
        userId: String,
        onResult: (EvVehicle?, String?) -> Unit
    ) {
        val firestore = db
        if (firestore == null) {
            onResult(null, "Firestore service unavailable")
            return
        }

        firestore.collection("vehicles").document(userId)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val vehicle = mapDocumentToEvVehicle(doc.data)
                    onResult(vehicle, null)
                } else {
                    onResult(null, "No vehicle details found for user $userId")
                }
            }
            .addOnFailureListener { e ->
                Log.e("FirestoreRepository", "Error fetching vehicle details", e)
                onResult(null, e.localizedMessage ?: "Failed to fetch vehicle details")
            }
    }

    // Real-time listener for vehicle details changes
    fun observeVehicleDetails(
        userId: String,
        onUpdate: (EvVehicle) -> Unit
    ) {
        vehicleListener?.remove()
        val firestore = db ?: return

        vehicleListener = firestore.collection("vehicles").document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreRepository", "Listen failed for vehicle $userId", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val vehicle = mapDocumentToEvVehicle(snapshot.data)
                    onUpdate(vehicle)
                }
            }
    }

    fun stopObserving() {
        profileListener?.remove()
        profileListener = null
        vehicleListener?.remove()
        vehicleListener = null
    }

    @Suppress("UNCHECKED_CAST")
    private fun mapDocumentToUserAccount(id: String, data: Map<String, Any>?): UserAccount? {
        if (data == null) return null

        val name = data["name"] as? String ?: "EV Rider"
        val email = data["email"] as? String ?: ""
        val phone = data["phone"] as? String ?: ""
        val evModelName = data["evModelName"] as? String ?: "Ather 450X Gen 3"
        val batteryCapacityKwh = (data["batteryCapacityKwh"] as? Number)?.toDouble() ?: 3.8
        val profileAvatarUrl = data["profileAvatarUrl"] as? String ?: ""
        val bloodGroup = data["bloodGroup"] as? String ?: "O+"
        val medicalNotes = data["medicalNotes"] as? String ?: "No known allergies"
        val savedStationIds = (data["savedStationIds"] as? List<*>)?.filterIsInstance<String>() ?: emptyList()

        val contactsRaw = data["emergencyContacts"] as? List<Map<String, Any>> ?: emptyList()
        val contacts = contactsRaw.map { c ->
            EmergencyContact(
                id = c["id"] as? String ?: "c_${System.currentTimeMillis()}",
                name = c["name"] as? String ?: "Emergency Contact",
                relationship = c["relationship"] as? String ?: "Family",
                phone = c["phone"] as? String ?: "",
                isPrimary = c["isPrimary"] as? Boolean ?: false
            )
        }

        return UserAccount(
            id = id,
            name = name,
            email = email,
            phone = phone,
            evModelName = evModelName,
            batteryCapacityKwh = batteryCapacityKwh,
            profileAvatarUrl = profileAvatarUrl,
            emergencyContacts = contacts,
            savedStationIds = savedStationIds,
            bloodGroup = bloodGroup,
            medicalNotes = medicalNotes
        )
    }

    private fun mapDocumentToEvVehicle(data: Map<String, Any>?): EvVehicle {
        if (data == null) return EvVehicle()

        return EvVehicle(
            batteryPercent = (data["batteryPercent"] as? Number)?.toInt() ?: 84,
            estimatedRangeKm = (data["estimatedRangeKm"] as? Number)?.toInt() ?: 126,
            maxRangeKm = (data["maxRangeKm"] as? Number)?.toInt() ?: 150,
            batteryTempC = (data["batteryTempC"] as? Number)?.toDouble() ?: 31.5,
            voltageV = (data["voltageV"] as? Number)?.toDouble() ?: 51.2,
            sohPercent = (data["sohPercent"] as? Number)?.toInt() ?: 96,
            cellBalanceOk = data["cellBalanceOk"] as? Boolean ?: true,
            tpmsFrontBar = (data["tpmsFrontBar"] as? Number)?.toDouble() ?: 2.3,
            tpmsRearBar = (data["tpmsRearBar"] as? Number)?.toDouble() ?: 2.5,
            motorTempC = (data["motorTempC"] as? Number)?.toDouble() ?: 42.0,
            isCharging = data["isCharging"] as? Boolean ?: false,
            currentSpeedKmh = (data["currentSpeedKmh"] as? Number)?.toInt() ?: 0,
            odometerKm = (data["odometerKm"] as? Number)?.toDouble() ?: 4280.5,
            isRiding = data["isRiding"] as? Boolean ?: false,
            currentDriveMode = data["currentDriveMode"] as? String ?: "ECO"
        )
    }
}
