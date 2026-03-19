package com.max.vaccinetracker

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.RelativeLayout
import androidx.appcompat.app.AppCompatActivity
import com.max.vaccinetracker.ui.auth.LoginActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val splashContent = findViewById<RelativeLayout>(R.id.splashContent)

        // After 2.5 seconds, fade out splash and go to LoginActivity
        Handler(Looper.getMainLooper()).postDelayed({
            splashContent.animate().alpha(0f).setDuration(500).withEndAction {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }.start()
        }, 2500)
    }
}