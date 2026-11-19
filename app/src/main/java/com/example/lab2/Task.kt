package com.example.lab2

data class Task(
    val id: Long = 0,
    val name: String,
    val date: Long = System.currentTimeMillis(),
    val noteBody: String,
    val color: String,
    val imageUri: String? = null
)
