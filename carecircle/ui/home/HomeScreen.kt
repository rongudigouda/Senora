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
fun HomeScreen(userName: String, onLogout: () -> Unit) {
    var selected by remember { mutableIntStateOf(0) }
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
                        onClick = { selected = i },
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
                QuickAction("Schedule\nCheck-in", Icons.Default.DateRange, CarePurple, Modifier.weight(1f)) { }
                QuickAction("Log\nCheck-in", Icons.Default.CheckCircle, CareGreen, Modifier.weight(1f)) { }
            }

            Spacer(Modifier.height(22.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Recent Activity", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = CareText)
                Text("View All", color = CarePurple, modifier = Modifier.clickable { })
            }
            Spacer(Modifier.height(10.dp))
            ActivityRow(Icons.Default.CheckCircle, CareGreen, "Check-in completed", "2 days ago")
            Spacer(Modifier.height(8.dp))
            ActivityRow(Icons.Default.DateRange, CarePurple, "New check-in scheduled", "3 days ago")
        }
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