package com.example.lab2

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class TaskDbHelper(context: Context): SQLiteOpenHelper(context, "tasks.db", null, 6) {
    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL(
            """CREATE TABLE tasks (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    date INTEGER NOT NULL,
                    noteBody TEXT,
                    color TEXT NOT NULL DEFAULT 'Red',
                    task_created TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    imageUri TEXT
                )
                """.trimIndent()


        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase?,
        oldVersion: Int,
        newVersion: Int
    ) {
        db?.execSQL("DROP TABLE IF EXISTS tasks")
        onCreate(db)
    }
}