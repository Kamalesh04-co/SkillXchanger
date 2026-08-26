package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LearningProgressItem
import com.example.model.User
import com.example.ui.theme.*

@Composable
fun ProgressScreen(
    currentUser: User,
    progressItems: List<LearningProgressItem>,
    onLogHours: (skillId: String, hours: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalHours = progressItems.sumOf { it.learningHours }
    val totalSessions = progressItems.sumOf { it.sessionsCompleted }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("progress_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Progress Metrics Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.Transparent,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF0D9488), Color(0xFF0284C7), Color(0xFF4F46E5))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Your Skill Journey & Growth",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("$totalHours Hours", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color.White)
                            Text("Total Time Invested", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                        }
                        Column {
                            Text("$totalSessions", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color.White)
                            Text("Sessions Completed", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                        }
                        Column {
                            Text("${progressItems.size}", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color.White)
                            Text("Active Skills", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                        }
                    }
                }
            }
        }

        // Section Title
        Text(
            text = "Active Skill Tracks (${progressItems.size})",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Progress List
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(progressItems) { item ->
                DetailedProgressCard(
                    item = item,
                    onLogHour = { onLogHours(item.id, 1) }
                )
            }

            item {
                // Achievement Badges Section
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Earned Badges", fontSize = 14.sp, fontWeight = FontWeight.Bold)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AchievementBadge(name = "First Swap", icon = Icons.Default.Handshake, color = AccentEmerald, modifier = Modifier.weight(1f))
                            AchievementBadge(name = "10+ Hours", icon = Icons.Default.AccessTime, color = AccentCyan, modifier = Modifier.weight(1f))
                            AchievementBadge(name = "Top Mentor", icon = Icons.Default.Star, color = Color(0xFFF59E0B), modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailedProgressCard(
    item: LearningProgressItem,
    onLogHour: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(item.skillName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Peer Learning Track", fontSize = 12.sp, color = PrimaryIndigo)
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PrimaryIndigoLight
                ) {
                    Text(
                        text = "${item.progressPercentage}% Completed",
                        color = PrimaryIndigoDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { item.progressPercentage / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = PrimaryIndigo,
                    trackColor = PrimaryIndigoLight
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${item.currentLevel.displayName} Level", fontSize = 11.sp, color = Slate500)
                    Text("Goal: ${item.targetLevel.displayName}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentViolet)
                }
            }

            // Metrics
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Slate100, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${item.sessionsCompleted} Sessions • ${item.learningHours} Hours Logged", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                TextButton(onClick = onLogHour) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("+1 Hour", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (item.notes.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Slate100,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.notes,
                        fontSize = 11.sp,
                        color = Slate700,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AchievementBadge(
    name: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.1f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Text(name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}
