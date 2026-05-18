package com.example.kaushalyakarnataka.ui

import android.app.Activity

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.kaushalyakarnataka.databinding.ActivityAddServiceBinding
import com.example.kaushalyakarnataka.model.Service
import com.example.kaushalyakarnataka.viewmodel.WorkerViewModel
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class AddServiceActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddServiceBinding
    private val viewModel: WorkerViewModel by viewModels()
    private var workerId: Int = -1
    private var selectedImageUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedImageUri = result.data?.data
            binding.ivServiceWork.setImageURI(selectedImageUri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddServiceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        workerId = intent.getIntExtra("WORKER_ID", -1)
        if (workerId == -1) {
            finish()
            return
        }

        binding.btnPickServiceImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            pickImageLauncher.launch(intent)
        }

        binding.btnAddService.setOnClickListener {
            val name = binding.etServiceName.text.toString()
            val desc = binding.etDescription.text.toString()
            val price = binding.etPrice.text.toString()

            if (name.isNotEmpty() && price.isNotEmpty()) {
                val imagePath = selectedImageUri?.let { saveImageToInternalStorage(it) } ?: ""
                val service = Service(
                    workerId = workerId,
                    serviceName = name,
                    description = desc,
                    price = "₹$price",
                    workImageUrl = imagePath
                )
                viewModel.insertService(service)
                Toast.makeText(this, "Service added!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveImageToInternalStorage(uri: Uri): String {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val fileName = "service_${UUID.randomUUID()}.jpg"
            val file = File(getDir("images", Context.MODE_PRIVATE), fileName)
            val fos = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
            fos.close()
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }
}

