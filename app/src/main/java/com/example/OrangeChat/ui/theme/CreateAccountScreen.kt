package com.example.OrangeChat.ui.theme


import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.OrangeChat.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun CreateAccountScreen(nav: NavController, vm: AuthViewModel) {

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    var loading by remember { mutableStateOf(false) }

    val db = FirebaseFirestore.getInstance()
    val uid = FirebaseAuth.getInstance().uid
    val currentUser = FirebaseAuth.getInstance().currentUser

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .size(120.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            myorangeprimary,
                            Color(0xFFFCF8F8)
                        )
                    )
                ), contentAlignment = Alignment.Center
        ) {}


Spacer(modifier = Modifier.height(22.dp))
        Text(
            "CREATE ACCOUNT",
            color = myorangeprimary,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp
        )

        Spacer(Modifier.height(20.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEEEDED)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().padding(18.dp)
        ) {
            Column(Modifier.padding(20.dp)) {

                // Username
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = myorangeprimary,
                        focusedLabelColor = myorangeprimary,
                        cursorColor = myorangeprimary,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedContainerColor = Color.White,
                        unfocusedLabelColor = DarkBg,
                        unfocusedBorderColor = DarkBg

                    ), shape = RoundedCornerShape(14.dp)
                )

                Spacer(Modifier.height(12.dp))

                var pass by remember { mutableStateOf(false) }
                var conpass by remember { mutableStateOf(false) }
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation =  if(pass) PasswordVisualTransformation() else VisualTransformation.None,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = myorangeprimary,
                        focusedLabelColor = myorangeprimary,
                        cursorColor = myorangeprimary,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedContainerColor = Color.White,
                        unfocusedLabelColor = com.example.OrangeChat.ui.theme.DarkBg,
                        unfocusedBorderColor = com.example.OrangeChat.ui.theme.DarkBg

                    ), shape = RoundedCornerShape(14.dp),
                    trailingIcon = {
                        Image(
                            painter = painterResource(id = R.drawable.eye),
                            contentDescription = null, modifier = Modifier.clickable{pass=!pass}.size(23.dp)
                        )
                    }
                )

                Spacer(Modifier.height(12.dp))


                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it },
                    label = { Text("Confirm Password") },
                    visualTransformation = if(conpass)  PasswordVisualTransformation() else VisualTransformation.None,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = myorangeprimary,
                        focusedLabelColor = myorangeprimary,
                        cursorColor = myorangeprimary,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedContainerColor = Color.White,
                        unfocusedLabelColor = DarkBg,
                        unfocusedBorderColor = DarkBg

                    ),

                    shape = RoundedCornerShape(14.dp),
                    trailingIcon = {
                        Image(
                            painter = painterResource(id = R.drawable.eye),
                            contentDescription = null, modifier = Modifier.clickable{conpass=!conpass}.size(23.dp)
                        )
                    }
                )


                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (username.isBlank() || password.isBlank() || confirm.isBlank()) {
                            Toast.makeText(nav.context, "Fill all fields", Toast.LENGTH_SHORT)
                                .show()
                            return@Button
                        }

                        if (password != confirm) {
                            Toast.makeText(
                                nav.context,
                                "Passwords do not match",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@Button
                        }
                        val userPhoneNumber = currentUser?.phoneNumber ?: ""

                        val userId = uid
                        if (userId == null) {
                            Toast.makeText(nav.context, "User not logged in", Toast.LENGTH_SHORT)
                                .show()
                            return@Button
                        }

                        loading = true

                        val userMap = mapOf(
                            "uid" to userId,
                            "username" to username.trim(),
                            "password" to password,
                            "phone" to userPhoneNumber, // 👈 THIS IS THE FIX
                            "createdAt" to System.currentTimeMillis(),
                            "online" to true,
                            "lastSeen" to System.currentTimeMillis()
                        )

                        db.collection("users")
                            .document(userId)
                            .set(userMap)
                            .addOnSuccessListener {

                                loading = false

                                Toast.makeText(nav.context, "Account created", Toast.LENGTH_SHORT)
                                    .show()

                                vm.needsProfile = false
                                vm.profileChecked = true
                                nav.navigate(Routes.HOME) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                            .addOnFailureListener {
                                loading = false
                                Toast.makeText(
                                    nav.context,
                                    "Error creating account",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = myorangeprimary)
                ) {
                    Text(
                        if (loading) "Creating..." else "Create Account",
                        color = Color.White, fontSize = 17.sp
                    )
                }
            }
        }
        Spacer(Modifier.fillMaxHeight(0.7f))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .size(150.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(

                            Color(0xFFFCF8F8),
                                    myorangeprimary
                        )
                    )
                ), contentAlignment = Alignment.Center
        ) {}
    }
}