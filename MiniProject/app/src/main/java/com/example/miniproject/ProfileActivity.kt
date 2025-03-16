package com.example.miniproject

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.miniproject.databinding.ActivityProfileBinding

class ProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        Log.d("ProfileActivity", "Received User_Id: ${intent.getIntExtra("User_Id", -1)}")
        // Assume userId is passed from LoginActivity or previous screen
        val userId = intent.getIntExtra("User_Id", -1)
        println(userId)
        if (userId != -1) {
            displayUserProfile(userId)
        } else {
            Toast.makeText(this, "User ID not found", Toast.LENGTH_SHORT).show()
            println("User ID not found in Intent extras.")
        }

        binding.logoutTextView.setOnClickListener {
            logoutUser()
        }

        binding.unsubscribeButton.setOnClickListener {
            val dialogView = layoutInflater.inflate(R.layout.custom_dialog_box, null)

            val dialogBuilder = AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(true)

            val alertDialog = dialogBuilder.create()
            alertDialog.show()

            val confirmButton = dialogView.findViewById<Button>(R.id.btnDialogConfirm)
            val cancelButton = dialogView.findViewById<Button>(R.id.btnDialogCancel)

            confirmButton.setOnClickListener {
                val isDeleted = db.unsubscribeUser(userId)
                if (isDeleted){
                    Toast.makeText(this, "Unsubscribed successfully", Toast.LENGTH_SHORT).show()
                    alertDialog.dismiss()
                    startActivity(Intent(this, LoginActivity::class.java))
                }else{
                    Toast.makeText(this, "Account did not deleted.",Toast.LENGTH_SHORT).show()
                }


            }

            cancelButton.setOnClickListener {
                alertDialog.dismiss()
            }
        }

    }

    private fun displayUserProfile(userId: Int) {
        // Fetch user data from the database
        val user = db.getUserById(userId)
        if (user != null) {
            // Populate data into views
            binding.apply {
                profileImage.setImageResource(R.drawable.logo)
                profileName.text = user.name
                profileEmail.text = user.email
                dob.text = "Date of Birth: ${user.dob}"
                tob.text = "Time of Birth: ${user.birthTime}"
                birthLocation.text = "Location of Birth: ${user.birthLocation}"
                bloodGroup.text = "Blood Group: ${user.bloodGroup}"
                sex.text = "Gender: ${user.sex}"
                height.text = "Height (cm): ${user.height}"
                ethnicity.text = "Ethnicity: ${user.ethnicity}"
                eyeColour.text = "Eye Color: ${user.eyeColor}"

                editProfileButton.setOnClickListener {
                    println(userId)
                    val intent = Intent(this@ProfileActivity, EditProfileActivity::class.java)
                    intent.putExtra("User_Id", userId)
                    startActivity(intent)
                }
                unsubscribeButton.setOnClickListener {
                    Toast.makeText(this@ProfileActivity, "Unsubscribe feature not implemented", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show()
            println("User data not found in DatabaseHelper for userId: $userId")
        }
    }

    private fun logoutUser() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()  // Optionally, finish the current activity to prevent returning to it
    }
}
