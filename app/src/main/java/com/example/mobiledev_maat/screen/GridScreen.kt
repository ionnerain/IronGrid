package com.example.mobiledev_maat.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobiledev_maat.ui.theme.Accent
import com.example.mobiledev_maat.ui.theme.DarkGreen
import com.example.mobiledev_maat.viewmodel.DayLogViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun GridScreen(
    viewModel: DayLogViewModel,
    onDayClick: (LocalDate) -> Unit,
    onRecoveryClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onLogout: () -> Unit
) {
    val logs by viewModel.logs.collectAsState()
    val currentMonth by viewModel.currentMonth.collectAsState()
    val today = LocalDate.now()
    val days = remember(currentMonth) { buildMonthDays(currentMonth) }

    val fabInteraction = remember { MutableInteractionSource() }
    val fabPressed by fabInteraction.collectIsPressedAsState()
    val fabScale by animateFloatAsState(if (fabPressed) 0.9f else 1f)

    Box(Modifier.fillMaxSize().background(Color(0xFF121212))) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 20.dp).padding(top = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("IronGrid", fontSize = 32.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text("Track your lifts. Know what to train.", fontSize = 13.sp, color = Color.LightGray, modifier = Modifier.padding(top = 4.dp))
                }
                IconButton(onClick = onLogout) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout", tint = Color.White)
                }
            }

            Spacer(Modifier.height(24.dp))

            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.horizontalGradient(listOf(Accent, DarkGreen)))
                    .clickable { onRecoveryClick() }
                    .padding(20.dp)
            ) {
                Text("TODAY'S RECOMMENDATION", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black.copy(alpha = 0.6f), letterSpacing = 1.2.sp)
                Spacer(Modifier.height(8.dp))
                Text(viewModel.recommendedMessage(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }

            Spacer(Modifier.height(16.dp))

            Row(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF1E1E1E))
                    .border(1.dp, Color.DarkGray.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    .clickable { onRecoveryClick() }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(Accent.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = Accent)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text("Recovery Dashboard", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("See which muscles are ready", color = Color.LightGray, fontSize = 13.sp)
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
            }

            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF1E1E1E))
                    .border(1.dp, Color.DarkGray.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    .clickable { onHistoryClick() }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = null, tint = Color.White)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text("Workout History", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("See all your past sessions", color = Color.LightGray, fontSize = 13.sp)
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
            }

            Spacer(Modifier.height(24.dp))

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Row {
                    TextButton(onClick = { viewModel.previousMonth() }) { Text("<", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Accent) }
                    TextButton(onClick = { viewModel.nextMonth() }) { Text(">", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Accent) }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(Modifier.fillMaxWidth()) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                    Text(it, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, color = Color.LightGray, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(days) { date ->
                    if (date == null) {
                        Box(Modifier.aspectRatio(1f))
                    } else {
                        val log = logs[date.toString()]
                        val isToday = date == today
                        val bgColor = when {
                            log != null -> Accent
                            date.isBefore(today) -> Color(0xFF3A2226)
                            else -> Color(0xFF1E1E1E)
                        }
                        val textColor = when {
                            log != null -> Color.Black
                            isToday -> Accent
                            else -> Color.LightGray
                        }

                        Box(
                            Modifier.aspectRatio(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(bgColor)
                                .border(
                                    width = if (isToday) 2.dp else 1.dp,
                                    color = if (isToday) Accent else Color.DarkGray.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onDayClick(date) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                date.dayOfMonth.toString(),
                                color = textColor, fontSize = 15.sp,
                                fontWeight = if (log != null || isToday) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(100.dp))
        }

        FloatingActionButton(
            onClick = { onDayClick(today) },
            containerColor = Color.White,
            contentColor = Color(0xFF121212),
            interactionSource = fabInteraction,
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp).scale(fabScale).size(64.dp),
            shape = CircleShape
        ) {
            Icon(Icons.Default.Add, contentDescription = "Log today", modifier = Modifier.size(32.dp))
        }
    }
}

private fun buildMonthDays(month: YearMonth): List<LocalDate?> {
    val firstDay = month.atDay(1)
    val daysInMonth = month.lengthOfMonth()
    val offset = firstDay.dayOfWeek.value % 7
    val list = mutableListOf<LocalDate?>()
    repeat(offset) { list.add(null) }
    for (day in 1..daysInMonth) list.add(month.atDay(day))
    return list
}