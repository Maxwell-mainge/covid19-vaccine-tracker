package com.max.vaccinetracker.ui.admin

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

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var rootLayout: ScrollView
    private lateinit var welcomeText: TextView
    private lateinit var statsCard: CardView
    private lateinit var statsTitle: TextView
    private lateinit var totalUsersText: TextView
    private lateinit var totalAppointmentsText: TextView
    private lateinit var totalRecordsText: TextView
    private lateinit var viewUsersButton: CardView
    private lateinit var viewAppointmentsButton: CardView
    private lateinit var manageCentersButton: CardView
    private lateinit var logoutButton: Button
    private lateinit var themeToggleButton: ImageButton

    private lateinit var dataManager: DataManager
    private lateinit var sessionManager: SessionManager

    private val themePrefs by lazy { getSharedPreferences("AdminTheme", MODE_PRIVATE) }
    private var isDarkMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        dataManager = DataManager()
        sessionManager = SessionManager(this)

        rootLayout = findViewById(R.id.rootLayout)
        welcomeText = findViewById(R.id.welcomeText)
        statsCard = findViewById(R.id.statsCard)
        statsTitle = findViewById(R.id.statsTitle)
        totalUsersText = findViewById(R.id.totalUsersText)
        totalAppointmentsText = findViewById(R.id.totalAppointmentsText)
        totalRecordsText = findViewById(R.id.totalRecordsText)
        viewUsersButton = findViewById(R.id.viewUsersButton)
        viewAppointmentsButton = findViewById(R.id.viewAppointmentsButton)
        manageCentersButton = findViewById(R.id.manageCentersButton)
        logoutButton = findViewById(R.id.logoutButton)
        themeToggleButton = findViewById(R.id.themeToggleButton)

        isDarkMode = themePrefs.getBoolean("is_dark", false)
        applyTheme()
        loadDashboard()

        themeToggleButton.setOnClickListener {
            isDarkMode = !isDarkMode
            themePrefs.edit().putBoolean("is_dark", isDarkMode).apply()
            applyTheme()
        }

        viewUsersButton.setOnClickListener { startActivity(Intent(this, ViewUsersActivity::class.java)) }
        viewAppointmentsButton.setOnClickListener { startActivity(Intent(this, ViewAppointmentsActivity::class.java)) }
        manageCentersButton.setOnClickListener { startActivity(Intent(this, ManageCentersActivity::class.java)) }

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
        val adminName = sessionManager.getUserName() ?: "Admin"
        welcomeText.text = "Welcome, $adminName!"

        dataManager.getAllUsers { users ->
            runOnUiThread { totalUsersText.text = "${users.size}" }
        }
        dataManager.getAllAppointments { appointments ->
            runOnUiThread { totalAppointmentsText.text = "${appointments.size}" }
        }
        dataManager.getAllVaccinationRecords { records ->
            runOnUiThread { totalRecordsText.text = "${records.size}" }
        }
    }

    private fun applyTheme() {
        val bg = if (isDarkMode) Color.parseColor("#121212") else Color.parseColor("#F5F7FA")
        val cardBg = if (isDarkMode) Color.parseColor("#1E1E1E") else Color.WHITE
        val textPrimary = if (isDarkMode) Color.WHITE else Color.parseColor("#1A1A1A")
        val textSecondary = if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#888888")
        val arrowColor = if (isDarkMode) Color.parseColor("#555555") else Color.parseColor("#CCCCCC")
        val iconBgUsers = if (isDarkMode) Color.parseColor("#1A2A3A") else Color.parseColor("#EBF3FB")
        val iconBgAppts = if (isDarkMode) Color.parseColor("#2A2A1A") else Color.parseColor("#FFF8E1")
        val iconBgCenters = if (isDarkMode) Color.parseColor("#1A2A1A") else Color.parseColor("#EDF7ED")

        rootLayout.setBackgroundColor(bg)
        welcomeText.setTextColor(textPrimary)
        statsCard.setCardBackgroundColor(cardBg)
        statsTitle.setTextColor(Color.parseColor("#1976D2"))
        totalUsersText.setTextColor(Color.parseColor("#1976D2"))
        totalAppointmentsText.setTextColor(Color.parseColor("#1976D2"))
        totalRecordsText.setTextColor(Color.parseColor("#1976D2"))

        data class ActionRow(val card: androidx.cardview.widget.CardView, val iconBg: Int)
        val rows = listOf(
            ActionRow(viewUsersButton, iconBgUsers),
            ActionRow(viewAppointmentsButton, iconBgAppts),
            ActionRow(manageCentersButton, iconBgCenters)
        )
        rows.forEach { (card, iconBgColor) ->
            card.setCardBackgroundColor(cardBg)
            val row = card.getChildAt(0) as? android.widget.LinearLayout ?: return@forEach
            (row.getChildAt(0) as? android.widget.LinearLayout)?.setBackgroundColor(iconBgColor)
            val textCol = row.getChildAt(1) as? android.widget.LinearLayout ?: return@forEach
            (textCol.getChildAt(0) as? android.widget.TextView)?.setTextColor(textPrimary)
            (textCol.getChildAt(1) as? android.widget.TextView)?.setTextColor(textSecondary)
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