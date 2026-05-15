package com.example.nammayantra.models

data class Request(
    var id: String = "",
    var machineId: String = "",
    var machineName: String = "",
    var durationValue: Int = 0,
    var rentalType: String = "Hourly",
    var totalPrice: Double = 0.0,
    var selectedDate: String = "",
    var status: String = "Pending"
)
