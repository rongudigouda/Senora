package com.example.carecircle.ui.home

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carecircle.ui.theme.*

@Composable
fun HomeScreen(userName: String, onLogout: () -> Unit, onSchedule: () -> Unit, onProfile: () -> Unit) {    var selected by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "Home" to Icons.Default.Home,
        "Schedule" to Icons.Default.DateRange,
        "Reports" to Icons.Default.BarChart,
        "Settings" to Icons.Default.Settings
    )

    Scaffold(
        containerColor = CareBg,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                tabs.forEachIndexed { i, tab ->
                    NavigationBarItem(
                        selected = selected == i,
                        onClick = { if (i == 1) onSchedule() else selected = i },
                        icon = { Icon(tab.second, tab.first) },
                        label = { Text(tab.first) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CarePurple,
                            selectedTextColor = CarePurple,
                            indicatorColor = CareLavender
                        )
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Hello, $userName! 👋", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = CareText)
                    Text("Let's keep Grandma healthy!", color = CareMuted)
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
                        Text("Grandma Lakshmi", fontWeight = FontWeight.Bold, color = CareText)
                        Text("● All Good!", color = CareGreen, fontWeight = FontWeight.Bold)
                        Text("Last check-in: 2 days ago", color = CareMuted, fontSize = 13.sp)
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
                        Text("Tomorrow, 10:00 AM", fontWeight = FontWeight.Bold, color = CareText)
                    }
                    Icon(Icons.Default.DateRange, null, tint = CareGreen)
                }
            }

            Spacer(Modifier.height(22.dp))
            Text("Quick Actions", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = CareText)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                QuickAction("Schedule\nCheck-in", Icons.Default.DateRange, CarePurple, Modifier.weight(1f)) { onSchedule() }
                QuickAction("Log\nCheck-in", Icons.Default.CheckCircle, CareGreen, Modifier.weight(1f)) { }
            }

        }
    }
}

@Composable
private fun QuickAction(
    title: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = modifier
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            }
            Text(title, fontWeight = FontWeight.Bold, color = CareText, fontSize = 15.sp)
        }
    }
}