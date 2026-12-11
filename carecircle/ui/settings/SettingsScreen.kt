package com.example.carecircle.ui.settings

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carecircle.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

@Composable
fun SettingsScreen(onBack: () -> Unit, onLogout: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("carecircle_settings", Context.MODE_PRIVATE) }
    val auth = remember { FirebaseAuth.getInstance() }
    val user = auth.currentUser

    var displayName by remember { mutableStateOf(user?.displayName.orEmpty()) }
    val email = user?.email.orEmpty()
    var reminders by remember { mutableStateOf(prefs.getBoolean("reminders", true)) }
    var showName by remember { mutableStateOf(false) }
    var showLogout by remember { mutableStateOf(false) }

    val shownName = displayName.ifBlank { email.substringBefore("@").ifBlank { "Your account" } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CareBg)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = CareText)
            }
            Text("Settings", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CareText)
        }

        Spacer(Modifier.height(14.dp))

        // Account card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CareLavender),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(56.dp).clip(CircleShape).background(CarePurple),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        shownName.take(1).uppercase(),
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(shownName, fontWeight = FontWeight.Bold, color = CareText, fontSize = 18.sp)
                    Text(email, color = CareMuted, fontSize = 14.sp)
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionTitle("Account")
        SettingsCard {
            SettingRow(Icons.Default.Person, "Change name", shownName) { showName = true }
            HorizontalDivider(color = CareLavender)
            SettingRow(Icons.Default.Lock, "Reset password", "Send a reset link to your email") {
                if (email.isBlank()) {
                    Toast.makeText(context, "No email found for this account", Toast.LENGTH_SHORT).show()
                } else {
                    auth.sendPasswordResetEmail(email).addOnCompleteListener { task ->
                        Toast.makeText(
                            context,
                            if (task.isSuccessful) "Reset link sent to $email" else "Couldn't send the email. Try again.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionTitle("Notifications")
        SettingsCard {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Notifications, null, tint = CarePurple)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Check-in reminders", color = CareText, fontWeight = FontWeight.Medium)
                    Text("Remind me before a scheduled check-in", color = CareMuted, fontSize = 13.sp)
                }
                Switch(
                    checked = reminders,
                    onCheckedChange = {
                        reminders = it
                        prefs.edit().putBoolean("reminders", it).apply()
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = CarePurple)
                )
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionTitle("About")
        SettingsCard {
            SettingRow(Icons.Default.Info, "CareCircle", "Version 1.0") { }
        }

        Spacer(Modifier.height(26.dp))
        OutlinedButton(
            onClick = { showLogout = true },
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = Color(0xFFB42318))
            Spacer(Modifier.width(8.dp))
            Text("Log out", color = Color(0xFFB42318), fontSize = 16.sp)
        }
        Spacer(Modifier.height(16.dp))
    }

    if (showName) {
        var draft by remember { mutableStateOf(displayName) }
        AlertDialog(
            onDismissRequest = { showName = false },
            title = { Text("Change name") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text("Full name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val newName = draft.trim()
                    val current = auth.currentUser
                    if (newName.isNotBlank() && current != null) {
                        val update = UserProfileChangeRequest.Builder().setDisplayName(newName).build()
                        current.updateProfile(update).addOnCompleteListener { task ->
                            if (task.isSuccessful) displayName = newName
                            Toast.makeText(
                                context,
                                if (task.isSuccessful) "Name updated" else "Couldn't update. Try again.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    showName = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showName = false }) { Text("Cancel") } }
        )
    }

    if (showLogout) {
        AlertDialog(
            onDismissRequest = { showLogout = false },
            title = { Text("Log out?") },
            text = { Text("You'll need to sign in again to see your check-ins.") },
            confirmButton = {
                TextButton(onClick = { showLogout = false; onLogout() }) { Text("Log out") }
            },
            dismissButton = { TextButton(onClick = { showLogout = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = CareText)
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) { Column(content = content) }
}

@Composable
private fun SettingRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = CarePurple)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = CareText, fontWeight = FontWeight.Medium)
            Text(subtitle, color = CareMuted, fontSize = 13.sp)
        }
    }
}