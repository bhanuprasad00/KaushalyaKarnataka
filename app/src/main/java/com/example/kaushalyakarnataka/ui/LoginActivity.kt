package com.example.kaushalyakarnataka.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.kaushalyakarnataka.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            val phone = binding.etPhone.text.toString()
            val pass = binding.etPassword.text.toString()

            val prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE)
            val editor = prefs.edit()

            if (phone == "9606624127" && pass == "Bhanu@123") {
                editor.putString("USER_ROLE", "ADMIN")
                editor.putString("USER_PHONE", phone)
                editor.apply()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else if (phone.isNotEmpty() && pass.isNotEmpty()) {
                editor.putString("USER_ROLE", "WORKER")
                editor.putString("USER_PHONE", phone)
                editor.apply()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }


        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
