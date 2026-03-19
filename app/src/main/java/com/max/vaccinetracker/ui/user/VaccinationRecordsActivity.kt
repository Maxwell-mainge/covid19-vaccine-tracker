package com.max.vaccinetracker.ui.user

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.max.vaccinetracker.R
import com.max.vaccinetracker.utils.DataManager
import com.max.vaccinetracker.utils.SessionManager

class VaccinationRecordsActivity : AppCompatActivity() {

    private lateinit var rootLayout: LinearLayout
    private lateinit var pageTitle: TextView
    private lateinit var backButton: ImageButton
    private lateinit var recordsContainer: LinearLayout

    private lateinit var dataManager: DataManager
    private lateinit var sessionManager: SessionManager

    private val themePrefs by lazy { getSharedPreferences("UserTheme", Context.MODE_PRIVATE) }
    private var isDarkMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vaccination_records)

        dataManager = DataManager()
        sessionManager = SessionManager(this)

        rootLayout = findViewById(R.id.rootLayout)
        pageTitle = findViewById(R.id.pageTitle)
        backButton = findViewById(R.id.backButton)
        recordsContainer = findViewById(R.id.recordsContainer)

        isDarkMode = themePrefs.getBoolean("is_dark", false)
        applyTheme()

        backButton.setOnClickListener { finish() }
        loadRecords()
    }

    private fun loadRecords() {
        val userId = sessionManager.getUserId() ?: return
        dataManager.getUserVaccinationRecords(userId) { records ->
            runOnUiThread {
                recordsContainer.removeAllViews()

                if (records.isEmpty()) {
                    val container = LinearLayout(this)
                    container.orientation = LinearLayout.VERTICAL
                    container.gravity = Gravity.CENTER
                    container.setPadding(0, 120, 0, 0)

                    val emoji = TextView(this)
                    emoji.text = "💉"
                    emoji.textSize = 64f
                    emoji.gravity = Gravity.CENTER
                    val emojiParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                    emojiParams.bottomMargin = 16
                    emoji.layoutParams = emojiParams

                    val emptyText = TextView(this)
                    emptyText.text = "No vaccination records yet"
                    emptyText.textSize = 16f
                    emptyText.gravity = Gravity.CENTER
                    emptyText.setTextColor(if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#666666"))

                    val subText = TextView(this)
                    subText.text = "Your records will appear here\nonce added by an administrator"
                    subText.textSize = 13f
                    subText.gravity = Gravity.CENTER
                    subText.setTextColor(if (isDarkMode) Color.parseColor("#777777") else Color.parseColor("#999999"))
                    val subParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                    subParams.topMargin = 8
                    subText.layoutParams = subParams

                    container.addView(emoji)
                    container.addView(emptyText)
                    container.addView(subText)
                    recordsContainer.addView(container)
                    return@runOnUiThread
                }

                for (record in records.sortedByDescending { it.vaccinationDate }) {
                    val card = CardView(this)
                    card.radius = 16f
                    card.cardElevation = 6f
                    card.setCardBackgroundColor(if (isDarkMode) Color.parseColor("#1E1E1E") else Color.WHITE)
                    val cardParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                    cardParams.setMargins(0, 0, 0, 16)
                    card.layoutParams = cardParams

                    val inner = LinearLayout(this)
                    inner.orientation = LinearLayout.VERTICAL
                    inner.setPadding(48, 40, 48, 40)

                    val topRow = LinearLayout(this)
                    topRow.orientation = LinearLayout.HORIZONTAL
                    topRow.gravity = Gravity.CENTER_VERTICAL

                    val vaccineName = TextView(this)
                    vaccineName.text = "💉 ${record.vaccineName}"
                    vaccineName.textSize = 17f
                    vaccineName.setTypeface(null, Typeface.BOLD)
                    vaccineName.setTextColor(if (isDarkMode) Color.WHITE else Color.BLACK)
                    val nameParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    vaccineName.layoutParams = nameParams

                    val doseBadge = TextView(this)
                    doseBadge.text = record.doseNumber
                    doseBadge.textSize = 11f
                    doseBadge.setTextColor(Color.WHITE)
                    doseBadge.setBackgroundColor(Color.parseColor("#1976D2"))
                    doseBadge.setPadding(20, 8, 20, 8)
                    doseBadge.setTypeface(null, Typeface.BOLD)

                    topRow.addView(vaccineName)
                    topRow.addView(doseBadge)

                    val divider = View(this)
                    divider.setBackgroundColor(if (isDarkMode) Color.parseColor("#333333") else Color.parseColor("#EEEEEE"))
                    val dividerParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1)
                    dividerParams.setMargins(0, 16, 0, 16)
                    divider.layoutParams = dividerParams

                    inner.addView(topRow)
                    inner.addView(divider)
                    inner.addView(makeInfoRow("📅 Date", record.vaccinationDate))
                    inner.addView(makeInfoRow("🏥 Site", record.vaccinationSite))
                    inner.addView(makeInfoRow("👨‍⚕️ Administered by", record.administeredBy))
                    inner.addView(makeInfoRow("🔢 Batch No.", record.batchNumber))
                    card.addView(inner)
                    recordsContainer.addView(card)
                }
            }
        }
    }

    private fun makeInfoRow(label: String, value: String): LinearLayout {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        val rowParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        rowParams.bottomMargin = 10
        row.layoutParams = rowParams

        val labelView = TextView(this)
        labelView.text = label
        labelView.textSize = 12f
        labelView.setTextColor(if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#888888"))
        labelView.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

        val valueView = TextView(this)
        valueView.text = value
        valueView.textSize = 13f
        valueView.setTypeface(null, Typeface.BOLD)
        valueView.setTextColor(if (isDarkMode) Color.WHITE else Color.BLACK)
        valueView.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.5f)

        row.addView(labelView)
        row.addView(valueView)
        return row
    }

    private fun applyTheme() {
        rootLayout.setBackgroundColor(if (isDarkMode) Color.parseColor("#121212") else Color.WHITE)
        pageTitle.setTextColor(if (isDarkMode) Color.WHITE else Color.parseColor("#1976D2"))
    }
}