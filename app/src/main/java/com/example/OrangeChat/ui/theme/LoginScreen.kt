package com.example.OrangeChat.ui.theme


import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.OrangeChat.R

@Composable
fun LoginScreen(nav: NavController, vm: AuthViewModel) {

    var username by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") } // Added phone state
    var password by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf("") }
    var loading by rememberSaveable { mutableStateOf(false) }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .size(60.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            myorangeprimary,
                            Color.White
                        )
                    )
                ), contentAlignment = Alignment.Center
        ) {

        }
        var visibel by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            visibel = true
        }
        AnimatedVisibility(
            visible = visibel,
            enter = scaleIn(
                initialScale = 0.8f,
                animationSpec = spring(
                    stiffness = Spring.StiffnessMediumLow,
                    dampingRatio = Spring.DampingRatioHighBouncy
                )
            ) + fadeIn(animationSpec = tween(durationMillis = 1200)) + slideInHorizontally(),
            exit = fadeOut(animationSpec = tween(durationMillis = 2000, delayMillis = 1000)),

            ) {


            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Image(
                    modifier = Modifier
                        .size(350.dp)
                        .rotate(-90f),
                    painter = painterResource(id = R.drawable.signin),

                    contentDescription = "signin"
                )

            }
        }




        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF8F6)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 0.dp, horizontal = 20.dp)
        ) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedVisibility(
                    visible = visibel,
                    enter = scaleIn(
                        initialScale = 0.2f,
                        animationSpec = spring(
                            stiffness = Spring.StiffnessVeryLow,
                            dampingRatio = Spring.DampingRatioHighBouncy
                        )
                    ),
                    exit = fadeOut(
                        animationSpec = tween(
                            durationMillis = 2000,
                            delayMillis = 1000
                        )
                    ),

                    ) {
                    Text(
                        "Sign in",
                        color = myorangeprimary,
                        style = MaterialTheme.typography.titleLarge,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(alignment = Alignment.CenterHorizontally)
                    )
                }
                Spacer(Modifier.height(16.dp))
                AnimatedVisibility(
                    visible = visibel,
                    enter = slideInHorizontally(initialOffsetX = { -250 }) + fadeIn(
                        animationSpec = tween(durationMillis = 500)
                    ),
                    exit = fadeOut(
                        animationSpec = tween(
                            durationMillis = 2000,
                            delayMillis = 1000
                        )
                    ),

                    ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {

                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it; error = "" },
                            label = { Text("Username") },
                            singleLine = true,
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

                            ),
                            shape = RoundedCornerShape(14.dp)
                        )

                        Spacer(Modifier.height(12.dp))
                        var x by remember { mutableStateOf(false) }

                        OutlinedTextField(
                            value = phone,
                            onValueChange = {
                                if (it.length <= 10) phone = it.filter { ch -> ch.isDigit() }
                            },
                            label = { Text("Phone Number") },
                            leadingIcon = {
                                Text(
                                    "+91 ",
                                    color = Orange,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = myorangeprimary,
                                focusedLabelColor = myorangeprimary,
                                cursorColor = myorangeprimary,
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedContainerColor = Color(0xFFF6F5F4),
                                unfocusedLabelColor = DarkBg,
                                unfocusedBorderColor = DarkBg
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; error = "" },
                            label = { Text("Password") },
                            visualTransformation = if(x)  PasswordVisualTransformation() else VisualTransformation.None,
                            singleLine = true,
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

                            ),
                            shape = RoundedCornerShape(14.dp),
                            trailingIcon = {
                                Image(
                                    painter = painterResource(id = R.drawable.eye),
                                    contentDescription = null, modifier = Modifier.clickable{x=!x}.size(23.dp)
                                )
                            }
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                AnimatedVisibility(
                    visible = visibel,
                    enter = fadeIn(
                        animationSpec = tween(durationMillis = 2500, delayMillis = 1200)
                    ),
                    exit = fadeOut(
                        animationSpec = tween(
                            durationMillis = 2000,
                            delayMillis = 1000
                        )
                    ),

                    ) {
                    Button(
                        enabled = !loading,
                        onClick = {
                            // Validation for all three fields
                            if (username.isBlank() || phone.isBlank() || password.isBlank()) {
                                error = "Enter username, phone & password"
                                return@Button
                            }

                            loading = true
                            error = ""

                            vm.login(username, "+91$phone", password) { success ->
                                loading = false
                                if (success) {
                                    nav.navigate(Routes.HOME) {
                                        popUpTo(Routes.LOGIN) { inclusive = true }
                                    }
                                } else {
                                    error = "Invalid credentials. Please check again."
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = myorangeprimary,
                            disabledContainerColor = Orange.copy(alpha = 0.5f)
                        )
                    ) {
                        Text(
                            text = if (loading) "Loading..." else "Sign in",
                            color = Color.White,
                            fontWeight = FontWeight.Bold, fontSize = 18.sp
                        )
                    }
                }
                TextButton(
                    onClick = { nav.navigate(Routes.PHONE) },
                    modifier = Modifier.align(alignment = Alignment.CenterHorizontally)
                ) {
                    Text("Don't have an account? Create one", color = Orange, fontSize = 15.sp)
                }

                if (error.isNotEmpty()) {
                    Toast.makeText(LocalContext.current, error, Toast.LENGTH_SHORT).show()
                }
            }
        }
        Spacer(Modifier.fillMaxHeight(0.2f))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            Color(0xFFFAF8F6),
                            myorangeprimary

                        )
                    )
                ), contentAlignment = Alignment.Center
        ) {

        }


    }
}