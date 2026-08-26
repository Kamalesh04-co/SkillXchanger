package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.User
import com.example.ui.ScreenSection
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillXchangerTopBar(
    currentSection: ScreenSection,
    unreadNotifications: Int,
    currentUser: User,
    onNavigate: (ScreenSection) -> Unit,
    onSearchClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit,
    onAuthClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("app_top_bar"),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Brand Logo & Name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable { onNavigate(ScreenSection.LANDING) }
                    .testTag("brand_logo_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(PrimaryIndigo, AccentViolet, AccentCyan)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = "SkillXchanger Logo",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Skill",
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Xchanger",
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Text(
                        text = "Learn & Share Skills",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Action Icons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Global Search button
                IconButton(
                    onClick = onSearchClick,
                    modifier = Modifier.testTag("global_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Notification Bell with Badge
                IconButton(
                    onClick = onNotificationClick,
                    modifier = Modifier.testTag("notification_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadNotifications > 0) {
                                Badge(
                                    containerColor = AccentRose,
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = "$unreadNotifications",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (unreadNotifications > 0) Icons.Default.Notifications else Icons.Outlined.Notifications,
                            contentDescription = "Notifications",
                            tint = if (unreadNotifications > 0) PrimaryIndigo else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Demo User / Auth Switcher Badge
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PrimaryIndigoLight,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onAuthClick() }
                        .testTag("user_switcher_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(currentUser.avatarColorHex)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentUser.name.take(1),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = currentUser.name.split(" ").first(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryIndigoDark
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Switch User",
                            tint = PrimaryIndigoDark,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SkillXchangerBottomNavigation(
    currentSection: ScreenSection,
    onNavigate: (ScreenSection) -> Unit,
    modifier: Modifier = Modifier
) {
    var showMoreMenu by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .testTag("bottom_nav_bar"),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        shadowElevation = 8.dp
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets(0, 0, 0, 0)
        ) {
            NavigationBarItem(
                selected = currentSection == ScreenSection.LANDING,
                onClick = { onNavigate(ScreenSection.LANDING) },
                icon = {
                    Icon(
                        imageVector = if (currentSection == ScreenSection.LANDING) Icons.Filled.Home else Icons.Outlined.Home,
                        contentDescription = "Home"
                    )
                },
                label = { Text("Home", fontSize = 11.sp) },
                modifier = Modifier.testTag("nav_home")
            )

            NavigationBarItem(
                selected = currentSection == ScreenSection.DASHBOARD,
                onClick = { onNavigate(ScreenSection.DASHBOARD) },
                icon = {
                    Icon(
                        imageVector = if (currentSection == ScreenSection.DASHBOARD) Icons.Filled.Dashboard else Icons.Outlined.Dashboard,
                        contentDescription = "Dashboard"
                    )
                },
                label = { Text("Dashboard", fontSize = 11.sp) },
                modifier = Modifier.testTag("nav_dashboard")
            )

            NavigationBarItem(
                selected = currentSection == ScreenSection.FIND_SKILLS,
                onClick = { onNavigate(ScreenSection.FIND_SKILLS) },
                icon = {
                    Icon(
                        imageVector = if (currentSection == ScreenSection.FIND_SKILLS) Icons.Filled.Search else Icons.Outlined.Search,
                        contentDescription = "Find"
                    )
                },
                label = { Text("Find", fontSize = 11.sp) },
                modifier = Modifier.testTag("nav_find_skills")
            )

            NavigationBarItem(
                selected = currentSection == ScreenSection.MATCHES,
                onClick = { onNavigate(ScreenSection.MATCHES) },
                icon = {
                    Icon(
                        imageVector = if (currentSection == ScreenSection.MATCHES) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                        contentDescription = "Matches",
                        tint = if (currentSection == ScreenSection.MATCHES) AccentViolet else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                label = { Text("Matches", fontSize = 11.sp) },
                modifier = Modifier.testTag("nav_matches")
            )

            NavigationBarItem(
                selected = currentSection == ScreenSection.CHAT,
                onClick = { onNavigate(ScreenSection.CHAT) },
                icon = {
                    Icon(
                        imageVector = if (currentSection == ScreenSection.CHAT) Icons.AutoMirrored.Filled.Chat else Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Chat"
                    )
                },
                label = { Text("Chat", fontSize = 11.sp) },
                modifier = Modifier.testTag("nav_chat")
            )

            // More Options item for Requests, Sessions, Progress, Profile, My Skills
            NavigationBarItem(
                selected = currentSection in listOf(
                    ScreenSection.MY_SKILLS,
                    ScreenSection.EXCHANGE_REQUESTS,
                    ScreenSection.LEARNING_SESSIONS,
                    ScreenSection.PROGRESS,
                    ScreenSection.PROFILE
                ),
                onClick = { showMoreMenu = true },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "More Sections"
                    )
                },
                label = { Text("More", fontSize = 11.sp) },
                modifier = Modifier.testTag("nav_more_menu")
            )

            DropdownMenu(
                expanded = showMoreMenu,
                onDismissRequest = { showMoreMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("My Skills (Teach & Learn)") },
                    leadingIcon = { Icon(Icons.Default.School, contentDescription = null) },
                    onClick = {
                        showMoreMenu = false
                        onNavigate(ScreenSection.MY_SKILLS)
                    }
                )
                DropdownMenuItem(
                    text = { Text("Exchange Requests") },
                    leadingIcon = { Icon(Icons.Default.Handshake, contentDescription = null) },
                    onClick = {
                        showMoreMenu = false
                        onNavigate(ScreenSection.EXCHANGE_REQUESTS)
                    }
                )
                DropdownMenuItem(
                    text = { Text("Learning Sessions") },
                    leadingIcon = { Icon(Icons.Default.VideoCall, contentDescription = null) },
                    onClick = {
                        showMoreMenu = false
                        onNavigate(ScreenSection.LEARNING_SESSIONS)
                    }
                )
                DropdownMenuItem(
                    text = { Text("Learning Progress") },
                    leadingIcon = { Icon(Icons.Default.TrendingUp, contentDescription = null) },
                    onClick = {
                        showMoreMenu = false
                        onNavigate(ScreenSection.PROGRESS)
                    }
                )
                DropdownMenuItem(
                    text = { Text("My Profile & Reviews") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    onClick = {
                        showMoreMenu = false
                        onNavigate(ScreenSection.PROFILE)
                    }
                )
            }
        }
    }
}
