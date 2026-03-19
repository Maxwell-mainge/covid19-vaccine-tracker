package com.max.vaccinetracker.ui.auth

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.max.vaccinetracker.R
import com.max.vaccinetracker.models.User
import com.max.vaccinetracker.utils.DataManager
import java.util.Calendar
import java.util.UUID

class RegisterActivity : AppCompatActivity() {

    private lateinit var nameInput: TextInputEditText
    private lateinit var emailInput: TextInputEditText
    private lateinit var passwordInput: TextInputEditText
    private lateinit var confirmPasswordInput: TextInputEditText
    private lateinit var idNumberInput: TextInputEditText
    private lateinit var dobInput: TextInputEditText
    private lateinit var phoneInput: TextInputEditText
    private lateinit var registerButton: Button

    private lateinit var auth: FirebaseAuth
    private lateinit var dataManager: DataManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()
        dataManager = DataManager()

        nameInput = findViewById(R.id.nameInput)
        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput)
        idNumberInput = findViewById(R.id.idNumberInput)
        dobInput = findViewById(R.id.dobInput)
        phoneInput = findViewById(R.id.phoneInput)
        registerButton = findViewById(R.id.registerButton)

        dobInput.isFocusable = false
        dobInput.isClickable = true
        dobInput.setOnClickListener { showDobPicker() }

        registerButton.setOnClickListener { performRegistration() }
    }

    private fun showDobPicker() {
        val cal = Calendar.getInstance()
        cal.add(Calendar.YEAR, -25)
        val picker = DatePickerDialog(this, { _, year, month, day ->
            dobInput.setText(String.format("%04d-%02d-%02d", year, month + 1, day))
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
        picker.datePicker.maxDate = System.currentTimeMillis()
        picker.show()
    }

    private fun performRegistration() {
        val name = nameInput.text.toString().trim()
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString().trim()
        val confirmPassword = confirmPasswordInput.text.toString().trim()
        val idNumber = idNumberInput.text.toString().trim()
        val dob = dobInput.text.toString().trim()
        val phone = phoneInput.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() ||
            confirmPassword.isEmpty() || idNumber.isEmpty() || dob.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }

        if (idNumber.length < 6) {
            Toast.makeText(this, "ID number must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return
        }

        if (phone.length < 10) {
            Toast.makeText(this, "Phone number must be at least 10 digits", Toast.LENGTH_SHORT).show()
            return
        }

        registerButton.isEnabled = false
        registerButton.text = "Creating account..."

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: UUID.randomUUID().toString()
                val newUser = User(
                    userId = uid,
                    name = name,
                    email = email,
                    password = "", // Firebase Auth handles passwords, not us
                    idNumber = idNumber,
                    dateOfBirth = dob,
                    phoneNumber = phone,
                    role = "USER"
                )
                dataManager.saveUser(newUser) { success ->
                    if (success) {
                        auth.signOut() // Force them to log in properly
                        Toast.makeText(this, "Registration successful! Please login.", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, "Failed to save profile. Try again.", Toast.LENGTH_SHORT).show()
                        result.user?.delete()
                        resetButton()
                    }
                }
            }
            .addOnFailureListener { e ->
                val msg = when {
                    e.message?.contains("email address is already in use") == true -> "Email already registered"
                    else -> "Registration failed: ${e.message}"
                }
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                resetButton()
            }
    }

    private fun resetButton() {
        registerButton.isEnabled = true
        registerButton.text = "Register"
    }
}