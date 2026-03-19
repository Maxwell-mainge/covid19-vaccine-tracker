package com.max.vaccinetracker.ui.user

import android.app.DatePickerDialog
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.max.vaccinetracker.R
import com.max.vaccinetracker.models.Appointment
import com.max.vaccinetracker.models.VaccinationCenter
import com.max.vaccinetracker.utils.DataManager
import com.max.vaccinetracker.utils.SessionManager
import java.util.*

class BookAppointmentActivity : AppCompatActivity() {

    private lateinit var rootScrollView: ScrollView
    private lateinit var pageTitle: TextView
    private lateinit var backButton: ImageButton
    private lateinit var centerSpinner: Spinner
    private lateinit var slotInfoText: TextView
    private lateinit var dateInput: TextInputEditText
    private lateinit var dateLayout: TextInputLayout
    private lateinit var doseLabel: TextView
    private lateinit var doseSectionLabel: TextView
    private lateinit var doseRadioGroup: RadioGroup
    private lateinit var bookButton: Button
    private lateinit var appointmentsContainer: LinearLayout
    private lateinit var existingAppointmentsLabel: TextView

    // Time slot cards
    private lateinit var slot8amCard: CardView
    private lateinit var slot12pmCard: CardView
    private lateinit var slot4pmCard: CardView
    private lateinit var slot8amText: TextView
    private lateinit var slot12pmText: TextView
    private lateinit var slot4pmText: TextView

    private lateinit var dataManager: DataManager
    private lateinit var sessionManager: SessionManager
    private var centers: List<VaccinationCenter> = emptyList()
    private var selectedTime: String = ""

    private val timeSlots = listOf("08:00 AM", "12:00 PM", "04:00 PM")

    private val themePrefs by lazy { getSharedPreferences("UserTheme", Context.MODE_PRIVATE) }
    private var isDarkMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_appointment)

        dataManager = DataManager()
        sessionManager = SessionManager(this)

        rootScrollView = findViewById(R.id.rootScrollView)
        pageTitle = findViewById(R.id.pageTitle)
        backButton = findViewById(R.id.backButton)
        centerSpinner = findViewById(R.id.centerSpinner)
        slotInfoText = findViewById(R.id.slotInfoText)
        dateInput = findViewById(R.id.dateInput)
        dateLayout = findViewById(R.id.dateLayout)
        doseLabel = findViewById(R.id.doseLabel)
        doseSectionLabel = findViewById(R.id.doseSectionLabel)
        doseRadioGroup = findViewById(R.id.doseRadioGroup)
        bookButton = findViewById(R.id.bookButton)
        appointmentsContainer = findViewById(R.id.appointmentsContainer)
        existingAppointmentsLabel = findViewById(R.id.existingAppointmentsLabel)

        slot8amCard = findViewById(R.id.slot8amCard)
        slot12pmCard = findViewById(R.id.slot12pmCard)
        slot4pmCard = findViewById(R.id.slot4pmCard)
        slot8amText = findViewById(R.id.slot8amText)
        slot12pmText = findViewById(R.id.slot12pmText)
        slot4pmText = findViewById(R.id.slot4pmText)

        isDarkMode = themePrefs.getBoolean("is_dark", false)
        applyTheme()
        loadCenters()

        dateInput.setOnClickListener { showDatePicker() }
        backButton.setOnClickListener { finish() }
        bookButton.setOnClickListener { bookAppointment() }

        // Time slot card clicks
        slot8amCard.setOnClickListener { selectTimeSlot("08:00 AM") }
        slot12pmCard.setOnClickListener { selectTimeSlot("12:00 PM") }
        slot4pmCard.setOnClickListener { selectTimeSlot("04:00 PM") }

        loadExistingAppointments()
    }

    private fun selectTimeSlot(time: String) {
        selectedTime = time
        val selectedBg = Color.parseColor("#1976D2")
        val unselectedBg = if (isDarkMode) Color.parseColor("#1E1E1E") else Color.WHITE
        val selectedText = Color.WHITE
        val unselectedText = if (isDarkMode) Color.WHITE else Color.parseColor("#1A1A1A")

        listOf(slot8amCard to "08:00 AM", slot12pmCard to "12:00 PM", slot4pmCard to "04:00 PM").forEach { (card, slotTime) ->
            val isSelected = slotTime == time
            card.setCardBackgroundColor(if (isSelected) selectedBg else unselectedBg)
            val textView = when (slotTime) {
                "08:00 AM" -> slot8amText
                "12:00 PM" -> slot12pmText
                else -> slot4pmText
            }
            textView.setTextColor(if (isSelected) selectedText else unselectedText)
        }
        updateSlotInfo()
    }

    private fun loadCenters() {
        dataManager.getAllCenters { result ->
            centers = result
            runOnUiThread {
                val textColor = if (isDarkMode) Color.WHITE else Color.BLACK
                val bgColor = if (isDarkMode) Color.parseColor("#1E1E1E") else Color.WHITE

                if (centers.isEmpty()) {
                    centerSpinner.adapter = makeSpinnerAdapter(listOf("No centers available — contact admin"), textColor, bgColor)
                    bookButton.isEnabled = false
                    return@runOnUiThread
                }
                val centerNames = centers.map { "${it.name} — ${it.location}" }
                centerSpinner.adapter = makeSpinnerAdapter(centerNames, textColor, bgColor)
                centerSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, pos: Int, id: Long) { updateSlotInfo() }
                    override fun onNothingSelected(parent: AdapterView<*>) {}
                }
            }
        }
    }

    private fun makeSpinnerAdapter(items: List<String>, textColor: Int, bgColor: Int): ArrayAdapter<String> {
        return object : ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, items) {
            override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                val view = super.getView(position, convertView, parent)
                (view as? TextView)?.apply { setTextColor(textColor); setBackgroundColor(bgColor); setPadding(24, 24, 24, 24) }
                return view
            }
            override fun getDropDownView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                val view = super.getDropDownView(position, convertView, parent)
                (view as? TextView)?.apply { setTextColor(textColor); setBackgroundColor(bgColor); setPadding(24, 24, 24, 24) }
                return view
            }
        }
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        // Start from tomorrow
        cal.add(Calendar.DAY_OF_MONTH, 1)

        val picker = DatePickerDialog(this, { _, year, month, day ->
            // Check if selected day is Saturday (Calendar.SATURDAY = 7)
            val selected = Calendar.getInstance()
            selected.set(year, month, day)
            if (selected.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY) {
                Toast.makeText(this, "Saturdays are not available. Please choose another day.", Toast.LENGTH_SHORT).show()
                return@DatePickerDialog
            }
            dateInput.setText(String.format("%04d-%02d-%02d", year, month + 1, day))
            updateSlotInfo()
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))

        // Block past dates
        picker.datePicker.minDate = System.currentTimeMillis()
        picker.show()
    }

    private fun updateSlotInfo() {
        val date = dateInput.text.toString().trim()
        if (date.isEmpty() || selectedTime.isEmpty() || centers.isEmpty()) {
            slotInfoText.visibility = android.view.View.GONE
            return
        }
        val selectedCenter = centers.getOrNull(centerSpinner.selectedItemPosition) ?: return
        dataManager.isSlotAvailable(selectedCenter.centerId, date, selectedTime) { available, booked, capacity ->
            runOnUiThread {
                slotInfoText.visibility = android.view.View.VISIBLE
                if (!available) {
                    slotInfoText.text = "⚠️ This slot is full ($booked/$capacity booked)"
                    slotInfoText.setTextColor(Color.parseColor("#F44336"))
                } else {
                    slotInfoText.text = "✅ ${capacity - booked} spot(s) available ($booked/$capacity booked)"
                    slotInfoText.setTextColor(Color.parseColor("#4CAF50"))
                }
            }
        }
    }

    private fun bookAppointment() {
        val date = dateInput.text.toString().trim()
        val selectedDoseId = doseRadioGroup.checkedRadioButtonId

        if (centers.isEmpty()) { Toast.makeText(this, "No vaccination centers available.", Toast.LENGTH_SHORT).show(); return }
        if (date.isEmpty()) { Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show(); return }
        if (selectedTime.isEmpty()) { Toast.makeText(this, "Please select a time slot", Toast.LENGTH_SHORT).show(); return }
        if (selectedDoseId == -1) { Toast.makeText(this, "Please select a dose number", Toast.LENGTH_SHORT).show(); return }

        // Double-check not Saturday
        val parts = date.split("-")
        val cal = Calendar.getInstance()
        cal.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
        if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY) {
            Toast.makeText(this, "Saturdays are not available.", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedCenter = centers.getOrNull(centerSpinner.selectedItemPosition) ?: return

        dataManager.isSlotAvailable(selectedCenter.centerId, date, selectedTime) { available, _, _ ->
            if (!available) {
                runOnUiThread { Toast.makeText(this, "This slot is full. Please choose a different time or date.", Toast.LENGTH_LONG).show() }
                return@isSlotAvailable
            }

            val doseNumber = when (selectedDoseId) {
                R.id.dose1Radio -> "Dose 1"
                R.id.dose2Radio -> "Dose 2"
                R.id.boosterRadio -> "Booster"
                else -> ""
            }

            val userId = sessionManager.getUserId() ?: return@isSlotAvailable
            val appointment = Appointment(
                appointmentId = UUID.randomUUID().toString(),
                userId = userId,
                centerId = selectedCenter.centerId,
                appointmentDate = date,
                appointmentTime = selectedTime,
                location = "${selectedCenter.name} — ${selectedCenter.location}",
                doseNumber = doseNumber,
                status = "Pending"
            )

            dataManager.saveAppointment(appointment) {
                runOnUiThread {
                    Toast.makeText(this, "Appointment booked successfully!", Toast.LENGTH_SHORT).show()
                    dateInput.setText("")
                    selectedTime = ""
                    doseRadioGroup.clearCheck()
                    slotInfoText.visibility = android.view.View.GONE
                    // Reset slot card colors
                    val unselectedBg = if (isDarkMode) Color.parseColor("#1E1E1E") else Color.WHITE
                    val unselectedText = if (isDarkMode) Color.WHITE else Color.parseColor("#1A1A1A")
                    listOf(slot8amCard, slot12pmCard, slot4pmCard).forEach { it.setCardBackgroundColor(unselectedBg) }
                    listOf(slot8amText, slot12pmText, slot4pmText).forEach { it.setTextColor(unselectedText) }
                    loadExistingAppointments()
                }
            }
        }
    }

    private fun loadExistingAppointments() {
        val userId = sessionManager.getUserId() ?: return
        dataManager.getUserAppointments(userId) { appointments ->
            runOnUiThread {
                appointmentsContainer.removeAllViews()
                if (appointments.isEmpty()) {
                    val emptyText = TextView(this)
                    emptyText.text = "No appointments booked yet."
                    emptyText.setTextColor(if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#666666"))
                    emptyText.textSize = 14f
                    appointmentsContainer.addView(emptyText)
                    return@runOnUiThread
                }
                for (appt in appointments.sortedBy { it.appointmentDate }) {
                    val card = CardView(this)
                    card.radius = 12f
                    card.cardElevation = 4f
                    card.setCardBackgroundColor(if (isDarkMode) Color.parseColor("#1E1E1E") else Color.WHITE)
                    val cardParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                    cardParams.setMargins(0, 0, 0, 12)
                    card.layoutParams = cardParams

                    val inner = LinearLayout(this)
                    inner.orientation = LinearLayout.VERTICAL
                    inner.setPadding(40, 32, 40, 32)

                    val dateText = TextView(this)
                    dateText.text = "📅 ${appt.appointmentDate} at ${appt.appointmentTime}"
                    dateText.textSize = 15f
                    dateText.setTextColor(if (isDarkMode) Color.WHITE else Color.BLACK)
                    dateText.setTypeface(null, Typeface.BOLD)

                    val locationText = TextView(this)
                    locationText.text = "📍 ${appt.location}"
                    locationText.textSize = 13f
                    locationText.setTextColor(if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#666666"))

                    val doseText = TextView(this)
                    doseText.text = "💉 ${appt.doseNumber}  •  Status: ${appt.status}"
                    doseText.textSize = 13f
                    doseText.setTextColor(if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#666666"))

                    // Status label with color
                    val statusText = TextView(this)
                    statusText.text = "Status: ${appt.status}"
                    statusText.textSize = 12f
                    statusText.setTypeface(null, android.graphics.Typeface.BOLD)
                    statusText.setTextColor(when (appt.status) {
                        "Confirmed"  -> Color.parseColor("#4CAF50")
                        "Completed"  -> Color.parseColor("#1976D2")
                        "Cancelled"  -> Color.parseColor("#F44336")
                        else         -> Color.parseColor("#FF9800")
                    })
                    val statusParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                    statusParams.topMargin = 4
                    statusText.layoutParams = statusParams

                    inner.addView(dateText)
                    inner.addView(locationText)
                    inner.addView(doseText)
                    inner.addView(statusText)

                    // Cancel only allowed if still Pending
                    if (appt.status == "Pending") {
                        val cancelButton = Button(this)
                        cancelButton.text = "Cancel Appointment"
                        cancelButton.textSize = 12f
                        cancelButton.setTextColor(Color.WHITE)
                        val cancelParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                        cancelParams.topMargin = 12
                        cancelButton.layoutParams = cancelParams
                        cancelButton.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F44336"))
                        cancelButton.setOnClickListener {
                            AlertDialog.Builder(this)
                                .setTitle("Cancel Appointment")
                                .setMessage("Are you sure you want to cancel this appointment?")
                                .setPositiveButton("Yes") { _, _ ->
                                    dataManager.saveAppointment(appt.copy(status = "Cancelled")) {
                                        runOnUiThread {
                                            Toast.makeText(this, "Appointment cancelled", Toast.LENGTH_SHORT).show()
                                            loadExistingAppointments()
                                        }
                                    }
                                }
                                .setNegativeButton("No", null)
                                .show()
                        }
                        inner.addView(cancelButton)
                    }
                    card.addView(inner)
                    appointmentsContainer.addView(card)
                }
            }
        }
    }

    private fun applyTheme() {
        val textColor = if (isDarkMode) Color.WHITE else Color.BLACK
        val hintColor = if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#666666")
        val strokeColor = if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#1976D2")
        val cardBg = if (isDarkMode) Color.parseColor("#1E1E1E") else Color.WHITE

        rootScrollView.setBackgroundColor(if (isDarkMode) Color.parseColor("#121212") else Color.WHITE)
        pageTitle.setTextColor(if (isDarkMode) Color.WHITE else Color.parseColor("#1976D2"))
        existingAppointmentsLabel.setTextColor(if (isDarkMode) Color.WHITE else Color.parseColor("#1976D2"))
        doseLabel.setTextColor(hintColor)
        doseSectionLabel.setTextColor(hintColor)
        dateInput.setTextColor(textColor)

        dateLayout.defaultHintTextColor = ColorStateList.valueOf(hintColor)
        dateLayout.hintTextColor = ColorStateList.valueOf(hintColor)
        dateLayout.boxStrokeColor = strokeColor
        dateLayout.setBoxStrokeColorStateList(ColorStateList.valueOf(strokeColor))

        // Default slot card colors
        listOf(slot8amCard, slot12pmCard, slot4pmCard).forEach { it.setCardBackgroundColor(cardBg) }
        listOf(slot8amText, slot12pmText, slot4pmText).forEach { it.setTextColor(textColor) }

        val radioColor = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(Color.parseColor("#1976D2"), textColor)
        )
        listOf(R.id.dose1Radio, R.id.dose2Radio, R.id.boosterRadio).forEach { id ->
            findViewById<android.widget.RadioButton>(id).apply {
                setTextColor(textColor)
                buttonTintList = radioColor
            }
        }
    }
}