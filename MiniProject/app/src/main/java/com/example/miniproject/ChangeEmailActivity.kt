package com.example.miniproject

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.miniproject.databinding.ActivityChangeEmailBinding
import com.example.miniproject.databinding.ActivityEditProfileBinding
import com.google.android.material.textfield.TextInputEditText

class ChangeEmailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityChangeEmailBinding
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangeEmailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        Log.d("ChangeEmailActivity", "Received User_Id: ${intent.getIntExtra("User_Id", -1)}")
        // Assume userId is passed from LoginActivity or previous screen
        val userId = intent.getIntExtra("User_Id", -1)
        println(userId)

        if (userId != -1) {
            val email = db.getUserEmailById(userId)
            val emailField: TextInputEditText = findViewById(R.id.text_current_email)
            if (email != null) {
                emailField.setText(email)
            }
        } else {
            Toast.makeText(this, "User ID not found", Toast.LENGTH_SHORT).show()
            println("User ID not found in Intent extras.")
        }

        binding.btnChangeEmail.setOnClickListener {
            changeEmail(userId)
        }
    }

    private fun changeEmail(userId: Int){
        val newEmail = binding.textInputNewEmail.text.toString()

        if(ValidationUtils.isTextNotEmpty(newEmail)){
            if (ValidationUtils.isValidEmail(newEmail)){
                val isUpdated = db.updateEmail(userId, newEmail)
                if (isUpdated){
                    Toast.makeText(this, "Email  updated", Toast.LENGTH_SHORT).show()
                    Log.d("ChangeEmailActivity", "Passing User_Id: $userId")
                    val intent = Intent(this, ProfileActivity::class.java)
                    intent.putExtra("User_Id", userId)
                    startActivity(intent)
                }else{
                    Toast.makeText(this, "Email has not updated", Toast.LENGTH_SHORT).show()
                }
            }else{
                Toast.makeText(this, "Invalid Email", Toast.LENGTH_SHORT).show()
            }
        }else{
            Toast.makeText(this, "Please enter new email", Toast.LENGTH_SHORT).show()
        }
    }
}
