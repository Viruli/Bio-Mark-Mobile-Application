package com.example.miniproject

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.provider.ContactsContract.Profile
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.miniproject.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.tvPasswordReset.setOnClickListener {
            passwordReset()
        }

        binding.btnLogin.setOnClickListener {
            loginUser()
        }
    }

    private fun loginUser() {
        val email = binding.textInputEmail.text.toString()
        var password = binding.textInputPassword.text.toString()
        password = EncryptionUtils.toSHA256(password)

        if (ValidationUtils.isTextNotEmpty(email) && ValidationUtils.isTextNotEmpty(password)) {
            if (ValidationUtils.isValidEmail(email)) {
                val isSuccess = db.loginUser(email, password)
                if (isSuccess) {
                    Toast.makeText(this, "Logged in Successfully", Toast.LENGTH_SHORT).show()

                    //val isFirstLogin = sharedPreferences.getBoolean(IS_FIRST_LOGIN, true)
                    val userId = db.getUserIdByEmail(email)
                    val isDataAvailable = db.isPersonalDataAvailable(userId)

                    if (isDataAvailable) {
                        Log.d("LoginActivity", "Passing User_Id: $userId")
                        val intent = Intent(this, ProfileActivity::class.java)
                        intent.putExtra("User_Id", userId)
                        startActivity(intent)

                    } else {
                        val intent = Intent(this, PersonalDataActivity::class.java)
                        intent.putExtra("User_Id", userId)
                        startActivity(intent)
                    }

                } else {
                    Toast.makeText(this, "Invalid Login!", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Invalid Email Format", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
        }
    }

    private fun passwordReset(){
        val email = binding.textInputEmail.text.toString()
        if(ValidationUtils.isTextNotEmpty(email)){
            val userId = db.getUserIdByEmail(email)
            if (userId != null){
                Log.d("LoginActivity", "Passing User_Id: $userId")
                val intent = Intent(this, AccountRecoveryActivity::class.java)
                intent.putExtra("User_Id", userId)
                startActivity(intent)
            }else{
                Toast.makeText(this, "User does not exist", Toast.LENGTH_SHORT).show()
            }
        }else{
            Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show()
        }
    }
}
