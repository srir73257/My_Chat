package com.example.OrangeChat.ui.theme

import OtpBox
import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.OrangeChat.R
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.TimeUnit

@Composable
fun ChangePasswordScreen(nav: NavController, vm: AuthViewModel) {

    val context = LocalContext.current
    val activity = context as? Activity

    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    val uid = vm.currentUid ?: auth.uid


    if (uid == null) {
        LaunchedEffect(Unit) {
            Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
            nav.popBackStack()
        }
        return
    }

    var o1 by remember { mutableStateOf("") }
    var o2 by remember { mutableStateOf("") }
    var o3 by remember { mutableStateOf("") }
    var o4 by remember { mutableStateOf("") }
    var o5 by remember { mutableStateOf("") }
    var o6 by remember { mutableStateOf("") }

    val f1 = remember { FocusRequester() }
    val f2 = remember { FocusRequester() }
    val f3 = remember { FocusRequester() }
    val f4 = remember { FocusRequester() }
    val f5 = remember { FocusRequester() }
    val f6 = remember { FocusRequester() }

    var design by remember { mutableStateOf(false) }

    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }

    var verificationId by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.dd = false
        design = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF9F9))

    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.1f)
                .clip(
                    shape = RoundedCornerShape(
                        bottomStart = 50.dp,
                        bottomEnd = 50.dp,
                    )
                )
                .background(myorangeprimary), verticalAlignment = Alignment.CenterVertically
        ) {
Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = {nav.popBackStack()}
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White, modifier = Modifier.size(50.dp))
            }

            Spacer(Modifier.fillMaxWidth(0.07f))

            Text(
                "CHANGE PASSWORD",
                color = Color(0xFFFDF8F0),
                style = MaterialTheme.typography.headlineMedium
            )
        }


        Spacer(Modifier.height(23.dp))
        if (!vm.dd) {
            var pass by remember { mutableStateOf(false) }
            var mypass by remember { mutableStateOf(false) }

            var x by remember { mutableStateOf(false) }
            Box(modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.35f)) {
                this@Column.AnimatedVisibility(
                    visible = design,
                    enter = slideInHorizontally(initialOffsetX = { -100 }) + fadeIn(
                        animationSpec = tween(durationMillis = 500)
                    ),
                    exit = slideOutHorizontally() + fadeOut(animationSpec = tween(durationMillis = 1000))
                ) {

                    Image(
                        painter = painterResource(id = R.drawable.changepassword),
                        contentDescription = "otp verify",
                        modifier = Modifier
                            .size(width = 450.dp, height = 300.dp)
                            .fillMaxWidth()

                    )
                }
            }


            OutlinedTextField(
                value = oldPass,
                onValueChange = { oldPass = it },
                placeholder = { Text("Old Password", color = Color.Gray) },
                visualTransformation = if (pass) PasswordVisualTransformation() else VisualTransformation.None,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = myorangeprimary,
                    focusedLabelColor = myorangeprimary,
                    cursorColor = myorangeprimary,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = Color.White,
                    unfocusedLabelColor = DarkBg,
                    unfocusedBorderColor = DarkBg

                ), shape = RoundedCornerShape(14.dp), trailingIcon = {
                    Image(
                        painter = painterResource(id = R.drawable.eye),
                        contentDescription = null,
                        modifier = Modifier
                            .clickable { pass = !pass }
                            .size(23.dp)
                    )
                }
            )

            Spacer(Modifier.height(10.dp))

            // New Password Input
            OutlinedTextField(
                value = newPass,
                onValueChange = { newPass = it },
                placeholder = { Text("New Password", color = Color.Gray) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                visualTransformation = if (mypass) PasswordVisualTransformation() else VisualTransformation.None,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = myorangeprimary,
                    focusedLabelColor = myorangeprimary,
                    cursorColor = myorangeprimary,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = Color.White,
                    unfocusedLabelColor = com.example.OrangeChat.ui.theme.DarkBg,
                    unfocusedBorderColor = com.example.OrangeChat.ui.theme.DarkBg

                ), shape = RoundedCornerShape(14.dp), trailingIcon = {
                    Image(
                        painter = painterResource(id = R.drawable.eye),
                        contentDescription = null,
                        modifier = Modifier
                            .clickable { mypass = !mypass }
                            .size(23.dp)
                    )
                }
            )

            Spacer(Modifier.height(15.dp))


            Button(
                enabled = if (!x) !loading else false,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 11.dp)
                    .fillMaxHeight(0.1f),
                colors = ButtonDefaults.buttonColors(containerColor = myorangeprimary),
                onClick = {
                    if (oldPass.isBlank() || newPass.isBlank()) {
                        Toast.makeText(context, "Fields cannot be empty", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    loading = true
                    db.collection("users").document(uid).get().addOnSuccessListener { doc ->
                        if (doc.getString("password") == oldPass) {
                            db.collection("users").document(uid).update("password", newPass)
                                .addOnSuccessListener {
                                    loading = false
                                    Toast.makeText(context, "Success!", Toast.LENGTH_SHORT).show()
                                    nav.popBackStack()
                                }
                        } else {
                            loading = false
                            Toast.makeText(context, "Wrong old password", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            ) {
                Text(
                    if (loading) "Processing..." else "Change using old password",
                    color = Color.White
                )
            }

            TextButton(
                enabled = !loading,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .align(alignment = Alignment.CenterHorizontally),
                onClick = {
                    if (activity == null) return@TextButton
                    x = true
                    loading = true

                    // Fetching phone from Firestore because auth.currentUser might be null
                    db.collection("users").document(uid).get().addOnSuccessListener { doc ->
                        val phoneNumber = doc.getString("phone") ?: ""
                        if (phoneNumber.isBlank()) {
                            loading = false
                            Toast.makeText(
                                context,
                                "Phone number not found in profile",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@addOnSuccessListener
                        }

                        val options = PhoneAuthOptions.newBuilder(auth)
                            .setPhoneNumber(phoneNumber)
                            .setTimeout(60L, TimeUnit.SECONDS)
                            .setActivity(activity)
                            .setCallbacks(object :
                                PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                                override fun onCodeSent(
                                    id: String,
                                    token: PhoneAuthProvider.ForceResendingToken
                                ) {
                                    loading = false
                                    verificationId = id
                                    Toast.makeText(
                                        context,
                                        "OTP Sent to $phoneNumber",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                override fun onVerificationFailed(e: FirebaseException) {
                                    loading = false
                                    Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                                }

                                override fun onVerificationCompleted(p0: PhoneAuthCredential) {}
                            }).build()
                        PhoneAuthProvider.verifyPhoneNumber(options)
                        vm.delay()
                    }
                }
            ) {
                Text(
                    "Forgot password?Use OTP",
                    color = myorangeprimary, fontSize = 17.sp
                )
            }
            Spacer(Modifier.fillMaxHeight(0.6f))
        } else {


            var newpassowrd by remember { mutableStateOf("") }

            val otp = (o1 + o2 + o3 + o4 + o5 + o6).toString()



            AnimatedVisibility(
                visible = design,
                enter = slideInHorizontally(initialOffsetX = { -100 }) + fadeIn(
                    animationSpec = tween(durationMillis = 500)
                ),
                exit = slideOutHorizontally() + fadeOut(animationSpec = tween(durationMillis = 1000))
            ) {

                Image(
                    painter = painterResource(id = R.drawable.otp_screen),
                    contentDescription = "otp verify",
                    modifier = Modifier
                        .size(width = 450.dp, height = 300.dp)
                        .fillMaxWidth()
                        .align(alignment = Alignment.CenterHorizontally)
                )
            }
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {

                this@Column.AnimatedVisibility(
                    visible = design,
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
                        "New Password", color = myorangeprimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,

                        )
                }
            }

            OutlinedTextField(
                value = newpassowrd,
                onValueChange = {
                    newpassowrd = it
                },
                label = { Text("New Passowrd..") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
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
                shape = RoundedCornerShape(25)
            )






            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {

                this@Column.AnimatedVisibility(
                    visible = design,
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
                        "Enter OTP", color = myorangeprimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,

                        )
                }
            }

            Spacer(Modifier.height(16.dp))

            AnimatedVisibility(
                visible = design,
                enter = slideInVertically(initialOffsetY = { 250 }) + fadeIn(
                    animationSpec = tween(durationMillis = 1500)
                ),
                exit = slideOutVertically() + fadeOut(animationSpec = tween(durationMillis = 1500))
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    OtpBox(o1, f1) { o1 = it; if (it.isNotEmpty()) f2.requestFocus() }
                    OtpBox(o2, f2) { o2 = it; if (it.isNotEmpty()) f3.requestFocus() }
                    OtpBox(o3, f3) { o3 = it; if (it.isNotEmpty()) f4.requestFocus() }
                    OtpBox(o4, f4) { o4 = it; if (it.isNotEmpty()) f5.requestFocus() }
                    OtpBox(o5, f5) { o5 = it; if (it.isNotEmpty()) f6.requestFocus() }
                    OtpBox(o6, f6) { o6 = it }
                }
            }

            Spacer(Modifier.height(10.dp))


            Spacer(Modifier.height(10.dp))

            Button(
                enabled = !loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .fillMaxHeight(0.16f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = myorangeprimary,
                    contentColor = Color.White
                ),
                onClick = {
                    if (otp.length < 6) {
                        Toast.makeText(context, "Enter 6-digit OTP", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (newpassowrd.isBlank()) {
                        Toast.makeText(context, "Enter password first", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    loading = true
                    val credential = PhoneAuthProvider.getCredential(verificationId!!, otp)

                    auth.signInWithCredential(credential).addOnSuccessListener {
                        db.collection("users").document(uid).update("password", newpassowrd)
                            .addOnSuccessListener {
                                loading = false
                                Toast.makeText(
                                    context,
                                    "Password Reset Success",
                                    Toast.LENGTH_SHORT
                                ).show()
                                nav.popBackStack()
                            }
                    }.addOnFailureListener {
                        loading = false
                        Toast.makeText(context, "Invalid OTP", Toast.LENGTH_SHORT).show()
                    }
                }
            ) {
                Text("Verify & Change Password")
            }
            TextButton(onClick = {
                vm.dd = false
            }, modifier = Modifier.align(alignment = Alignment.CenterHorizontally)) {
                Text(
                    "Change Password Using Old Password",
                    color = myorangeprimary,
                    fontSize = 15.sp
                )
            }
            Spacer(Modifier.fillMaxHeight(0.3f))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .size(150.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFCF8F8),
                            myorangeprimary,

                            )
                    )
                ), contentAlignment = Alignment.Center

        ) {}
    }
}


@Composable
fun OtpBox(
    value: String,
    focus: FocusRequester,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = {
            if (it.length <= 1) onChange(it.filter { ch -> ch.isDigit() })
        },
        modifier = Modifier
            .width(45.dp)
            .focusRequester(focus),
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(
            color = DarkBg,
            textAlign = TextAlign.Center
        ),
        shape = CircleShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = myorangeprimary,
            focusedLabelColor = myorangeprimary,
            cursorColor = myorangeprimary,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            focusedContainerColor = Color(0xFFF6F5F4),
            unfocusedLabelColor = DarkBg,
            unfocusedBorderColor = DarkBg

        )
    )
    Spacer(modifier = Modifier.width(8.dp))
}
