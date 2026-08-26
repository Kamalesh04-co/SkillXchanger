package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LearningSession
import com.example.model.User
import com.example.ui.components.UserAvatar
import com.example.ui.theme.*

@Composable
fun LearningSessionsScreen(
    currentUser: User,
    allUsers: List<User>,
    sessions: List<LearningSession>,
    onOpenScheduleDialog: () -> Unit,
    onJoinMeeting: (LearningSession) -> Unit,
    onCompleteSession: (String) -> Unit,
    onCancelSession: (String) -> Unit,
    onOpenReview: (User) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Upcoming, 1: Past / Completed

    val upcomingList = sessions.filter { !it.isCompleted }
    val completedList = sessions.filter { it.isCompleted }
    val displayList = if (selectedTab == 0) upcomingList else completedList

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("learning_sessions_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Banner
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = AccentViolet,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "1-on-1 Learning Sessions",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Collaborative virtual spaces for real-time skill transfer.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                Button(
                    onClick = onOpenScheduleDialog,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = AccentViolet),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Schedule", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Tab Row
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Upcoming (${upcomingList.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Completed (${completedList.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            )
        }

        if (displayList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EventAvailable,
                        contentDescription = null,
                        tint = Slate400,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = if (selectedTab == 0) "No upcoming sessions scheduled" else "No completed sessions yet",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    if (selectedTab == 0) {
                        Button(onClick = onOpenScheduleDialog) {
                            Text("Schedule a Session")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(displayList) { session ->
                    val partnerUser = allUsers.find { it.id == session.partnerId } ?: User(
                        id = session.partnerId,
                        name = session.partnerName,
                        email = "",
                        title = "Member",
                        location = "Remote",
                        bio = "",
                        avatarColorHex = session.partnerAvatarColorHex
                    )

                    DetailedSessionCard(
                        session = session,
                        partnerUser = partnerUser,
                        isUpcoming = selectedTab == 0,
                        onJoin = { onJoinMeeting(session) },
                        onComplete = { onCompleteSession(session.id) },
                        onCancel = { onCancelSession(session.id) },
                        onReview = { onOpenReview(partnerUser) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailedSessionCard(
    session: LearningSession,
    partnerUser: User,
    isUpcoming: Boolean,
    onJoin: () -> Unit,
    onComplete: () -> Unit,
    onCancel: () -> Unit,
    onReview: () -> Unit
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
            // Header: Date/Time Badge & Partner Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UserAvatar(name = session.partnerName, avatarColorHex = session.partnerAvatarColorHex, size = 42.dp)
                    Column {
                        Text(session.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Partner: ${session.partnerName} • Skill: ${session.skillName}", fontSize = 12.sp, color = PrimaryIndigo, fontWeight = FontWeight.Medium)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isUpcoming) PrimaryIndigoLight else AccentEmerald.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = if (isUpcoming) "${session.durationMinutes} min" else "COMPLETED",
                        color = if (isUpcoming) PrimaryIndigoDark else AccentEmerald,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Date & Time Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Slate100, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = PrimaryIndigo, modifier = Modifier.size(16.dp))
                    Text(session.date, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.AccessTime, contentDescription = null, tint = PrimaryIndigo, modifier = Modifier.size(16.dp))
                    Text(session.time, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }

            if (session.description.isNotBlank()) {
                Text(
                    text = session.description,
                    fontSize = 12.sp,
                    color = Slate600,
                    lineHeight = 16.sp
                )
            }

            // Buttons
            if (isUpcoming) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", fontSize = 12.sp)
                    }
                    Button(
                        onClick = onComplete,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald)
                    ) {
                        Text("Mark Done", fontSize = 12.sp)
                    }
                    Button(
                        onClick = onJoin,
                        modifier = Modifier.weight(1.3f),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Join Room", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onReview,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B))
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Rate & Review Exchange", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
