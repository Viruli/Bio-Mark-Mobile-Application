package com.example.miniproject

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.miniproject.databinding.ActivityPasswordResetBinding
import com.example.miniproject.databinding.ActivityRegisterBinding
import com.google.android.material.textfield.TextInputEditText

class PasswordResetActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPasswordResetBinding
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPasswordResetBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)

        Log.d("PasswordResetActivity", "Received User_Id: ${intent.getIntExtra("User_Id", -1)}")
        // Assume userId is passed from LoginActivity or previous screen
        val userId = intent.getIntExtra("User_Id", -1)
        println(userId)

        if (userId != -1) {
            val email = db.getUserEmailById(userId)
            val emailField: TextInputEditText = findViewById(R.id.text_input_email)
            if (email != null) {
                emailField.setText(email)
            }
        } else {
            Toast.makeText(this, "User ID not found", Toast.LENGTH_SHORT).show()
            println("User ID not found in Intent extras.")
        }

        binding.btnReset.setOnClickListener {
            passwordReset(userId)
        }
    }

    private fun passwordReset(userId: Int){
        var password = binding.textInputPassword.text.toString()
        var confirmPassword = binding.textInputConfirmpassword.text.toString()

        password = EncryptionUtils.toSHA256(password)
        confirmPassword = EncryptionUtils.toSHA256(confirmPassword)

        if(ValidationUtils.isTextNotEmpty(password) && ValidationUtils.isTextNotEmpty(confirmPassword)){
            if (ValidationUtils.isMatchPassword(password, confirmPassword)){
                val isUpdated = db.updatePassword(userId, password)
                if (isUpdated){
                    startActivity(Intent(this, LoginActivity::class.java))
                }else{
                    Toast.makeText(this, "Password has not updated", Toast.LENGTH_SHORT).show()
                }
            }else{
                Toast.makeText(this, "Passwords does not match", Toast.LENGTH_SHORT).show()
            }
        }else{
            Toast.makeText(this, "Please fill all the feilds", Toast.LENGTH_SHORT).show()
        }
    }

}