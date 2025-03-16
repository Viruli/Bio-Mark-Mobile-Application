package com.example.miniproject

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.miniproject.databinding.ActivityPersonalDataBinding
import com.example.miniproject.databinding.ActivityRecoveryDataBinding

class PersonalDataActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPersonalDataBinding
    private lateinit var db: DatabaseHelper
    //private lateinit var sharedPreferences: SharedPreferences
    //private val PREFS_NAME = "UserPrefs"
    //private val IS_FIRST_LOGIN = "isFirstLogin"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        binding = ActivityPersonalDataBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)

        val userId = intent?.getIntExtra("User_Id", -1) ?: -1

        if (userId != -1) {
            binding.btnSubmit.setOnClickListener {
                addPersonalData(userId)
            }
        } else {
            Toast.makeText(this, "User ID not found", Toast.LENGTH_SHORT).show()
        }
    }

    private fun addPersonalData(userId: Int) {
        val tob = binding.textInputBirthTime.text.toString()
        val birthLocation = binding.textInputBirthLocation.text.toString()
        val bloodGroup = binding.textInputBloodGroup.text.toString()
        val sex = binding.textInputSex.text.toString()
        val height = binding.textInputHeight.text.toString()
        val ethnicity = binding.textInputEthnicity.text.toString()
        val eyeColour = binding.textInputEyeColour.text.toString()

        if (ValidationUtils.isTextNotEmpty(tob) && ValidationUtils.isTextNotEmpty(birthLocation) &&
            ValidationUtils.isTextNotEmpty(bloodGroup) && ValidationUtils.isTextNotEmpty(sex) &&
            ValidationUtils.isTextNotEmpty(height) && ValidationUtils.isTextNotEmpty(ethnicity) &&
            ValidationUtils.isTextNotEmpty(eyeColour)) {

            val personalData = PersonalData(
                userId = userId, birthTime = tob, birthLocation = birthLocation,
                bloodGroup = bloodGroup, sex = sex, height = height,
                ethnicity = ethnicity, eyeColor = eyeColour
            )

            val isDetailsAdded = db.addPersonalData(personalData)
            if (isDetailsAdded) {
                Toast.makeText(this, "Personal Data Added Successfully", Toast.LENGTH_SHORT).show()

                val intent = Intent(this, ProfileActivity::class.java)
                intent.putExtra("User_Id", userId)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Failed to Add Personal Data!", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
        }
    }
}
