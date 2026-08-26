package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SkillXchangerRepository
import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ScreenSection(val title: String, val route: String) {
    LANDING("Home", "landing"),
    DASHBOARD("Dashboard", "dashboard"),
    FIND_SKILLS("Find Skills", "find_skills"),
    MY_SKILLS("My Skills", "my_skills"),
    MATCHES("Smart Matches", "matches"),
    EXCHANGE_REQUESTS("Requests", "requests"),
    CHAT("Chat", "chat"),
    LEARNING_SESSIONS("Sessions", "sessions"),
    PROGRESS("Progress", "progress"),
    PROFILE("Profile", "profile"),
    NOTIFICATIONS("Notifications", "notifications")
}

class MainViewModel : ViewModel() {
    val repository = SkillXchangerRepository

    val currentUser: StateFlow<User> = repository.currentUser
    val allUsers: StateFlow<List<User>> = repository.allUsers
    val exchangeRequests: StateFlow<List<ExchangeRequest>> = repository.exchangeRequests
    val messagesMap: StateFlow<Map<String, List<ChatMessage>>> = repository.messages
    val learningSessions: StateFlow<List<LearningSession>> = repository.learningSessions
    val reviews: StateFlow<List<Review>> = repository.reviews
    val learningProgress: StateFlow<List<LearningProgressItem>> = repository.learningProgress
    val notifications: StateFlow<List<NotificationItem>> = repository.notifications

    private val _currentSection = MutableStateFlow(ScreenSection.LANDING)
    val currentSection: StateFlow<ScreenSection> = _currentSection.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedLevel = MutableStateFlow<SkillLevel?>(null)
    val selectedLevel: StateFlow<SkillLevel?> = _selectedLevel.asStateFlow()

    private val _minRating = MutableStateFlow(0.0)
    val minRating: StateFlow<Double> = _minRating.asStateFlow()

    private val _activeChatUser = MutableStateFlow<User?>(null)
    val activeChatUser: StateFlow<User?> = _activeChatUser.asStateFlow()

    private val _viewingProfileUser = MutableStateFlow<User?>(null)
    val viewingProfileUser: StateFlow<User?> = _viewingProfileUser.asStateFlow()

    private val _activeMeetingSession = MutableStateFlow<LearningSession?>(null)
    val activeMeetingSession: StateFlow<LearningSession?> = _activeMeetingSession.asStateFlow()

    // Smart matches reactive flow
    val smartMatches: StateFlow<List<SkillMatch>> = combine(currentUser, allUsers) { _, _ ->
        repository.getSmartMatches()
    }.stateIn(viewModelScope, SharingStarted.Lazily, repository.getSmartMatches())

    // Filtered users for Find Skills
    val filteredUsers: StateFlow<List<User>> = combine(
        allUsers,
        currentUser,
        searchQuery,
        selectedCategory,
        selectedLevel
    ) { users, current, query, category, level ->
        val minR = minRating.value
        users.filter { user ->
            if (user.id == current.id) return@filter false

            val matchesQuery = query.isBlank() ||
                    user.name.contains(query, ignoreCase = true) ||
                    user.location.contains(query, ignoreCase = true) ||
                    user.skillsTeaching.any { it.name.contains(query, ignoreCase = true) } ||
                    user.skillsLearning.any { it.name.contains(query, ignoreCase = true) }

            val matchesCategory = category == "All" ||
                    user.skillsTeaching.any { it.category.equals(category, ignoreCase = true) }

            val matchesLevel = level == null ||
                    user.skillsTeaching.any { it.level == level }

            val matchesRating = user.rating >= minR

            matchesQuery && matchesCategory && matchesLevel && matchesRating
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val unreadNotificationsCount: StateFlow<Int> = combine(notifications) { notifs ->
        notifs[0].count { !it.isRead }
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0)

    fun navigateTo(section: ScreenSection) {
        _currentSection.value = section
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSelectedLevel(level: SkillLevel?) {
        _selectedLevel.value = level
    }

    fun setMinRating(rating: Double) {
        _minRating.value = rating
    }

    fun openChatWith(user: User) {
        _activeChatUser.value = user
        _currentSection.value = ScreenSection.CHAT
    }

    fun closeChatDetail() {
        _activeChatUser.value = null
    }

    fun openUserProfile(user: User) {
        _viewingProfileUser.value = user
        _currentSection.value = ScreenSection.PROFILE
    }

    fun clearViewingProfile() {
        _viewingProfileUser.value = null
    }

    fun joinMeetingSession(session: LearningSession) {
        _activeMeetingSession.value = session
    }

    fun closeMeetingRoom() {
        _activeMeetingSession.value = null
    }

    fun addSkill(name: String, category: String, level: SkillLevel, isTeaching: Boolean, experienceYears: Int, description: String) {
        repository.addSkill(name, category, level, isTeaching, experienceYears, description)
    }

    fun removeSkill(skillId: String, isTeaching: Boolean) {
        repository.deleteSkill(skillId, isTeaching)
    }

    fun sendExchangeRequest(receiverUser: User, offeredSkill: String, requestedSkill: String, message: String) {
        repository.sendExchangeRequest(receiverUser, offeredSkill, requestedSkill, message)
    }

    fun acceptExchangeRequest(requestId: String) {
        repository.acceptRequest(requestId)
    }

    fun rejectExchangeRequest(requestId: String) {
        repository.rejectRequest(requestId)
    }

    fun cancelExchangeRequest(requestId: String) {
        repository.cancelRequest(requestId)
    }

    fun completeExchangeRequest(requestId: String) {
        repository.completeExchange(requestId)
    }

    fun sendMessage(text: String) {
        val partner = _activeChatUser.value ?: return
        repository.sendMessage(partner.id, text)
    }

    fun scheduleSession(partner: User, skillName: String, title: String, date: String, time: String, description: String, duration: Int) {
        repository.scheduleSession(partner, skillName, title, date, time, description, duration)
    }

    fun completeLearningSession(sessionId: String) {
        repository.completeSession(sessionId)
    }

    fun cancelLearningSession(sessionId: String) {
        repository.cancelSession(sessionId)
    }

    fun submitReview(targetUserId: String, rating: Int, comment: String, skillExchanged: String) {
        repository.addReview(targetUserId, rating, comment, skillExchanged)
    }

    fun logLearningHour(skillId: String, hours: Int) {
        repository.updateProgressItem(skillId, hours, 10, "")
    }

    fun getReviewsForUser(userId: String): List<Review> {
        return reviews.value.filter { it.targetUserId == userId }
    }

    fun updateProfile(name: String, title: String, location: String, bio: String, availability: String) {
        repository.updateProfile(name, title, location, bio, availability)
    }

    fun switchUser(userId: String) {
        repository.switchUser(userId)
        _activeChatUser.value = null
        _viewingProfileUser.value = null
    }

    fun registerUser(name: String, email: String, title: String, location: String, bio: String, teachSkill: String, teachLevel: SkillLevel, learnSkill: String, learnLevel: SkillLevel) {
        repository.registerNewUser(name, email, title, location, bio, teachSkill, teachLevel, learnSkill, learnLevel)
        _activeChatUser.value = null
        _viewingProfileUser.value = null
    }

    fun markAllNotificationsRead() {
        repository.markNotificationsRead()
    }

    fun clearNotifications() {
        repository.clearNotifications()
    }

    fun markNotificationRead(notifId: String) {
        repository.markNotificationsRead()
    }
}
