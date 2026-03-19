package com.max.vaccinetracker.ui.admin

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.max.vaccinetracker.R
import com.max.vaccinetracker.models.User
import com.max.vaccinetracker.utils.DataManager

class ViewUsersActivity : AppCompatActivity() {

    private lateinit var rootLayout: LinearLayout
    private lateinit var pageTitle: TextView
    private lateinit var backButton: ImageButton
    private lateinit var usersContainer: LinearLayout
    private lateinit var searchInput: EditText
    private lateinit var userCountText: TextView

    private lateinit var dataManager: DataManager
    private var allUsers: List<User> = emptyList()

    private val themePrefs by lazy { getSharedPreferences("AdminTheme", Context.MODE_PRIVATE) }
    private var isDarkMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_users)

        dataManager = DataManager()

        rootLayout = findViewById(R.id.rootLayout)
        pageTitle = findViewById(R.id.pageTitle)
        backButton = findViewById(R.id.backButton)
        usersContainer = findViewById(R.id.usersContainer)
        searchInput = findViewById(R.id.searchInput)
        userCountText = findViewById(R.id.userCountText)

        isDarkMode = themePrefs.getBoolean("is_dark", false)
        applyTheme()

        backButton.setOnClickListener { finish() }

        loadUsers()

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim().lowercase()
                val filtered = if (query.isEmpty()) allUsers
                else allUsers.filter {
                    it.name.lowercase().contains(query) || it.email.lowercase().contains(query)
                }
                userCountText.text = "${filtered.size} users"
                renderUsers(filtered)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    override fun onResume() {
        super.onResume()
        loadUsers()
    }

    private fun loadUsers() {
        dataManager.getAllUsers { users ->
            allUsers = users.filter { it.role != "ADMIN" }
            runOnUiThread {
                userCountText.text = "${allUsers.size} users"
                renderUsers(allUsers)
            }
        }
    }

    private fun renderUsers(users: List<User>) {
        usersContainer.removeAllViews()

        if (users.isEmpty()) {
            val emptyText = TextView(this)
            emptyText.text = "No users found"
            emptyText.textSize = 15f
            emptyText.gravity = Gravity.CENTER
            emptyText.setTextColor(if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#888888"))
            emptyText.setPadding(0, 80, 0, 0)
            usersContainer.addView(emptyText)
            return
        }

        for (user in users) {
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
            inner.setPadding(40, 32, 40, 32)

            val avatar = TextView(this)
            avatar.text = user.name.firstOrNull()?.uppercase() ?: "?"
            avatar.textSize = 18f
            avatar.setTypeface(null, Typeface.BOLD)
            avatar.setTextColor(Color.WHITE)
            avatar.gravity = Gravity.CENTER
            avatar.setBackgroundColor(Color.parseColor("#1976D2"))
            val avatarParams = LinearLayout.LayoutParams(80, 80)
            avatarParams.marginEnd = 24
            avatar.layoutParams = avatarParams

            val infoLayout = LinearLayout(this)
            infoLayout.orientation = LinearLayout.VERTICAL
            val infoParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            infoLayout.layoutParams = infoParams

            val nameText = TextView(this)
            nameText.text = user.name
            nameText.textSize = 15f
            nameText.setTypeface(null, Typeface.BOLD)
            nameText.setTextColor(if (isDarkMode) Color.WHITE else Color.BLACK)

            val emailText = TextView(this)
            emailText.text = user.email
            emailText.textSize = 12f
            emailText.setTextColor(if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#666666"))

            val phoneText = TextView(this)
            phoneText.text = "📞 ${user.phoneNumber}"
            phoneText.textSize = 12f
            phoneText.setTextColor(if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#888888"))
            val phoneParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            phoneParams.topMargin = 4
            phoneText.layoutParams = phoneParams

            infoLayout.addView(nameText)
            infoLayout.addView(emailText)
            infoLayout.addView(phoneText)

            val addRecordBtn = Button(this)
            addRecordBtn.text = "Add\nRecord"
            addRecordBtn.textSize = 11f
            addRecordBtn.setTextColor(Color.WHITE)
            addRecordBtn.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#1976D2"))
            val btnParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            btnParams.marginStart = 16
            addRecordBtn.layoutParams = btnParams
            addRecordBtn.setOnClickListener {
                val intent = Intent(this@ViewUsersActivity, AddVaccinationRecordActivity::class.java)
                intent.putExtra("userId", user.userId)
                intent.putExtra("userName", user.name)
                startActivity(intent)
            }

            val deleteBtn = Button(this)
            deleteBtn.text = "Delete"
            deleteBtn.textSize = 11f
            deleteBtn.setTextColor(Color.WHITE)
            deleteBtn.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F44336"))
            val deleteBtnParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            deleteBtnParams.marginStart = 8
            deleteBtn.layoutParams = deleteBtnParams
            deleteBtn.setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle("Delete User")
                    .setMessage("Delete ${user.name}? This will also remove all their appointments and vaccination records.")
                    .setPositiveButton("Delete") { _, _ ->
                        dataManager.deleteUser(user.userId) {
                            runOnUiThread {
                                Toast.makeText(this, "${user.name} deleted", Toast.LENGTH_SHORT).show()
                                loadUsers()
                            }
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }

            inner.addView(avatar)
            inner.addView(infoLayout)
            inner.addView(addRecordBtn)
            inner.addView(deleteBtn)
            card.addView(inner)
            usersContainer.addView(card)
        }
    }

    private fun applyTheme() {
        rootLayout.setBackgroundColor(if (isDarkMode) Color.parseColor("#121212") else Color.WHITE)
        pageTitle.setTextColor(if (isDarkMode) Color.WHITE else Color.parseColor("#1976D2"))
        userCountText.setTextColor(if (isDarkMode) Color.parseColor("#AAAAAA") else Color.parseColor("#888888"))
        searchInput.setTextColor(if (isDarkMode) Color.WHITE else Color.BLACK)
        searchInput.setHintTextColor(if (isDarkMode) Color.parseColor("#777777") else Color.parseColor("#AAAAAA"))
    }
}