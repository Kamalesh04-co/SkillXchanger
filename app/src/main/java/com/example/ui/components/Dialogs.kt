package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.SkillXchangerRepository
import com.example.model.*
import com.example.ui.ScreenSection
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun AddSkillDialog(
    isTeaching: Boolean,
    onDismiss: () -> Unit,
    onSkillAdded: (name: String, category: String, level: SkillLevel, isTeaching: Boolean, experienceYears: Int, description: String) -> Unit
) {
    var skillName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Design") }
    var selectedLevel by remember { mutableStateOf(SkillLevel.INTERMEDIATE) }
    var experienceYears by remember { mutableIntStateOf(2) }
    var description by remember { mutableStateOf("") }

    val categories = listOf("Design", "Programming", "Data Science", "Marketing", "Writing", "Media", "Languages", "Business")
    val popularPresets = if (isTeaching) {
        listOf("UI/UX Design", "Figma", "React", "Python", "SEO Strategy", "Public Speaking", "Canva", "Video Editing")
    } else {
        listOf("Python", "AI/ML", "JavaScript", "Graphic Design", "Data Analysis", "Spanish", "Copywriting", "Flutter")
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("add_skill_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isTeaching) "Add Skill I Can Teach" else "Add Skill I Want To Learn",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isTeaching) "Share your expertise with the community" else "Set your learning goals to find mentors",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                // Quick presets
                Text(
                    text = "Popular Skills (Tap to pick):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    popularPresets.take(4).forEach { preset ->
                        AssistChip(
                            onClick = { skillName = preset },
                            label = { Text(preset, fontSize = 11.sp) }
                        )
                    }
                }

                // Skill Name
                OutlinedTextField(
                    value = skillName,
                    onValueChange = { skillName = it },
                    label = { Text("Skill Name *") },
                    placeholder = { Text("e.g. Python, Graphic Design, Figma") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_skill_name"),
                    singleLine = true
                )

                // Category selector
                Text("Category:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.take(4).forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 11.sp) }
                        )
                    }
                }

                // Skill Level selector
                Text("Skill Level:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SkillLevel.entries.forEach { level ->
                        FilterChip(
                            selected = selectedLevel == level,
                            onClick = { selectedLevel = level },
                            label = { Text(level.displayName, fontSize = 11.sp) }
                        )
                    }
                }

                if (isTeaching) {
                    // Experience
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Years of Experience: $experienceYears yrs", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (experienceYears > 1) experienceYears-- }) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease")
                            }
                            Text("$experienceYears", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            IconButton(onClick = { experienceYears++ }) {
                                Icon(Icons.Default.Add, contentDescription = "Increase")
                            }
                        }
                    }
                }

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Brief Description / Topics covered") },
                    placeholder = { Text("What specific topics or tools can you cover or want to learn?") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            if (skillName.isNotBlank()) {
                                onSkillAdded(skillName.trim(), selectedCategory, selectedLevel, isTeaching, experienceYears, description)
                                onDismiss()
                            }
                        },
                        enabled = skillName.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_confirm_add_skill")
                    ) {
                        Text("Add Skill")
                    }
                }
            }
        }
    }
}

@Composable
fun ScheduleSessionDialog(
    partner: User?,
    allUsers: List<User>,
    currentUser: User,
    onDismiss: () -> Unit,
    onSessionScheduled: (partner: User, skillName: String, title: String, date: String, time: String, description: String, duration: Int) -> Unit
) {
    var selectedPartner by remember { mutableStateOf(partner ?: allUsers.firstOrNull { it.id != currentUser.id } ?: allUsers.first()) }
    var selectedSkill by remember { mutableStateOf(selectedPartner.skillsTeaching.firstOrNull()?.name ?: "Skill Exchange") }
    var title by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("Saturday, Aug 30") }
    var time by remember { mutableStateOf("06:00 PM") }
    var durationMinutes by remember { mutableIntStateOf(60) }
    var description by remember { mutableStateOf("") }

    val dateOptions = listOf("Today, 07:00 PM", "Tomorrow, 06:00 PM", "Saturday, 11:00 AM", "Saturday, 06:00 PM", "Sunday, 04:00 PM")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("schedule_session_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Schedule Learning Session",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Set up a 1-on-1 virtual peer exchange",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                // Partner display
                Text("Partner:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PrimaryIndigoLight, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    UserAvatar(
                        name = selectedPartner.name,
                        avatarColorHex = selectedPartner.avatarColorHex,
                        size = 36.dp
                    )
                    Column {
                        Text(
                            text = selectedPartner.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PrimaryIndigoDark
                        )
                        Text(
                            text = "${selectedPartner.location} • ${selectedPartner.rating} ★",
                            fontSize = 11.sp,
                            color = Slate600
                        )
                    }
                }

                // Skill Selection
                Text("Exchange Skill Topic:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                val skillChoices = (selectedPartner.skillsTeaching.map { it.name } + currentUser.skillsTeaching.map { it.name }).distinct()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    skillChoices.take(3).forEach { skill ->
                        FilterChip(
                            selected = selectedSkill == skill,
                            onClick = { selectedSkill = skill },
                            label = { Text(skill, fontSize = 11.sp) }
                        )
                    }
                }

                // Quick Date / Time Presets
                Text("Suggested Slots:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    dateOptions.take(3).forEach { slot ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (date == slot) PrimaryIndigo else Slate100,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val parts = slot.split(", ")
                                    date = parts[0]
                                    if (parts.size > 1) time = parts[1]
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = slot,
                                    color = if (date == slot) Color.White else Slate800,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                if (date == slot) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                // Custom Title
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Session Title") },
                    placeholder = { Text("e.g. $selectedSkill - Foundations & Live Hands-on") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Agenda / Prep Notes") },
                    placeholder = { Text("e.g. Install Python or open Figma file...") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val finalTitle = title.ifBlank { "$selectedSkill Peer Session" }
                            onSessionScheduled(selectedPartner, selectedSkill, finalTitle, date, time, description, durationMinutes)
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_confirm_schedule_session")
                    ) {
                        Text("Schedule")
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewDialog(
    targetUser: User,
    onDismiss: () -> Unit,
    onSubmitReview: (rating: Int, comment: String, skillExchanged: String) -> Unit
) {
    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }
    var skillExchanged by remember { mutableStateOf(targetUser.skillsTeaching.firstOrNull()?.name ?: "Skill Exchange") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("review_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Rate & Review Exchange",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "How was your learning experience with ${targetUser.name}?",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                // Star Rating
                InteractiveStarRatingPicker(
                    currentRating = rating,
                    onRatingChange = { rating = it }
                )
                Text(
                    text = when (rating) {
                        5 -> "Excellent! Highly recommended 🌟"
                        4 -> "Great session, very helpful 👍"
                        3 -> "Good, learned the basics 🙂"
                        2 -> "Fair experience"
                        else -> "Needs improvement"
                    },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )

                // Comment
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Write your experience...") },
                    placeholder = { Text("What did you learn? How was their teaching style?") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_review_comment"),
                    minLines = 3,
                    maxLines = 5
                )

                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val finalComment = comment.ifBlank { "Great peer exchange session! Learned a lot and had a productive exchange." }
                            onSubmitReview(rating, finalComment, skillExchanged)
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_submit_review")
                    ) {
                        Text("Submit Review")
                    }
                }
            }
        }
    }
}

@Composable
fun ExchangeRequestDialog(
    targetUser: User,
    currentUser: User,
    onDismiss: () -> Unit,
    onSendRequest: (offeredSkill: String, requestedSkill: String, message: String) -> Unit
) {
    var offeredSkill by remember { mutableStateOf(currentUser.skillsTeaching.firstOrNull()?.name ?: "Graphic Design") }
    var requestedSkill by remember { mutableStateOf(targetUser.skillsTeaching.firstOrNull()?.name ?: "Python") }
    var customMessage by remember {
        mutableStateOf("Hi ${targetUser.name}! I would love to exchange $offeredSkill for $requestedSkill with you on SkillXchanger.")
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("send_request_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Send Exchange Request",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Propose a mutual skill swap",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                // Synergy Graphic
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
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("YOU TEACH", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigo)
                            Text(offeredSkill, fontSize = 13.sp, fontWeight = FontWeight.Black, color = PrimaryIndigoDark)
                        }
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = null,
                            tint = AccentViolet,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("${targetUser.name.uppercase()} TEACHES", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentViolet)
                            Text(requestedSkill, fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color(0xFF581C87))
                        }
                    }
                }

                // Choose your offered skill
                Text("Select Skill You Will Teach:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    currentUser.skillsTeaching.forEach { skill ->
                        FilterChip(
                            selected = offeredSkill == skill.name,
                            onClick = {
                                offeredSkill = skill.name
                                customMessage = "Hi ${targetUser.name}! I would love to exchange ${skill.name} for $requestedSkill with you on SkillXchanger."
                            },
                            label = { Text(skill.name, fontSize = 11.sp) }
                        )
                    }
                }

                // Choose requested skill
                Text("Select Skill You Want To Learn:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    targetUser.skillsTeaching.forEach { skill ->
                        FilterChip(
                            selected = requestedSkill == skill.name,
                            onClick = {
                                requestedSkill = skill.name
                                customMessage = "Hi ${targetUser.name}! I would love to exchange $offeredSkill for ${skill.name} with you on SkillXchanger."
                            },
                            label = { Text(skill.name, fontSize = 11.sp) }
                        )
                    }
                }

                // Message
                OutlinedTextField(
                    value = customMessage,
                    onValueChange = { customMessage = it },
                    label = { Text("Personalized Note") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            onSendRequest(offeredSkill, requestedSkill, customMessage)
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_confirm_send_request")
                    ) {
                        Text("Send Request")
                    }
                }
            }
        }
    }
}

@Composable
fun AuthDialog(
    currentUser: User,
    allUsers: List<User>,
    onDismiss: () -> Unit,
    onSwitchUser: (userId: String) -> Unit,
    onRegister: (name: String, email: String, title: String, location: String, bio: String, teachSkill: String, teachLevel: SkillLevel, learnSkill: String, learnLevel: SkillLevel) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Quick Switch Demo Users, 1: Sign Up New User, 2: Login / Forgot Password

    // Sign Up Fields
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var teachSkill by remember { mutableStateOf("") }
    var teachLevel by remember { mutableStateOf(SkillLevel.INTERMEDIATE) }
    var learnSkill by remember { mutableStateOf("") }
    var learnLevel by remember { mutableStateOf(SkillLevel.BEGINNER) }

    // Login Fields
    var loginEmail by remember { mutableStateOf("priya@skillxchanger.io") }
    var loginPassword by remember { mutableStateOf("••••••••") }
    var forgotPasswordMessage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("auth_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SkillXchanger Account",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                // Tabs
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Demo Users", fontSize = 12.sp) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Sign Up", fontSize = 12.sp) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Login", fontSize = 12.sp) }
                    )
                }

                when (selectedTab) {
                    0 -> {
                        // Quick Switcher
                        Text(
                            text = "Select a demo persona to test bidirectional skill exchanges:",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            allUsers.forEach { user ->
                                val isSelected = user.id == currentUser.id
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) PrimaryIndigoLight else Slate50,
                                    border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryIndigo) else null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onSwitchUser(user.id)
                                            onDismiss()
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        UserAvatar(
                                            name = user.name,
                                            avatarColorHex = user.avatarColorHex,
                                            size = 40.dp,
                                            isOnline = user.isOnline
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(user.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                if (isSelected) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = PrimaryIndigo
                                                    ) {
                                                        Text("ACTIVE", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                                    }
                                                }
                                            }
                                            Text(user.title, fontSize = 11.sp, color = Slate600)
                                            Text("Teaches: ${user.skillsTeaching.joinToString { it.name }}", fontSize = 10.sp, color = PrimaryIndigoDark, fontWeight = FontWeight.Medium)
                                            Text("Wants to Learn: ${user.skillsLearning.joinToString { it.name }}", fontSize = 10.sp, color = AccentViolet, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        // Sign Up Full Flow
                        Text("Create Your SkillXchanger Profile", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name *") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email *") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password *") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = location,
                            onValueChange = { location = it },
                            label = { Text("Location (City, Country)") },
                            placeholder = { Text("e.g. San Francisco, USA") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it },
                            label = { Text("Short Bio") },
                            placeholder = { Text("Tell other members about yourself...") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Skills I Can Teach:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = teachSkill,
                            onValueChange = { teachSkill = it },
                            label = { Text("Skill Name (e.g. Graphic Design)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            SkillLevel.entries.forEach { lvl ->
                                FilterChip(
                                    selected = teachLevel == lvl,
                                    onClick = { teachLevel = lvl },
                                    label = { Text(lvl.displayName, fontSize = 10.sp) }
                                )
                            }
                        }

                        Text("Skills I Want To Learn:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = learnSkill,
                            onValueChange = { learnSkill = it },
                            label = { Text("Skill Name (e.g. Python)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            SkillLevel.entries.forEach { lvl ->
                                FilterChip(
                                    selected = learnLevel == lvl,
                                    onClick = { learnLevel = lvl },
                                    label = { Text(lvl.displayName, fontSize = 10.sp) }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (name.isNotBlank() && teachSkill.isNotBlank() && learnSkill.isNotBlank()) {
                                    onRegister(
                                        name.trim(),
                                        email.ifBlank { "$name@skillxchanger.io" },
                                        "Skill Exchange Member",
                                        location.ifBlank { "Remote" },
                                        bio.ifBlank { "Passionate about learning & sharing skills." },
                                        teachSkill.trim(),
                                        teachLevel,
                                        learnSkill.trim(),
                                        learnLevel
                                    )
                                    onDismiss()
                                }
                            },
                            enabled = name.isNotBlank() && teachSkill.isNotBlank() && learnSkill.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Create Account & Join")
                        }
                    }
                    2 -> {
                        // Login & Forgot Password
                        Text("Sign In to SkillXchanger", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = loginEmail,
                            onValueChange = { loginEmail = it },
                            label = { Text("Email Address") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = loginPassword,
                            onValueChange = { loginPassword = it },
                            label = { Text("Password") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (forgotPasswordMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = AccentEmerald.copy(alpha = 0.15f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = forgotPasswordMessage ?: "",
                                    color = AccentEmerald,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    forgotPasswordMessage = "Password reset instructions sent to $loginEmail."
                                }
                            ) {
                                Text("Forgot Password?", fontSize = 12.sp)
                            }
                        }

                        Button(
                            onClick = {
                                onSwitchUser("user_priya")
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Login")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GlobalSearchDialog(
    allUsers: List<User>,
    onDismiss: () -> Unit,
    onSelectUser: (User) -> Unit,
    onSelectSkill: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }

    val matchedUsers = remember(query, allUsers) {
        if (query.isBlank()) allUsers else allUsers.filter {
            it.name.contains(query, ignoreCase = true) ||
                    it.skillsTeaching.any { s -> s.name.contains(query, ignoreCase = true) } ||
                    it.skillsLearning.any { s -> s.name.contains(query, ignoreCase = true) }
        }
    }

    val matchedSkills = remember(query, allUsers) {
        val allSkills = allUsers.flatMap { it.skillsTeaching + it.skillsLearning }.map { it.name }.distinct()
        if (query.isBlank()) allSkills else allSkills.filter { it.contains(query, ignoreCase = true) }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Global Search", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search people, skills, topics...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 350.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text("Skills & Topics", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    items(matchedSkills.take(5)) { skill ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Slate100,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectSkill(skill)
                                    onDismiss()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.School, contentDescription = null, tint = PrimaryIndigo, modifier = Modifier.size(18.dp))
                                Text(skill, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Community Mentors", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    }
                    items(matchedUsers) { user ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Slate50,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectUser(user)
                                    onDismiss()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                UserAvatar(name = user.name, avatarColorHex = user.avatarColorHex, size = 34.dp)
                                Column {
                                    Text(user.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Teaches: ${user.skillsTeaching.joinToString { it.name }}", fontSize = 11.sp, color = PrimaryIndigo)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InteractiveMeetingDialog(
    session: LearningSession,
    onDismiss: () -> Unit,
    onCompleteAndReview: () -> Unit
) {
    var isMicOn by remember { mutableStateOf(true) }
    var isCameraOn by remember { mutableStateOf(true) }
    var isScreenSharing by remember { mutableStateOf(false) }
    var activeTab by remember { mutableIntStateOf(0) } // 0: Live Video/Screen, 1: Shared Code/Whiteboard, 2: Session Notes

    var sharedNotes by remember {
        mutableStateOf("• Session Goal: Master ${session.skillName}\n• Step 1: Core concepts and syntax walkthrough\n• Step 2: Live interactive problem solving\n• Step 3: Feedback & takeaways")
    }

    var codeSnippet by remember {
        mutableStateOf(
            if (session.skillName.contains("Python", ignoreCase = true)) {
                "# Python Peer Learning Scratchpad\ndef calculate_skill_match(teach_a, learn_b):\n    if teach_a == learn_b:\n        return '100% Perfect Match! 🚀'\n    return 'Exchange Synergy Found!'\n\nprint(calculate_skill_match('Python', 'Python'))"
            } else {
                "/* Design Principles Scratchpad */\n1. Contrast & Visual Weight\n2. 8pt Grid spacing discipline\n3. Harmonious Color Triads"
            }
        )
    }

    var sessionSeconds by remember { mutableIntStateOf(145) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            sessionSeconds++
        }
    }

    val minutes = sessionSeconds / 60
    val seconds = sessionSeconds % 60
    val timerFormatted = String.format("%02d:%02d", minutes, seconds)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(Slate950),
            color = Slate950
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                // Top Room Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = AccentRose
                            ) {
                                Box(modifier = Modifier.size(8.dp))
                            }
                            Text(
                                text = "LIVE: ${session.title}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        Text(
                            text = "With ${session.partnerName} • Duration: $timerFormatted",
                            color = Slate400,
                            fontSize = 12.sp
                        )
                    }

                    Button(
                        onClick = onCompleteAndReview,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald)
                    ) {
                        Text("Finish & Review", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Navigation tabs inside meeting room
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        label = { Text("Video & Screen") },
                        leadingIcon = { Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryIndigo,
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        label = { Text("Collaborative Code") },
                        leadingIcon = { Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryIndigo,
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = activeTab == 2,
                        onClick = { activeTab = 2 },
                        label = { Text("Live Notes") },
                        leadingIcon = { Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryIndigo,
                            selectedLabelColor = Color.White
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Content View
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Slate900)
                ) {
                    when (activeTab) {
                        0 -> {
                            // Video Stream Grid
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Partner Video Box
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Slate800, Slate900)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        UserAvatar(
                                            name = session.partnerName,
                                            avatarColorHex = session.partnerAvatarColorHex,
                                            size = 72.dp,
                                            isOnline = true
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "${session.partnerName} (Speaking)",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = "Teaching ${session.skillName}",
                                            color = AccentCyan,
                                            fontSize = 12.sp
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.Black.copy(alpha = 0.6f),
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Default.Mic, contentDescription = null, tint = AccentEmerald, modifier = Modifier.size(14.dp))
                                            Text(session.partnerName, color = Color.White, fontSize = 11.sp)
                                        }
                                    }
                                }

                                // My Video Box
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0xFF1E1B4B), Slate900)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isCameraOn) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            UserAvatar(
                                                name = "You",
                                                avatarColorHex = 0xFF4F46E5,
                                                size = 64.dp,
                                                isOnline = true
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("You (Active Participant)", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                        }
                                    } else {
                                        Text("Camera is off", color = Slate400, fontSize = 13.sp)
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.Black.copy(alpha = 0.6f),
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isMicOn) Icons.Default.Mic else Icons.Default.MicOff,
                                                contentDescription = null,
                                                tint = if (isMicOn) AccentEmerald else AccentRose,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text("You", color = Color.White, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                        1 -> {
                            // Collaborative Code Pad
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Shared Code Pad", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Surface(shape = RoundedCornerShape(6.dp), color = AccentEmerald.copy(alpha = 0.2f)) {
                                        Text("Sync Active", color = AccentEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = codeSnippet,
                                    onValueChange = { codeSnippet = it },
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Slate950, RoundedCornerShape(8.dp)),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color(0xFF38BDF8),
                                        unfocusedTextColor = Color(0xFF38BDF8),
                                        focusedContainerColor = Slate950,
                                        unfocusedContainerColor = Slate950
                                    ),
                                    textStyle = androidx.compose.ui.text.TextStyle(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        lineHeight = 18.sp
                                    )
                                )
                            }
                        }
                        2 -> {
                            // Live Shared Notes
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp)
                            ) {
                                Text("Interactive Shared Notes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = sharedNotes,
                                    onValueChange = { sharedNotes = it },
                                    modifier = Modifier.fillMaxSize(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedContainerColor = Slate950,
                                        unfocusedContainerColor = Slate950
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom Call Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Mic toggle
                    IconButton(
                        onClick = { isMicOn = !isMicOn },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isMicOn) Slate800 else AccentRose)
                    ) {
                        Icon(
                            imageVector = if (isMicOn) Icons.Default.Mic else Icons.Default.MicOff,
                            contentDescription = "Toggle Mic",
                            tint = Color.White
                        )
                    }

                    // Camera toggle
                    IconButton(
                        onClick = { isCameraOn = !isCameraOn },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isCameraOn) Slate800 else AccentRose)
                    ) {
                        Icon(
                            imageVector = if (isCameraOn) Icons.Default.Videocam else Icons.Default.VideocamOff,
                            contentDescription = "Toggle Camera",
                            tint = Color.White
                        )
                    }

                    // Screen Share toggle
                    IconButton(
                        onClick = { isScreenSharing = !isScreenSharing },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isScreenSharing) AccentCyan else Slate800)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ScreenShare,
                            contentDescription = "Share Screen",
                            tint = Color.White
                        )
                    }

                    // Hang up / Leave
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(AccentRose)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CallEnd,
                            contentDescription = "Leave Session",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}
