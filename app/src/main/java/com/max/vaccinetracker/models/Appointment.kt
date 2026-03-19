package com.max.vaccinetracker.models

data class Appointment(
    val appointmentId: String = "",
    val userId: String = "",
    val centerId: String = "",
    val appointmentDate: String = "",
    val appointmentTime: String = "",
    val location: String = "",
    val doseNumber: String = "",
    val status: String = "Pending"
)