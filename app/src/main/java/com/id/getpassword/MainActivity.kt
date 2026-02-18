package com.id.getpassword

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.id.getpassword.adapter.UserAdapter
import com.id.getpassword.database.DBHelper
import com.id.getpassword.model.User

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DBHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: UserAdapter
    private lateinit var userList: MutableList<User>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DBHelper(this)

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        userList = dbHelper.getAllUsers().toMutableList()

        // ✅ Correct adapter with click & long click
        adapter = UserAdapter(
            userList,
            onItemClick = { user -> showEditDialog(user) },
            onItemLongClick = { user -> showDeleteDialog(user) }
        )
        recyclerView.adapter = adapter

        findViewById<ImageButton>(R.id.imageButton).setOnClickListener {
            showAddUserDialog()
        }

        findViewById<ImageButton>(R.id.imageButton2).setOnClickListener {
            showSearchDialog()
        }

        findViewById<ImageButton>(R.id.btnsettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    // ➕ ADD
    private fun showAddUserDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_user, null)
        val etUsername = dialogView.findViewById<EditText>(R.id.etUsername)
        val etPassword = dialogView.findViewById<EditText>(R.id.etPassword)

        AlertDialog.Builder(this)
            .setTitle("Add User")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val username = etUsername.text.toString()
                val password = etPassword.text.toString()

                if (username.isNotEmpty() && password.isNotEmpty()) {
                    dbHelper.insertUser(username, password)
                    refreshData()
                } else {
                    Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // 🔍 SEARCH
    private fun showSearchDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_search_user, null)
        val etSearch = dialogView.findViewById<EditText>(R.id.etSearchUsername)

        AlertDialog.Builder(this)
            .setTitle("Search User")
            .setView(dialogView)
            .setPositiveButton("Search") { _, _ ->
                val keyword = etSearch.text.toString()
                userList.clear()

                if (keyword.isNotEmpty()) {
                    userList.addAll(dbHelper.searchUserByUsername(keyword))
                } else {
                    userList.addAll(dbHelper.getAllUsers())
                }

                adapter.notifyDataSetChanged()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ✏️ EDIT
    private fun showEditDialog(user: User) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_user, null)
        val etUsername = dialogView.findViewById<EditText>(R.id.etEditUsername)
        val etPassword = dialogView.findViewById<EditText>(R.id.etEditPassword)

        etUsername.setText(user.username)
        etPassword.setText(user.password)

        AlertDialog.Builder(this)
            .setTitle("Edit User")
            .setView(dialogView)
            .setPositiveButton("Update") { _, _ ->
                dbHelper.updateUser(
                    user.id,
                    etUsername.text.toString(),
                    etPassword.text.toString()
                )
                refreshData()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // 🗑 DELETE
    private fun showDeleteDialog(user: User) {
        AlertDialog.Builder(this)
            .setTitle("Delete User")
            .setMessage("Are you sure you want to delete ${user.username}?")
            .setPositiveButton("Delete") { _, _ ->
                dbHelper.deleteUser(user.id)
                refreshData()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // 🔄 REFRESH
    private fun refreshData() {
        userList.clear()
        userList.addAll(dbHelper.getAllUsers())
        adapter.notifyDataSetChanged()
    }
}
