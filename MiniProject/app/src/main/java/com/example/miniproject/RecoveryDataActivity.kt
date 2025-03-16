package com.example.miniproject

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.miniproject.databinding.ActivityRecoveryDataBinding

class RecoveryDataActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRecoveryDataBinding
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize the binding for the correct layout
        binding = ActivityRecoveryDataBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize the database helper
        db = DatabaseHelper(this)

        // Retrieve the userId from the Intent
        val userId = intent?.getIntExtra("User_Id", -1) ?: -1

        if (userId != -1) {
            Toast.makeText(this, "User ID: $userId", Toast.LENGTH_SHORT).show()

            // Example usage: Add recovery data when a button is clicked
            binding.btnSave.setOnClickListener {
                addRecoveryData(userId)
            }
        } else {
            Toast.makeText(this, "User ID not found", Toast.LENGTH_SHORT).show()
        }
    }

    private fun addRecoveryData(userId: Int) {
        val maidenName = binding.textInputMaidenName.text.toString()
        val bestFriend = binding.textInputBestFriend.text.toString()
        val petName = binding.textInputPetName.text.toString()
        val customQuestion = binding.textInputCustomQuestion.text.toString()

        if (ValidationUtils.isTextNotEmpty(maidenName) && ValidationUtils.isTextNotEmpty(bestFriend) && ValidationUtils.isTextNotEmpty(petName) && ValidationUtils.isTextNotEmpty(customQuestion)) {
            val recoveryData = AccountRecovery(userId = userId, mothersMaidenName = maidenName, childhoodBestFriend = bestFriend, childhoodPet = petName, customQuestion = customQuestion)

            val isDetailsAdded = db.addRecoveryData(recoveryData)
            if (isDetailsAdded) {
                Toast.makeText(this, "Recovery Data Added Successfully", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this,LoginActivity::class.java))
            } else {
                Toast.makeText(this, "Failed to Add Recovery Data!", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
        }
    }
}
