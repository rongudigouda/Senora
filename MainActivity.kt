package com.example.carecircle

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CareCircleApp()
            }
        }
    }
}

@Composable
fun CareCircleApp() {
    var token by remember { mutableStateOf<String?>(null) }
    var currentUser by remember { mutableStateOf<UserDto?>(null) }

    if (token == null || currentUser == null) {
        LoginScreen(
            onLoginSuccess = { jwt, user ->
                token = jwt
                currentUser = user
            }
        )
    } else if (currentUser?.role == "ELDER") {
        ElderHomeScreen(
            token = token!!,
            user = currentUser!!,
            onLogout = {
                token = null
                currentUser = null
            }
        )
    } else {
        CaregiverDashboardScreen(
            token = token!!,
            user = currentUser!!,
            onLogout = {
                token = null
                currentUser = null
            }
        )
    }
}

// ==================== 1. LOGIN SCREEN ====================

@Composable
fun LoginScreen(onLoginSuccess: (String, UserDto) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("elder1@carecircle.org") }
    var password by remember { mutableStateOf("elder123") }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0FDF4))
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "CareCircle",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF15803D)
        )
        Text(
            text = "Elderly Companion & Wellness Check-In",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(28.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMsg != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = errorMsg!!, color = Color.Red, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                scope.launch {
                    loading = true
                    errorMsg = null
                    try {
                        val res = ApiClient.service.login(LoginRequest(email.trim(), password))
                        if (res.success && res.token != null && res.user != null) {
                            onLoginSuccess(res.token, res.user)
                        } else {
                            errorMsg = res.message ?: "Login failed"
                        }
                    } catch (e: Exception) {
                        errorMsg = "Connection failed: ${e.localizedMessage}"
                        Toast.makeText(context, "Is server running on port 5000?", Toast.LENGTH_LONG).show()
                    } finally {
                        loading = false
                    }
                }
            },
            enabled = !loading,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = if (loading) "Signing in..." else "Sign In",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("1-Tap Demo Accounts:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { email = "elder1@carecircle.org"; password = "elder123" },
                modifier = Modifier.weight(1f)
            ) { Text("Elder", fontSize = 12.sp) }

            OutlinedButton(
                onClick = { email = "family1@carecircle.org"; password = "family123" },
                modifier = Modifier.weight(1f)
            ) { Text("Family", fontSize = 12.sp) }

            OutlinedButton(
                onClick = { email = "volunteer1@carecircle.org"; password = "volunteer123" },
                modifier = Modifier.weight(1f)
            ) { Text("Volunteer", fontSize = 12.sp) }
        }
    }
}

// ==================== 2. ELDER HOME SCREEN ====================

@Composable
fun ElderHomeScreen(token: String, user: UserDto, onLogout: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var elder by remember { mutableStateOf<ElderDto?>(null) }
    var isOkToday by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(token) {
        try {
            val res = ApiClient.service.getElders("Bearer $token")
            if (res.success && res.elders.isNotEmpty()) {
                elder = res.elders.first()
                isOkToday = elder?.isOkToday == true
            }
        } catch (_: Exception) {
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("WELCOME", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                Text(user.name, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            }
            TextButton(onClick = onLogout) {
                Text("Log Out", color = Color.Red, fontWeight = FontWeight.Bold)
            }
        }

        if (statusBanner != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = statusBanner!!,
                    modifier = Modifier.padding(16.dp),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF166534),
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            // GIANT GREEN "I'M OK TODAY" BUTTON
            Button(
                onClick = {
                    scope.launch {
                        try {
                            val res = ApiClient.service.sendImOk(
                                "Bearer $token",
                                ImOkRequest(elderId = elder?.id)
                            )
                            if (res.success) {
                                isOkToday = true
                                statusBanner = "Confirmed Safe Today! Family has been notified."
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                enabled = !isOkToday,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF16A34A),
                    disabledContainerColor = Color(0xFFBBF7D0)
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isOkToday) "CONFIRMED SAFE TODAY ✓" else "I'M OK TODAY",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isOkToday) Color(0xFF166534) else Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isOkToday) "Family received your update" else "Tap once to notify your family",
                        fontSize = 14.sp,
                        color = if (isOkToday) Color(0xFF166534) else Color.White
                    )
                }
            }

            // GIANT RED "EMERGENCY SOS" BUTTON
            Button(
                onClick = {
                    val targetId = elder?.id ?: return@Button
                    scope.launch {
                        try {
                            val res = ApiClient.service.triggerSos(
                                "Bearer $token",
                                SosRequest(elderId = targetId)
                            )
                            if (res.success) {
                                statusBanner = "EMERGENCY SOS SENT! Help is on the way."
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "SOS Failed: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "EMERGENCY SOS",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap for immediate help from family & volunteers",
                        fontSize = 14.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Text(
            text = "CareCircle Elderly Safety System",
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

// ==================== 3. FAMILY / VOLUNTEER DASHBOARD ====================

@Composable
fun CaregiverDashboardScreen(token: String, user: UserDto, onLogout: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var elders by remember { mutableStateOf<List<ElderDto>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var selectedElderForLog by remember { mutableStateOf<ElderDto?>(null) }

    fun refreshElders() {
        scope.launch {
            loading = true
            try {
                val res = ApiClient.service.getElders("Bearer $token")
                if (res.success) elders = res.elders
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load elders: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(token) {
        refreshElders()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("${user.role} DASHBOARD", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                Text("Hello, ${user.name}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = onLogout) {
                Text("Log Out", color = Color.Red, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF16A34A))
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(elders) { elder ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(elder.fullName, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (elder.isOkToday) "I'm OK ✓" else "Pending",
                                    color = if (elder.isOkToday) Color(0xFF16A34A) else Color(0xFFD97706),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            Text(
                                text = "${elder.age ?: "--"} yrs • ${elder.address ?: ""}",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                            if (!elder.medicalConditions.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Conditions: ${elder.medicalConditions}", fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { selectedElderForLog = elder },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Log Wellness Check-In")
                            }
                        }
                    }
                }
            }
        }
    }

    // Quick Check-In Dialog
    if (selectedElderForLog != null) {
        var mood by remember { mutableStateOf(4) }
        var health by remember { mutableStateOf(4) }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { selectedElderForLog = null },
            title = { Text("Log Check-In: ${selectedElderForLog!!.fullName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Mood Rating (1-5): $mood")
                    Slider(
                        value = mood.toFloat(),
                        onValueChange = { mood = it.toInt() },
                        valueRange = 1f..5f,
                        steps = 3
                    )
                    Text("Health Rating (1-5): $health")
                    Slider(
                        value = health.toFloat(),
                        onValueChange = { health = it.toInt() },
                        valueRange = 1f..5f,
                        steps = 3
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = selectedElderForLog!!
                        scope.launch {
                            try {
                                val res = ApiClient.service.logCheckIn(
                                    "Bearer $token",
                                    CheckInRequest(
                                        elderId = target.id,
                                        mood = mood,
                                        health = health,
                                        notes = notes.ifBlank { "Checked in via Android App" }
                                    )
                                )
                                if (res.success) {
                                    Toast.makeText(context, "Check-in saved!", Toast.LENGTH_SHORT).show()
                                    selectedElderForLog = null
                                    refreshElders()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedElderForLog = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
