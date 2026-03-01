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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.OrangeChat.ui.theme.AuthViewModel
import com.example.OrangeChat.ui.theme.DarkBg
import com.example.OrangeChat.ui.theme.Orange
import com.example.OrangeChat.ui.theme.Routes
import com.example.OrangeChat.R
import com.example.OrangeChat.ui.theme.myorangeprimary

@Composable
fun PhoneScreen(nav: NavController, vm: AuthViewModel) {

    val context = LocalContext.current
    val activity = context as Activity


    val loading by vm.loading.collectAsState()
    val verificationId by vm.verificationId.collectAsState()

    var phone by remember { mutableStateOf("") }

    // 6 OTP digits
    var o1 by rememberSaveable { mutableStateOf("") }
    var o2 by rememberSaveable { mutableStateOf("") }
    var o3 by rememberSaveable { mutableStateOf("") }
    var o4 by rememberSaveable { mutableStateOf("") }
    var o5 by rememberSaveable { mutableStateOf("") }
    var o6 by rememberSaveable { mutableStateOf("") }

    val otp = o1 + o2 + o3 + o4 + o5 + o6

    val f1 = remember { FocusRequester() }
    val f2 = remember { FocusRequester() }
    val f3 = remember { FocusRequester() }
    val f4 = remember { FocusRequester() }
    val f5 = remember { FocusRequester() }
    val f6 = remember { FocusRequester() }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFCF8F8)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        var ani by remember { mutableStateOf(false) }
        var visibel by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            ani =true
            visibel=true

        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .size(150.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            myorangeprimary,
                            Color(0xFFFCF8F8)
                        )
                    )
                ), contentAlignment = Alignment.Center
        ) {
            this@Column.AnimatedVisibility(
                visible = visibel,
                enter = scaleIn(
                    initialScale = 0.8f,
                    animationSpec = spring(
                        stiffness = Spring.StiffnessVeryLow,
                        dampingRatio = Spring.DampingRatioHighBouncy
                    )
                ) + fadeIn(animationSpec = tween(durationMillis = 2000))+slideInHorizontally(),
                exit = fadeOut(animationSpec = tween(durationMillis = 2000, delayMillis = 1000)),

                ){


                Image(
                    painter = painterResource(id = R.drawable.splashscreen_title),
                    modifier = Modifier.size(height = 70.dp, width = 250.dp),
                    contentDescription = "heading"
                )
            }
        }



        Spacer(Modifier.height(8.dp))
        var x by remember { mutableStateOf(false) }

        // 📱 Phone field
        OutlinedTextField(
            value = phone,
            onValueChange = {
                if (it.length <= 10) phone = it.filter { ch -> ch.isDigit() }
            },
            label = { Text("Phone Number") },
            leadingIcon = { Text("+91 ", color = myorangeprimary, fontWeight = FontWeight.SemiBold) },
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



        Spacer(Modifier.height(16.dp))
        if (loading) {
            CircularProgressIndicator(
                color = myorangeprimary,
                modifier = Modifier
                    .size(40.dp)
                    .align(Alignment.CenterHorizontally)
            )
        } else {
            AnimatedVisibility(
                visible = ani,
                enter = slideInVertically(initialOffsetY = { 250 }) + fadeIn(
                    animationSpec = tween(durationMillis = 1000)
                ),
                exit = slideOutVertically() +fadeOut( animationSpec = tween(durationMillis = 1500))
            ) {


                Button(
                    onClick = {
                        if (phone.length != 10) {
                            Toast.makeText(context, "Enter valid number", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        x=true
                        vm.sendOtp(activity, "+91$phone")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .padding(horizontal = 18.dp, vertical = 2.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = myorangeprimary),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !loading
                ) {
                    Text(
                        when {
                            verificationId != null && x -> "Resend OTP"
                            else -> "Send OTP"
                        },
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

        }


        TextButton(onClick = { nav.navigate(Routes.LOGIN) }) {
            Text(
                "Already have account? Sign in",
                color = myorangeprimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.W400
            )
        }

        var design by remember { mutableStateOf(false) }

        LaunchedEffect(verificationId) {
            if (verificationId != null) {
                design = true
            }

        }
        if (verificationId != null && x) {

            AnimatedVisibility(
                visible = design,
                enter = slideInHorizontally(initialOffsetX = { -100 }) + fadeIn(
                    animationSpec = tween(durationMillis = 500)
                ),
                exit = slideOutHorizontally()+fadeOut( animationSpec = tween(durationMillis = 1000))
            ) {

                Image(
                    painter = painterResource(id = R.drawable.otp_screen),
                    contentDescription = "otp verify",
                    modifier = Modifier.size(width = 400.dp, height = 300.dp)
                )
            }

            AnimatedVisibility(
                visible = design,
                enter =  fadeIn(
                    animationSpec = tween(durationMillis = 1800)
                ),
                exit = fadeOut( animationSpec = tween(durationMillis = 1000))
            ) {
                Text(
                    "Enter OTP", color = myorangeprimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(6.dp))

            AnimatedVisibility(
                visible = design,
                enter = slideInVertically(initialOffsetY = { 250 }) + fadeIn(
                    animationSpec = tween(durationMillis = 1500)
                ),
                exit = slideOutVertically() +fadeOut( animationSpec = tween(durationMillis = 1500))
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

            AnimatedVisibility(
                visible = design,
                enter =  fadeIn(
                    animationSpec = tween(durationMillis = 2500)
                ),
                exit = fadeOut( animationSpec = tween(durationMillis = 1500))
            ){
            Button(
                onClick = {

                    if (otp.length != 6) {
                        Toast.makeText(context, "Enter valid OTP", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    vm.verifyOtp(otp) {
                        nav.navigate(Routes.CREATE) {
                            popUpTo(0)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .padding(horizontal = 18.dp, vertical = 2.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Orange),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    "Verify OTP", color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }}
            Spacer(Modifier.fillMaxHeight(0.3f))
        } else {
            Spacer(modifier = Modifier.fillMaxHeight(0.8f))
        }

        Spacer(Modifier.height(12.dp))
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

        ) {

        }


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


