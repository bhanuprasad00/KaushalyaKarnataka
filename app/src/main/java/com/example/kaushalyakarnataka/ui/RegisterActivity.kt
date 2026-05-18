package com.example.kaushalyakarnataka.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.kaushalyakarnataka.databinding.ActivityRegisterBinding

import com.example.kaushalyakarnataka.model.Worker
import com.example.kaushalyakarnataka.viewmodel.WorkerViewModel
import kotlinx.coroutines.launch
import java.io.File

import java.io.FileOutputStream
import java.util.UUID

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private var selectedImageUri: Uri? = null
    private val viewModel: WorkerViewModel by viewModels()

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedImageUri = result.data?.data
            binding.ivProfile.setImageURI(selectedImageUri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupCategorySpinner()

        binding.ivProfile.setOnClickListener { pickImage() }
        binding.btnPickImage.setOnClickListener { pickImage() }

        binding.btnSuggestPassword.setOnClickListener {
            binding.etPassword.setText(generateStrongPassword())
        }


        binding.btnRegister.setOnClickListener {
            saveWorker()
        }
    }

    private fun pickImage() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        pickImageLauncher.launch(intent)
    }

    private fun generateStrongPassword(): String {

        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*"
        return (1..12).map { chars.random() }.joinToString("")
    }

    private fun setupCategorySpinner() {
        val categories = arrayOf("Electrician", "Plumber", "Carpenter", "Painter", "Mechanic", "Cleaner", "Gardener")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        binding.spinnerCategory.setAdapter(adapter)
    }

    private fun saveWorker() {
        val name = binding.etName.text.toString()
        val phone = binding.etPhone.text.toString()
        val email = binding.etEmail.text.toString()
        val password = binding.etPassword.text.toString()
        val category = binding.spinnerCategory.text.toString()
        val experience = binding.etExperience.text.toString()
        val address = binding.etAddress.text.toString()
        val description = binding.etDescription.text.toString()

        if (name.isEmpty() || phone.isEmpty() || password.isEmpty() || category.isEmpty() || experience.isEmpty() || address.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {

            val existingWorker = viewModel.getWorkerByPhone(phone)
            if (existingWorker != null) {
                Toast.makeText(this@RegisterActivity, "Account already exists with this phone number!", Toast.LENGTH_LONG).show()
                return@launch
            }

            val internalImagePath = selectedImageUri?.let { saveImageToInternalStorage(it) } ?: ""

            val worker = Worker(
                name = name,
                phone = phone,
                email = email,
                password = password,
                category = category,
                experience = experience,
                address = address,
                imageUrl = internalImagePath,
                description = if (description.isNotEmpty()) description else "Professional service provider."
            )

            viewModel.insertWorker(worker) { id ->
                runOnUiThread {
                    Toast.makeText(this@RegisterActivity, "Worker Registered Successfully!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }


    private fun saveImageToInternalStorage(uri: Uri): String {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val fileName = "worker_${UUID.randomUUID()}.jpg"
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

