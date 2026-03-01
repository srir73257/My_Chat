package com.example.OrangeChat.ui.theme

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class UserItem(val uid: String, val username: String)

@Composable
fun SearchScreen(nav: NavController, vm: AuthViewModel) {

    val db = FirebaseFirestore.getInstance()
    val myUid = vm.currentUid ?: FirebaseAuth.getInstance().uid ?: ""
    var query by remember { mutableStateOf("") }
    val list = remember { mutableStateListOf<UserItem>() }

    // Load all users
    LaunchedEffect(Unit) {
        db.collection("users").get().addOnSuccessListener { snap ->
            list.clear()
            snap.documents.forEach { doc ->
                val userId = doc.getString("uid") ?: doc.id

                // 🛑 IMPORTANT: Double check if your Firestore field is "username" or "userName"
                val fetchedName = doc.getString("username") ?: "Unknown User"

                // Don't add yourself to the search list
                if (userId != myUid) {
                    list.add(UserItem(uid = userId, username = fetchedName))
                }
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(myorangeprimary)
    ) {

        Spacer(Modifier.fillMaxHeight(0.05f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.fillMaxWidth(0.03f))
            IconButton(
                onClick = {nav.popBackStack()}
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null, modifier = Modifier.size(40.dp), tint = Color.White)
            }

            Spacer(Modifier.fillMaxWidth(0.03f))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search User") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(1.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = myorangeprimary,
                    focusedLabelColor = myorangeprimary,
                    cursorColor = myorangeprimary,
                    focusedTextColor = Color.DarkGray,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = Color.White,
                    unfocusedLabelColor = DarkBg,
                    unfocusedBorderColor =Color.White,
                    unfocusedContainerColor = Color.White

                ), shape = RoundedCornerShape(14.dp)
            )


        }
        Spacer(modifier = Modifier.height(12.dp))

Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
    LazyColumn {


        val filteredList = list.filter { it.username.contains(query, ignoreCase = true) }

        items(filteredList) { user ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {

                        val myUid = vm.currentUid ?: ""

                        if (myUid.isEmpty()) {
                            return@clickable
                        }
                        val chatId =
                            if (myUid < user.uid) "${myUid}_${user.uid}" else "${user.uid}_$myUid"
                        val encodedName = Uri.encode(user.username)
                        nav.navigate("chat/$chatId/${user.uid}/$encodedName")
                    }
                    .padding(16.dp), verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(myorangeprimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, null, tint = Color.White)
                }
                Spacer(modifier = Modifier.fillMaxWidth(0.05f))
                Text(
                    user.username,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = myorangeprimary
                )
            }
            HorizontalDivider(
                thickness = 3.dp,
                color = Color(0xFFF6E3E3),
                modifier = Modifier.padding(horizontal = 3.dp)
            )

        }
    }
}
    }
}