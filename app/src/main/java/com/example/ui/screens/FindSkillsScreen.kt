package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun FindSkillsScreen(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    selectedLevel: SkillLevel?,
    onSelectLevel: (SkillLevel?) -> Unit,
    minRating: Double,
    onSelectMinRating: (Double) -> Unit,
    filteredUsers: List<User>,
    onViewProfile: (User) -> Unit,
    onSendRequest: (User) -> Unit,
    onOpenChat: (User) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = listOf("All", "Programming", "Design", "Data Science", "Marketing", "Media", "Writing", "Languages")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("find_skills_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Search Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search skill e.g. Python, Figma, Canva, Java...") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear")
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_skills_input"),
            singleLine = true
        )

        // Categories Bar
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat, fontSize = 12.sp) }
                )
            }
        }

        // Skill Level Filter Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = selectedLevel == null,
                onClick = { onSelectLevel(null) },
                label = { Text("Any Level", fontSize = 11.sp) }
            )
            SkillLevel.entries.forEach { lvl ->
                FilterChip(
                    selected = selectedLevel == lvl,
                    onClick = { onSelectLevel(if (selectedLevel == lvl) null else lvl) },
                    label = { Text(lvl.displayName, fontSize = 11.sp) }
                )
            }
        }

        // Header with count
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${filteredUsers.size} Mentors Available",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (searchQuery.isNotBlank() || selectedCategory != "All" || selectedLevel != null) {
                TextButton(
                    onClick = {
                        onSearchQueryChange("")
                        onSelectCategory("All")
                        onSelectLevel(null)
                    }
                ) {
                    Text("Reset Filters", fontSize = 12.sp)
                }
            }
        }

        // User Results List
        if (filteredUsers.isEmpty()) {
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
                        imageVector = Icons.Default.SearchOff,
                        contentDescription = null,
                        tint = Slate400,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "No mentors found for \"$searchQuery\"",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Slate600
                    )
                    Text(
                        text = "Try adjusting your search keywords or clearing filters.",
                        fontSize = 12.sp,
                        color = Slate500
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredUsers) { user ->
                    MentorCard(
                        user = user,
                        onViewProfile = { onViewProfile(user) },
                        onSendRequest = { onSendRequest(user) },
                        onOpenChat = { onOpenChat(user) }
                    )
                }
            }
        }
    }
}

@Composable
fun MentorCard(
    user: User,
    onViewProfile: () -> Unit,
    onSendRequest: () -> Unit,
    onOpenChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("mentor_card_${user.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Row: Avatar, Name, Rating, Location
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
                        name = user.name,
                        avatarColorHex = user.avatarColorHex,
                        size = 46.dp,
                        isOnline = user.isOnline
                    )
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(user.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = PrimaryIndigoLight
                            ) {
                                Text(
                                    text = "${user.rating} ★",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryIndigoDark,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(user.title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${user.location} • ${user.availability}", fontSize = 11.sp, color = Slate500)
                    }
                }

                IconButton(
                    onClick = onOpenChat,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PrimaryIndigoLight)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = "Message",
                        tint = PrimaryIndigo,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Bio snippet
            Text(
                text = user.bio,
                fontSize = 12.sp,
                color = Slate600,
                lineHeight = 16.sp,
                maxLines = 2
            )

            // Skills Section
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Can Teach:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigo)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    user.skillsTeaching.forEach { skill ->
                        SkillBadge(skillName = skill.name, level = skill.level, isTeaching = true)
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                Text("Wants to Learn:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentViolet)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    user.skillsLearning.forEach { skill ->
                        SkillBadge(skillName = skill.name, level = skill.level, isTeaching = false)
                    }
                }
            }

            // Action Buttons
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
                    Text("Send Request", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
