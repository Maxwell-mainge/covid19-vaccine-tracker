package com.max.vaccinetracker.ui.admin

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.max.vaccinetracker.R
import com.max.vaccinetracker.models.VaccinationCenter
import com.max.vaccinetracker.utils.DataManager
import java.util.UUID

class ManageCentersActivity : AppCompatActivity() {

    private lateinit var rootLayout: LinearLayout
    private lateinit var pageTitle: TextView
    private lateinit var backButton: ImageButton
    private lateinit var centersContainer: LinearLayout
    private lateinit var centerNameInput: TextInputEditText
    private lateinit var centerLocationInput: TextInputEditText
    private lateinit var slotCapacityInput: TextInputEditText
    private lateinit var centerNameLayout: TextInputLayout
    private lateinit var centerLocationLayout: TextInputLayout
    private lateinit var slotCapacityLayout: TextInputLayout
    private lateinit var addCenterButton: Button

    private lateinit var dataManager: DataManager

    private val themePrefs by lazy { getSharedPreferences("AdminTheme", Context.MODE_PRIVATE) }
    private var isDarkMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_centers)

        dataManager = DataManager()

        rootLayout = findViewById(R.id.rootLayout)
        pageTitle = findViewById(R.id.pageTitle)
        backButton = findViewById(R.id.backButton)
        centersContainer = findViewById(R.id.centersContainer)
        centerNameInput = findViewById(R.id.centerNameInput)
        centerLocationInput = findViewById(R.id.centerLocationInput)
        slotCapacityInput = findViewById(R.id.slotCapacityInput)
        centerNameLayout = findViewById(R.id.centerNameLayout)
        centerLocationLayout = findViewById(R.id.centerLocationLayout)
        slotCapacityLayout = findViewById(R.id.slotCapacityLayout)
        addCenterButton = findViewById(R.id.addCenterButton)

        isDarkMode = themePrefs.getBoolean("is_dark", false)
        applyTheme()

        backButton.setOnClickListener { finish() }
        addCenterButton.setOnClickListener { addCenter() }

        renderCenters()
    }

    private fun addCenter() {
        val name = centerNameInput.text.toString().trim()
        val location = centerLocationInput.text.toString().trim()
        val capacityStr = slotCapacityInput.text.toString().trim()

        if (name.isEmpty() || location.isEmpty() || capacityStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val capacity = capacityStr.toIntOrNull()
        if (capacity == null || capacity < 1) {
            Toast.makeText(this, "Slot capacity must be a number greater than 0", Toast.LENGTH_SHORT).show()
            return
        }

        val center = VaccinationCenter(
            centerId = UUID.randomUUID().toString(),
            name = name,
            location = location,
            slotCapacity = capacity
        )

        dataManager.saveCenter(center) {
            runOnUiThread {
                centerNameInput.setText("")
                centerLocationInput.setText("")
                slotCapacityInput.setText("")
                Toast.makeText(this, "Center added!", Toast.LENGTH_SHORT).show()
                renderCenters()
            }
        }
    }

    private fun renderCenters() {
        dataManager.getAllCenters { centers ->
            runOnUiThread {
                centersContainer.removeAllViews()

                if (centers.isEmpty()) {
                    val emptyText = TextView(this)
                    emptyText.text = "No centers added yet"
                    emptyText.textSize = 14f
                    emptyText.gravity = Gravity.CENTER
                    emptyText.setTextColor(if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#888888"))
                    emptyText.setPadding(0, 32, 0, 0)
                    centersContainer.addView(emptyText)
                    return@runOnUiThread
                }

                for (center in centers) {
                    val card = CardView(this)
                    card.radius = 16f
                    card.cardElevation = 4f
                    card.setCardBackgroundColor(if (isDarkMode) Color.parseColor("#1E1E1E") else Color.WHITE)
                    val cardParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                    cardParams.setMargins(0, 0, 0, 12)
                    card.layoutParams = cardParams

                    val inner = LinearLayout(this)
                    inner.orientation = LinearLayout.HORIZONTAL
                    inner.gravity = Gravity.CENTER_VERTICAL
                    inner.setPadding(32, 24, 32, 24)

                    val infoLayout = LinearLayout(this)
                    infoLayout.orientation = LinearLayout.VERTICAL
                    val infoParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    infoLayout.layoutParams = infoParams

                    val nameText = TextView(this)
                    nameText.text = "🏥 ${center.name}"
                    nameText.textSize = 15f
                    nameText.setTypeface(null, Typeface.BOLD)
                    nameText.setTextColor(if (isDarkMode) Color.WHITE else Color.BLACK)

                    val locationText = TextView(this)
                    locationText.text = "📍 ${center.location}"
                    locationText.textSize = 13f
                    locationText.setTextColor(if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#666666"))

                    val capacityText = TextView(this)
                    capacityText.text = "👥 Max ${center.slotCapacity} per slot"
                    capacityText.textSize = 12f
                    capacityText.setTextColor(Color.parseColor("#1976D2"))

                    infoLayout.addView(nameText)
                    infoLayout.addView(locationText)
                    infoLayout.addView(capacityText)

                    val deleteBtn = Button(this)
                    deleteBtn.text = "Delete"
                    deleteBtn.textSize = 11f
                    deleteBtn.setTextColor(Color.WHITE)
                    deleteBtn.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F44336"))
                    deleteBtn.setOnClickListener {
                        AlertDialog.Builder(this)
                            .setTitle("Delete Center")
                            .setMessage("Delete ${center.name}? Existing appointments will remain.")
                            .setPositiveButton("Delete") { _, _ ->
                                dataManager.deleteCenter(center.centerId) {
                                    runOnUiThread { renderCenters() }
                                }
                            }
                            .setNegativeButton("Cancel", null)
                            .show()
                    }

                    inner.addView(infoLayout)
                    inner.addView(deleteBtn)
                    card.addView(inner)
                    centersContainer.addView(card)
                }
            }
        }
    }

    private fun applyTheme() {
        val textColor = if (isDarkMode) Color.WHITE else Color.BLACK
        val hintColor = if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#666666")
        val strokeColor = if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#1976D2")

        rootLayout.setBackgroundColor(if (isDarkMode) Color.parseColor("#121212") else Color.WHITE)
        pageTitle.setTextColor(if (isDarkMode) Color.WHITE else Color.parseColor("#1976D2"))

        centerNameInput.setTextColor(textColor)
        centerLocationInput.setTextColor(textColor)
        slotCapacityInput.setTextColor(textColor)

        val hintStateList = ColorStateList.valueOf(hintColor)
        val strokeStateList = ColorStateList.valueOf(strokeColor)
        listOf(centerNameLayout, centerLocationLayout, slotCapacityLayout).forEach { layout ->
            layout.defaultHintTextColor = hintStateList
            layout.hintTextColor = hintStateList
            layout.boxStrokeColor = strokeColor
            layout.setBoxStrokeColorStateList(strokeStateList)
        }
    }
}