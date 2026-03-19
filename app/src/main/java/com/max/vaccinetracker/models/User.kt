package com.max.vaccinetracker.models

data class User(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val idNumber: String = "",
    val dateOfBirth: String = "",
    val phoneNumber: String = "",
    val role: String = "USER"
)
