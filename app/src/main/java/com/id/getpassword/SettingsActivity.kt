package com.id.getpassword

import android.content.Intent
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class SettingsActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        prefs = getSharedPreferences("loginPrefs", MODE_PRIVATE)

        // 🔤 Font Size Button
        val btnFontSize = findViewById<ImageView>(R.id.arrow1)
        btnFontSize.setOnClickListener {
            val sizes = arrayOf("Small", "Medium", "Large")

            AlertDialog.Builder(this)
                .setTitle("Choose Font Size")
                .setItems(sizes) { _, which ->
                    val scale = when (which) {
                        0 -> 0.85f
                        1 -> 1.0f
                        else -> 1.15f
                    }

                    prefs.edit().putFloat("fontScale", scale).apply()
                    setFontScale(scale)
                }
                .show()
        }

        // 👤 Show logged-in username
        val etUsername = findViewById<EditText>(R.id.editTextText3)
        val savedUsername = prefs.getString("username", "admin")
        etUsername.setText(savedUsername)

        // 🏠 Back button
        findViewById<ImageButton>(R.id.btnhome)?.setOnClickListener {
            finish()
        }

        // 🌙 Dark Mode toggle
        findViewById<ImageButton>(R.id.imageButton5)?.setOnClickListener {
            val currentMode = AppCompatDelegate.getDefaultNightMode()
            AppCompatDelegate.setDefaultNightMode(
                if (currentMode == AppCompatDelegate.MODE_NIGHT_YES)
                    AppCompatDelegate.MODE_NIGHT_NO
                else
                    AppCompatDelegate.MODE_NIGHT_YES
            )
        }

        // 🔑 Change credentials
        findViewById<ImageButton>(R.id.imageButton7)?.setOnClickListener {
            showChangeCredentialDialog()
        }

        // 🚪 Logout
        findViewById<ImageButton>(R.id.imageButton3)?.setOnClickListener {
            prefs.edit().putBoolean("isLogin", false).apply()

            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    // ✅ MUST be outside onCreate
    private fun setFontScale(scale: Float) {
        val configuration: Configuration = resources.configuration
        configuration.fontScale = scale
        resources.updateConfiguration(configuration, resources.displayMetrics)
        recreate()
    }

    private fun showChangeCredentialDialog() {
        val view = LayoutInflater.from(this)
            .inflate(R.layout.dialog_change_credential, null)

        val etUsername = view.findViewById<EditText>(R.id.etNewUsername)
        val etPassword = view.findViewById<EditText>(R.id.etNewPassword)

        AlertDialog.Builder(this)
            .setTitle("Change Username & Password")
            .setView(view)
            .setPositiveButton("Save") { _, _ ->
                val newUsername = etUsername.text.toString().trim()
                val newPassword = etPassword.text.toString().trim()

                if (newUsername.isEmpty() || newPassword.isEmpty()) {
                    Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                prefs.edit()
                    .putString("username", newUsername)
                    .putString("password", newPassword)
                    .apply()

                Toast.makeText(this, "Credentials updated", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
