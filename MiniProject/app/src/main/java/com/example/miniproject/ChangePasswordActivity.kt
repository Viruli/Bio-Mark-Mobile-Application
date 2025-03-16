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
import com.example.miniproject.databinding.ActivityChangePasswordBinding
import com.google.android.material.textfield.TextInputEditText

class ChangePasswordActivity : AppCompatActivity() {
    private lateinit var binding: ActivityChangePasswordBinding
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangePasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        Log.d("ChangePasswordActivity", "Received User_Id: ${intent.getIntExtra("User_Id", -1)}")

        val userId = intent.getIntExtra("User_Id", -1)
        println(userId)

        val password = db.getUserPasswordById(userId)
        binding.btnChangePassword.setOnClickListener {
            changePassword(userId, password.toString())
        }

    }

    private fun changePassword(userId: Int, password: String){
        var currentPassword = binding.textInputCurrentPassword.text.toString()
        var newPassword = binding.textInputNewPassword.text.toString()
        var confirmPassword = binding.textInputConfirmpassword.text.toString()

        currentPassword = EncryptionUtils.toSHA256(currentPassword)
        newPassword = EncryptionUtils.toSHA256(newPassword)
        confirmPassword = EncryptionUtils.toSHA256(confirmPassword)

        if(ValidationUtils.isTextNotEmpty(currentPassword) && ValidationUtils.isTextNotEmpty(newPassword) && ValidationUtils.isTextNotEmpty(confirmPassword)){
            if (ValidationUtils.isMatchPassword(password,currentPassword)) {
                if (ValidationUtils.isMatchPassword(newPassword, confirmPassword)) {
                    val isUpdated = db.updatePassword(userId, newPassword)
                    if (isUpdated) {
                        Toast.makeText(this, "Password Changed", Toast.LENGTH_SHORT).show()
                        Log.d("ChangePasswordActivity", "Passing User_Id: $userId")
                        val intent = Intent(this, ProfileActivity::class.java)
                        intent.putExtra("User_Id", userId)
                        startActivity(intent)
                    } else {
                        Toast.makeText(this, "Password has not updated", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Passwords does not match", Toast.LENGTH_SHORT).show()
                }
            }else{
                Toast.makeText(this, "Invalid Current Password", Toast.LENGTH_SHORT).show()
            }
        }else{
            Toast.makeText(this, "Please fill all the feilds", Toast.LENGTH_SHORT).show()
        }
    }
}