package com.example

import android.app.Application
import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions

class SmartChargeApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        ensureFirebaseInitialized(this)
    }

    companion object {
        fun ensureFirebaseInitialized(context: Context) {
            try {
                if (FirebaseApp.getApps(context).isEmpty()) {
                    val options = FirebaseOptions.Builder()
                        .setApplicationId("1:201139656604:android:smartchargeev")
                        .setApiKey("AIzaSySmartChargeEV2026ApiKeyPlaceholder")
                        .setProjectId("smartcharge-ev-app")
                        .build()
                    FirebaseApp.initializeApp(context, options)
                    Log.i("SmartChargeApplication", "FirebaseApp initialized programmatically.")
                }
            } catch (e: Exception) {
                Log.w("SmartChargeApplication", "FirebaseApp initialization note: ${e.message}")
            }
        }
    }
}
