package com.example.miniproject

import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec
import android.util.Base64


object EncryptionUtils {
    fun toSHA256(password: String): String {
        val bytes = password.toByteArray() // Convert password to bytes
        val md = MessageDigest.getInstance("SHA-256") // Create SHA-256 hash function
        val digest = md.digest(bytes) // Hash the byte array
        return digest.joinToString("") { "%02x".format(it) } // Convert to hex string
    }


    val key = "MySecretKey123456" // Replace with a secure 16-byte key
    val secretKeySpec = SecretKeySpec(key.toByteArray(Charsets.UTF_8), "AES")


    fun encrypt(string: String): String {
        val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec)
        val encryptBytes = cipher.doFinal(string.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(encryptBytes, Base64.DEFAULT)
    }

    fun decrypt(string:String):String{
        val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec)
        val decryptBytes = cipher.doFinal(Base64.decode(string,Base64.DEFAULT))
        return String(decryptBytes, Charsets.UTF_8)
    }



}


