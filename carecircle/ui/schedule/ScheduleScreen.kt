package com.example.carecircle.ui.schedule

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carecircle.data.CareRepository
import com.example.carecircle.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(onBack: () -> Unit, onScheduled: () -> Unit) {
    val context = LocalContext.current

    var dateMillis by remember { mutableStateOf<Long?>(null) }
    var hour by remember { mutableIntStateOf(10) }
    var minute by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf("") }
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val dateText = dateMillis?.let {
        SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
            .format(Date(it))
    } ?: "Choose a date"
    val timeText = String.format(
        Locale.getDefault(), "%d:%02d %s",
        if (hour % 12 == 0) 12 else hour % 12, minute, if (hour < 12) "AM" else "PM"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CareBg)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = CareText)
            }
            Text("Schedule Check-in", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CareText)
        }

        Spacer(Modifier.height(12.dp))
        Text("Choose a date and time for the wellness check-in.", color = CareMuted, fontSize = 16.sp)
        Spacer(Modifier.height(18.dp))

        PickerCard("Select Date", dateText, Icons.Default.DateRange) { showDate = true }
        Spacer(Modifier.height(14.dp))
        PickerCard("Select Time", timeText, Icons.Default.Schedule) { showTime = true }

        Spacer(Modifier.height(22.dp))
        Text("Add a Note (Optional)", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = CareText)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            placeholder = { Text("e.g., Check health, take medicine...") },
            minLines = 3,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CarePurple,
                cursorColor = CarePurple
            ),
            modifier = Modifier.fillMaxWidth()
        )

        error?.let {
            Spacer(Modifier.height(10.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(22.dp))
        Button(
            onClick = {
                val picked = dateMillis
                if (picked == null) {
                    error = "Please choose a date first."
                    return@Button
                }
                // The date picker returns UTC midnight, so rebuild the date in local time
                val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = picked }
                val local = Calendar.getInstance().apply {
                    clear()
                    set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH), hour, minute)
                }
                if (local.timeInMillis < System.currentTimeMillis()) {
                    error = "Choose a time in the future."
                    return@Button
                }
                error = null
                saving = true
                CareRepository.addCheckIn(local.timeInMillis, note.trim()) { ok ->
                    saving = false
                    if (ok) {
                        Toast.makeText(context, "Check-in scheduled for $dateText, $timeText", Toast.LENGTH_LONG).show()
                        onScheduled()
                    } else {
                        error = "Couldn't save. Check your connection and try again."
                    }
                }
            },
            enabled = !saving,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(27.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CarePurple)
        ) {
            if (saving) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Schedule Check-in", fontSize = 17.sp)
        }
    }

    if (showDate) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = { dateMillis = state.selectedDateMillis; showDate = false }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("Cancel") } }
        ) { DatePicker(state = state) }
    }

    if (showTime) {
        val state = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = false)
        AlertDialog(
            onDismissRequest = { showTime = false },
            confirmButton = {
                TextButton(onClick = { hour = state.hour; minute = state.minute; showTime = false }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showTime = false }) { Text("Cancel") } },
            text = { TimePicker(state = state) }
        )
    }
}

@Composable
private fun PickerCard(label: String, value: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CareLavender, RoundedCornerShape(16.dp))
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = CarePurple, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(label, color = CareMuted, fontSize = 14.sp)
                Text(value, color = CareText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Icon(Icons.Default.KeyboardArrowDown, null, tint = CareMuted)
        }
    }
}