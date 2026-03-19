package com.max.vaccinetracker.ui.admin

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.max.vaccinetracker.R
import com.max.vaccinetracker.models.Appointment
import com.max.vaccinetracker.utils.DataManager

class ViewAppointmentsActivity : AppCompatActivity() {

    private lateinit var rootLayout: LinearLayout
    private lateinit var pageTitle: TextView
    private lateinit var backButton: ImageButton
    private lateinit var appointmentsContainer: LinearLayout
    private lateinit var searchInput: EditText
    private lateinit var appointmentCountText: TextView

    private lateinit var dataManager: DataManager
    private var allAppointments: List<Appointment> = emptyList()

    private val themePrefs by lazy { getSharedPreferences("AdminTheme", Context.MODE_PRIVATE) }
    private var isDarkMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_appointments)

        dataManager = DataManager()

        rootLayout = findViewById(R.id.rootLayout)
        pageTitle = findViewById(R.id.pageTitle)
        backButton = findViewById(R.id.backButton)
        appointmentsContainer = findViewById(R.id.appointmentsContainer)
        searchInput = findViewById(R.id.searchInput)
        appointmentCountText = findViewById(R.id.appointmentCountText)

        isDarkMode = themePrefs.getBoolean("is_dark", false)
        applyTheme()
        backButton.setOnClickListener { finish() }
        loadAppointments()

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim().lowercase()
                val filtered = if (query.isEmpty()) allAppointments
                else allAppointments.filter {
                    it.location.lowercase().contains(query) || it.appointmentDate.contains(query) || it.status.lowercase().contains(query)
                }
                appointmentCountText.text = "${filtered.size} appointments"
                renderAppointments(filtered)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun loadAppointments() {
        dataManager.getAllAppointments { appointments ->
            allAppointments = appointments
            runOnUiThread {
                appointmentCountText.text = "${allAppointments.size} appointments"
                renderAppointments(allAppointments)
            }
        }
    }

    private fun renderAppointments(appointments: List<Appointment>) {
        appointmentsContainer.removeAllViews()

        if (appointments.isEmpty()) {
            val emptyText = TextView(this)
            emptyText.text = "No appointments found"
            emptyText.textSize = 15f
            emptyText.gravity = Gravity.CENTER
            emptyText.setTextColor(if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#888888"))
            emptyText.setPadding(0, 80, 0, 0)
            appointmentsContainer.addView(emptyText)
            return
        }

        for (appt in appointments) {
            val card = CardView(this)
            card.radius = 16f
            card.cardElevation = 4f
            card.setCardBackgroundColor(if (isDarkMode) Color.parseColor("#1E1E1E") else Color.WHITE)
            val cardParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            cardParams.setMargins(0, 0, 0, 12)
            card.layoutParams = cardParams

            val inner = LinearLayout(this)
            inner.orientation = LinearLayout.VERTICAL
            inner.setPadding(40, 32, 40, 32)

            // Top row: user name + status badge
            val topRow = LinearLayout(this)
            topRow.orientation = LinearLayout.HORIZONTAL
            topRow.gravity = Gravity.CENTER_VERTICAL

            val nameText = TextView(this)
            nameText.text = "👤 Loading..."
            nameText.textSize = 15f
            nameText.setTypeface(null, Typeface.BOLD)
            nameText.setTextColor(if (isDarkMode) Color.WHITE else Color.BLACK)
            nameText.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

            dataManager.getUserById(appt.userId) { user ->
                runOnUiThread { nameText.text = "👤 ${user?.name ?: "Unknown User"}" }
            }

            val statusBadge = TextView(this)
            statusBadge.text = appt.status
            statusBadge.textSize = 11f
            statusBadge.setTextColor(Color.WHITE)
            statusBadge.setPadding(20, 8, 20, 8)
            statusBadge.setTypeface(null, Typeface.BOLD)
            statusBadge.setBackgroundColor(Color.parseColor(when (appt.status) {
                "Confirmed"  -> "#4CAF50"
                "Completed"  -> "#1976D2"
                "Cancelled"  -> "#F44336"
                else         -> "#FF9800" // Pending
            }))

            topRow.addView(nameText)
            topRow.addView(statusBadge)

            val dateText = TextView(this)
            dateText.text = "📅 ${appt.appointmentDate} at ${appt.appointmentTime}"
            dateText.textSize = 13f
            dateText.setTextColor(if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#666666"))
            val dateParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            dateParams.topMargin = 10
            dateText.layoutParams = dateParams

            val locationText = TextView(this)
            locationText.text = "📍 ${appt.location}"
            locationText.textSize = 13f
            locationText.setTextColor(if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#666666"))
            val locParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            locParams.topMargin = 4
            locationText.layoutParams = locParams

            val doseText = TextView(this)
            doseText.text = "💉 ${appt.doseNumber}"
            doseText.textSize = 13f
            doseText.setTextColor(if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#666666"))
            val doseParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            doseParams.topMargin = 4
            doseText.layoutParams = doseParams

            // Action buttons row
            val btnRow = LinearLayout(this)
            btnRow.orientation = LinearLayout.HORIZONTAL
            val btnRowParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            btnRowParams.topMargin = 16
            btnRow.layoutParams = btnRowParams

            when (appt.status) {
                "Pending" -> {
                    val confirmBtn = makeStatusButton("Confirm", "#4CAF50")
                    confirmBtn.setOnClickListener { updateAppointmentStatus(appt, "Confirmed") }

                    val cancelBtn = makeStatusButton("Cancel", "#F44336")
                    val p = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                    p.marginStart = 12
                    cancelBtn.layoutParams = p
                    cancelBtn.setOnClickListener { updateAppointmentStatus(appt, "Cancelled") }

                    btnRow.addView(confirmBtn)
                    btnRow.addView(cancelBtn)
                }
                "Confirmed" -> {
                    val completeBtn = makeStatusButton("Mark Completed", "#1976D2")
                    completeBtn.setOnClickListener { updateAppointmentStatus(appt, "Completed") }

                    val cancelBtn = makeStatusButton("Cancel", "#F44336")
                    val p = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                    p.marginStart = 12
                    cancelBtn.layoutParams = p
                    cancelBtn.setOnClickListener { updateAppointmentStatus(appt, "Cancelled") }

                    btnRow.addView(completeBtn)
                    btnRow.addView(cancelBtn)
                }
                "Completed", "Cancelled" -> {
                    val finalText = TextView(this)
                    finalText.text = if (appt.status == "Completed") "✓ Appointment completed" else "✗ Appointment cancelled"
                    finalText.textSize = 12f
                    finalText.setTextColor(if (appt.status == "Completed") Color.parseColor("#1976D2") else Color.parseColor("#F44336"))
                    btnRow.addView(finalText)
                }
            }

            inner.addView(topRow)
            inner.addView(dateText)
            inner.addView(locationText)
            inner.addView(doseText)
            inner.addView(btnRow)
            card.addView(inner)
            appointmentsContainer.addView(card)
        }
    }

    private fun makeStatusButton(label: String, colorHex: String): Button {
        val btn = Button(this)
        btn.text = label
        btn.textSize = 12f
        btn.setTextColor(Color.WHITE)
        btn.backgroundTintList = ColorStateList.valueOf(Color.parseColor(colorHex))
        return btn
    }

    private fun updateAppointmentStatus(appt: Appointment, newStatus: String) {
        dataManager.saveAppointment(appt.copy(status = newStatus)) {
            runOnUiThread {
                Toast.makeText(this, "Appointment marked as $newStatus", Toast.LENGTH_SHORT).show()
                loadAppointments()
            }
        }
    }

    private fun applyTheme() {
        rootLayout.setBackgroundColor(if (isDarkMode) Color.parseColor("#121212") else Color.WHITE)
        pageTitle.setTextColor(if (isDarkMode) Color.WHITE else Color.parseColor("#1976D2"))
        appointmentCountText.setTextColor(if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#888888"))
        searchInput.setTextColor(if (isDarkMode) Color.WHITE else Color.BLACK)
        searchInput.setHintTextColor(if (isDarkMode) Color.parseColor("#777777") else Color.parseColor("#AAAAAA"))
    }
}