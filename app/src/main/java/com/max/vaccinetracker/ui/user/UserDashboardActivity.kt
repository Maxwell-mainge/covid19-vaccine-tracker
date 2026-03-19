package com.max.vaccinetracker.ui.user

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.ScrollView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.appcompat.app.AppCompatActivity
import com.max.vaccinetracker.R
import com.max.vaccinetracker.ui.auth.LoginActivity
import com.max.vaccinetracker.utils.DataManager
import com.max.vaccinetracker.utils.SessionManager

class UserDashboardActivity : AppCompatActivity() {

    private lateinit var rootLayout: ScrollView
    private lateinit var welcomeText: TextView
    private lateinit var appointmentsCard: CardView
    private lateinit var recordsCard: CardView
    private lateinit var nextAppointmentCard: CardView
    private lateinit var appointmentsTitle: TextView
    private lateinit var appointmentsCountText: TextView
    private lateinit var recordsTitle: TextView
    private lateinit var recordsCountText: TextView
    private lateinit var nextApptLabel: TextView
    private lateinit var nextApptDate: TextView
    private lateinit var nextApptTime: TextView
    private lateinit var nextApptLocation: TextView
    private lateinit var nextApptStatus: TextView
    private lateinit var viewAppointmentsButton: CardView
    private lateinit var viewRecordsButton: CardView
    private lateinit var profileButton: CardView
    private lateinit var logoutButton: Button
    private lateinit var themeToggleButton: ImageButton

    private lateinit var dataManager: DataManager
    private lateinit var sessionManager: SessionManager

    private val themePrefs by lazy { getSharedPreferences("UserTheme", Context.MODE_PRIVATE) }
    private var isDarkMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_dashboard)

        dataManager = DataManager()
        sessionManager = SessionManager(this)

        rootLayout = findViewById(R.id.rootLayout)
        welcomeText = findViewById(R.id.welcomeText)
        appointmentsCard = findViewById(R.id.appointmentsCard)
        recordsCard = findViewById(R.id.recordsCard)
        nextAppointmentCard = findViewById(R.id.nextAppointmentCard)
        appointmentsTitle = findViewById(R.id.appointmentsTitle)
        appointmentsCountText = findViewById(R.id.appointmentsCountText)
        recordsTitle = findViewById(R.id.recordsTitle)
        recordsCountText = findViewById(R.id.recordsCountText)
        nextApptLabel = findViewById(R.id.nextApptLabel)
        nextApptDate = findViewById(R.id.nextApptDate)
        nextApptTime = findViewById(R.id.nextApptTime)
        nextApptLocation = findViewById(R.id.nextApptLocation)
        nextApptStatus = findViewById(R.id.nextApptStatus)
        viewAppointmentsButton = findViewById(R.id.viewAppointmentsButton)
        viewRecordsButton = findViewById(R.id.viewRecordsButton)
        profileButton = findViewById(R.id.profileButton)
        logoutButton = findViewById(R.id.logoutButton)
        themeToggleButton = findViewById(R.id.themeToggleButton)

        isDarkMode = themePrefs.getBoolean("is_dark", false)
        applyTheme()
        loadDashboard()

        themeToggleButton.setOnClickListener {
            isDarkMode = !isDarkMode
            themePrefs.edit().putBoolean("is_dark", isDarkMode).apply()
            applyTheme()
            loadDashboard()
        }

        viewAppointmentsButton.setOnClickListener { startActivity(Intent(this, BookAppointmentActivity::class.java)) }
        viewRecordsButton.setOnClickListener { startActivity(Intent(this, VaccinationRecordsActivity::class.java)) }
        profileButton.setOnClickListener { startActivity(Intent(this, ProfileActivity::class.java)) }

        logoutButton.setOnClickListener {
            sessionManager.logout()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        loadDashboard()
    }

    private fun loadDashboard() {
        val userName = sessionManager.getUserName() ?: "User"
        val userId = sessionManager.getUserId() ?: return
        welcomeText.text = "Welcome, $userName!"

        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())

        dataManager.getUserAppointments(userId) { appointments ->
            runOnUiThread {
                appointmentsCountText.text = "${appointments.size} appointment(s)"
                val next = appointments
                    .filter { it.status != "Cancelled" && it.appointmentDate >= today }
                    .sortedBy { it.appointmentDate }
                    .firstOrNull()

                if (next != null) {
                    nextApptDate.text = next.appointmentDate
                    nextApptTime.text = next.appointmentTime
                    nextApptLocation.text = next.location
                    nextApptStatus.text = next.status
                    nextApptStatus.setBackgroundColor(Color.parseColor(when (next.status) {
                        "Confirmed" -> "#4CAF50"
                        "Cancelled" -> "#F44336"
                        else -> "#FF9800"
                    }))
                    nextApptDate.setTextColor(Color.WHITE)
                    nextApptTime.setTextColor(Color.parseColor(if (isDarkMode) "#CCCCCC" else "#E3F2FD"))
                    nextApptLocation.setTextColor(Color.parseColor(if (isDarkMode) "#AAAAAA" else "#BBDEFB"))
                } else {
                    nextApptDate.text = "No upcoming appointments"
                    nextApptTime.text = ""
                    nextApptLocation.text = "Book one using the button below"
                    nextApptStatus.text = ""
                    nextApptStatus.setBackgroundColor(Color.TRANSPARENT)
                    nextApptDate.setTextColor(Color.WHITE)
                    nextApptTime.setTextColor(Color.parseColor(if (isDarkMode) "#AAAAAA" else "#BBDEFB"))
                    nextApptLocation.setTextColor(Color.parseColor(if (isDarkMode) "#AAAAAA" else "#BBDEFB"))
                }
            }
        }

        dataManager.getUserVaccinationRecords(userId) { records ->
            runOnUiThread { recordsCountText.text = "${records.size} record(s)" }
        }
    }

    private fun applyTheme() {
        val bg = if (isDarkMode) Color.parseColor("#121212") else Color.parseColor("#F5F7FA")
        val cardBg = if (isDarkMode) Color.parseColor("#1E1E1E") else Color.WHITE
        val textPrimary = if (isDarkMode) Color.WHITE else Color.parseColor("#1A1A1A")
        val textSecondary = if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#888888")
        val arrowColor = if (isDarkMode) Color.parseColor("#555555") else Color.parseColor("#CCCCCC")
        val iconBgAppointments = if (isDarkMode) Color.parseColor("#1A2A3A") else Color.parseColor("#EBF3FB")
        val iconBgRecords = if (isDarkMode) Color.parseColor("#1A2A1A") else Color.parseColor("#EDF7ED")
        val iconBgProfile = if (isDarkMode) Color.parseColor("#2A1A2A") else Color.parseColor("#F3EBF8")

        rootLayout.setBackgroundColor(bg)
        welcomeText.setTextColor(textPrimary)
        appointmentsCard.setCardBackgroundColor(cardBg)
        recordsCard.setCardBackgroundColor(cardBg)
        appointmentsCountText.setTextColor(textSecondary)
        recordsCountText.setTextColor(textSecondary)
        nextAppointmentCard.setCardBackgroundColor(
            if (isDarkMode) Color.parseColor("#1E3A5F") else Color.parseColor("#1976D2")
        )
        nextApptLabel.setTextColor(Color.parseColor("#BBDEFB"))

        // Style each action row card
        data class ActionRow(val card: androidx.cardview.widget.CardView, val iconBg: Int)
        val rows = listOf(
            ActionRow(viewAppointmentsButton, iconBgAppointments),
            ActionRow(viewRecordsButton, iconBgRecords),
            ActionRow(profileButton, iconBgProfile)
        )
        rows.forEach { (card, iconBgColor) ->
            card.setCardBackgroundColor(cardBg)
            val row = card.getChildAt(0) as? android.widget.LinearLayout ?: return@forEach
            // Icon container (index 0)
            (row.getChildAt(0) as? android.widget.LinearLayout)?.setBackgroundColor(iconBgColor)
            // Text column (index 1)
            val textCol = row.getChildAt(1) as? android.widget.LinearLayout ?: return@forEach
            (textCol.getChildAt(0) as? android.widget.TextView)?.setTextColor(textPrimary)
            (textCol.getChildAt(1) as? android.widget.TextView)?.setTextColor(textSecondary)
            // Arrow (index 2)
            (row.getChildAt(2) as? android.widget.TextView)?.setTextColor(arrowColor)
        }

        if (isDarkMode) {
            themeToggleButton.setImageResource(R.drawable.ic_sun)
            themeToggleButton.setColorFilter(Color.WHITE)
        } else {
            themeToggleButton.setImageResource(R.drawable.ic_moon)
            themeToggleButton.clearColorFilter()
        }
    }
}