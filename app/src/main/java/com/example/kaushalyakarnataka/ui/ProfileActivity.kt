package com.example.kaushalyakarnataka.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.kaushalyakarnataka.databinding.ActivityProfileBinding
import com.example.kaushalyakarnataka.viewmodel.WorkerViewModel

class ProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding
    private val viewModel: WorkerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.profileToolbar.setNavigationOnClickListener { finish() }

        // Mock data for demonstration
        binding.tvProfileName.text = "Admin User"
        binding.tvProfileEmail.text = "admin@kaushalya.kar.in"
        binding.tvProfilePhone.text = "9606631506"
        binding.tvProfileDetails.text = "Role: Administrator\nLocation: Karnataka"

        binding.btnEditProfile.setOnClickListener {
            Toast.makeText(this, "Edit Profile feature coming soon!", Toast.LENGTH_SHORT).show()
        }

        binding.btnLogout.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
