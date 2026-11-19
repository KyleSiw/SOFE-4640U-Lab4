package com.example.lab2

import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EditTask : AppCompatActivity() {

    private lateinit var doneBtn: MaterialButton
    private lateinit var backBtn: MaterialButton
    private lateinit var addImageBtn: MaterialButton
    private lateinit var viewImageBtn: MaterialButton
    private lateinit var removeImageBtn: MaterialButton
    private lateinit var deleteTaskBtn: MaterialButton
    private lateinit var imageControlsLayout: LinearLayout

    private lateinit var titleView: EditText
    private lateinit var dateView: EditText
    private lateinit var infoView: EditText
    private lateinit var colorGroup: RadioGroup

    private lateinit var taskDao: TaskDao
    private var selectedImageUri: String? = null
    private var taskId: Long = -1L

    private val pickMediaLauncher = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        uri?.let {
            val localPath: String? = saveImageToInternalStorage(it)
            if (localPath != null) {
                selectedImageUri = localPath
                imageControlsLayout.visibility = View.VISIBLE
                addImageBtn.text = "Change Image"
                Toast.makeText(this, "Image Selected!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
        bitmap?.let {
            val localPath: String? = saveBitmapToInternalStorage(it)
            if (localPath != null) {
                selectedImageUri = localPath
                imageControlsLayout.visibility = View.VISIBLE
                addImageBtn.text = "Change Image"
                Toast.makeText(this, "Photo Captured!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit_task)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        doneBtn = findViewById(R.id.doneButton)
        backBtn = findViewById(R.id.backButton)
        addImageBtn = findViewById(R.id.imageButton)
        viewImageBtn = findViewById(R.id.viewImageButton)
        removeImageBtn = findViewById(R.id.removeImageButton)
        deleteTaskBtn = findViewById(R.id.deleteButton)
        imageControlsLayout = findViewById(R.id.imageControls)

        titleView = findViewById(R.id.titleField)
        dateView = findViewById(R.id.dateField)
        infoView = findViewById(R.id.infoField)
        colorGroup = findViewById(R.id.colorChoice)

        taskDao = TaskDao(this)
        taskId = intent.getLongExtra("task_id", -1L)

        val existingTask = taskDao.getById(taskId)
        if (existingTask != null) {
            titleView.setText(existingTask.name)
            dateView.setText(SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(Date(existingTask.date)))
            infoView.setText(existingTask.noteBody)

            when (existingTask.color) {
                "Red" -> colorGroup.check(R.id.radioRed)
                "Blue" -> colorGroup.check(R.id.radioBlue)
                "Green" -> colorGroup.check(R.id.radioGreen)
                "Yellow" -> colorGroup.check(R.id.radioYellow)
                "Purple" -> colorGroup.check(R.id.radioPurple)
            }

            selectedImageUri = existingTask.imageUri
            if (!selectedImageUri.isNullOrEmpty() && File(selectedImageUri!!).exists()) {
                imageControlsLayout.visibility = View.VISIBLE
                addImageBtn.text = "Change Image"
            } else {
                imageControlsLayout.visibility = View.GONE
                addImageBtn.text = "Add Image"
            }
        }

        backBtn.setOnClickListener { finish() }

        addImageBtn.setOnClickListener {
            val options = arrayOf("Choose from gallery", "Take photo with camera")
            AlertDialog.Builder(this)
                .setTitle("Select Image Source")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> pickMediaLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                        1 -> takePictureLauncher.launch(null)
                    }
                }
                .show()
        }

        viewImageBtn.setOnClickListener {
            selectedImageUri?.let { path ->
                val file = File(path)
                if (file.exists()) {
                    val imageView = ImageView(this).apply {
                        setImageURI(Uri.fromFile(file))
                        adjustViewBounds = true
                        setPadding(32, 32, 32, 32)
                    }
                    AlertDialog.Builder(this)
                        .setTitle("Selected Image")
                        .setView(imageView)
                        .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                        .show()
                }
            }
        }

        removeImageBtn.setOnClickListener {
            selectedImageUri = null
            imageControlsLayout.visibility = View.GONE
            addImageBtn.text = "Add Image"
            Toast.makeText(this, "Image Removed!", Toast.LENGTH_SHORT).show()
        }

        doneBtn.setOnClickListener {
            val name = titleView.text.toString()
            val date = dateView.text.toString()
            val body = infoView.text.toString()

            val selectedId = colorGroup.checkedRadioButtonId
            val selectedColor = if (selectedId != -1) {
                findViewById<RadioButton>(selectedId).text.toString()
            } else {
                "Red"
            }

            if (name.isBlank()) {
                Toast.makeText(this, "Please enter a title for your task.", Toast.LENGTH_SHORT).show()
            } else {
                val formatter = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
                val dateEpoch: Long = try {
                    formatter.parse(date)?.time ?: System.currentTimeMillis()
                } catch (e: Exception) {
                    System.currentTimeMillis()
                }

                val updatedTask = Task(
                    id = taskId,
                    name = name,
                    date = dateEpoch,
                    color = selectedColor,
                    noteBody = body,
                    imageUri = selectedImageUri
                )

                taskDao.update(updatedTask)
                Toast.makeText(this, "Task Saved!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        deleteTaskBtn.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete this task?")
                .setPositiveButton("Delete") { _, _ ->
                    if (taskId != -1L) {
                        taskDao.delete(taskId)
                        Toast.makeText(this, "Task Deleted!", Toast.LENGTH_SHORT).show()
                    }
                    finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun saveImageToInternalStorage(uri: Uri): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val file = File(filesDir, "task_image_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(file)
            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.close()
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun saveBitmapToInternalStorage(bitmap: Bitmap): String? {
        return try {
            val file = File(filesDir, "task_image_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
            outputStream.close()
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
