package com.example.miniproject

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.miniproject.databinding.ActivityRegisterBinding


class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)

        binding.btnRegister.setOnClickListener {
            registerUser()
        }

        binding.tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

    }

    private fun registerUser() {
        val name = binding.textInputFullname.text.toString()
        val dob = binding.textInputDob.text.toString()
        val email = binding.textInputEmail.text.toString()
        var password = binding.textInputPassword.text.toString()
        var confirmPassword = binding.textInputConfirmpassword.text.toString()

        password = EncryptionUtils.toSHA256(password)
        confirmPassword = EncryptionUtils.toSHA256(confirmPassword)
        //name = EncryptionUtils.encrypt(name)
        //dob = EncryptionUtils.encrypt(dob)

        if (ValidationUtils.isTextNotEmpty(name) && ValidationUtils.isTextNotEmpty(email) && ValidationUtils.isTextNotEmpty(dob) && ValidationUtils.isTextNotEmpty(password) && ValidationUtils.isTextNotEmpty(confirmPassword)) {
            if (ValidationUtils.isValidEmail(email)) {
                if (ValidationUtils.isMatchPassword(password, confirmPassword)) {
                    val user = User(fname = name,dob = dob, email = email, password = password)
                    val isRegistered = db.registerUser(user)
                    if (isRegistered) {
                        Toast.makeText(this, "Registered Successfully", Toast.LENGTH_SHORT).show()
                        val userId = db.getUserIdByEmail(email)
                        val intent = Intent(this, RecoveryDataActivity::class.java)
                        intent.putExtra("User_Id", userId)
                        startActivity(intent)
                    } else {
                        Toast.makeText(this, "Registration Failed!", Toast.LENGTH_SHORT).show()
                    }
                }else{
                    Toast.makeText(this, "Password does not match", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Invalid Email Format", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
        }
    }
}
