package com.example.myapplication.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "HabitTracker.db", null, 5) {
    fun userExists(email: String): Boolean {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT id FROM users WHERE email = ?",
            arrayOf(email.trim().lowercase())
        )

        val exists = cursor.moveToFirst()
        cursor.close()

        return exists
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Таблица пользователей
        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, email TEXT, password TEXT)")
        // Таблица привычек (добавлено поле date)
        db.execSQL("""
    CREATE TABLE habits (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        user_email TEXT,
        title TEXT,
        description TEXT,
        is_completed INTEGER DEFAULT 0,
        date TEXT,
        category TEXT DEFAULT 'Личное',
        cloud_id TEXT DEFAULT ''
    )
""")
    }


    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        fun hasColumn(columnName: String): Boolean {
            val cursor = db.rawQuery("PRAGMA table_info(habits)", null)
            var found = false

            while (cursor.moveToNext()) {
                if (cursor.getString(
                        cursor.getColumnIndexOrThrow("name")
                    ) == columnName
                ) {
                    found = true
                    break
                }
            }

            cursor.close()
            return found
        }

        if (!hasColumn("date")) {
            db.execSQL(
                "ALTER TABLE habits ADD COLUMN date TEXT NOT NULL DEFAULT ''"
            )
        }

        if (!hasColumn("category")) {
            db.execSQL(
                "ALTER TABLE habits ADD COLUMN category TEXT NOT NULL DEFAULT 'Личное'"
            )
        }

        if (!hasColumn("cloud_id")) {
            db.execSQL(
                "ALTER TABLE habits ADD COLUMN cloud_id TEXT NOT NULL DEFAULT ''"
            )
        }
    }


    // --- Методы для пользователей ---
    fun registerUser(email: String, password: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("email", email.trim().lowercase())
            put("password", password)
        }
        val id = db.insert("users", null, values)
        return id != -1L
    }
    fun updateHabit(
        id: Int,
        title: String,
        description: String,
        category: String
    ) {
        val values = ContentValues().apply {
            put("title", title)
            put("description", description)
            put("category", category)
        }

        writableDatabase.update(
            "habits",
            values,
            "id = ?",
            arrayOf(id.toString())
        )
    }

    fun checkUser(email: String, password: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM users WHERE email = ? AND password = ?", arrayOf(email, password))
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    // --- Методы для привычек ---
    fun addHabit(
        userEmail: String,
        title: String,
        description: String,
        date: String,
        category: String = "Личное",
        cloudId: String = ""
    ): Boolean {
        val values = ContentValues().apply {
            put("user_email", userEmail)
            put("title", title)
            put("description", description)
            put("date", date)
            put("category", category)
            put("cloud_id", cloudId)
        }

        val result = writableDatabase.insert("habits", null, values)

        android.util.Log.d("HABIT_DB", "Результат добавления: $result")
        return result != -1L
    }

    fun getHabits(userEmail: String): List<Habit> {
        val list = mutableListOf<Habit>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM habits WHERE user_email = ?", arrayOf(userEmail))
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
                val title = cursor.getString(cursor.getColumnIndexOrThrow("title"))
                val desc = cursor.getString(cursor.getColumnIndexOrThrow("description"))
                val isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow("is_completed")) == 1
                // Читаем дату из базы
                val date = cursor.getString(cursor.getColumnIndexOrThrow("date")) ?: ""
                val category = cursor.getString(
                    cursor.getColumnIndexOrThrow("category")
                ) ?: "Личное"

                val cloudId = cursor.getString(
                    cursor.getColumnIndexOrThrow("cloud_id")
                ) ?: ""

                list.add(Habit(id, title, desc, isCompleted, date, category, cloudId))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun deleteHabit(id: Int) {
        val db = writableDatabase
        db.delete("habits", "id = ?", arrayOf(id.toString()))
    }

    fun toggleHabit(id: Int, isCompleted: Boolean) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("is_completed", if (isCompleted) 1 else 0)
        }
        db.update("habits", values, "id = ?", arrayOf(id.toString()))
    }

    fun updateCloudId(localId: Int, cloudId: String) {
        val values = ContentValues().apply {
            put("cloud_id", cloudId)
        }

        writableDatabase.update(
            "habits",
            values,
            "id = ?",
            arrayOf(localId.toString())
        )
    }

    fun getHabitByCloudId(cloudId: String): Habit? {
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM habits WHERE cloud_id = ?",
            arrayOf(cloudId)
        )

        var habit: Habit? = null

        if (cursor.moveToFirst()) {
            habit = Habit(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                description = cursor.getString(cursor.getColumnIndexOrThrow("description")),
                isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow("is_completed")) == 1,
                date = cursor.getString(cursor.getColumnIndexOrThrow("date")) ?: "",
                category = cursor.getString(cursor.getColumnIndexOrThrow("category")) ?: "Личное",
                cloudId = cursor.getString(cursor.getColumnIndexOrThrow("cloud_id")) ?: ""
            )
        }

        cursor.close()
        return habit
    }

    fun importHabit(userEmail: String, habit: Habit) {
        val db = writableDatabase

        val values = ContentValues().apply {
            put("user_email", userEmail)
            put("title", habit.title)
            put("description", habit.description)
            put("is_completed", if (habit.isCompleted) 1 else 0)
            put("date", habit.date)
            put("category", habit.category)
            put("cloud_id", habit.cloudId)
        }

        val cursor = db.rawQuery(
            "SELECT id FROM habits WHERE user_email = ? AND cloud_id = ?",
            arrayOf(userEmail, habit.cloudId)
        )

        val exists = cursor.moveToFirst()
        cursor.close()

        if (exists) {
            db.update(
                "habits",
                values,
                "user_email = ? AND cloud_id = ?",
                arrayOf(userEmail, habit.cloudId)
            )
        } else {
            db.insert("habits", null, values)
        }
    }


}

// Модель данных

data class Habit(
    val id: Int,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val date: String = "",
    val category: String = "Личное",
    val cloudId: String = ""
)
