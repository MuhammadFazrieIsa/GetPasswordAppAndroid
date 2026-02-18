package com.id.getpassword

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment

class SettingFragment : Fragment(R.layout.fragment_setting) {

    private lateinit var prefs: SharedPreferences

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefs = requireContext().getSharedPreferences("loginPrefs", 0)

        // 🏠 Home / Back
        view.findViewById<ImageButton>(R.id.btnhome).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // 🌙 Dark Mode
        view.findViewById<ImageButton>(R.id.imageButton5).setOnClickListener {
            val currentMode = AppCompatDelegate.getDefaultNightMode()
            AppCompatDelegate.setDefaultNightMode(
                if (currentMode == AppCompatDelegate.MODE_NIGHT_YES)
                    AppCompatDelegate.MODE_NIGHT_NO
                else
                    AppCompatDelegate.MODE_NIGHT_YES
            )
        }

        // 🔑 Change Username & Password
        view.findViewById<ImageButton>(R.id.imageButton7).setOnClickListener {
            showChangeCredentialDialog()
        }

        // 🚪 Logout
        view.findViewById<ImageButton>(R.id.imageButton3).setOnClickListener {
            prefs.edit().putBoolean("isLogin", false).apply()

            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    private fun showChangeCredentialDialog() {
        val dialogView = layoutInflater.inflate(
            R.layout.dialog_change_credential,
            null
        )

        val etUsername = dialogView.findViewById<EditText>(R.id.etNewUsername)
        val etPassword = dialogView.findViewById<EditText>(R.id.etNewPassword)

        AlertDialog.Builder(requireContext())
            .setTitle("Change Username & Password")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val newUsername = etUsername.text.toString().trim()
                val newPassword = etPassword.text.toString().trim()

                if (newUsername.isEmpty() || newPassword.isEmpty()) {
                    Toast.makeText(requireContext(), "Fields cannot be empty", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                prefs.edit()
                    .putString("username", newUsername)
                    .putString("password", newPassword)
                    .apply()

                Toast.makeText(requireContext(), "Credentials updated", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
