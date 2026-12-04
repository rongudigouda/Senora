package com.example.carecircle.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carecircle.ui.theme.*

@Composable
fun LoginScreen(onLogin: (String) -> Unit, onCreateAccount: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CareBg)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Favorite, null, tint = CarePurple, modifier = Modifier.size(64.dp))
        Text("CareCircle", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = CarePurple)
        Text("Care Today. Comfort Tomorrow.", color = CareMuted)
        Spacer(Modifier.height(32.dp))

        Text("Welcome back", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CareText)
        Text("Sign in to check on your loved ones.", color = CareMuted)
        Spacer(Modifier.height(20.dp))

        AuthField(email, { email = it }, "Email", Icons.Default.Email, KeyboardType.Email)
        Spacer(Modifier.height(12.dp))
        AuthField(password, { password = it }, "Password", Icons.Default.Lock, isPassword = true)

        error?.let {
            Spacer(Modifier.height(10.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                if (!email.contains("@") || password.isBlank()) {
                    error = "Enter a valid email and your password."
                } else {
                    error = null
                    onLogin(email.substringBefore("@"))
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CarePurple)
        ) { Text("Sign In", fontSize = 17.sp) }

        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Don't have an account?", color = CareMuted)
            TextButton(onClick = onCreateAccount) {
                Text("Create new account", color = CarePurple, fontWeight = FontWeight.Bold)
            }
        }
    }
}