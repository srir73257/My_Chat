package com.example.OrangeChat.ui.theme

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

@Composable
fun ProfileScreen(nav: NavController) {

    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val storage = FirebaseStorage.getInstance()

    var username by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var photoUrl by remember { mutableStateOf("") }

    val uid = auth.currentUser!!.uid

    // Load existing profile
    LaunchedEffect(Unit) {
        val doc = db.collection("users").document(uid).get().await()
        username = doc.getString("username") ?: ""
        photoUrl = doc.getString("photoUrl") ?: ""
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> imageUri = uri }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(Modifier.height(40.dp))

        // Profile photo
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(Color.Gray),
            contentAlignment = Alignment.Center
        ) {
            when {
                imageUri != null -> AsyncImage(model = imageUri, contentDescription = null)
                photoUrl.isNotEmpty() -> AsyncImage(model = photoUrl, contentDescription = null)
                else -> Text("DP", color = Color.White)
            }
        }

        TextButton(onClick = { launcher.launch("image/*") }) {
            Text("Change Photo", color = Color(0xFFFF7A00))
        }

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                saveProfile(uid, username, imageUri, storage, db, nav)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save")
        }
    }
}

// 🔥 Upload + Save
private fun saveProfile(
    uid: String,
    username: String,
    imageUri: Uri?,
    storage: FirebaseStorage,
    db: FirebaseFirestore,
    nav: NavController
) {
    if (imageUri == null) {
        db.collection("users").document(uid)
            .update("username", username)
            .addOnSuccessListener { nav.popBackStack() }
        return
    }

    val ref = storage.reference.child("profile/$uid.jpg")
    ref.putFile(imageUri)
        .continueWithTask { ref.downloadUrl }
        .addOnSuccessListener { url ->
            db.collection("users").document(uid)
                .set(
                    mapOf(
                        "username" to username,
                        "photoUrl" to url.toString()
                    )
                )
                .addOnSuccessListener { nav.popBackStack() }
        }
}
