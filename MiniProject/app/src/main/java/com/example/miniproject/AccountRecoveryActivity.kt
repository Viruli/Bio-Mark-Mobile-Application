package com.example.miniproject

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.miniproject.databinding.ActivityAccountRecoveryBinding
import com.example.miniproject.databinding.ActivityRegisterBinding

class AccountRecoveryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAccountRecoveryBinding
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAccountRecoveryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)

        binding.btnRecovery.setOnClickListener {
            accountRecovery()
        }
    }

    private fun accountRecovery(){
        val name = binding.textInputFullName.text.toString()
        val dob = binding.textInputBirthday.text.toString()
        val maiden_name = binding.textInputMaidenName.text.toString()
        val best_friend = binding.textInputBestFriend.text.toString()
        val pet_name = binding.textInputPetName.text.toString()
        val custom_question = binding.textInputCustomQuestion.text.toString()

        val isTwoFields = checkForTwoFields(maiden_name,best_friend,pet_name,custom_question)

        if(ValidationUtils.isTextNotEmpty(name) && ValidationUtils.isTextNotEmpty(dob)){
            if(isTwoFields) {
                val userId = db.getUserIdForRecovery(name, dob, maiden_name, best_friend, pet_name, custom_question)
                println("Entered feilds successfully")
                println(userId)
                if (userId != null){
                    val intent = Intent(this, PasswordResetActivity::class.java)
                    intent.putExtra("User_Id", userId)
                    startActivity(intent)
                }else{
                    Toast.makeText(this, "Invalid data entered", Toast.LENGTH_SHORT).show()
                }
            }else{
                Toast.makeText(this, "Please Enter at least Two Recovery Information", Toast.LENGTH_SHORT).show()
            }
        }else{
            Toast.makeText(this, "You must enter full name and date of birth", Toast.LENGTH_SHORT).show()
        }
    }

   private fun checkForTwoFields(field1: String?, field2: String?, field3: String?, field4: String?): Boolean {
        val filledFieldsCount = listOf(field1, field2, field3, field4).count { !it.isNullOrEmpty() }
        return filledFieldsCount >= 2
    }
}