package com.example.carecircle.ui.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carecircle.data.CareRepository
import com.example.carecircle.data.Elder
import com.example.carecircle.ui.theme.*

@Composable
fun ProfileScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val elderFlow = remember { CareRepository.elderFlow() }
    val elder by elderFlow.collectAsState(initial = Elder())
    var showEdit by remember { mutableStateOf(false) }

    val members = listOf("P", "R")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CareBg)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = CareText)
            }
            Text(
                "Elder Profile",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = CareText,
                modifier = Modifier.weight(1f).padding(end = 48.dp),
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(16.dp))

        Box(Modifier.align(Alignment.CenterHorizontally)) {
            Box(
                Modifier.size(130.dp).clip(CircleShape).background(CareLavender),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, null, tint = CarePurple, modifier = Modifier.size(80.dp))
            }
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = {
                    Toast.makeText(context, "Photo upload comes later", Toast.LENGTH_SHORT).show()
                }) {
                    Icon(Icons.Default.Edit, "Change photo", tint = CarePurple, modifier = Modifier.size(20.dp))
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            elder.name,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = CareText,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(16.dp))
        InfoRow(Icons.Default.Cake, "Age: ${elder.age}")
        InfoRow(Icons.Default.LocationOn, "Lives Alone")
        InfoRow(Icons.Default.Phone, if (elder.phone.isBlank()) "Contact: not added yet" else "Contact: ${elder.phone}")

        Spacer(Modifier.height(14.dp))
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CareLavender),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(CarePurple),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.Add, null, tint = Color.White) }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Health Notes", fontWeight = FontWeight.Bold, color = CareText, fontSize = 17.sp)
                    Text(if (elder.notes.isBlank()) "No notes yet." else elder.notes, color = CareMuted)
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = CareMuted)
            }
        }

        Spacer(Modifier.height(22.dp))
        Text("Care Circle Members", fontWeight = FontWeight.Bold, color = CareText, fontSize = 17.sp)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            members.forEach { initial ->
                Box(
                    Modifier.size(56.dp).clip(CircleShape).background(CareLavender),
                    contentAlignment = Alignment.Center
                ) { Text(initial, fontWeight = FontWeight.Bold, color = CarePurple, fontSize = 20.sp) }
            }
            Box(
                Modifier.size(56.dp).clip(CircleShape).background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = {
                    Toast.makeText(context, "Invite members comes later", Toast.LENGTH_SHORT).show()
                }) { Icon(Icons.Default.Add, "Add member", tint = CarePurple) }
            }
        }

        Spacer(Modifier.height(26.dp))
        OutlinedButton(
            onClick = { showEdit = true },
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Icon(Icons.Default.Edit, null, tint = CarePurple)
            Spacer(Modifier.width(8.dp))
            Text("Edit Profile", color = CareText, fontSize = 16.sp)
        }
    }

    if (showEdit) {
        var eName by remember { mutableStateOf(elder.name) }
        var eAge by remember { mutableStateOf(elder.age) }
        var ePhone by remember { mutableStateOf(elder.phone) }
        var eNotes by remember { mutableStateOf(elder.notes) }

        AlertDialog(
            onDismissRequest = { showEdit = false },
            title = { Text("Edit Profile") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(eName, { eName = it }, label = { Text("Name") }, singleLine = true)
                    OutlinedTextField(eAge, { eAge = it.filter { c -> c.isDigit() }.take(3) }, label = { Text("Age") }, singleLine = true)
                    OutlinedTextField(ePhone, { ePhone = it }, label = { Text("Contact number") }, singleLine = true)
                    OutlinedTextField(eNotes, { eNotes = it }, label = { Text("Health notes") }, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (eName.isNotBlank()) {
                        CareRepository.saveElder(
                            Elder(eName.trim(), eAge, ePhone.trim(), eNotes.trim())
                        ) { ok ->
                            Toast.makeText(
                                context,
                                if (ok) "Profile saved" else "Couldn't save. Try again.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    showEdit = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEdit = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun InfoRow(icon: ImageVector, text: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = CarePurple, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(14.dp))
        Text(text, color = CareText, fontSize = 17.sp)
    }
}