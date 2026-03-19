package com.max.vaccinetracker.ui.admin

import android.app.DatePickerDialog
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.max.vaccinetracker.R
import com.max.vaccinetracker.models.VaccinationRecord
import com.max.vaccinetracker.utils.DataManager
import java.util.*

class AddVaccinationRecordActivity : AppCompatActivity() {

    private lateinit var rootScrollView: ScrollView
    private lateinit var pageTitle: TextView
    private lateinit var backButton: ImageButton
    private lateinit var userNameBanner: TextView
    private lateinit var vaccineNameInput: TextInputEditText
    private lateinit var vaccinationDateInput: TextInputEditText
    private lateinit var batchNumberInput: TextInputEditText
    private lateinit var vaccinationSiteInput: TextInputEditText
    private lateinit var administeredByInput: TextInputEditText
    private lateinit var vaccineNameLayout: TextInputLayout
    private lateinit var vaccinationDateLayout: TextInputLayout
    private lateinit var batchNumberLayout: TextInputLayout
    private lateinit var vaccinationSiteLayout: TextInputLayout
    private lateinit var administeredByLayout: TextInputLayout
    private lateinit var doseRadioGroup: RadioGroup
    private lateinit var doseLabel: TextView
    private lateinit var saveButton: Button

    private lateinit var dataManager: DataManager
    private var userId: String = ""
    private var userName: String = ""

    private val themePrefs by lazy { getSharedPreferences("AdminTheme", Context.MODE_PRIVATE) }
    private var isDarkMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_vaccination_record)

        dataManager = DataManager()

        userId = intent.getStringExtra("userId") ?: ""
        userName = intent.getStringExtra("userName") ?: ""

        rootScrollView = findViewById(R.id.rootScrollView)
        pageTitle = findViewById(R.id.pageTitle)
        backButton = findViewById(R.id.backButton)
        userNameBanner = findViewById(R.id.userNameBanner)
        vaccineNameInput = findViewById(R.id.vaccineNameInput)
        vaccinationDateInput = findViewById(R.id.vaccinationDateInput)
        batchNumberInput = findViewById(R.id.batchNumberInput)
        vaccinationSiteInput = findViewById(R.id.vaccinationSiteInput)
        administeredByInput = findViewById(R.id.administeredByInput)
        vaccineNameLayout = findViewById(R.id.vaccineNameLayout)
        vaccinationDateLayout = findViewById(R.id.vaccinationDateLayout)
        batchNumberLayout = findViewById(R.id.batchNumberLayout)
        vaccinationSiteLayout = findViewById(R.id.vaccinationSiteLayout)
        administeredByLayout = findViewById(R.id.administeredByLayout)
        doseRadioGroup = findViewById(R.id.doseRadioGroup)
        doseLabel = findViewById(R.id.doseLabel)
        saveButton = findViewById(R.id.saveButton)

        userNameBanner.text = "Recording for: $userName"

        isDarkMode = themePrefs.getBoolean("is_dark", false)
        applyTheme()

        vaccinationDateInput.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                vaccinationDateInput.setText(String.format("%04d-%02d-%02d", year, month + 1, day))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        backButton.setOnClickListener { finish() }
        saveButton.setOnClickListener { saveRecord() }
    }

    private fun saveRecord() {
        val vaccineName = vaccineNameInput.text.toString().trim()
        val date = vaccinationDateInput.text.toString().trim()
        val batchNumber = batchNumberInput.text.toString().trim()
        val site = vaccinationSiteInput.text.toString().trim()
        val administeredBy = administeredByInput.text.toString().trim()
        val selectedDoseId = doseRadioGroup.checkedRadioButtonId

        if (vaccineName.isEmpty() || date.isEmpty() || batchNumber.isEmpty() || site.isEmpty() || administeredBy.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedDoseId == -1) {
            Toast.makeText(this, "Please select a dose number", Toast.LENGTH_SHORT).show()
            return
        }

        val doseNumber = when (selectedDoseId) {
            R.id.dose1Radio -> "Dose 1"
            R.id.dose2Radio -> "Dose 2"
            R.id.boosterRadio -> "Booster"
            else -> ""
        }

        val record = VaccinationRecord(
            recordId = UUID.randomUUID().toString(),
            userId = userId,
            vaccineName = vaccineName,
            vaccinationDate = date,
            doseNumber = doseNumber,
            batchNumber = batchNumber,
            vaccinationSite = site,
            administeredBy = administeredBy
        )

        saveButton.isEnabled = false
        dataManager.saveVaccinationRecord(record) {
            runOnUiThread {
                Toast.makeText(this, "Record saved for $userName!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun applyTheme() {
        val textColor = if (isDarkMode) Color.WHITE else Color.BLACK
        val hintColor = if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#666666")
        val strokeColor = if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#1976D2")

        rootScrollView.setBackgroundColor(if (isDarkMode) Color.parseColor("#121212") else Color.WHITE)
        pageTitle.setTextColor(if (isDarkMode) Color.WHITE else Color.parseColor("#1976D2"))
        doseLabel.setTextColor(hintColor)

        listOf(vaccineNameInput, vaccinationDateInput, batchNumberInput, vaccinationSiteInput, administeredByInput).forEach {
            it.setTextColor(textColor)
        }

        val hintStateList = ColorStateList.valueOf(hintColor)
        val strokeStateList = ColorStateList.valueOf(strokeColor)
        listOf(vaccineNameLayout, vaccinationDateLayout, batchNumberLayout, vaccinationSiteLayout, administeredByLayout).forEach { layout ->
            layout.defaultHintTextColor = hintStateList
            layout.hintTextColor = hintStateList
            layout.boxStrokeColor = strokeColor
            layout.setBoxStrokeColorStateList(strokeStateList)
        }

        val radioColor = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(Color.parseColor("#1976D2"), textColor)
        )
        listOf(R.id.dose1Radio, R.id.dose2Radio, R.id.boosterRadio).forEach { id ->
            findViewById<RadioButton>(id).apply {
                setTextColor(textColor)
                buttonTintList = radioColor
            }
        }
    }
}