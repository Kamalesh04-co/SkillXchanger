package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import com.example.model.*
import com.example.ui.ScreenSection
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    currentUser: User,
    smartMatches: List<SkillMatch>,
    exchangeRequests: List<ExchangeRequest>,
    learningSessions: List<LearningSession>,
    messagesMap: Map<String, List<ChatMessage>>,
    learningProgress: List<LearningProgressItem>,
    allUsers: List<User>,
    onNavigate: (ScreenSection) -> Unit,
    onOpenProfile: (User) -> Unit,
    onSendRequest: (User) -> Unit,
    onAcceptRequest: (String) -> Unit,
    onRejectRequest: (String) -> Unit,
    onOpenChat: (User) -> Unit,
    onJoinSession: (LearningSession) -> Unit,
    onOpenAddSkill: (isTeaching: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val pendingRequests = exchangeRequests.filter { it.status == RequestStatus.PENDING && it.receiverId == currentUser.id }
    val upcomingSessions = learningSessions.filter { !it.isCompleted }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("dashboard_screen"),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Welcome Header & Quick Stats
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        UserAvatar(
                            name = currentUser.name,
                            avatarColorHex = currentUser.avatarColorHex,
                            size = 48.dp,
                            isOnline = true
                        )
                        Column {
                            Text(
                                text = "Welcome back, ${currentUser.name} 👋",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = currentUser.title,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PrimaryIndigoLight
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                            Text(
                                text = "${currentUser.rating}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = PrimaryIndigoDark
                            )
                        }
                    }
                }

                // Profile Completion Indicator
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Profile Completion", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Slate600)
                        Text("92%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigo)
                    }
                    LinearProgressIndicator(
                        progress = { 0.92f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = PrimaryIndigo,
                        trackColor = PrimaryIndigoLight
                    )
                }

                // Metric Badges (Completed Exchanges, Learning Hours, Teaching Skills)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DashboardMetricPill(
                        label = "Exchanges",
                        value = "${currentUser.completedExchanges}",
                        icon = Icons.Default.Handshake,
                        color = AccentEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardMetricPill(
                        label = "Hours Learned",
                        value = "${currentUser.learningHours}h",
                        icon = Icons.Default.AccessTime,
                        color = AccentViolet,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardMetricPill(
                        label = "Reviews",
                        value = "${currentUser.reviewCount}",
                        icon = Icons.Default.RateReview,
                        color = AccentAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Skills Quick Overview (Skills I Teach & Skills I Want To Learn)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("My Skills Hub", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { onNavigate(ScreenSection.MY_SKILLS) }) {
                        Text("Manage All")
                    }
                }

                // Skills I Teach
                Text("Skills I Teach:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PrimaryIndigo)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    currentUser.skillsTeaching.forEach { skill ->
                        SkillBadge(skillName = skill.name, level = skill.level, isTeaching = true)
                    }
                    IconButton(
                        onClick = { onOpenAddSkill(true) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Default.AddCircle, contentDescription = "Add Skill", tint = PrimaryIndigo)
                    }
                }

                // Skills I Want To Learn
                Text("Skills I Want To Learn:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AccentViolet)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    currentUser.skillsLearning.forEach { skill ->
                        SkillBadge(skillName = skill.name, level = skill.level, isTeaching = false)
                    }
                    IconButton(
                        onClick = { onOpenAddSkill(false) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Default.AddCircle, contentDescription = "Add Goal", tint = AccentViolet)
                    }
                }
            }
        }

        // Suggested Matches
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AccentViolet, modifier = Modifier.size(20.dp))
                    Text("Suggested Matches", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = { onNavigate(ScreenSection.MATCHES) }) {
                    Text("See All Matches")
                }
            }

            smartMatches.take(2).forEach { match ->
                MatchCard(
                    match = match,
                    onViewProfile = { onOpenProfile(match.otherUser) },
                    onSendRequest = { onSendRequest(match.otherUser) }
                )
            }
        }

        // Pending Exchange Requests
        if (pendingRequests.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pending Requests (${pendingRequests.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { onNavigate(ScreenSection.EXCHANGE_REQUESTS) }) {
                        Text("View Requests")
                    }
                }

                pendingRequests.forEach { req ->
                    PendingRequestCard(
                        request = req,
                        onAccept = { onAcceptRequest(req.id) },
                        onReject = { onRejectRequest(req.id) },
                        onViewProfile = {
                            val user = allUsers.find { it.id == req.senderId }
                            if (user != null) onOpenProfile(user)
                        }
                    )
                }
            }
        }

        // Upcoming Learning Sessions
        if (upcomingSessions.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Upcoming Sessions", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { onNavigate(ScreenSection.LEARNING_SESSIONS) }) {
                        Text("All Sessions")
                    }
                }

                upcomingSessions.take(2).forEach { session ->
                    SessionCard(
                        session = session,
                        onJoin = { onJoinSession(session) }
                    )
                }
            }
        }

        // Learning Progress Snapshot
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Learning Progress", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                TextButton(onClick = { onNavigate(ScreenSection.PROGRESS) }) {
                    Text("Detailed View")
                }
            }

            learningProgress.forEach { prog ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(prog.skillName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${prog.progressPercentage}% Completed", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigo)
                        }
                        LinearProgressIndicator(
                            progress = { prog.progressPercentage / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = PrimaryIndigo
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${prog.currentLevel.displayName} → ${prog.targetLevel.displayName}", fontSize = 11.sp, color = Slate500)
                            Text("${prog.sessionsCompleted} Sessions • ${prog.learningHours}h", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Slate600)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardMetricPill(
    label: String,
    value: String,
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
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontWeight = FontWeight.Black, fontSize = 15.sp, color = color)
            Text(label, fontSize = 10.sp, color = Slate600, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun MatchCard(
    match: SkillMatch,
    onViewProfile: () -> Unit,
    onSendRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("match_card_${match.otherUser.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header: Avatar, Name, Location & Match Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UserAvatar(
                        name = match.otherUser.name,
                        avatarColorHex = match.otherUser.avatarColorHex,
                        size = 44.dp,
                        isOnline = match.otherUser.isOnline
                    )
                    Column {
                        Text(
                            text = match.otherUser.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${match.otherUser.location} • ${match.otherUser.rating} ★",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                MatchScoreBadge(score = match.matchPercentage, isPerfect = match.isPerfectMatch)
            }

            // Skill Swap Box
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = PrimaryIndigoLight,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("CAN TEACH YOU", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigo)
                        Text(match.theyTeach, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigoDark)
                    }
                    Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = AccentViolet, modifier = Modifier.size(20.dp))
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text("WANTS YOUR", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = AccentViolet)
                        Text(match.youTeach, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF581C87))
                    }
                }
            }

            // Synergy Explanation
            Text(
                text = "“You can teach ${match.youTeach} to ${match.otherUser.name}, and ${match.otherUser.name} can teach ${match.theyTeach} to you.”",
                fontSize = 12.sp,
                color = Slate600,
                lineHeight = 16.sp
            )

            // Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onViewProfile,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("View Profile", fontSize = 12.sp)
                }
                Button(
                    onClick = onSendRequest,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Start Exchange", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PendingRequestCard(
    request: ExchangeRequest,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onViewProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UserAvatar(name = request.senderName, avatarColorHex = request.senderAvatarColorHex, size = 36.dp)
                    Column {
                        Text(request.senderName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(request.timestamp, fontSize = 11.sp, color = Slate500)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = StatusPending.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = request.status.label,
                        color = StatusPending,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "${request.senderName} wants to exchange ${request.offeredSkill} ↔ ${request.requestedSkill} with you.",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (request.message.isNotBlank()) {
                Text(
                    text = "\"${request.message}\"",
                    fontSize = 12.sp,
                    color = Slate600,
                    lineHeight = 16.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onReject,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejected)
                ) {
                    Text("Reject", fontSize = 12.sp)
                }
                Button(
                    onClick = onAccept,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald)
                ) {
                    Text("Accept", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SessionCard(
    session: LearningSession,
    onJoin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PrimaryIndigoLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Videocam, contentDescription = null, tint = PrimaryIndigo, modifier = Modifier.size(24.dp))
                }
                Column {
                    Text(session.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("${session.date} • ${session.time}", fontSize = 12.sp, color = PrimaryIndigo, fontWeight = FontWeight.Medium)
                    Text("With ${session.partnerName} (${session.skillName})", fontSize = 11.sp, color = Slate500)
                }
            }

            Button(
                onClick = onJoin,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
            ) {
                Text("Join", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
