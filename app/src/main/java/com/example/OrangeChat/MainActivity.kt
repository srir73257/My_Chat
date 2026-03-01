package com.example.OrangeChat

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.OrangeChat.ui.theme.AppNav
import com.example.OrangeChat.ui.theme.AuthViewModel
import com.example.OrangeChat.ui.theme.ChatNotificationService
import com.example.OrangeChat.ui.theme.My_ChatTheme
import com.example.OrangeChat.ui.theme.PresenceManager

class MainActivity : ComponentActivity() {

    // ... permission launcher code ...
    // ✅ Ensure this is at the top level of the class
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            // Handle permission result if needed
        }

    private lateinit var vm: AuthViewModel // Define it here to access in lifecycle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            My_ChatTheme {
                vm = viewModel() // Initialize the ViewModel
                val context = androidx.compose.ui.platform.LocalContext.current

                LaunchedEffect(vm.currentUid) {
                    val uid = vm.currentUid
                    if (!uid.isNullOrEmpty()) {
                        // ✅ START THE SERVICE (Fixes "Closed App" issue)
                        val intent = Intent(context, ChatNotificationService::class.java).apply {
                            putExtra("uid", uid)
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            context.startForegroundService(intent)
                        } else {
                            context.startService(intent)
                        }
                        while(true) {
                            PresenceManager.updateStatus(uid, true)
                            kotlinx.coroutines.delay(30_000)
                        }
                    }
                }


                AppNav(vm)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // ✅ Use vm.currentUid instead of FirebaseAuth
        if (::vm.isInitialized) {
            vm.currentUid?.let { PresenceManager.updateStatus(it, true) }
        }
    }

    override fun onStop() {
        super.onStop()
        // ✅ Use vm.currentUid instead of FirebaseAuth
        if (::vm.isInitialized) {
            vm.currentUid?.let { PresenceManager.updateStatus(it, false) }
        }
    }
}