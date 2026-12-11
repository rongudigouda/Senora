package com.example.carecircle.ui.home

import com.example.carecircle.ui.common.dial
import android.text.format.DateUtils
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carecircle.data.CareRepository
import com.example.carecircle.data.Elder
import com.example.carecircle.notifications.ReminderSetup
import com.example.carecircle.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private fun formatWhen(millis: Long): String {
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = millis }
    val tomorrow = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
    val time = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(millis))
    fun sameDay(a: Calendar, b: Calendar) =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    return when {
        sameDay(then, now) -> "Today, $time"
        sameDay(then, tomorrow) -> "Tomorrow, $time"
        else -> SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(millis)) + ", $time"
    }
}

private fun relative(millis: Long): String =
    DateUtils.getRelativeTimeSpanString(millis, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString()

@Composable
fun HomeScreen(
    userName: String,
    onLogout: () -> Unit,
    onSchedule: () -> Unit,
    onProfile: () -> Unit,
    onReports: () -> Unit
) {
    val context = LocalContext.current
    val elderFlow = remember { CareRepository.elderFlow() }
    val checkInsFlow = remember { CareRepository.checkInsFlow() }
    val elder by elderFlow.collectAsState(initial = Elder())
    val checkIns by checkInsFlow.collectAsState(initial = emptyList())
    val elderName = elder.name.ifBlank { "your loved one" }
    ReminderSetup(checkIns, elderName)

    var showLog by remember { mutableStateOf(false) }
    var mood by remember { mutableStateOf("good") }
    var logNote by remember { mutableStateOf("") }

    val now = System.currentTimeMillis()
    val nextCheckIn = checkIns.firstOrNull { it.status == "scheduled" }
    val dueNow = checkIns.firstOrNull { it.status == "scheduled" && it.whenMillis <= now }
    val lastDone = checkIns.filter { it.status == "done" }.maxByOrNull { it.completedAt }
    val recent = checkIns
        .sortedByDescending { if (it.status == "done") it.completedAt else it.createdAt }
        .take(3)

    val (statusText, statusColor) = when (lastDone?.mood) {
        null -> "No check-ins yet" to CareMuted
        "attention" -> "● Needs attention" to Color(0xFFC2410C)
        else -> "● All Good!" to CareGreen
    }
    val lastText = if (lastDone == null) "Tap Log Check-in below" else "Last check-in: ${relative(lastDone.completedAt)}"
    val nextText = nextCheckIn?.let { (if (it.whenMillis <= now) "Due now · " else "") + formatWhen(it.whenMillis) }
        ?: "Nothing scheduled"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CareBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Hello, $userName! 👋", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = CareText)
                Text("Let's keep $elderName healthy!", color = CareMuted)
            }
            IconButton(onClick = { }) { Icon(Icons.Default.Notifications, "Notifications", tint = CareText) }
            IconButton(onClick = onLogout) { Icon(Icons.AutoMirrored.Filled.ExitToApp, "Log out", tint = CareText) }
        }

        Spacer(Modifier.height(20.dp))

        Card(
            onClick = onProfile,
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CareLavender),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(56.dp).clip(CircleShape).background(Color.White),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.Person, null, tint = CarePurple, modifier = Modifier.size(32.dp)) }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(elder.name.ifBlank { "Add your loved one" }, fontWeight = FontWeight.Bold, color = CareText)
                    Text(statusText, color = statusColor, fontWeight = FontWeight.Bold)
                    Text(lastText, color = CareMuted, fontSize = 13.sp)
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = CareMuted)
            }
        }

        Spacer(Modifier.height(14.dp))

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CareGreenBg),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Favorite, null, tint = CareGreen, modifier = Modifier.size(40.dp))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Next Check-in", color = CareText)
                    Text(nextText, fontWeight = FontWeight.Bold, color = CareText)
                }
                Icon(Icons.Default.DateRange, null, tint = CareGreen)
            }
        }

        Spacer(Modifier.height(22.dp))
        Text("Emergency", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = CareText)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            EmergencyButton(
                "Call\n${elder.name.substringBefore(" ").ifBlank { "loved one" }}",
                Icons.Default.Phone, CarePurple, Modifier.weight(1f)
            ) { dial(context, elder.phone) }
            EmergencyButton(
                "Call\n${elder.emergencyName.substringBefore(" ").ifBlank { "contact" }}",
                Icons.Default.ContactPhone, CareGreen, Modifier.weight(1f)
            ) { dial(context, elder.emergencyPhone) }
            EmergencyButton(
                "Emergency\n112",
                Icons.Default.LocalHospital, Color(0xFFB42318), Modifier.weight(1f)
            ) { dial(context, "112") }
        }
        Spacer(Modifier.height(22.dp))
        Text("Quick Actions", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = CareText)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            QuickAction("Schedule\nCheck-in", Icons.Default.DateRange, CarePurple, Modifier.weight(1f)) { onSchedule() }
            QuickAction("Log\nCheck-in", Icons.Default.CheckCircle, CareGreen, Modifier.weight(1f)) { showLog = true }
        }

        Spacer(Modifier.height(22.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Recent Activity", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = CareText)
            Text("View All", color = CarePurple, modifier = Modifier.clickable { onReports() })
        }
        Spacer(Modifier.height(10.dp))
        if (recent.isEmpty()) {
            Text("No activity yet. Schedule or log a check-in to get started.", color = CareMuted)
        } else {
            recent.forEach { c ->
                if (c.status == "done") {
                    ActivityRow(Icons.Default.CheckCircle, CareGreen, "Check-in completed", relative(c.completedAt))
                } else {
                    ActivityRow(Icons.Default.DateRange, CarePurple, "New check-in scheduled", relative(c.createdAt))
                }
                Spacer(Modifier.height(8.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    if (showLog) {
        AlertDialog(
            onDismissRequest = { showLog = false },
            title = { Text("Log Check-in") },
            text = {
                Column {
                    Text("How is $elderName doing?")
                    Spacer(Modifier.height(8.dp))
                    MoodOption("All good", mood == "good") { mood = "good" }
                    MoodOption("Needs attention", mood == "attention") { mood = "attention" }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = logNote,
                        onValueChange = { logNote = it },
                        label = { Text("Note (optional)") },
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    CareRepository.logCheckIn(mood, logNote.trim(), dueNow?.id) { ok ->
                        Toast.makeText(
                            context,
                            if (ok) "Check-in logged" else "Couldn't save. Try again.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    showLog = false
                    logNote = ""
                    mood = "good"
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showLog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun MoodOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(label)
    }
}

@Composable
private fun QuickAction(label: String, icon: ImageVector, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CareLavender),
        modifier = modifier
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(34.dp))
            Spacer(Modifier.height(8.dp))
            Text(label, color = CareText, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun ActivityRow(icon: ImageVector, tint: Color, title: String, time: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = tint)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Medium, color = CareText)
                Text(time, color = CareMuted, fontSize = 13.sp)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = CareMuted)
        }
    }
}
@Composable
private fun EmergencyButton(label: String, icon: ImageVector, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = tint.copy(alpha = 0.12f)),
        modifier = modifier
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(6.dp))
            Text(
                label,
                color = CareText,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}