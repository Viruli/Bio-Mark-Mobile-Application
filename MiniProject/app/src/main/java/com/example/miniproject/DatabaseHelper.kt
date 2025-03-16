package com.example.miniproject

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase?) {
        val CREATE_TABLE_USER = """
            CREATE TABLE $TABLE_USER (
                $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_FULL_NAME TEXT NOT NULL,
                $COL_DOB TEXT NOT NULL,
                $COL_EMAIL TEXT NOT NULL UNIQUE,
                $COL_PASSWORD TEXT NOT NULL,
                $COL_CREATED_AT TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                $COL_UPDATED_AT TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """.trimIndent()

        val CREATE_TABLE_PERSONAL_DATA = """
            CREATE TABLE $TABLE_PERSONAL_DATA (
                $COL_PERSONAL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_ID_REF INTEGER NOT NULL UNIQUE,
                $COL_TOB DATETIME,
                $COL_LOCATION_BIRTH TEXT,
                $COL_BLOOD_GROUP TEXT,
                $COL_SEX TEXT,
                $COL_HEIGHT TEXT,
                $COL_ETHNICITY TEXT,
                $COL_EYE_COLOUR TEXT,
                FOREIGN KEY($COL_USER_ID_REF) REFERENCES $TABLE_USER($COL_USER_ID) ON DELETE CASCADE  
            )
        """.trimIndent()

        val CREATE_TABLE_RECOVERY_DATA = """
            CREATE TABLE $TABLE_RECOVERY_DATA (
                $COL_RECOVERY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_ID_FOREIGN INTEGER NOT NULL UNIQUE,
                $COL_MOTHERS_MAIDEN_NAME TEXT ,
                $COL_BEST_FRIEND TEXT,
                $COL_PETS_NAME TEXT,
                $COL_CUSTOM_QUESTION TEXT,
                FOREIGN KEY($COL_USER_ID_FOREIGN) REFERENCES $TABLE_USER($COL_USER_ID) ON DELETE CASCADE  
            )
        """.trimIndent()

        try {
            db?.execSQL(CREATE_TABLE_USER)
            db?.execSQL(CREATE_TABLE_PERSONAL_DATA)
            db?.execSQL(CREATE_TABLE_RECOVERY_DATA)
            Log.d("DatabaseHelper", "All tables created successfully")
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error creating tables : ${e.message}")
        }
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USER")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_PERSONAL_DATA")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_RECOVERY_DATA")
        onCreate(db)
    }

    fun registerUser(user: User): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_FULL_NAME, user.fname)
            put(COL_DOB, user.dob)
            put(COL_EMAIL, user.email)
            put(COL_PASSWORD, user.password)
        }

        return try {
            val result = db.insert(TABLE_USER, null, values)
            db.close()
            result != -1L
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error inserting user: ${e.message}")
            false
        }
    }

    fun getUserIdByEmail(email: String): Int? {
        val db = readableDatabase
        val query = """
        SELECT $COL_USER_ID FROM $TABLE_USER 
        WHERE $COL_EMAIL = ? 
    """
        val cursor = db.rawQuery(query, arrayOf(email))

        var userId: Int? = null
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID))
        }
        cursor.close()
        db.close()

        return userId
    }

    fun getUserEmailById(userId: Int): String? {
        val db = readableDatabase
        val query = """
        SELECT $COL_EMAIL FROM $TABLE_USER 
        WHERE $COL_USER_ID = ? 
        """
        val cursor = db.rawQuery(query, arrayOf(userId.toString()))

        var email: String? = null
        if (cursor.moveToFirst()) {
            email = cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL))  // Ensure you're using the correct column name
        }
        cursor.close()
        db.close()

        return email
    }

    fun updateEmail(userId: Int, email: String): Boolean {
        val db = writableDatabase
        val contentValues = ContentValues().apply {
            put(COL_EMAIL, email)
        }

        val result = db.update(
            TABLE_USER,
            contentValues,
            "$COL_USER_ID = ?",
            arrayOf(userId.toString())
        )
        Log.d("UpdateEmail", "Rows affected: $result") // Log the result

        db.close()
        return result > 0
    }


    fun updatePassword(userId: Int, password: String): Boolean{
        val db = writableDatabase
        val contentValues = ContentValues().apply {
            put(COL_PASSWORD, password)
        }

        val result = db.update(
            TABLE_USER,
            contentValues,
            "$COL_USER_ID = ?",
            arrayOf(userId.toString())
        )

        db.close()
        return result > 0
    }


    fun isPersonalDataAvailable(userId: Int?): Boolean {
        val db = readableDatabase
        val query = """
        SELECT * FROM $TABLE_PERSONAL_DATA
        WHERE $COL_USER_ID_REF = ?
    """
        val cursor = db.rawQuery(query, arrayOf(userId.toString()))

        // Check if the count is greater than 0, meaning there are records for this user
        val isAvailable = cursor.count > 0
        cursor.close()
        db.close()

        return isAvailable
    }
    fun addRecoveryData(recovery: AccountRecovery):Boolean{
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USER_ID_FOREIGN, recovery.userId)
            put(COL_MOTHERS_MAIDEN_NAME, recovery.mothersMaidenName)
            put(COL_BEST_FRIEND, recovery.childhoodBestFriend)
            put(COL_PETS_NAME, recovery.childhoodPet)
            put(COL_CUSTOM_QUESTION, recovery.customQuestion)
        }

        return try {
            val result = db.insert(TABLE_RECOVERY_DATA, null, values)
            db.close()
            result != -1L
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error adding recovery data: ${e.message}")
            false
        }
    }

    fun getUserPasswordById(userId: Int): String?{
        val db = readableDatabase
        val query = """
        SELECT $COL_PASSWORD FROM $TABLE_USER 
        WHERE $COL_USER_ID = ? 
        """
        val cursor = db.rawQuery(query, arrayOf(userId.toString()))

        var password: String? = null
        if (cursor.moveToFirst()) {
            password = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD))  // Ensure you're using the correct column name
        }
        cursor.close()
        db.close()

        return password
    }

    fun addPersonalData(personalData: PersonalData):Boolean{
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USER_ID_REF, personalData.userId)
            put(COL_TOB, personalData.birthTime)
            put(COL_LOCATION_BIRTH, personalData.birthLocation)
            put(COL_BLOOD_GROUP, personalData.bloodGroup)
            put(COL_SEX, personalData.sex)
            put(COL_HEIGHT, personalData.height)
            put(COL_ETHNICITY, personalData.ethnicity)
            put(COL_EYE_COLOUR, personalData.eyeColor)
        }

        return try {
            val result = db.insert(TABLE_PERSONAL_DATA, null, values)
            db.close()
            result != -1L
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error adding personal data: ${e.message}")
            false
        }
    }

    fun getUserById(userId: Int?): UserDetails? {
        val db = readableDatabase
        val query = """
        SELECT * FROM $TABLE_USER 
        INNER JOIN $TABLE_PERSONAL_DATA
        ON $TABLE_USER.$COL_USER_ID = $TABLE_PERSONAL_DATA.$COL_USER_ID_REF
        WHERE $TABLE_USER.$COL_USER_ID = ?
    """

        val cursor = db.rawQuery(query, arrayOf(userId.toString()))
        var user: UserDetails? = null

        if (cursor.moveToFirst()) {
            // Retrieve user details from both tables (user data and personal data)
            val userId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID))
            val email = cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COL_FULL_NAME))
            val dob  = cursor.getString(cursor.getColumnIndexOrThrow(COL_DOB))

            // Personal Data columns
            val birthTime = cursor.getString(cursor.getColumnIndexOrThrow(COL_TOB))
            val birthLocation = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION_BIRTH))
            val bloodGroup = cursor.getString(cursor.getColumnIndexOrThrow(COL_BLOOD_GROUP))
            val sex = cursor.getString(cursor.getColumnIndexOrThrow(COL_SEX))
            val height = cursor.getString(cursor.getColumnIndexOrThrow(COL_HEIGHT))
            val ethnicity = cursor.getString(cursor.getColumnIndexOrThrow(COL_ETHNICITY))
            val eyeColor = cursor.getString(cursor.getColumnIndexOrThrow(COL_EYE_COLOUR))

            // Create User object with all retrieved data
            user = UserDetails(
                userId = userId,
                email = email,
                name = name,
                dob = dob,
                birthTime = birthTime,
                birthLocation = birthLocation,
                bloodGroup = bloodGroup,
                sex = sex,
                height = height,
                ethnicity = ethnicity,
                eyeColor = eyeColor
            )
        }

        cursor.close()
        db.close()

        return user  // Return the user object or null if not found
    }

    fun getUserIdForRecovery(name: String, dob: String, maiden_name: String, best_friend: String, pet_name: String, custom_question: String): Int? {
        val db = readableDatabase
        // Query to get the user ID based on full_name and dob, along with the recovery data fields
        val query = """
        SELECT $TABLE_USER.$COL_USER_ID, $TABLE_RECOVERY_DATA.$COL_MOTHERS_MAIDEN_NAME, $TABLE_RECOVERY_DATA.$COL_BEST_FRIEND, $TABLE_RECOVERY_DATA.$COL_PETS_NAME, $TABLE_RECOVERY_DATA.$COL_CUSTOM_QUESTION
        FROM $TABLE_USER
        INNER JOIN $TABLE_RECOVERY_DATA
        ON $TABLE_USER.$COL_USER_ID = $TABLE_RECOVERY_DATA.$COL_USER_ID_FOREIGN
        WHERE $TABLE_USER.$COL_FULL_NAME = ? AND $TABLE_USER.$COL_DOB = ?
    """

        val cursor = db.rawQuery(query, arrayOf(name, dob))

        var userId: Int? = null
        var correctFieldsCount = 0

        if (cursor.moveToFirst()) {
            // Retrieve the recovery data fields from the cursor
            val dbMaidenName = cursor.getString(cursor.getColumnIndexOrThrow(COL_MOTHERS_MAIDEN_NAME))
            val dbBestFriend = cursor.getString(cursor.getColumnIndexOrThrow(COL_BEST_FRIEND))
            val dbPetName = cursor.getString(cursor.getColumnIndexOrThrow(COL_PETS_NAME))
            val dbCustomQuestion = cursor.getString(cursor.getColumnIndexOrThrow(COL_CUSTOM_QUESTION))

            // Compare recovery data fields with the entered data
            if (maiden_name == dbMaidenName) correctFieldsCount++
            if (best_friend == dbBestFriend) correctFieldsCount++
            if (pet_name == dbPetName) correctFieldsCount++
            if (custom_question == dbCustomQuestion) correctFieldsCount++

            // If at least two recovery fields are correct, fetch the user ID
            if (correctFieldsCount >= 2) {
                userId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID))
            }
        }

        cursor.close()
        db.close()

        return userId
    }

    fun unsubscribeUser(userId: Int): Boolean {
        val db = writableDatabase
        try {
            db.beginTransaction()

            val resultUser = db.delete(TABLE_USER, "$COL_USER_ID = ?", arrayOf(userId.toString()))

            val resultRecovery = db.delete(TABLE_RECOVERY_DATA, "$COL_USER_ID_REF = ?", arrayOf(userId.toString()))

            val resultPersonalData = db.delete(TABLE_PERSONAL_DATA, "$COL_USER_ID_FOREIGN = ?", arrayOf(userId.toString()))

            if (resultUser > 0 && resultRecovery > 0 && resultPersonalData > 0) {
                db.setTransactionSuccessful() // Commit transaction if all deletes succeed
                return true
            } else {
                return false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        } finally {
            db.endTransaction()
            db.close()
        }
    }


    fun loginUser(email: String, password: String): Boolean {
        val db = readableDatabase
        val query = """
            SELECT * FROM $TABLE_USER 
            WHERE $COL_EMAIL = ? AND $COL_PASSWORD = ?
        """
        val cursor = db.rawQuery(query, arrayOf(email, password))

        val isLoggedIn = cursor.count > 0
        cursor.close()
        db.close()

        return isLoggedIn
    }

    companion object {
        private const val DATABASE_VERSION = 2
        private const val DATABASE_NAME = "bio-mark.db"

        //Users table
        private const val TABLE_USER = "tbl_user"
        private const val COL_USER_ID = "user_id"
        private const val COL_FULL_NAME = "user_fullname"
        private const val COL_DOB = "dob"
        private const val COL_EMAIL = "user_email"
        private const val COL_PASSWORD = "user_password"
        private const val COL_CREATED_AT = "user_created_at"
        private const val COL_UPDATED_AT = "user_updated_at"

        //Personal Data Table
        private const val TABLE_PERSONAL_DATA = "tbl_personal_data"
        private const val COL_PERSONAL_ID = "personal_id"
        private const val COL_USER_ID_REF = "user_id"
        private const val COL_TOB = "tob"
        private const val COL_LOCATION_BIRTH = "location_birth"
        private const val COL_BLOOD_GROUP = "blood_group"
        private const val COL_SEX = "sex"
        private const val COL_HEIGHT = "height"
        private const val COL_ETHNICITY = "ethnicity"
        private const val COL_EYE_COLOUR = "eye_colour"

        //Account Recovery Table
        private const val TABLE_RECOVERY_DATA = "tbl_recovery_data"
        private const val COL_RECOVERY_ID = "personal_id"
        private const val COL_USER_ID_FOREIGN = "user_id"
        private const val COL_MOTHERS_MAIDEN_NAME = "mothers_maiden_name"
        private const val COL_BEST_FRIEND = "best_friend"
        private const val COL_PETS_NAME = "pet_name"
        private const val COL_CUSTOM_QUESTION = "custom_question"
    }
}
