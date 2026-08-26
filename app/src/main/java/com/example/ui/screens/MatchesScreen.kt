package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.SwapHoriz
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
import com.example.model.SkillMatch
import com.example.model.User
import com.example.ui.components.MatchScoreBadge
import com.example.ui.components.UserAvatar
import com.example.ui.theme.*

@Composable
fun MatchesScreen(
    smartMatches: List<SkillMatch>,
    currentUser: User,
    onViewProfile: (User) -> Unit,
    onSendRequest: (User) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("matches_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Smart Matching Header Banner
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
                            listOf(Color(0xFF4338CA), Color(0xFF7C3AED), Color(0xFF0891B2))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFFDE047), modifier = Modifier.size(24.dp))
                        Text(
                            text = "AI Smart Skill Matcher",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "We analyzed your teaching skills against community learning goals to find complementary synergy pairs.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Section Title
        Text(
            text = "High Synergy Matches (${smartMatches.size})",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Matches Feed
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(smartMatches) { match ->
                DetailedMatchCard(
                    match = match,
                    onViewProfile = { onViewProfile(match.otherUser) },
                    onStartExchange = { onSendRequest(match.otherUser) }
                )
            }
        }
    }
}

@Composable
private fun DetailedMatchCard(
    match: SkillMatch,
    onViewProfile: () -> Unit,
    onStartExchange: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row: User Info & Match Pill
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
                        name = match.otherUser.name,
                        avatarColorHex = match.otherUser.avatarColorHex,
                        size = 48.dp,
                        isOnline = match.otherUser.isOnline
                    )
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = match.otherUser.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (match.isPerfectMatch) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = AccentEmerald.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "PERFECT FIT",
                                        color = AccentEmerald,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = match.otherUser.title,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${match.otherUser.location} • ${match.otherUser.rating} ★ (${match.otherUser.completedExchanges} exchanges)",
                            fontSize = 11.sp,
                            color = Slate500
                        )
                    }
                }

                MatchScoreBadge(score = match.matchPercentage, isPerfect = match.isPerfectMatch)
            }

            // Skill Exchange Graphic Box
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PrimaryIndigoLight,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("THEY TEACH YOU", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigo)
                        Text(match.theyTeach, fontSize = 14.sp, fontWeight = FontWeight.Black, color = PrimaryIndigoDark)
                    }
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = null,
                        tint = AccentViolet,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text("YOU TEACH THEM", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentViolet)
                        Text(match.youTeach, fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFF581C87))
                    }
                }
            }

            // Synergy Explanation
            Text(
                text = "“You can teach ${match.youTeach} to ${match.otherUser.name}, and ${match.otherUser.name} can teach ${match.theyTeach} to you.”",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 18.sp
            )

            // Match Reasons Checklist
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                match.matchReasons.forEach { reason ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = AccentEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = reason,
                            fontSize = 11.sp,
                            color = Slate600
                        )
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onViewProfile,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("View Profile", fontSize = 13.sp)
                }
                Button(
                    onClick = onStartExchange,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Start Exchange", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
