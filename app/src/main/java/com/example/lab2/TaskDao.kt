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
        values.put("imageUri", task.imageUri)
        return dbHelper.writableDatabase.insert("tasks", null, values)
    }

    fun delete(taskId: Long) {
        dbHelper.writableDatabase.delete("tasks", "id = ?", arrayOf(taskId.toString()))
    }

    fun update(task: Task): Int {
        val values = ContentValues()
        values.put("name", task.name)
        values.put("date", task.date)
        values.put("color", task.color)
        values.put("noteBody", task.noteBody)
        values.put("imageUri", task.imageUri)
        return dbHelper.writableDatabase.update("tasks", values, "id = ?", arrayOf(task.id.toString()))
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
                    noteBody = cursor.getString(cursor.getColumnIndexOrThrow("noteBody")),
                    imageUri = cursor.getString(cursor.getColumnIndexOrThrow("imageUri"))
                )
            )
        }
        cursor.close()
        return tasks
    }

    fun getById(id: Long): Task? {
        val cursor = dbHelper.readableDatabase.query(
            "tasks", null,
            "id = ?", arrayOf(id.toString()),
            null, null, null
        )
        var task: Task? = null
        if (cursor.moveToFirst()) {
            task = Task(
                id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                date = cursor.getLong(cursor.getColumnIndexOrThrow("date")),
                name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                color = cursor.getString(cursor.getColumnIndexOrThrow("color")),
                noteBody = cursor.getString(cursor.getColumnIndexOrThrow("noteBody")),
                imageUri = cursor.getString(cursor.getColumnIndexOrThrow("imageUri"))
            )
        }
        cursor.close()
        return task
    }
        }

