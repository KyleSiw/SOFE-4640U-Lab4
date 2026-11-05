package com.example.lab2

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Locale

class NewTask : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_new_recipe)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val doneBtn = findViewById<com.google.android.material.button.MaterialButton>(R.id.doneButton)

        val backBtn = findViewById<com.google.android.material.button.MaterialButton>(R.id.backButton)

        val titleView = findViewById<EditText>(R.id.titleField)

        val dateView = findViewById<EditText>(R.id.dateField)

        val infoView = findViewById<EditText>(R.id.infoField)

        val colorGroup = findViewById<RadioGroup>(R.id.colorChoice)

        backBtn.setOnClickListener {
            finish()
        }

        doneBtn.setOnClickListener {

            val name = titleView.text.toString()
            val date = dateView.text.toString()
            val body = infoView.text.toString()

            val selectedId = colorGroup.checkedRadioButtonId
            val selectedColor = if (selectedId != -1) {
                findViewById<RadioButton>(selectedId).text.toString()
            } else{
                "Red"
            }

            if (name.isBlank()){
                Toast.makeText(this, "Please enter a title for your task.", Toast.LENGTH_SHORT).show()
            }
            else{

                val formatter = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())

                val dateEpoch: Long = try{
                    formatter.parse(date)?.time ?: System.currentTimeMillis()
                } catch (e: Exception){
                    System.currentTimeMillis()
                }

                val task = Task(name = name, date = dateEpoch, color = selectedColor, noteBody = body )

                val taskDAO = TaskDao(this)
                taskDAO.insert(task)

                Toast.makeText(this, "Task Saved!", Toast.LENGTH_SHORT).show()

                finish()


            }

        }

    }
}