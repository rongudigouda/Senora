package com.example.carecircle.ui.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carecircle.data.CareRepository
import com.example.carecircle.data.CheckIn
import com.example.carecircle.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val DAY = 24 * 60 * 60 * 1000L
private val Amber = Color(0xFFC2410C)

@Composable
fun ReportsScreen(onBack: () -> Unit) {
    val flow = remember { CareRepository.checkInsFlow() }
    val all by flow.collectAsState(initial = emptyList())

    val now = System.currentTimeMillis()
    val done = all.filter { it.status == "done" }
    val doneThisWeek = done.filter { it.completedAt >= now - 7 * DAY }
    val attention = doneThisWeek.count { it.mood == "attention" }
    val upcoming = all.count { it.status == "scheduled" && it.whenMillis >= now }
    val overdue = all.count { it.status == "scheduled" && it.whenMillis < now }

    // One entry per day for the last 7 days: (first letter of weekday, had a completed check-in)
    val week = (6 downTo 0).map { offset ->
        val start = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -offset)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val letter = SimpleDateFormat("EEE", Locale.getDefault()).format(Date(start)).take(1)
        letter to done.any { it.completedAt >= start && it.completedAt < start + DAY }
    }

    val history = all.sortedByDescending { if (it.status == "done") it.completedAt else it.whenMillis }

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
            Text("Reports", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CareText)
        }

        Spacer(Modifier.height(14.dp))
        Text("Last 7 days", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = CareText)
        Spacer(Modifier.height(10.dp))
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                week.forEach { (letter, hadCheckIn) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.size(36.dp).clip(CircleShape)
                                .background(if (hadCheckIn) CareGreen else CareLavender),
                            contentAlignment = Alignment.Center
                        ) {
                            if (hadCheckIn) Icon(Icons.Default.Check, "Checked in", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(letter, color = CareMuted, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Completed", doneThisWeek.size.toString(), CareGreen, Modifier.weight(1f))
            StatCard("Needs attention", attention.toString(), Amber, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Upcoming", upcoming.toString(), CarePurple, Modifier.weight(1f))
            StatCard("Overdue", overdue.toString(), if (overdue > 0) Color(0xFFB42318) else CareMuted, Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))
        Text("History", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = CareText)
        Spacer(Modifier.height(10.dp))
        if (history.isEmpty()) {
            Text("No check-ins yet. Schedule or log one from Home.", color = CareMuted)
        } else {
            history.forEach { c ->
                HistoryRow(c, now)
                Spacer(Modifier.height(8.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun StatCard(label: String, value: String, color: Color, modifier: Modifier) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CareLavender),
        modifier = modifier
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(value, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = color)
            Text(label, color = CareText)
        }
    }
}

@Composable
private fun HistoryRow(c: CheckIn, now: Long) {
    val isDone = c.status == "done"
    val isOverdue = !isDone && c.whenMillis < now
    val icon: ImageVector = when {
        isDone && c.mood == "attention" -> Icons.Default.Warning
        isDone -> Icons.Default.CheckCircle
        else -> Icons.Default.DateRange
    }
    val tint = when {
        isDone && c.mood == "attention" -> Amber
        isDone -> CareGreen
        isOverdue -> Color(0xFFB42318)
        else -> CarePurple
    }
    val title = when {
        isDone && c.mood == "attention" -> "Completed, needs attention"
        isDone -> "Completed, all good"
        isOverdue -> "Overdue"
        else -> "Scheduled"
    }
    val whenText = SimpleDateFormat("EEE, MMM d, h:mm a", Locale.getDefault())
        .format(Date(if (isDone) c.completedAt else c.whenMillis))
    val noteText = if (isDone) c.logNote else c.note

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Icon(icon, null, tint = tint)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Medium, color = CareText)
                Text(whenText, color = CareMuted, fontSize = 13.sp)
                if (noteText.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(noteText, color = CareText, fontSize = 14.sp)
                }
            }
        }
    }
}