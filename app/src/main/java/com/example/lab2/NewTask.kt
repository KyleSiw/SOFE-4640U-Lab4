package com.example.lab2

import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Locale
import android.net.Uri
import android.view.View
import android.graphics.Bitmap
import android.widget.ImageView
import androidx.activity.result.PickVisualMediaRequest
import androidx.appcompat.app.AlertDialog
import java.io.File
import java.io.FileOutputStream

class NewTask : AppCompatActivity() {

    private lateinit var doneBtn: com.google.android.material.button.MaterialButton
    private lateinit var backBtn: com.google.android.material.button.MaterialButton
    private lateinit var addImageBtn: com.google.android.material.button.MaterialButton
    private lateinit var viewImageBtn: com.google.android.material.button.MaterialButton
    private lateinit var removeImageBtn: com.google.android.material.button.MaterialButton
    private lateinit var imageControlsLayout: LinearLayout

    private lateinit var titleView: EditText
    private lateinit var dateView: EditText
    private lateinit var infoView: EditText
    private lateinit var colorGroup: RadioGroup

    private var selectedImageUri: String? = null

    private val pickMediaLauncher = registerForActivityResult(ActivityResultContracts.PickVisualMedia())
    { uri: Uri? ->
        uri?.let {
            val localPath : String? = saveImageToInternalStorage(it)
            if (localPath != null){
                selectedImageUri = localPath
                imageControlsLayout.visibility = View.VISIBLE
                addImageBtn.text = "Change Image"
                Toast.makeText(this, "Image Selected!", Toast.LENGTH_SHORT).show()
            }
            }
        }

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview())
    {
        bitmap: Bitmap? ->
        bitmap?.let {
            val localPath : String? = saveBitmapToInternalStorage(it)
            if(localPath != null){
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
        setContentView(R.layout.activity_new_task)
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
        imageControlsLayout = findViewById(R.id.imageControls)

        titleView = findViewById(R.id.titleField)
        dateView = findViewById(R.id.dateField)
        infoView = findViewById(R.id.infoField)
        colorGroup = findViewById(R.id.colorChoice)


        imageControlsLayout.visibility = View.GONE


        backBtn.setOnClickListener {
            finish()
        }

        addImageBtn.setOnClickListener {
            val options = arrayOf("Choose from gallery", "Take photo with camera")
            AlertDialog.Builder(this)
                .setTitle("Select Image Source")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> {
                            pickMediaLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        1 -> {
                            takePictureLauncher.launch(null)
                        }
                    }
                }
                .show()

        }

        viewImageBtn.setOnClickListener {
            selectedImageUri?.let { path ->
                val file = File(path)
                if (file.exists()){
                    val imageView = ImageView(this).apply{
                        setImageURI(Uri.fromFile(file))
                        adjustViewBounds = true
                        setPadding(32,32,32,32)
                    }
                    AlertDialog.Builder(this)
                        .setTitle("Selected Image")
                        .setView(imageView)
                        .setPositiveButton("OK") { dialog, _ ->
                            dialog.dismiss()
                        }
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

                val task = Task(name = name, date = dateEpoch, color = selectedColor, noteBody = body, imageUri = selectedImageUri )

                val taskDAO = TaskDao(this)
                taskDAO.insert(task)

                Toast.makeText(this, "Task Saved!", Toast.LENGTH_SHORT).show()

                finish()


            }

        }

    }

    private fun saveImageToInternalStorage(uri: Uri): String? {
        return try{
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val file = File(filesDir, "task_image_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(file)
            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.close()
            file.absolutePath
        } catch (e: Exception){
            e.printStackTrace()
            null
        }
        }

    private fun saveBitmapToInternalStorage(bitmap: Bitmap): String? {
        return try{
            val file = File(filesDir, "task_image_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
            outputStream.close()
            file.absolutePath
        } catch (e: Exception){
            e.printStackTrace()
            null
        }
    }
}


