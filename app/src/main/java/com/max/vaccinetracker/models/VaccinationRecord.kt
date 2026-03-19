package com.max.vaccinetracker.models

data class VaccinationRecord(
    val recordId: String = "",
    val userId: String = "",
    val vaccineName: String = "",
    val vaccinationDate: String = "",
    val doseNumber: String = "",
    val batchNumber: String = "",
    val vaccinationSite: String = "",
    val administeredBy: String = ""
)