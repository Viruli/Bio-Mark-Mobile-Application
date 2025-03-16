package com.example.miniproject

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.miniproject.databinding.ActivityEditProfileBinding
import com.example.miniproject.databinding.ActivityProfileBinding

class EditProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditProfileBinding
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        Log.d("EditProfileActivity", "Received User_Id: ${intent.getIntExtra("User_Id", -1)}")
        // Assume userId is passed from LoginActivity or previous screen
        val userId = intent.getIntExtra("User_Id", -1)
        println(userId)

        binding.changeEmail.setOnClickListener {
            println(userId)
            val intent = Intent(this, ChangeEmailActivity::class.java)
            intent.putExtra("User_Id", userId)
            startActivity(intent)
        }

        binding.changePassword.setOnClickListener {
            println(userId)
            val intent = Intent(this, ChangePasswordActivity::class.java)
            intent.putExtra("User_Id", userId)
            startActivity(intent)
        }

        binding.btnBack.setOnClickListener {
            println(userId)
            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("User_Id", userId)
            startActivity(intent)
        }
    }
}