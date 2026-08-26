package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.model.*
import com.example.ui.*
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.SkillXchangerTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SkillXchangerTheme {
                SkillXchangerApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun SkillXchangerApp(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val currentSection by viewModel.currentSection.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val smartMatches by viewModel.smartMatches.collectAsState()
    val exchangeRequests by viewModel.exchangeRequests.collectAsState()
    val learningSessions by viewModel.learningSessions.collectAsState()
    val messagesMap by viewModel.messagesMap.collectAsState()
    val learningProgress by viewModel.learningProgress.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val unreadNotificationsCount by viewModel.unreadNotificationsCount.collectAsState()

    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedLevel by viewModel.selectedLevel.collectAsState()
    val minRating by viewModel.minRating.collectAsState()
    val filteredUsers by viewModel.filteredUsers.collectAsState()

    val activeChatUser by viewModel.activeChatUser.collectAsState()
    val viewingProfileUser by viewModel.viewingProfileUser.collectAsState()
    val activeMeetingSession by viewModel.activeMeetingSession.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Dialog States
    var showAddSkillDialog by remember { mutableStateOf(false) }
    var addSkillIsTeaching by remember { mutableStateOf(true) }

    var showScheduleDialog by remember { mutableStateOf(false) }
    var schedulePartner by remember { mutableStateOf<User?>(null) }

    var showReviewDialog by remember { mutableStateOf(false) }
    var reviewTargetUser by remember { mutableStateOf<User?>(null) }

    var showExchangeRequestDialog by remember { mutableStateOf(false) }
    var exchangeTargetUser by remember { mutableStateOf<User?>(null) }

    var showAuthDialog by remember { mutableStateOf(false) }
    var showGlobalSearchDialog by remember { mutableStateOf(false) }

    // Android Hardware / Gesture Back Handling
    BackHandler(enabled = currentSection != ScreenSection.LANDING || viewingProfileUser != null || activeChatUser != null) {
        if (activeMeetingSession != null) {
            viewModel.closeMeetingRoom()
        } else if (viewingProfileUser != null) {
            viewModel.clearViewingProfile()
        } else if (activeChatUser != null) {
            viewModel.closeChatDetail()
        } else if (currentSection != ScreenSection.LANDING) {
            viewModel.navigateTo(ScreenSection.LANDING)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("app_root_scaffold"),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SkillXchangerTopBar(
                currentSection = currentSection,
                unreadNotifications = unreadNotificationsCount,
                currentUser = currentUser,
                onNavigate = { viewModel.navigateTo(it) },
                onSearchClick = { showGlobalSearchDialog = true },
                onNotificationClick = { viewModel.navigateTo(ScreenSection.NOTIFICATIONS) },
                onProfileClick = { viewModel.openUserProfile(currentUser) },
                onAuthClick = { showAuthDialog = true }
            )
        },
        bottomBar = {
            if (activeMeetingSession == null) {
                SkillXchangerBottomNavigation(
                    currentSection = currentSection,
                    onNavigate = { viewModel.navigateTo(it) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Main Screen Content with Animated Transitions
            AnimatedContent(
                targetState = currentSection,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "ScreenTransition"
            ) { section ->
                when (section) {
                    ScreenSection.LANDING -> {
                        LandingScreen(
                            onNavigate = { viewModel.navigateTo(it) },
                            onOpenAddSkill = {
                                addSkillIsTeaching = true
                                showAddSkillDialog = true
                            },
                            onSkillClick = { skill ->
                                viewModel.setSearchQuery(skill)
                                viewModel.navigateTo(ScreenSection.FIND_SKILLS)
                            }
                        )
                    }
                    ScreenSection.DASHBOARD -> {
                        DashboardScreen(
                            currentUser = currentUser,
                            smartMatches = smartMatches,
                            exchangeRequests = exchangeRequests,
                            learningSessions = learningSessions,
                            messagesMap = messagesMap,
                            learningProgress = learningProgress,
                            allUsers = allUsers,
                            onNavigate = { viewModel.navigateTo(it) },
                            onOpenProfile = { viewModel.openUserProfile(it) },
                            onSendRequest = { user ->
                                exchangeTargetUser = user
                                showExchangeRequestDialog = true
                            },
                            onAcceptRequest = { reqId ->
                                viewModel.acceptExchangeRequest(reqId)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Exchange request accepted! Chat & session unlocked.")
                                }
                            },
                            onRejectRequest = { reqId ->
                                viewModel.rejectExchangeRequest(reqId)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Request declined.")
                                }
                            },
                            onOpenChat = { viewModel.openChatWith(it) },
                            onJoinSession = { viewModel.joinMeetingSession(it) },
                            onOpenAddSkill = { isTeaching ->
                                addSkillIsTeaching = isTeaching
                                showAddSkillDialog = true
                            }
                        )
                    }
                    ScreenSection.FIND_SKILLS -> {
                        FindSkillsScreen(
                            searchQuery = searchQuery,
                            onSearchQueryChange = { viewModel.setSearchQuery(it) },
                            selectedCategory = selectedCategory,
                            onSelectCategory = { viewModel.setSelectedCategory(it) },
                            selectedLevel = selectedLevel,
                            onSelectLevel = { viewModel.setSelectedLevel(it) },
                            minRating = minRating,
                            onSelectMinRating = { viewModel.setMinRating(it) },
                            filteredUsers = filteredUsers,
                            onViewProfile = { viewModel.openUserProfile(it) },
                            onSendRequest = { user ->
                                exchangeTargetUser = user
                                showExchangeRequestDialog = true
                            },
                            onOpenChat = { viewModel.openChatWith(it) }
                        )
                    }
                    ScreenSection.MY_SKILLS -> {
                        MySkillsScreen(
                            currentUser = currentUser,
                            onOpenAddSkill = { isTeaching ->
                                addSkillIsTeaching = isTeaching
                                showAddSkillDialog = true
                            },
                            onDeleteSkill = { skillId, isTeaching ->
                                viewModel.removeSkill(skillId, isTeaching)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Skill removed from portfolio.")
                                }
                            }
                        )
                    }
                    ScreenSection.MATCHES -> {
                        MatchesScreen(
                            smartMatches = smartMatches,
                            currentUser = currentUser,
                            onViewProfile = { viewModel.openUserProfile(it) },
                            onSendRequest = { user ->
                                exchangeTargetUser = user
                                showExchangeRequestDialog = true
                            }
                        )
                    }
                    ScreenSection.EXCHANGE_REQUESTS -> {
                        ExchangeRequestsScreen(
                            currentUser = currentUser,
                            allUsers = allUsers,
                            exchangeRequests = exchangeRequests,
                            onAcceptRequest = { reqId ->
                                viewModel.acceptExchangeRequest(reqId)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Exchange request accepted! Chat unlocked.")
                                }
                            },
                            onRejectRequest = { reqId ->
                                viewModel.rejectExchangeRequest(reqId)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Request declined.")
                                }
                            },
                            onCancelRequest = { reqId ->
                                viewModel.cancelExchangeRequest(reqId)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Request cancelled.")
                                }
                            },
                            onCompleteExchange = { reqId ->
                                viewModel.completeExchangeRequest(reqId)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Exchange marked as completed! You can now rate your partner.")
                                }
                            },
                            onOpenChat = { viewModel.openChatWith(it) },
                            onScheduleSession = { user ->
                                schedulePartner = user
                                showScheduleDialog = true
                            },
                            onOpenReview = { user ->
                                reviewTargetUser = user
                                showReviewDialog = true
                            },
                            onViewProfile = { viewModel.openUserProfile(it) }
                        )
                    }
                    ScreenSection.CHAT -> {
                        ChatScreen(
                            currentUser = currentUser,
                            allUsers = allUsers,
                            messagesMap = messagesMap,
                            activeChatUser = activeChatUser,
                            onSelectChatUser = { viewModel.openChatWith(it) },
                            onCloseChatDetail = { viewModel.closeChatDetail() },
                            onSendMessage = { viewModel.sendMessage(it) },
                            onScheduleSession = { user ->
                                schedulePartner = user
                                showScheduleDialog = true
                            },
                            onViewProfile = { viewModel.openUserProfile(it) }
                        )
                    }
                    ScreenSection.LEARNING_SESSIONS -> {
                        LearningSessionsScreen(
                            currentUser = currentUser,
                            allUsers = allUsers,
                            sessions = learningSessions,
                            onOpenScheduleDialog = {
                                schedulePartner = null
                                showScheduleDialog = true
                            },
                            onJoinMeeting = { viewModel.joinMeetingSession(it) },
                            onCompleteSession = { sessionId ->
                                viewModel.completeLearningSession(sessionId)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Session completed & progress updated!")
                                }
                            },
                            onCancelSession = { sessionId ->
                                viewModel.cancelLearningSession(sessionId)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Session cancelled.")
                                }
                            },
                            onOpenReview = { user ->
                                reviewTargetUser = user
                                showReviewDialog = true
                            }
                        )
                    }
                    ScreenSection.PROGRESS -> {
                        ProgressScreen(
                            currentUser = currentUser,
                            progressItems = learningProgress,
                            onLogHours = { skillId, hours ->
                                viewModel.logLearningHour(skillId, hours)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Logged $hours hour of learning!")
                                }
                            }
                        )
                    }
                    ScreenSection.PROFILE -> {
                        val profileUser = viewingProfileUser ?: currentUser
                        val reviews = viewModel.getReviewsForUser(profileUser.id)
                        ProfileScreen(
                            user = profileUser,
                            currentUser = currentUser,
                            reviews = reviews,
                            onBack = if (viewingProfileUser != null) { { viewModel.clearViewingProfile() } } else null,
                            onSendRequest = { user ->
                                exchangeTargetUser = user
                                showExchangeRequestDialog = true
                            },
                            onOpenChat = { viewModel.openChatWith(it) },
                            onOpenReviewDialog = { user ->
                                reviewTargetUser = user
                                showReviewDialog = true
                            },
                            onUpdateProfile = { name, title, location, bio, availability ->
                                viewModel.updateProfile(name, title, location, bio, availability)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Profile updated successfully!")
                                }
                            }
                        )
                    }
                    ScreenSection.NOTIFICATIONS -> {
                        NotificationsScreen(
                            notifications = notifications,
                            onMarkAllAsRead = { viewModel.markAllNotificationsRead() },
                            onClearAll = { viewModel.clearNotifications() },
                            onNotificationClick = { item ->
                                viewModel.markNotificationRead(item.id)
                                when (item.type) {
                                    NotificationType.MATCH -> viewModel.navigateTo(ScreenSection.MATCHES)
                                    NotificationType.REQUEST -> viewModel.navigateTo(ScreenSection.EXCHANGE_REQUESTS)
                                    NotificationType.ACCEPTED, NotificationType.MESSAGE -> viewModel.navigateTo(ScreenSection.CHAT)
                                    NotificationType.SESSION -> viewModel.navigateTo(ScreenSection.LEARNING_SESSIONS)
                                    NotificationType.REVIEW -> viewModel.navigateTo(ScreenSection.PROFILE)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Interactive Dialogs
    if (showAddSkillDialog) {
        AddSkillDialog(
            isTeaching = addSkillIsTeaching,
            onDismiss = { showAddSkillDialog = false },
            onSkillAdded = { name, category, level, isTeaching, experienceYears, description ->
                viewModel.addSkill(name, category, level, isTeaching, experienceYears, description)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Added '$name' to your skills portfolio!")
                }
            }
        )
    }

    if (showScheduleDialog) {
        ScheduleSessionDialog(
            partner = schedulePartner,
            allUsers = allUsers,
            currentUser = currentUser,
            onDismiss = { showScheduleDialog = false },
            onSessionScheduled = { partner, skillName, title, date, time, description, duration ->
                viewModel.scheduleSession(partner, skillName, title, date, time, description, duration)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Learning session scheduled with ${partner.name}!")
                }
            }
        )
    }

    if (showReviewDialog && reviewTargetUser != null) {
        ReviewDialog(
            targetUser = reviewTargetUser!!,
            onDismiss = { showReviewDialog = false },
            onSubmitReview = { rating, comment, skillExchanged ->
                viewModel.submitReview(reviewTargetUser!!.id, rating, comment, skillExchanged)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Review submitted! Thank you for supporting peer learning.")
                }
            }
        )
    }

    if (showExchangeRequestDialog && exchangeTargetUser != null) {
        ExchangeRequestDialog(
            targetUser = exchangeTargetUser!!,
            currentUser = currentUser,
            onDismiss = { showExchangeRequestDialog = false },
            onSendRequest = { offeredSkill, requestedSkill, message ->
                viewModel.sendExchangeRequest(exchangeTargetUser!!, offeredSkill, requestedSkill, message)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Exchange request sent to ${exchangeTargetUser!!.name}!")
                }
            }
        )
    }

    if (showAuthDialog) {
        AuthDialog(
            currentUser = currentUser,
            allUsers = allUsers,
            onDismiss = { showAuthDialog = false },
            onSwitchUser = { userId ->
                viewModel.switchUser(userId)
                coroutineScope.launch {
                    val user = allUsers.find { it.id == userId }
                    snackbarHostState.showSnackbar("Switched active persona to ${user?.name ?: "User"}")
                }
            },
            onRegister = { name, email, title, location, bio, teachSkill, teachLevel, learnSkill, learnLevel ->
                viewModel.registerUser(name, email, title, location, bio, teachSkill, teachLevel, learnSkill, learnLevel)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Welcome to SkillXchanger, $name!")
                }
            }
        )
    }

    if (showGlobalSearchDialog) {
        GlobalSearchDialog(
            allUsers = allUsers,
            onDismiss = { showGlobalSearchDialog = false },
            onSelectUser = { user ->
                viewModel.openUserProfile(user)
            },
            onSelectSkill = { skill ->
                viewModel.setSearchQuery(skill)
                viewModel.navigateTo(ScreenSection.FIND_SKILLS)
            }
        )
    }

    // Live Meeting Room Modal
    if (activeMeetingSession != null) {
        InteractiveMeetingDialog(
            session = activeMeetingSession!!,
            onDismiss = { viewModel.closeMeetingRoom() },
            onCompleteAndReview = {
                val currentPartnerId = activeMeetingSession!!.partnerId
                val currentSessionId = activeMeetingSession!!.id
                viewModel.completeLearningSession(currentSessionId)
                viewModel.closeMeetingRoom()
                val partner = allUsers.find { it.id == currentPartnerId }
                if (partner != null) {
                    reviewTargetUser = partner
                    showReviewDialog = true
                }
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Session completed!")
                }
            }
        )
    }
}
