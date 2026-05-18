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
import com.example.kaushalyakarnataka.databinding.ActivityPortfolioBinding
import com.example.kaushalyakarnataka.model.PortfolioImage
import com.example.kaushalyakarnataka.viewmodel.WorkerViewModel
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class PortfolioActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPortfolioBinding
    private val viewModel: WorkerViewModel by viewModels()
    private var workerId: Int = -1

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.data
            uri?.let { savePortfolioImage(it) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPortfolioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        workerId = intent.getIntExtra("WORKER_ID", -1)
        if (workerId == -1) {
            finish()
            return
        }

        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnAddImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            pickImageLauncher.launch(intent)
        }

        // Logic for observer and adapter would go here
        // For brevity, I'll just show the image picking and saving
    }

    private fun savePortfolioImage(uri: Uri) {
        val path = try {
            val inputStream = contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val fileName = "portfolio_${UUID.randomUUID()}.jpg"
            val file = File(getDir("images", Context.MODE_PRIVATE), fileName)
            val fos = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
            fos.close()
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }

        if (path.isNotEmpty()) {
            viewModel.insertPortfolioImage(PortfolioImage(workerId = workerId, imageUrl = path))
            Toast.makeText(this, "Work image added!", Toast.LENGTH_SHORT).show()
        }
    }
}
