package com.example.lab2

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView


class HomeScreen : AppCompatActivity() {

    private lateinit var taskDao: TaskDao
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var searchBar: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        taskDao = TaskDao(this)

        val recyclerView = findViewById<RecyclerView>(R.id.taskList)
        taskAdapter = TaskAdapter(emptyList())
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = taskAdapter

        searchBar = findViewById(R.id.searchBar)
        searchBar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString() ?: ""
                val filteredTasks = taskDao.search(query)
                taskAdapter.updateList(filteredTasks)
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })

        val btnNew = findViewById<com.google.android.material.button.MaterialButton>(R.id.newRecipe)


        btnNew.setOnClickListener {

            val intent = Intent(this, NewTask::class.java)

            startActivity(intent)




        }

    }
    override fun onResume() {
        super.onResume()

        val query = searchBar.text.toString()
        val currentTasks = taskDao.search(query)
        taskAdapter.updateList(currentTasks)
    }
}