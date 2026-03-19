package com.max.vaccinetracker.utils

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.max.vaccinetracker.models.Appointment
import com.max.vaccinetracker.models.User
import com.max.vaccinetracker.models.VaccinationCenter
import com.max.vaccinetracker.models.VaccinationRecord

class DataManager {

    private val db: FirebaseFirestore = Firebase.firestore

    // Collections
    private val usersCol = db.collection("users")
    private val appointmentsCol = db.collection("appointments")
    private val recordsCol = db.collection("vaccination_records")
    private val centersCol = db.collection("vaccination_centers")

    // USER OPERATIONS
    fun saveUser(user: User, onComplete: (Boolean) -> Unit = {}) {
        usersCol.document(user.userId).set(user)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun getUserByEmail(email: String, onResult: (User?) -> Unit) {
        usersCol.whereEqualTo("email", email).get()
            .addOnSuccessListener { docs ->
                onResult(docs.documents.firstOrNull()?.toObject(User::class.java))
            }
            .addOnFailureListener { onResult(null) }
    }

    fun getUserById(userId: String, onResult: (User?) -> Unit) {
        usersCol.document(userId).get()
            .addOnSuccessListener { doc ->
                onResult(if (doc.exists()) doc.toObject(User::class.java) else null)
            }
            .addOnFailureListener { onResult(null) }
    }

    fun getAllUsers(onResult: (List<User>) -> Unit) {
        usersCol.whereEqualTo("role", "USER").get()
            .addOnSuccessListener { docs ->
                onResult(docs.mapNotNull { it.toObject(User::class.java) })
            }
            .addOnFailureListener { onResult(emptyList()) }
    }

    fun deleteUser(userId: String, onComplete: (Boolean) -> Unit = {}) {
        usersCol.document(userId).delete()
            .addOnSuccessListener {
                // Cascade delete appointments
                appointmentsCol.whereEqualTo("userId", userId).get()
                    .addOnSuccessListener { docs ->
                        docs.forEach { it.reference.delete() }
                    }
                // Cascade delete records
                recordsCol.whereEqualTo("userId", userId).get()
                    .addOnSuccessListener { docs ->
                        docs.forEach { it.reference.delete() }
                    }
                onComplete(true)
            }
            .addOnFailureListener { onComplete(false) }
    }

    // APPOINTMENT OPERATIONS
    fun saveAppointment(appointment: Appointment, onComplete: (Boolean) -> Unit = {}) {
        appointmentsCol.document(appointment.appointmentId).set(appointment)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun getAllAppointments(onResult: (List<Appointment>) -> Unit) {
        appointmentsCol.get()
            .addOnSuccessListener { docs ->
                onResult(docs.mapNotNull { it.toObject(Appointment::class.java) }
                    .sortedBy { it.appointmentDate })
            }
            .addOnFailureListener { onResult(emptyList()) }
    }

    fun getUserAppointments(userId: String, onResult: (List<Appointment>) -> Unit) {
        appointmentsCol.whereEqualTo("userId", userId).get()
            .addOnSuccessListener { docs ->
                onResult(docs.mapNotNull { it.toObject(Appointment::class.java) })
            }
            .addOnFailureListener { onResult(emptyList()) }
    }

    fun deleteAppointment(appointmentId: String, onComplete: (Boolean) -> Unit = {}) {
        appointmentsCol.document(appointmentId).delete()
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    // VACCINATION RECORD OPERATIONS
    fun saveVaccinationRecord(record: VaccinationRecord, onComplete: (Boolean) -> Unit = {}) {
        recordsCol.document(record.recordId).set(record)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun getAllVaccinationRecords(onResult: (List<VaccinationRecord>) -> Unit) {
        recordsCol.get()
            .addOnSuccessListener { docs ->
                onResult(docs.mapNotNull { it.toObject(VaccinationRecord::class.java) })
            }
            .addOnFailureListener { onResult(emptyList()) }
    }

    fun getUserVaccinationRecords(userId: String, onResult: (List<VaccinationRecord>) -> Unit) {
        recordsCol.whereEqualTo("userId", userId).get()
            .addOnSuccessListener { docs ->
                onResult(docs.mapNotNull { it.toObject(VaccinationRecord::class.java) })
            }
            .addOnFailureListener { onResult(emptyList()) }
    }

    // VACCINATION CENTER OPERATIONS
    fun saveCenter(center: VaccinationCenter, onComplete: (Boolean) -> Unit = {}) {
        centersCol.document(center.centerId).set(center)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun getAllCenters(onResult: (List<VaccinationCenter>) -> Unit) {
        centersCol.get()
            .addOnSuccessListener { docs ->
                onResult(docs.mapNotNull { it.toObject(VaccinationCenter::class.java) })
            }
            .addOnFailureListener { onResult(emptyList()) }
    }

    fun deleteCenter(centerId: String, onComplete: (Boolean) -> Unit = {}) {
        centersCol.document(centerId).delete()
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun getSlotBookingCount(centerId: String, date: String, time: String, onResult: (Int) -> Unit) {
        appointmentsCol
            .whereEqualTo("centerId", centerId)
            .whereEqualTo("appointmentDate", date)
            .whereEqualTo("appointmentTime", time)
            .get()
            .addOnSuccessListener { docs ->
                val count = docs.count { it.getString("status") != "Cancelled" }
                onResult(count)
            }
            .addOnFailureListener { onResult(0) }
    }

    fun isSlotAvailable(centerId: String, date: String, time: String, onResult: (Boolean, Int, Int) -> Unit) {
        centersCol.document(centerId).get()
            .addOnSuccessListener { doc ->
                val center = doc.toObject(VaccinationCenter::class.java)
                if (center == null) { onResult(false, 0, 0); return@addOnSuccessListener }
                getSlotBookingCount(centerId, date, time) { booked ->
                    onResult(booked < center.slotCapacity, booked, center.slotCapacity)
                }
            }
            .addOnFailureListener { onResult(false, 0, 0) }
    }
}