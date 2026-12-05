package com.example.hazardx

import android.util.Patterns
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.hazardx.ui.theme.DeepNavy
import com.example.hazardx.ui.theme.SoftPink

@Composable
fun SignUpScreen(navController: NavHostController) {

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }

    fun validate(): Boolean {
        nameError = if (name.isNotBlank()) null else "Enter your name"
        emailError = if (Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) null
        else "Enter a valid email address"
        passwordError = if (password.length >= 6) null
        else "Password must be at least 6 characters"
        confirmError = if (confirm == password) null else "Passwords do not match"
        return listOf(nameError, emailError, passwordError, confirmError).all { it == null }
    }

    AuthBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 48.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "HazardX",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
            Text(
                "Create account",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                "Join HazardX for safer roads",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.75f),
                modifier = Modifier.padding(top = 4.dp, bottom = 28.dp)
            )

            AuthTextField(name, { name = it }, "Full name", error = nameError)
            Spacer(Modifier.height(8.dp))
            AuthTextField(email, { email = it }, "Email", KeyboardType.Email, error = emailError)
            Spacer(Modifier.height(8.dp))
            AuthTextField(password, { password = it }, "Password", KeyboardType.Password, true, passwordError)
            Spacer(Modifier.height(8.dp))
            AuthTextField(confirm, { confirm = it }, "Confirm password", KeyboardType.Password, true, confirmError)

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    if (validate()) {
                        // TODO: replace with real account creation
                        UserSession.name = name.trim()
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.SignIn.route) { inclusive = true }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SoftPink,
                    contentColor = DeepNavy
                )
            ) {
                Text("CREATE ACCOUNT", fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Already have an account? ", fontSize = 12.sp, color = Color.White.copy(alpha = 0.75f))
                Text(
                    "Sign in",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftPink,
                    modifier = Modifier.clickable { navController.popBackStack() }
                )
            }
        }
    }
}