package com.max.vaccinetracker.ui.user

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.max.vaccinetracker.R
import com.max.vaccinetracker.ui.auth.LoginActivity
import com.max.vaccinetracker.utils.DataManager
import com.max.vaccinetracker.utils.SessionManager
import java.util.Calendar

class ProfileActivity : AppCompatActivity() {

    private lateinit var rootScrollView: ScrollView
    private lateinit var backButton: ImageButton
    private lateinit var pageTitle: TextView
    private lateinit var avatarText: TextView
    private lateinit var nameInput: TextInputEditText
    private lateinit var emailInput: TextInputEditText
    private lateinit var phoneInput: TextInputEditText
    private lateinit var dobInput: TextInputEditText
    private lateinit var idNumberInput: TextInputEditText
    private lateinit var nameLayout: TextInputLayout
    private lateinit var emailLayout: TextInputLayout
    private lateinit var phoneLayout: TextInputLayout
    private lateinit var dobLayout: TextInputLayout
    private lateinit var idNumberLayout: TextInputLayout
    private lateinit var saveButton: Button
    private lateinit var deleteAccountButton: Button

    private lateinit var dataManager: DataManager
    private lateinit var sessionManager: SessionManager

    private val themePrefs by lazy { getSharedPreferences("UserTheme", Context.MODE_PRIVATE) }
    private var isDarkMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        dataManager = DataManager()
        sessionManager = SessionManager(this)

        rootScrollView = findViewById(R.id.rootScrollView)
        backButton = findViewById(R.id.backButton)
        pageTitle = findViewById(R.id.pageTitle)
        avatarText = findViewById(R.id.avatarText)
        nameInput = findViewById(R.id.nameInput)
        emailInput = findViewById(R.id.emailInput)
        phoneInput = findViewById(R.id.phoneInput)
        dobInput = findViewById(R.id.dobInput)
        idNumberInput = findViewById(R.id.idNumberInput)
        nameLayout = findViewById(R.id.nameLayout)
        emailLayout = findViewById(R.id.emailLayout)
        phoneLayout = findViewById(R.id.phoneLayout)
        dobLayout = findViewById(R.id.dobLayout)
        idNumberLayout = findViewById(R.id.idNumberLayout)
        saveButton = findViewById(R.id.saveButton)
        deleteAccountButton = findViewById(R.id.deleteAccountButton)

        isDarkMode = themePrefs.getBoolean("is_dark", false)
        applyTheme()
        loadProfile()

        dobInput.isFocusable = false
        dobInput.isClickable = true
        dobInput.setOnClickListener { showDobPicker() }

        backButton.setOnClickListener { finish() }
        saveButton.setOnClickListener { saveProfile() }

        deleteAccountButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to permanently delete your account? This cannot be undone.")
                .setPositiveButton("Delete") { _, _ -> deleteAccount() }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun showDobPicker() {
        val cal = Calendar.getInstance()
        val existing = dobInput.text.toString().trim()
        if (existing.isNotEmpty()) {
            try {
                val parts = existing.split("-")
                cal.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
            } catch (e: Exception) { cal.add(Calendar.YEAR, -25) }
        } else {
            cal.add(Calendar.YEAR, -25)
        }
        val picker = DatePickerDialog(this, { _, year, month, day ->
            dobInput.setText(String.format("%04d-%02d-%02d", year, month + 1, day))
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
        picker.datePicker.maxDate = System.currentTimeMillis()
        picker.show()
    }

    private fun loadProfile() {
        val userId = sessionManager.getUserId() ?: return
        dataManager.getUserById(userId) { user ->
            if (user == null) return@getUserById
            runOnUiThread {
                avatarText.text = user.name.firstOrNull()?.uppercase() ?: "?"
                nameInput.setText(user.name)
                emailInput.setText(user.email)
                phoneInput.setText(user.phoneNumber)
                dobInput.setText(user.dateOfBirth)
                idNumberInput.setText(user.idNumber)
            }
        }
    }

    private fun saveProfile() {
        val userId = sessionManager.getUserId() ?: return
        val name = nameInput.text.toString().trim()
        val phone = phoneInput.text.toString().trim()
        val dob = dobInput.text.toString().trim()

        if (name.isEmpty() || phone.isEmpty() || dob.isEmpty()) {
            Toast.makeText(this, "Name, phone and date of birth cannot be empty", Toast.LENGTH_SHORT).show()
            return
        }

        dataManager.getUserById(userId) { user ->
            if (user == null) return@getUserById
            val updatedUser = user.copy(name = name, phoneNumber = phone, dateOfBirth = dob)
            dataManager.saveUser(updatedUser) {
                runOnUiThread {
                    sessionManager.saveUserSession(updatedUser.userId, updatedUser.name, updatedUser.role)
                    avatarText.text = name.firstOrNull()?.uppercase() ?: "?"
                    Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun deleteAccount() {
        val userId = sessionManager.getUserId() ?: return
        dataManager.deleteUser(userId) {
            runOnUiThread {
                sessionManager.logout()
                Toast.makeText(this, "Account deleted.", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }
    }

    private fun applyTheme() {
        val textColor = if (isDarkMode) Color.WHITE else Color.BLACK
        val hintColor = if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#666666")
        val strokeColor = if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#1976D2")

        rootScrollView.setBackgroundColor(if (isDarkMode) Color.parseColor("#121212") else Color.WHITE)
        pageTitle.setTextColor(if (isDarkMode) Color.WHITE else Color.parseColor("#1976D2"))

        listOf(nameInput, emailInput, phoneInput, dobInput, idNumberInput).forEach { it.setTextColor(textColor) }

        val hintStateList = ColorStateList.valueOf(hintColor)
        val strokeStateList = ColorStateList.valueOf(strokeColor)
        listOf(nameLayout, emailLayout, phoneLayout, dobLayout, idNumberLayout).forEach { layout ->
            layout.defaultHintTextColor = hintStateList
            layout.hintTextColor = hintStateList
            layout.boxStrokeColor = strokeColor
            layout.setBoxStrokeColorStateList(strokeStateList)
        }
    }
}