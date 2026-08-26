package com.example.model

enum class SkillLevel(val displayName: String, val levelNumber: Int) {
    BEGINNER("Beginner", 1),
    INTERMEDIATE("Intermediate", 2),
    ADVANCED("Advanced", 3),
    EXPERT("Expert", 4)
}

enum class RequestStatus(val label: String) {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    REJECTED("Rejected"),
    COMPLETED("Completed")
}

enum class NotificationType {
    MATCH,
    REQUEST,
    ACCEPTED,
    MESSAGE,
    SESSION,
    REVIEW
}

data class SkillItem(
    val id: String,
    val name: String,
    val category: String,
    val level: SkillLevel,
    val isTeaching: Boolean,
    val experienceYears: Int = 1,
    val description: String = ""
)

data class User(
    val id: String,
    val name: String,
    val email: String,
    val location: String,
    val bio: String,
    val title: String,
    val avatarColorHex: Long = 0xFF4F46E5,
    val skillsTeaching: List<SkillItem> = emptyList(),
    val skillsLearning: List<SkillItem> = emptyList(),
    val rating: Double = 5.0,
    val reviewCount: Int = 0,
    val completedExchanges: Int = 0,
    val learningHours: Int = 0,
    val availability: String = "Weekends & Evenings",
    val isOnline: Boolean = true
)

data class SkillMatch(
    val id: String,
    val otherUser: User,
    val youTeach: String,
    val theyTeach: String,
    val matchPercentage: Int,
    val matchReasons: List<String>,
    val isPerfectMatch: Boolean = true
)

data class ExchangeRequest(
    val id: String,
    val senderId: String,
    val senderName: String,
    val senderAvatarColorHex: Long,
    val receiverId: String,
    val receiverName: String,
    val receiverAvatarColorHex: Long,
    val offeredSkill: String,
    val requestedSkill: String,
    val status: RequestStatus,
    val message: String,
    val timestamp: String
)

data class ChatMessage(
    val id: String,
    val conversationId: String,
    val senderId: String,
    val text: String,
    val timestamp: String,
    val isRead: Boolean = true
)

data class Conversation(
    val id: String,
    val otherUser: User,
    val lastMessage: String,
    val lastTimestamp: String,
    val unreadCount: Int = 0
)

data class LearningSession(
    val id: String,
    val title: String,
    val skillName: String,
    val partnerId: String,
    val partnerName: String,
    val partnerAvatarColorHex: Long,
    val date: String,
    val time: String,
    val description: String,
    val isCompleted: Boolean = false,
    val durationMinutes: Int = 60,
    val notes: String = ""
)

data class Review(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorAvatarColorHex: Long,
    val targetUserId: String,
    val rating: Int,
    val comment: String,
    val skillExchanged: String,
    val date: String
)

data class LearningProgressItem(
    val id: String,
    val skillName: String,
    val currentLevel: SkillLevel,
    val targetLevel: SkillLevel,
    val progressPercentage: Int,
    val sessionsCompleted: Int,
    val learningHours: Int,
    val notes: String = ""
)

data class NotificationItem(
    val id: String,
    val title: String,
    val description: String,
    val type: NotificationType,
    val timestamp: String,
    val isRead: Boolean = false
)
