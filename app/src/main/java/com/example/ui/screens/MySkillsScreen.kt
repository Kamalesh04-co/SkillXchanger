package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.model.SkillItem
import com.example.model.SkillLevel
import com.example.model.User
import com.example.ui.components.SkillBadge
import com.example.ui.theme.*

@Composable
fun MySkillsScreen(
    currentUser: User,
    onOpenAddSkill: (isTeaching: Boolean) -> Unit,
    onDeleteSkill: (skillId: String, isTeaching: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Skills I Teach, 1: Skills I Want to Learn

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("my_skills_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Banner Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = PrimaryIndigo,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "My Skills Portfolio",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Exchange what you know to learn what you desire.",
                        fontSize = 12.sp,
                        color = PrimaryIndigoLight
                    )
                }

                Button(
                    onClick = { onOpenAddSkill(selectedTab == 0) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = PrimaryIndigoDark),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Skill", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Tab Row
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Skills I Teach (${currentUser.skillsTeaching.size})", fontWeight = FontWeight.Bold)
                    }
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Skills I Learn (${currentUser.skillsLearning.size})", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // Skill list
        val currentList = if (selectedTab == 0) currentUser.skillsTeaching else currentUser.skillsLearning

        if (currentList.isEmpty()) {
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
                        imageVector = if (selectedTab == 0) Icons.Default.School else Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = Slate400,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = if (selectedTab == 0) "No teaching skills listed yet" else "No learning goals added yet",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Button(onClick = { onOpenAddSkill(selectedTab == 0) }) {
                        Text("Add Your First Skill")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(currentList) { skill ->
                    MySkillCard(
                        skill = skill,
                        isTeaching = selectedTab == 0,
                        onDelete = { onDeleteSkill(skill.id, selectedTab == 0) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MySkillCard(
    skill: SkillItem,
    isTeaching: Boolean,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = skill.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    SkillBadge(skillName = skill.category, level = skill.level, isTeaching = isTeaching)
                }

                if (isTeaching && skill.experienceYears > 0) {
                    Text(
                        text = "${skill.experienceYears} years of practical experience",
                        fontSize = 12.sp,
                        color = PrimaryIndigo,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (skill.description.isNotBlank()) {
                    Text(
                        text = skill.description,
                        fontSize = 12.sp,
                        color = Slate600,
                        lineHeight = 16.sp
                    )
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Slate100)
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete",
                    tint = StatusRejected,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
