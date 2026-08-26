package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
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
import com.example.model.Review
import com.example.model.User
import com.example.ui.components.SkillBadge
import com.example.ui.components.StarRatingBar
import com.example.ui.components.UserAvatar
import com.example.ui.theme.*

@Composable
fun ProfileScreen(
    user: User,
    currentUser: User,
    reviews: List<Review>,
    onBack: (() -> Unit)?,
    onSendRequest: (User) -> Unit,
    onOpenChat: (User) -> Unit,
    onOpenReviewDialog: (User) -> Unit,
    onUpdateProfile: (name: String, title: String, location: String, bio: String, availability: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isMe = user.id == currentUser.id
    var showEditProfileDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("profile_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Bar if navigating from another screen
        if (onBack != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Member Profile", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                UserAvatar(
                                    name = user.name,
                                    avatarColorHex = user.avatarColorHex,
                                    size = 56.dp,
                                    isOnline = user.isOnline
                                )
                                Column {
                                    Text(
                                        text = user.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = user.title,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${user.location} • ${user.availability}",
                                        fontSize = 11.sp,
                                        color = Slate500
                                    )
                                }
                            }

                            if (isMe) {
                                OutlinedButton(
                                    onClick = { showEditProfileDialog = true },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit", fontSize = 11.sp)
                                }
                            }
                        }

                        // Rating & Stats Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(PrimaryIndigoLight, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                                    Text("${user.rating}", fontWeight = FontWeight.Black, fontSize = 15.sp, color = PrimaryIndigoDark)
                                }
                                Text("${user.reviewCount} Reviews", fontSize = 10.sp, color = Slate600)
                            }
                            Box(modifier = Modifier.size(1.dp, 24.dp).background(PrimaryIndigo.copy(alpha = 0.2f)))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${user.completedExchanges}", fontWeight = FontWeight.Black, fontSize = 15.sp, color = PrimaryIndigoDark)
                                Text("Exchanges Done", fontSize = 10.sp, color = Slate600)
                            }
                            Box(modifier = Modifier.size(1.dp, 24.dp).background(PrimaryIndigo.copy(alpha = 0.2f)))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${user.learningHours}h", fontWeight = FontWeight.Black, fontSize = 15.sp, color = PrimaryIndigoDark)
                                Text("Learning Hours", fontSize = 10.sp, color = Slate600)
                            }
                        }

                        // Bio
                        Text(
                            text = user.bio,
                            fontSize = 13.sp,
                            color = Slate700,
                            lineHeight = 18.sp
                        )

                        // If viewing other user -> Send Request / Chat actions
                        if (!isMe) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onOpenChat(user) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Message", fontSize = 12.sp)
                                }
                                Button(
                                    onClick = { onSendRequest(user) },
                                    modifier = Modifier.weight(1.3f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Handshake, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Propose Exchange", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Skills I Can Teach
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Skills ${if (isMe) "I" else user.name} Can Teach", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigo)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            user.skillsTeaching.forEach { skill ->
                                SkillBadge(skillName = skill.name, level = skill.level, isTeaching = true)
                            }
                        }
                    }
                }
            }

            // Skills I Want To Learn
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Skills ${if (isMe) "I Want" else user.name + " Wants"} To Learn", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = AccentViolet)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            user.skillsLearning.forEach { skill ->
                                SkillBadge(skillName = skill.name, level = skill.level, isTeaching = false)
                            }
                        }
                    }
                }
            }

            // Community Reviews Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Verified Reviews (${reviews.size})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    if (!isMe) {
                        TextButton(onClick = { onOpenReviewDialog(user) }) {
                            Icon(Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Write Review")
                        }
                    }
                }
            }

            items(reviews) { rev ->
                ReviewItemCard(review = rev)
            }
        }
    }

    if (showEditProfileDialog) {
        var editName by remember { mutableStateOf(user.name) }
        var editTitle by remember { mutableStateOf(user.title) }
        var editLocation by remember { mutableStateOf(user.location) }
        var editBio by remember { mutableStateOf(user.bio) }
        var editAvailability by remember { mutableStateOf(user.availability) }

        androidx.compose.ui.window.Dialog(onDismissRequest = { showEditProfileDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Edit Profile", fontSize = 18.sp, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text("Professional Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editLocation,
                        onValueChange = { editLocation = it },
                        label = { Text("Location") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editAvailability,
                        onValueChange = { editAvailability = it },
                        label = { Text("Availability (e.g. Weekends, 10 hrs/week)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editBio,
                        onValueChange = { editBio = it },
                        label = { Text("Bio") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showEditProfileDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                onUpdateProfile(editName, editTitle, editLocation, editBio, editAvailability)
                                showEditProfileDialog = false
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save Changes")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewItemCard(review: Review) {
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UserAvatar(name = review.authorName, avatarColorHex = review.authorAvatarColorHex, size = 36.dp)
                    Column {
                        Text(review.authorName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(review.date, fontSize = 10.sp, color = Slate400)
                    }
                }

                StarRatingBar(rating = review.rating.toDouble())
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = PrimaryIndigoLight
            ) {
                Text(
                    text = "Skill Exchanged: ${review.skillExchanged}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryIndigoDark,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Text(
                text = review.comment,
                fontSize = 12.sp,
                color = Slate700,
                lineHeight = 16.sp
            )
        }
    }
}
