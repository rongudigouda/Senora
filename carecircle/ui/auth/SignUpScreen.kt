package com.example.carecircle.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carecircle.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

@Composable
fun SignUpScreen(onSignUpSuccess: () -> Unit, onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CareBg)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = CareText)
        }
        Spacer(Modifier.height(8.dp))
        Text("Create your account", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = CareText)
        Text("Join your family's care circle.", color = CareMuted)
        Spacer(Modifier.height(24.dp))

        AuthField(name, { name = it }, "Full name", Icons.Default.Person)
        Spacer(Modifier.height(12.dp))
        AuthField(email, { email = it }, "Email", Icons.Default.Email, KeyboardType.Email)
        Spacer(Modifier.height(12.dp))
        AuthField(password, { password = it }, "Password (6+ characters)", Icons.Default.Lock, isPassword = true)
        Spacer(Modifier.height(12.dp))
        AuthField(confirm, { confirm = it }, "Confirm password", Icons.Default.Lock, isPassword = true)

        error?.let {
            Spacer(Modifier.height(10.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                when {
                    name.isBlank() || !email.contains("@") -> error = "Enter your name and a valid email."
                    password.length < 6 -> error = "Password must be at least 6 characters."
                    password != confirm -> error = "Passwords don't match."
                    else -> {
                        loading = true
                        error = null
                        val auth = FirebaseAuth.getInstance()
                        auth.createUserWithEmailAndPassword(email.trim(), password)
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    val update = UserProfileChangeRequest.Builder()
                                        .setDisplayName(name.trim())
                                        .build()
                                    val user = auth.currentUser
                                    if (user != null) {
                                        user.updateProfile(update).addOnCompleteListener {
                                            loading = false
                                            onSignUpSuccess()
                                        }
                                    } else {
                                        loading = false
                                        onSignUpSuccess()
                                    }
                                } else {
                                    loading = false
                                    error = task.exception?.localizedMessage ?: "Could not create account."
                                }
                            }
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CarePurple)
        ) {
            if (loading) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Create Account", fontSize = 17.sp)
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Already have an account?", color = CareMuted)
            TextButton(onClick = onBack) {
                Text("Sign in", color = CarePurple, fontWeight = FontWeight.Bold)
            }
        }
    }
}