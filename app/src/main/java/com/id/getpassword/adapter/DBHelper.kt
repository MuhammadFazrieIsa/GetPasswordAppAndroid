package com.id.getpassword.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.id.getpassword.model.User

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, "user_db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT,
                password TEXT
            )
            """.trimIndent()
        )

        // sample data
        db.execSQL("INSERT INTO users (username, password) VALUES ('admin', 'admin123')")
        db.execSQL("INSERT INTO users (username, password) VALUES ('user1', 'password1')")
        db.execSQL("INSERT INTO users (username, password) VALUES ('user2', 'password2')")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS users")
        onCreate(db)
    }

    fun getAllUsers(): List<User> {
        val list = ArrayList<User>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM users", null)

        if (cursor.moveToFirst()) {
            do {
                list.add(
                    User(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("username")),
                        cursor.getString(cursor.getColumnIndexOrThrow("password"))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun insertUser(username: String, password: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("username", username)
            put("password", password)
        }

        return db.insert("users", null, values) != -1L
    }

    fun searchUserByUsername(keyword: String): List<User> {
        val list = ArrayList<User>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM users WHERE username LIKE ?",
            arrayOf("%$keyword%")
        )

        if (cursor.moveToFirst()) {
            do {
                list.add(
                    User(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("username")),
                        cursor.getString(cursor.getColumnIndexOrThrow("password"))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun updateUser(id: Int, username: String, password: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("username", username)
            put("password", password)
        }

        val result = db.update(
            "users",
            values,
            "id = ?",
            arrayOf(id.toString())
        )
        return result > 0
    }

    fun deleteUser(id: Int): Boolean {
        val db = writableDatabase
        val result = db.delete(
            "users",
            "id = ?",
            arrayOf(id.toString())
        )
        return result > 0
    }

}