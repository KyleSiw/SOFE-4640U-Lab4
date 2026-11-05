package com.example.lab2

import android.content.ContentValues
import android.content.Context

class TaskDao(context: Context) {
    private val dbHelper = TaskDbHelper(context)

    fun insert(task: Task): Long {
        val values = ContentValues()
        values.put("name", task.name)
        values.put("date", task.date)
        values.put("color", task.color)
        values.put("noteBody", task.noteBody)
        return dbHelper.writableDatabase.insert("tasks", null, values)
    }

    fun search(text: String): List<Task>{
        val tasks = mutableListOf<Task>()
        val cursor = dbHelper.readableDatabase.query(
            "tasks", null,
            "name LIKE ?", arrayOf("%$text%"),
            null, null, "id DESC"
        )
        while (cursor.moveToNext()){
            tasks.add(
                Task(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                    date = cursor.getLong(cursor.getColumnIndexOrThrow("date")),
                    name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    color = cursor.getString(cursor.getColumnIndexOrThrow("color")),
                    noteBody = cursor.getString(cursor.getColumnIndexOrThrow("noteBody"))
                )
            )
        }
        cursor.close()
        return tasks
    }
}