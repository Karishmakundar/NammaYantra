package com.example.nammayantra

import android.app.Application
import com.google.firebase.database.FirebaseDatabase

class NammaYantraApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Enable disk persistence so the app works perfectly offline
        // and immediately shows locally saved requests!
        val database = FirebaseDatabase.getInstance("https://namma-yantra-ff503-default-rtdb.asia-southeast1.firebasedatabase.app")
        database.setPersistenceEnabled(true)
    }
}
