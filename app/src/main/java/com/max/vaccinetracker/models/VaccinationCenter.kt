package com.max.vaccinetracker.models

data class VaccinationCenter(
    val centerId: String = "",
    val name: String = "",
    val location: String = "",
    val slotCapacity: Int = 5
)