package com.example.OrangeChat.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.OrangeChat.R
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(nav: NavController) {

    var option by remember { mutableStateOf(false) }
    var animation by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(1500)
        animation = true

        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            option = true
            nav.navigate(Routes.HOME) {
                popUpTo(Routes.SPLASH) { inclusive = true }
            }

        } else {
            option = false

        }
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            myorangeprimary.copy(alpha = 0.8f), // Dark at the top
                            Color.Transparent             // Fades to nothing at the bottom
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {


            Spacer(modifier = Modifier.fillMaxHeight(0.045f))
            Box(
                modifier = Modifier
                    .background(Color.White, shape = RoundedCornerShape(5))
                    .fillMaxWidth(), contentAlignment = Alignment.Center
            ) {


                Image(
                    painter = painterResource(id = R.drawable.splash_screen_logo),
                    contentDescription = "Orange Chat Logo",
                    modifier = Modifier
                        .size(400.dp),
                )


            }
            Spacer(Modifier.fillMaxHeight(0.22f))

            var active by remember { mutableStateOf(true) }

            Box() {
                this@Column.AnimatedVisibility(
                    visible = animation,
                    enter = fadeIn(
                        tween(
                            durationMillis = 1000,
                            delayMillis = 150
                        )
                    )
                ) {
                    Button(
                        onClick = {
                            active = false
                            nav.navigate(Routes.PHONE) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(75.dp)
                            .padding(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            contentColor = if (!active) myorangeprimary else Color.White,
                            containerColor = if (active) myorangeprimary else Color.White,

                            ),
                        elevation = ButtonDefaults.elevatedButtonElevation(
                            defaultElevation = 12.dp
                        ),

                        ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Spacer(modifier = Modifier.fillMaxWidth(0.1f))
                            Text("Get Started", fontWeight = FontWeight.SemiBold, fontSize = 20.sp)
                            Spacer(modifier = Modifier.fillMaxWidth(0.2f))

                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = "move",
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.fillMaxWidth(0.2f))
                        }

                    }
                }
            }
            Spacer(modifier = Modifier.fillMaxHeight(0.39f))
            Box(modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.4f))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                // Dark at the top
                                Color.Transparent,
                                myorangeprimary.copy(alpha = 0.8f)// Fades to nothing at the bottom
                            )
                        )
                    )
            )


        }


    }
}

@Preview
@Composable
fun preview() {
    val nav = rememberNavController()
    SplashScreen(nav)
}