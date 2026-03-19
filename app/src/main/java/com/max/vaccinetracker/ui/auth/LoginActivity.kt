package com.max.vaccinetracker.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.max.vaccinetracker.R
import com.max.vaccinetracker.ui.admin.AdminDashboardActivity
import com.max.vaccinetracker.ui.user.UserDashboardActivity
import com.max.vaccinetracker.utils.DataManager
import com.max.vaccinetracker.utils.SessionManager

class LoginActivity : AppCompatActivity() {

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button
    private lateinit var registerLink: TextView

    private lateinit var auth: FirebaseAuth
    private lateinit var dataManager: DataManager
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()
        dataManager = DataManager()
        sessionManager = SessionManager(this)

        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        loginButton = findViewById(R.id.loginButton)
        registerLink = findViewById(R.id.registerLink)

        loginButton.setOnClickListener { performLogin() }
        registerLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun performLogin() {
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        loginButton.isEnabled = false
        loginButton.text = "Signing in..."

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: return@addOnSuccessListener
                dataManager.getUserById(uid) { user ->
                    if (user == null) {
                        Toast.makeText(this, "Account not found", Toast.LENGTH_SHORT).show()
                        resetButton()
                        return@getUserById
                    }
                    sessionManager.saveUserSession(user.userId, user.name, user.role)
                    Toast.makeText(this, "Welcome ${user.name}!", Toast.LENGTH_SHORT).show()
                    val intent = if (user.role == "ADMIN") {
                        Intent(this, AdminDashboardActivity::class.java)
                    } else {
                        Intent(this, UserDashboardActivity::class.java)
                    }
                    startActivity(intent)
                    finish()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show()
                resetButton()
            }
    }

    private fun resetButton() {
        loginButton.isEnabled = true
        loginButton.text = "Login"
    }
}