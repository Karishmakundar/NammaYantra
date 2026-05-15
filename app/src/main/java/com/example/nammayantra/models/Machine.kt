package com.example.nammayantra.models

import java.io.Serializable

data class Machine(
    var id: String = "",
    var name: String = "",
    var type: String = "", // "Tractor", "Harvester", "Sprayer"
    var hourlyRate: Double = 0.0,
    var dailyRate: Double = 0.0,
    var distanceKm: Double = 0.0,
    var conditionRating: Double = 0.0, // out of 5.0
    var lastServiceDate: String = "",
    var isAvailable: Boolean = true,
    var imageUrl: String = "" // Placeholder for future
) : Serializable
