package com.example.OrangeChat.ui.theme

import android.app.Activity
import android.app.Application
import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

// ✅ Changed to AndroidViewModel to use Application context for SharedPreferences
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // ✅ Initialize SharedPreferences
    private val prefs = application.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    private val _verificationId = MutableStateFlow<String?>(null)
    val verificationId = _verificationId.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    // ✅ Session state
    var currentUid by mutableStateOf<String?>(null)
        private set

    // ✅ Load saved session immediately when ViewModel is created
    init {
        currentUid = prefs.getString("saved_uid", null)
        println("DEBUG: Restored session for UID: $currentUid")
    }

    // =====================================================
    // SEND OTP
    // =====================================================
    fun sendOtp(activity: Activity, phone: String) {
        if (phone.isBlank()) {
            Log.e("OTP", "Phone number empty")
            return
        }
        _loading.value = true
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    _loading.value = false
                    auth.signInWithCredential(credential)
                }
                override fun onVerificationFailed(e: FirebaseException) {
                    _loading.value = false
                    Log.e("OTP", "OTP Failed: ${e.message}")
                }
                override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                    _loading.value = false
                    _verificationId.value = id
                }
            })
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    // =====================================================
    // VERIFY OTP + SAVE FCM TOKEN
    // =====================================================
    fun verifyOtp(otp: String, onNavigate: (Boolean) -> Unit) { // Change: pass Boolean to callback
        val id = _verificationId.value ?: return
        if (otp.isBlank()) return

        _loading.value = true
        val credential = PhoneAuthProvider.getCredential(id, otp)

        auth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: return@addOnSuccessListener

                // 1. First, check if the user actually exists in Firestore
                db.collection("users").document(uid).get()
                    .addOnSuccessListener { document ->
                        val userExists = document.exists() && document.contains("username")

                        // 2. Now save the session
                        saveSession(uid)

                        // 3. Update basic info (token, online status)
                        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                            val data = mutableMapOf(
                                "uid" to uid,
                                "phone" to auth.currentUser?.phoneNumber,
                                "fcmToken" to token,
                                "online" to true,
                                "lastSeen" to System.currentTimeMillis()
                            )
                            db.collection("users").document(uid).set(data, SetOptions.merge())
                        }

                        _loading.value = false
                        // 4. Tell the UI: true = go Home, false = go Create
                        onNavigate(userExists)
                    }
            }
            .addOnFailureListener {
                _loading.value = false
                Log.e("OTP", "Error: ${it.message}")
            }
    }
    // =====================================================
    // MANUAL LOGIN WITH PERSISTENCE
    // =====================================================
    fun login(usernameInput: String, phoneInput: String, passwordInput: String, onResult: (Boolean) -> Unit) {
        _loading.value = true
        db.collection("users")
            .whereEqualTo("username", usernameInput.trim())
            .whereEqualTo("phone", phoneInput.trim())
            .get()
            .addOnSuccessListener { snap ->
                if (!snap.isEmpty) {
                    val doc = snap.documents[0]
                    val dbPass = doc.getString("password") ?: ""
                    if (dbPass == passwordInput) {
                        val uid = doc.getString("uid") ?: ""

                        // ✅ Save to live state and SharedPreferences
                        saveSession(uid)

                        println("DEBUG: Login Success. UID set to: $uid")
                        onResult(true)
                    } else { onResult(false) }
                } else { onResult(false) }
                _loading.value = false
            }
            .addOnFailureListener {
                _loading.value = false
                onResult(false)
            }
    }

    // ✅ Helper to save session
    private fun saveSession(uid: String) {
        currentUid = uid
        prefs.edit().putString("saved_uid", uid).apply()
    }

    // ✅ Clear session on logout
    fun clearSession() {
        currentUid = null
        prefs.edit().remove("saved_uid").apply()
        auth.signOut()
    }
    var profileChecked by mutableStateOf(false)
    var needsProfile by mutableStateOf(false)

    fun checkUserStatus(uid: String) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                needsProfile = !doc.exists() || !doc.contains("username")
                profileChecked = true
            }
            .addOnFailureListener {
                profileChecked = true
            }
    }
    var dd by mutableStateOf(false)
    fun delay(){
        viewModelScope.launch {
            delay(1000)
            dd=true

        }
    }

}