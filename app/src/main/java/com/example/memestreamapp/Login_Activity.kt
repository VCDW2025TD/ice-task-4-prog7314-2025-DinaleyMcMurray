package com.example.memestreamapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.example.memestreamapp.databinding.ActivityLoginBinding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import java.util.concurrent.Executor

class Login_Activity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(Exception::class.java)
            val idToken = account.idToken
            if (idToken != null) {
                firebaseAuthWithGoogle(idToken)
            } else {
                Log.e("Login", "No ID token!")
            }
        } catch (e: Exception) {
            Log.e("Login", "Google sign-in failed", e)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Init Firebase Auth
        auth = FirebaseAuth.getInstance()

        // 2. Configure Google Sign-In
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id)) // from google-services.json
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        // 3. Handle Sign-In Button
        binding.btnGoogleSignIn.setOnClickListener {
            googleSignIn()
        }
    }

    private fun googleSignIn() {
        val signInIntent = googleSignInClient.signInIntent
        googleSignInLauncher.launch(signInIntent)
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential).addOnCompleteListener(this) { task ->
            if (task.isSuccessful) {
                Log.d("Login", "Firebase sign-in success")
                showBiometricPrompt()
            } else {
                Log.w("Login", "Firebase sign-in failed", task.exception)
                Toast.makeText(this, "Authentication Failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showBiometricPrompt() {
        val executor: Executor = ContextCompat.getMainExecutor(this)
        val biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    Log.d("Login", "Biometric success")
                    startActivity(Intent(this@Login_Activity, MainActivity::class.java))
                    finish()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    Toast.makeText(applicationContext, "Biometric failed", Toast.LENGTH_SHORT).show()
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Biometric Authentication")
            .setSubtitle("Verify your identity")
            .setNegativeButtonText("Cancel")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }
}


//package com.example.memestreamapp
//
//import android.os.Bundle
//import android.widget.Button
//import android.widget.Toast
////import androidx.appcompat.app.AppCompatActivity
//import androidx.biometric.BiometricManager
//import androidx.biometric.BiometricPrompt
//import androidx.core.content.ContextCompat
//import java.util.concurrent.Executor
//
//
//                    //: AppCompatActivity()
//class Login_Activity  {
//
////    private lateinit var biometricPrompt: BiometricPrompt
////    private lateinit var promptInfo: BiometricPrompt.PromptInfo
////    private lateinit var executor: Executor
////
////    override fun onCreate(savedInstanceState: Bundle?) {
////        super.onCreate(savedInstanceState)
////        setContentView(R.layout.activity_login)
////
////        val biometricButton = findViewById<Button>(R.id.btnBiometricLogin)
////
////        executor = ContextCompat.getMainExecutor(this)
////
////        biometricPrompt = BiometricPrompt(this, executor,
////            object : BiometricPrompt.AuthenticationCallback() {
////                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
////                    super.onAuthenticationSucceeded(result)
////                    Toast.makeText(applicationContext, "Authentication succeeded!", Toast.LENGTH_SHORT).show()
////                    // Navigate to main screen or dashboard
////                }
////
////                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
////                    super.onAuthenticationError(errorCode, errString)
////                    Toast.makeText(applicationContext, "Authentication error: $errString", Toast.LENGTH_SHORT).show()
////                }
////
////                override fun onAuthenticationFailed() {
////                    super.onAuthenticationFailed()
////                    Toast.makeText(applicationContext, "Authentication failed", Toast.LENGTH_SHORT).show()
////                }
////            })
////
////        promptInfo = BiometricPrompt.PromptInfo.Builder()
////            .setTitle("Biometric login")
////            .setSubtitle("Log in using your fingerprint or face")
////            .setNegativeButtonText("Cancel")
////            .build()
////
////        biometricButton.setOnClickListener {
////            biometricPrompt.authenticate(promptInfo)
////        }
////    }
//}
