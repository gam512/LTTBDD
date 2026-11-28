
package com.example.b3_btvn_t4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale

private val MainBlue = Color(0xFF4998E9)
private val TextDark = Color(0xFF20242B)
private val TextGray = Color(0xFF888888)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                SmartTasksApp()
            }
        }
    }
}

@Composable
fun SmartTasksApp() {
    val navController = rememberNavController()

    var email by rememberSaveable { mutableStateOf("") }
    var otp by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }

    NavHost(
        navController = navController,
        startDestination = "forgot"
    ) {
        composable("forgot") {
            ForgotPasswordScreen(
                email = email,
                onEmailChange = {
                    email = it
                    submitted = false
                },
                submitted = submitted,
                otp = otp,
                password = password,
                onNext = {
                    navController.navigate("verification")
                }
            )
        }

        composable("verification") {
            VerificationScreen(
                otp = otp,
                onOtpChange = { otp = it },
                onBack = { navController.popBackStack() },
                onNext = {
                    navController.navigate("reset")
                }
            )
        }

        composable("reset") {
            ResetPasswordScreen(
                password = password,
                confirmPassword = confirmPassword,
                onPasswordChange = { password = it },
                onConfirmPasswordChange = { confirmPassword = it },
                onBack = { navController.popBackStack() },
                onNext = {
                    navController.navigate("confirm")
                }
            )
        }

        composable("confirm") {
            ConfirmScreen(
                email = email,
                otp = otp,
                password = password,
                onBack = { navController.popBackStack() },
                onSubmit = {
                    submitted = true
                    navController.navigate("forgot") {
                        popUpTo("forgot") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}

@Composable
private fun PageLayout(
    title: String,
    description: String,
    showBack: Boolean = false,
    onBack: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(24.dp))

        if (showBack) {
            Button(
                onClick = onBack,
                modifier = Modifier.size(42.dp),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF58B9EB)
                )
            ) {
                Text("‹", fontSize = 30.sp)
            }
        } else {
            Spacer(Modifier.height(42.dp))
        }

        Spacer(Modifier.height(30.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.uth_logo),
                contentDescription = "Logo UTH",
                modifier = Modifier
                    .width(105.dp)
                    .height(80.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.height(32.dp))

            Text(
                title,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )

            Spacer(Modifier.height(10.dp))

            Text(
                description,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = TextGray,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(28.dp))

        content()
    }
}

@Composable
private fun AppField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(
                placeholder,
                color = TextGray,
                fontSize = 13.sp
            )
        },
        singleLine = true,
        visualTransformation = if (isPassword) {
            PasswordVisualTransformation()
        } else {
            androidx.compose.ui.text.input.VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
        shape = RoundedCornerShape(9.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MainBlue,
            unfocusedBorderColor = Color(0xFFE1E1E7),
            focusedContainerColor = Color(0xFFF9F9FD),
            unfocusedContainerColor = Color(0xFFF9F9FD)
        )
    )
}

@Composable
private fun NextButton(
    text: String = "Next",
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MainBlue
        )
    ) {
        Text(text, fontSize = 15.sp)
    }
}

@Composable
private fun ForgotPasswordScreen(
    email: String,
    onEmailChange: (String) -> Unit,
    submitted: Boolean,
    otp: String,
    password: String,
    onNext: () -> Unit
) {
    PageLayout(
        title = "Forget Password?",
        description = "Enter your Email, we will send you a verification code."
    ) {
        AppField(
            value = email,
            onValueChange = onEmailChange,
            placeholder = "✉  Your Email",
            keyboardType = KeyboardType.Email
        )

        Spacer(Modifier.height(22.dp))

        NextButton(
            enabled = email.isNotBlank(),
            onClick = onNext
        )

        if (submitted) {
            Spacer(Modifier.height(36.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xFFDDEBFC),
                        RoundedCornerShape(22.dp)
                    )
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Data received from Confirm",
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )

                Spacer(Modifier.height(14.dp))

                Text("Email: $email")
                Text("OTP: $otp")
                Text("Password: ${"*".repeat(password.length)}")
            }
        }
    }
}

@Composable
private fun VerificationScreen(
    otp: String,
    onOtpChange: (String) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    PageLayout(
        title = "Verify Code",
        description = "Enter the code\nwe just sent you on your registered Email",
        showBack = true,
        onBack = onBack
    ) {
        OutlinedTextField(
            value = otp,
            onValueChange = { value ->
                if (value.length <= 5 && value.all(Char::isDigit)) {
                    onOtpChange(value)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(
                fontSize = 26.sp,
                letterSpacing = 12.sp,
                textAlign = TextAlign.Center
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword
            ),
            placeholder = {
                Text(
                    "○ ○ ○ ○ ○",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = TextGray
                )
            },
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(Modifier.height(24.dp))

        NextButton(
            enabled = otp.length == 5,
            onClick = onNext
        )
    }
}

@Composable
private fun ResetPasswordScreen(
    password: String,
    confirmPassword: String,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    PageLayout(
        title = "Create new password",
        description = "Your new password must be different from\npreviously used password",
        showBack = true,
        onBack = onBack
    ) {
        AppField(
            value = password,
            onValueChange = onPasswordChange,
            placeholder = "Password",
            isPassword = true,
            keyboardType = KeyboardType.Password
        )

        Spacer(Modifier.height(14.dp))

        AppField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            placeholder = "Confirm Password",
            isPassword = true,
            keyboardType = KeyboardType.Password
        )

        if (confirmPassword.isNotEmpty() &&
            password != confirmPassword
        ) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Passwords do not match",
                color = Color.Red,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(24.dp))

        NextButton(
            enabled = password.isNotEmpty() &&
                    password == confirmPassword,
            onClick = onNext
        )
    }
}

@Composable
private fun ConfirmScreen(
    email: String,
    otp: String,
    password: String,
    onBack: () -> Unit,
    onSubmit: () -> Unit
) {
    PageLayout(
        title = "Confirm",
        description = "We are here to help you!",
        showBack = true,
        onBack = onBack
    ) {
        AppField(
            value = email,
            onValueChange = {},
            placeholder = "Email"
        )

        Spacer(Modifier.height(14.dp))

        AppField(
            value = otp,
            onValueChange = {},
            placeholder = "OTP"
        )

        Spacer(Modifier.height(14.dp))

        AppField(
            value = password,
            onValueChange = {},
            placeholder = "Password",
            isPassword = true
        )

        Spacer(Modifier.height(24.dp))

        NextButton(
            text = "Submit",
            onClick = onSubmit
        )
    }
}
