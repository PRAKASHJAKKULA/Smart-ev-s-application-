package com.example.data

import android.util.Log
import com.example.model.ChargingStation
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions

class StationBackendService {

    private val db: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Throwable) {
            Log.w("StationBackendService", "Firestore notice: ${e.message}")
            null
        }
    }

    private var stationsListener: ListenerRegistration? = null

    fun fetchNearbyStations(
        onSuccess: (List<ChargingStation>) -> Unit,
        onError: (String) -> Unit
    ) {
        val firestore = db
        if (firestore == null) {
            onSuccess(SampleData.chargingStations)
            return
        }

        firestore.collection("stations")
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (querySnapshot.isEmpty) {
                    // Seed sample stations into Firestore if empty
                    seedDefaultStations(firestore)
                    onSuccess(SampleData.chargingStations)
                } else {
                    val stations = querySnapshot.documents.mapNotNull { doc ->
                        mapDocToChargingStation(doc.id, doc.data)
                    }
                    onSuccess(if (stations.isEmpty()) SampleData.chargingStations else stations)
                }
            }
            .addOnFailureListener { e ->
                Log.e("StationBackendService", "Error fetching stations, using fallback", e)
                onSuccess(SampleData.chargingStations)
            }
    }

    fun observeStationsRealtime(
        onUpdate: (List<ChargingStation>) -> Unit
    ) {
        stationsListener?.remove()
        val firestore = db ?: return

        stationsListener = firestore.collection("stations")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("StationBackendService", "Realtime listen failed", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && !snapshot.isEmpty) {
                    val stations = snapshot.documents.mapNotNull { doc ->
                        mapDocToChargingStation(doc.id, doc.data)
                    }
                    onUpdate(stations)
                }
            }
    }

    fun stopObserving() {
        stationsListener?.remove()
        stationsListener = null
    }

    private fun seedDefaultStations(firestore: FirebaseFirestore) {
        SampleData.chargingStations.forEach { station ->
            val map = hashMapOf<String, Any>(
                "id" to station.id,
                "name" to station.name,
                "provider" to station.provider,
                "distanceKm" to station.distanceKm,
                "totalSockets" to station.totalSockets,
                "availableSockets" to station.availableSockets,
                "chargingPowerKw" to station.chargingPowerKw,
                "chargerType" to station.chargerType,
                "pricePerKwh" to station.pricePerKwh,
                "rating" to station.rating,
                "address" to station.address,
                "phone" to station.phone,
                "latitude" to station.latitude,
                "longitude" to station.longitude,
                "isPartner" to station.isPartner,
                "amenities" to station.amenities
            )
            firestore.collection("stations").document(station.id).set(map, SetOptions.merge())
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun mapDocToChargingStation(id: String, data: Map<String, Any>?): ChargingStation? {
        if (data == null) return null
        return ChargingStation(
            id = id,
            name = data["name"] as? String ?: "EV Charging Hub",
            provider = data["provider"] as? String ?: "SmartCharge Partner",
            distanceKm = (data["distanceKm"] as? Number)?.toDouble() ?: 2.4,
            totalSockets = (data["totalSockets"] as? Number)?.toInt() ?: 6,
            availableSockets = (data["availableSockets"] as? Number)?.toInt() ?: 4,
            chargingPowerKw = (data["chargingPowerKw"] as? Number)?.toInt() ?: 30,
            chargerType = data["chargerType"] as? String ?: "DC Fast Charger",
            pricePerKwh = (data["pricePerKwh"] as? Number)?.toDouble() ?: 18.5,
            rating = (data["rating"] as? Number)?.toDouble() ?: 4.8,
            address = data["address"] as? String ?: "Main Highway Rd",
            phone = data["phone"] as? String ?: "+91 98000 00000",
            latitude = (data["latitude"] as? Number)?.toDouble() ?: 12.9716,
            longitude = (data["longitude"] as? Number)?.toDouble() ?: 77.5946,
            isPartner = data["isPartner"] as? Boolean ?: true,
            amenities = (data["amenities"] as? List<*>)?.filterIsInstance<String>() ?: listOf("Restroom", "Café")
        )
    }
}
