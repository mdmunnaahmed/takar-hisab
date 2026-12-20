package com.example

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions

class TakaFlowApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ensureFirebaseInitialized()
    }

    private fun ensureFirebaseInitialized() {
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                val options = FirebaseOptions.Builder()
                    .setApiKey("AIzaSyDummyApiKeyForLocalDev12345")
                    .setApplicationId("1:123456789012:android:abcdef1234567890")
                    .setProjectId("takaflow-dev-dummy")
                    .setGcmSenderId("123456789012")
                    .build()
                FirebaseApp.initializeApp(this, options)
                Log.i("TakaFlowApplication", "Initialized fallback FirebaseApp for local development")
            }
        } catch (e: Exception) {
            Log.e("TakaFlowApplication", "Failed to initialize FirebaseApp", e)
        }
    }
}
