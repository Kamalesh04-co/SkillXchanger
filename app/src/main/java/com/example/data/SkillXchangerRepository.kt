package com.example.data

import com.example.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

object SkillXchangerRepository {
    private val scope = CoroutineScope(Dispatchers.Default)

    // Predefined realistic users
    private val userPriyadharshini = User(
        id = "user_priya",
        name = "Priyadharshini",
        email = "priya@skillxchanger.io",
        title = "Brand & Graphic Designer",
        location = "Chennai, India",
        bio = "Brand Designer & Visual Illustrator with 4+ years of experience. Excited to teach Graphic Design, Canva & Photoshop in exchange for Python and AI/ML skills.",
        avatarColorHex = 0xFF4F46E5,
        rating = 4.9,
        reviewCount = 18,
        completedExchanges = 14,
        learningHours = 38,
        availability = "Weekends & Weekday Evenings",
        isOnline = true,
        skillsTeaching = listOf(
            SkillItem("st_1", "Graphic Design", "Design", SkillLevel.ADVANCED, true, 4, "Branding, layout design, typography and visual hierarchy"),
            SkillItem("st_2", "Photoshop", "Design", SkillLevel.INTERMEDIATE, true, 3, "Photo manipulation, digital retouching & composition"),
            SkillItem("st_3", "Canva", "Design", SkillLevel.EXPERT, true, 5, "Social media templates, presentations & pitch decks")
        ),
        skillsLearning = listOf(
            SkillItem("sl_1", "Python", "Programming", SkillLevel.BEGINNER, false, 0, "Core syntax, data structures, scripting, and automation"),
            SkillItem("sl_2", "JavaScript", "Programming", SkillLevel.BEGINNER, false, 0, "Frontend interactivity, modern ES6+ features"),
            SkillItem("sl_3", "AI/ML", "Data Science", SkillLevel.BEGINNER, false, 0, "Prompt engineering, Gemini API and foundation models")
        )
    )

    private val userKavi = User(
        id = "user_kavi",
        name = "Kavi",
        email = "kavi@skillxchanger.io",
        title = "Python Engineer & Data Specialist",
        location = "Bengaluru, India",
        bio = "Backend software developer who loves Python, automation, and backend architectures. Looking to learn Graphic Design to create UI mockups for side projects.",
        avatarColorHex = 0xFF0891B2,
        rating = 4.95,
        reviewCount = 24,
        completedExchanges = 19,
        learningHours = 52,
        availability = "Weekends (Sat & Sun 10 AM - 6 PM)",
        isOnline = true,
        skillsTeaching = listOf(
            SkillItem("st_k1", "Python", "Programming", SkillLevel.EXPERT, true, 6, "Python from scratch, OOP, Pandas, scripting, Flask"),
            SkillItem("st_k2", "Django", "Programming", SkillLevel.ADVANCED, true, 4, "REST APIs, database models, authentication"),
            SkillItem("st_k3", "Data Analysis", "Data Science", SkillLevel.ADVANCED, true, 3, "Numpy, Pandas, Jupyter notebooks & charting")
        ),
        skillsLearning = listOf(
            SkillItem("sl_k1", "Graphic Design", "Design", SkillLevel.BEGINNER, false, 0, "Visual aesthetics, poster design & branding"),
            SkillItem("sl_k2", "UI/UX", "Design", SkillLevel.BEGINNER, false, 0, "Figma prototyping and user flows")
        )
    )

    private val userArun = User(
        id = "user_arun",
        name = "Arun",
        email = "arun@skillxchanger.io",
        title = "Android & Java Architect",
        location = "Hyderabad, India",
        bio = "Senior Java developer building Android and Spring Boot microservices. Eager to master UI/UX design and Figma wireframing.",
        avatarColorHex = 0xFF059669,
        rating = 4.8,
        reviewCount = 12,
        completedExchanges = 9,
        learningHours = 26,
        availability = "Weekdays (7 PM - 9 PM)",
        isOnline = false,
        skillsTeaching = listOf(
            SkillItem("st_a1", "Java", "Programming", SkillLevel.ADVANCED, true, 5, "Core Java, collections, multi-threading, clean code"),
            SkillItem("st_a2", "Android Development", "Mobile", SkillLevel.ADVANCED, true, 4, "Jetpack Compose, Kotlin, MVVM architecture"),
            SkillItem("st_a3", "Spring Boot", "Backend", SkillLevel.INTERMEDIATE, true, 3, "Microservices and REST APIs")
        ),
        skillsLearning = listOf(
            SkillItem("sl_a1", "UI/UX", "Design", SkillLevel.BEGINNER, false, 0, "Figma design systems and responsive layouts"),
            SkillItem("sl_a2", "Graphic Design", "Design", SkillLevel.INTERMEDIATE, false, 1, "Logo creation and vector illustrations")
        )
    )

    private val userDivya = User(
        id = "user_divya",
        name = "Divya",
        email = "divya@skillxchanger.io",
        title = "Growth & Digital Strategist",
        location = "Mumbai, India",
        bio = "Helping startups scale organic traffic. Want to learn Web Development & Python to automate data crawling and build custom landing pages.",
        avatarColorHex = 0xFF7C3AED,
        rating = 4.88,
        reviewCount = 15,
        completedExchanges = 11,
        learningHours = 31,
        availability = "Flexible / Remote anytime",
        isOnline = true,
        skillsTeaching = listOf(
            SkillItem("st_d1", "Digital Marketing", "Marketing", SkillLevel.EXPERT, true, 5, "SEO, Google Ads, Meta Ad campaigns, inbound funnels"),
            SkillItem("st_d2", "Content Writing", "Writing", SkillLevel.EXPERT, true, 4, "Copywriting, blog strategies, engagement"),
            SkillItem("st_d3", "SEO Strategy", "Marketing", SkillLevel.ADVANCED, true, 4, "Keyword research, technical SEO, backlinks")
        ),
        skillsLearning = listOf(
            SkillItem("sl_d1", "Web Development", "Programming", SkillLevel.BEGINNER, false, 0, "HTML, CSS, basic JavaScript & React"),
            SkillItem("sl_d2", "Python", "Programming", SkillLevel.BEGINNER, false, 0, "Web scraping and workflow automations")
        )
    )

    private val userRahul = User(
        id = "user_rahul",
        name = "Rahul",
        email = "rahul@skillxchanger.io",
        title = "Cinematographer & Photographer",
        location = "Pune, India",
        bio = "Professional commercial photographer and color grader. Looking to learn advanced 3D motion and video editing plugins.",
        avatarColorHex = 0xFFD97706,
        rating = 4.75,
        reviewCount = 9,
        completedExchanges = 8,
        learningHours = 22,
        availability = "Weekends",
        isOnline = true,
        skillsTeaching = listOf(
            SkillItem("st_r1", "Photography", "Media", SkillLevel.EXPERT, true, 6, "Studio lighting, portrait framing, camera settings"),
            SkillItem("st_r2", "Adobe Lightroom", "Media", SkillLevel.ADVANCED, true, 4, "Color grading, preset creation, raw workflow"),
            SkillItem("st_r3", "Video Editing", "Media", SkillLevel.INTERMEDIATE, true, 2, "Premiere Pro cutting, audio sync, color grading")
        ),
        skillsLearning = listOf(
            SkillItem("sl_r1", "Video Editing", "Media", SkillLevel.ADVANCED, false, 2, "After Effects visual effects & motion design"),
            SkillItem("sl_r2", "JavaScript", "Programming", SkillLevel.BEGINNER, false, 0, "Interactive portfolio website creation")
        )
    )

    // Current logged in user
    private val _currentUser = MutableStateFlow(userPriyadharshini)
    val currentUser: StateFlow<User> = _currentUser.asStateFlow()

    // All available community users
    private val _allUsers = MutableStateFlow(listOf(userPriyadharshini, userKavi, userArun, userDivya, userRahul))
    val allUsers: StateFlow<List<User>> = _allUsers.asStateFlow()

    // Requests
    private val _exchangeRequests = MutableStateFlow<List<ExchangeRequest>>(
        listOf(
            ExchangeRequest(
                id = "req_1",
                senderId = "user_kavi",
                senderName = "Kavi",
                senderAvatarColorHex = 0xFF0891B2,
                receiverId = "user_priya",
                receiverName = "Priyadharshini",
                receiverAvatarColorHex = 0xFF4F46E5,
                offeredSkill = "Python",
                requestedSkill = "Graphic Design",
                status = RequestStatus.PENDING,
                message = "Hi Priyadharshini! I saw your portfolio and would love to exchange Python mentoring for Graphic Design basics. Let's connect!",
                timestamp = "Today at 09:30 AM"
            ),
            ExchangeRequest(
                id = "req_2",
                senderId = "user_priya",
                senderName = "Priyadharshini",
                senderAvatarColorHex = 0xFF4F46E5,
                receiverId = "user_divya",
                receiverName = "Divya",
                receiverAvatarColorHex = 0xFF7C3AED,
                offeredSkill = "Canva",
                requestedSkill = "Digital Marketing",
                status = RequestStatus.ACCEPTED,
                message = "Hey Divya, I can guide you on brand templates in Canva if you can share SEO insights!",
                timestamp = "Yesterday at 04:15 PM"
            ),
            ExchangeRequest(
                id = "req_3",
                senderId = "user_arun",
                senderName = "Arun",
                senderAvatarColorHex = 0xFF059669,
                receiverId = "user_priya",
                receiverName = "Priyadharshini",
                receiverAvatarColorHex = 0xFF4F46E5,
                offeredSkill = "Java",
                requestedSkill = "Photoshop",
                status = RequestStatus.COMPLETED,
                message = "Thanks for the great Photoshop retouching sessions! Successfully completed our exchange.",
                timestamp = "3 days ago"
            )
        )
    )
    val exchangeRequests: StateFlow<List<ExchangeRequest>> = _exchangeRequests.asStateFlow()

    // Messages
    private val _messages = MutableStateFlow<Map<String, List<ChatMessage>>>(
        mapOf(
            "user_kavi" to listOf(
                ChatMessage("m1", "user_kavi", "user_kavi", "Hi Priyadharshini! Shall we start our skill exchange this weekend?", "10:15 AM", true),
                ChatMessage("m2", "user_kavi", "user_priya", "Sure! I can prepare the Graphic Design principles and color theory session.", "10:18 AM", true),
                ChatMessage("m3", "user_kavi", "user_kavi", "Awesome! I will walk you through Python setup and writing your first scripts.", "10:22 AM", true)
            ),
            "user_divya" to listOf(
                ChatMessage("m4", "user_divya", "user_divya", "Hey Priya, our SEO checklist is ready for our next session!", "Yesterday", true),
                ChatMessage("m5", "user_divya", "user_priya", "Perfect! I also have 5 Canva social kit templates for you.", "Yesterday", true)
            ),
            "user_arun" to listOf(
                ChatMessage("m6", "user_arun", "user_arun", "Thanks again for the Photoshop guide, Priya!", "3 days ago", true)
            )
        )
    )
    val messages: StateFlow<Map<String, List<ChatMessage>>> = _messages.asStateFlow()

    // Learning Sessions
    private val _learningSessions = MutableStateFlow<List<LearningSession>>(
        listOf(
            LearningSession(
                id = "sess_1",
                title = "Python Basics & Scripting Fundamentals",
                skillName = "Python",
                partnerId = "user_kavi",
                partnerName = "Kavi",
                partnerAvatarColorHex = 0xFF0891B2,
                date = "Saturday, Aug 30",
                time = "06:00 PM - 07:00 PM",
                description = "Variables, lists, loops, writing functions, and building a mini CLI tool together.",
                isCompleted = false,
                durationMinutes = 60,
                notes = "Set up Python 3.12 and VS Code beforehand."
            ),
            LearningSession(
                id = "sess_2",
                title = "Graphic Design & Visual Hierarchy Workshop",
                skillName = "Graphic Design",
                partnerId = "user_kavi",
                partnerName = "Kavi",
                partnerAvatarColorHex = 0xFF0891B2,
                date = "Sunday, Aug 31",
                time = "11:00 AM - 12:00 PM",
                description = "Teaching Kavi typography pairing, color contrast, and creating a modern hero banner.",
                isCompleted = false,
                durationMinutes = 60,
                notes = "Bring reference branding inspirations."
            ),
            LearningSession(
                id = "sess_3",
                title = "SEO Inbound Strategy & Keyword Mapping",
                skillName = "Digital Marketing",
                partnerId = "user_divya",
                partnerName = "Divya",
                partnerAvatarColorHex = 0xFF7C3AED,
                date = "Wednesday, Sep 3",
                time = "07:30 PM - 08:30 PM",
                description = "Deep dive into long-tail keywords and content audit checklist.",
                isCompleted = false,
                durationMinutes = 60,
                notes = "Divya will share the spreadsheet template."
            ),
            LearningSession(
                id = "sess_4",
                title = "Photoshop Layer Masks & Retouching Mastery",
                skillName = "Photoshop",
                partnerId = "user_arun",
                partnerName = "Arun",
                partnerAvatarColorHex = 0xFF059669,
                date = "Last Week",
                time = "05:00 PM - 06:30 PM",
                description = "Advanced pen tool selections, frequency separation, and color grading for app screenshots.",
                isCompleted = true,
                durationMinutes = 90,
                notes = "Session concluded successfully."
            )
        )
    )
    val learningSessions: StateFlow<List<LearningSession>> = _learningSessions.asStateFlow()

    // Reviews
    private val _reviews = MutableStateFlow<List<Review>>(
        listOf(
            Review(
                id = "rev_1",
                authorId = "user_arun",
                authorName = "Arun",
                authorAvatarColorHex = 0xFF059669,
                targetUserId = "user_priya",
                rating = 5,
                comment = "Priyadharshini is an exceptional design mentor! She explained Photoshop mask blending with immense patience. Super clear and practical.",
                skillExchanged = "Photoshop ↔ Java",
                date = "3 days ago"
            ),
            Review(
                id = "rev_2",
                authorId = "user_divya",
                authorName = "Divya",
                authorAvatarColorHex = 0xFF7C3AED,
                targetUserId = "user_priya",
                rating = 5,
                comment = "Amazing experience exchanging Canva skills for SEO marketing! The visual templates she created were top-tier.",
                skillExchanged = "Canva ↔ Digital Marketing",
                date = "1 week ago"
            ),
            Review(
                id = "rev_3",
                authorId = "user_rahul",
                authorName = "Rahul",
                authorAvatarColorHex = 0xFFD97706,
                targetUserId = "user_kavi",
                rating = 5,
                comment = "Kavi is a genius at explaining Python algorithms. Broke down complex loops into simple everyday concepts.",
                skillExchanged = "Python ↔ Photography",
                date = "2 weeks ago"
            )
        )
    )
    val reviews: StateFlow<List<Review>> = _reviews.asStateFlow()

    // Learning Progress
    private val _learningProgress = MutableStateFlow<List<LearningProgressItem>>(
        listOf(
            LearningProgressItem(
                id = "prog_1",
                skillName = "Python",
                currentLevel = SkillLevel.BEGINNER,
                targetLevel = SkillLevel.INTERMEDIATE,
                progressPercentage = 65,
                sessionsCompleted = 8,
                learningHours = 12,
                notes = "Mastered syntax, conditionals, functions. Next up: Object-oriented programming & APIs."
            ),
            LearningProgressItem(
                id = "prog_2",
                skillName = "JavaScript",
                currentLevel = SkillLevel.BEGINNER,
                targetLevel = SkillLevel.INTERMEDIATE,
                progressPercentage = 40,
                sessionsCompleted = 4,
                learningHours = 6,
                notes = "Practiced DOM manipulation, event listeners, and arrow functions."
            ),
            LearningProgressItem(
                id = "prog_3",
                skillName = "AI/ML",
                currentLevel = SkillLevel.BEGINNER,
                targetLevel = SkillLevel.ADVANCED,
                progressPercentage = 25,
                sessionsCompleted = 2,
                learningHours = 4,
                notes = "Explored prompt engineering patterns, token limits, and LLM orchestration."
            )
        )
    )
    val learningProgress: StateFlow<List<LearningProgressItem>> = _learningProgress.asStateFlow()

    // Notifications
    private val _notifications = MutableStateFlow<List<NotificationItem>>(
        listOf(
            NotificationItem(
                id = "notif_1",
                title = "Perfect Match Found! 🎉",
                description = "Kavi wants to learn Graphic Design and can teach you Python (96% match).",
                type = NotificationType.MATCH,
                timestamp = "10m ago",
                isRead = false
            ),
            NotificationItem(
                id = "notif_2",
                title = "New Exchange Request 🤝",
                description = "Kavi sent you a skill exchange request for Python ↔ Graphic Design.",
                type = NotificationType.REQUEST,
                timestamp = "30m ago",
                isRead = false
            ),
            NotificationItem(
                id = "notif_3",
                title = "Request Accepted ✅",
                description = "Divya accepted your Canva ↔ Digital Marketing exchange request.",
                type = NotificationType.ACCEPTED,
                timestamp = "Yesterday",
                isRead = true
            ),
            NotificationItem(
                id = "notif_4",
                title = "Upcoming Session 📅",
                description = "Python Basics with Kavi is scheduled for Saturday at 06:00 PM.",
                type = NotificationType.SESSION,
                timestamp = "2 days ago",
                isRead = true
            ),
            NotificationItem(
                id = "notif_5",
                title = "New 5-Star Review ⭐",
                description = "Arun rated you 5 stars for the Photoshop exchange session.",
                type = NotificationType.REVIEW,
                timestamp = "3 days ago",
                isRead = true
            )
        )
    )
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    // Compute matches dynamically
    fun getSmartMatches(): List<SkillMatch> {
        val current = _currentUser.value
        val teachNames = current.skillsTeaching.map { it.name.lowercase().trim() }
        val learnNames = current.skillsLearning.map { it.name.lowercase().trim() }

        val matches = mutableListOf<SkillMatch>()

        for (other in _allUsers.value) {
            if (other.id == current.id) continue

            val otherTeachNames = other.skillsTeaching.map { it.name.lowercase().trim() }
            val otherLearnNames = other.skillsLearning.map { it.name.lowercase().trim() }

            // Check if current user wants what other user teaches
            val theyCanTeachYou = current.skillsLearning.filter { learn ->
                otherTeachNames.any { it.contains(learn.name.lowercase().trim()) || learn.name.lowercase().trim().contains(it) }
            }

            // Check if other user wants what current user teaches
            val youCanTeachThem = current.skillsTeaching.filter { teach ->
                otherLearnNames.any { it.contains(teach.name.lowercase().trim()) || teach.name.lowercase().trim().contains(it) }
            }

            val isMutual = theyCanTeachYou.isNotEmpty() && youCanTeachThem.isNotEmpty()

            val youTeachStr = if (youCanTeachThem.isNotEmpty()) youCanTeachThem.first().name else current.skillsTeaching.firstOrNull()?.name ?: "General Skills"
            val theyTeachStr = if (theyCanTeachYou.isNotEmpty()) theyCanTeachYou.first().name else other.skillsTeaching.firstOrNull()?.name ?: "General Skills"

            val reasons = mutableListOf<String>()
            var score = 60

            if (isMutual) {
                score += 30
                reasons.add("Perfect mutual skill synergy ($youTeachStr ↔ $theyTeachStr)")
            } else if (theyCanTeachYou.isNotEmpty()) {
                score += 15
                reasons.add("${other.name} teaches $theyTeachStr which matches your goals")
            } else if (youCanTeachThem.isNotEmpty()) {
                score += 15
                reasons.add("You can teach $youTeachStr which ${other.name} is seeking")
            }

            if (other.rating >= 4.8) {
                score += 5
                reasons.add("Highly rated mentor (${other.rating} ★)")
            }

            if (other.availability.contains("Weekend") && current.availability.contains("Weekend")) {
                score += 5
                reasons.add("Compatible schedule & availability")
            }

            score = score.coerceIn(55, 98)

            matches.add(
                SkillMatch(
                    id = "match_${current.id}_${other.id}",
                    otherUser = other,
                    youTeach = youTeachStr,
                    theyTeach = theyTeachStr,
                    matchPercentage = score,
                    matchReasons = reasons,
                    isPerfectMatch = isMutual || score >= 88
                )
            )
        }

        return matches.sortedByDescending { it.matchPercentage }
    }

    // Skill Management
    fun addSkill(name: String, category: String, level: SkillLevel, isTeaching: Boolean, experienceYears: Int = 1, description: String = "") {
        val newSkill = SkillItem(
            id = "skill_${System.currentTimeMillis()}",
            name = name,
            category = category,
            level = level,
            isTeaching = isTeaching,
            experienceYears = experienceYears,
            description = description
        )

        _currentUser.update { user ->
            if (isTeaching) {
                user.copy(skillsTeaching = user.skillsTeaching + newSkill)
            } else {
                user.copy(skillsLearning = user.skillsLearning + newSkill)
            }
        }

        // Also add learning progress tracker item if adding a learning skill
        if (!isTeaching) {
            _learningProgress.update { list ->
                if (list.none { it.skillName.equals(name, ignoreCase = true) }) {
                    list + LearningProgressItem(
                        id = "prog_${System.currentTimeMillis()}",
                        skillName = name,
                        currentLevel = level,
                        targetLevel = SkillLevel.ADVANCED,
                        progressPercentage = 10,
                        sessionsCompleted = 0,
                        learningHours = 0,
                        notes = "Started learning journey for $name."
                    )
                } else list
            }
        }

        // Add a notification for matches updated
        addNotification(
            title = "Skills Updated 💡",
            description = "Your skill '$name' was added. New exchange matches have been calculated!",
            type = NotificationType.MATCH
        )
    }

    fun updateSkill(skillId: String, name: String, category: String, level: SkillLevel, isTeaching: Boolean, experienceYears: Int, description: String) {
        _currentUser.update { user ->
            if (isTeaching) {
                user.copy(
                    skillsTeaching = user.skillsTeaching.map {
                        if (it.id == skillId) it.copy(name = name, category = category, level = level, experienceYears = experienceYears, description = description) else it
                    }
                )
            } else {
                user.copy(
                    skillsLearning = user.skillsLearning.map {
                        if (it.id == skillId) it.copy(name = name, category = category, level = level, experienceYears = experienceYears, description = description) else it
                    }
                )
            }
        }
    }

    fun deleteSkill(skillId: String, isTeaching: Boolean) {
        _currentUser.update { user ->
            if (isTeaching) {
                user.copy(skillsTeaching = user.skillsTeaching.filterNot { it.id == skillId })
            } else {
                user.copy(skillsLearning = user.skillsLearning.filterNot { it.id == skillId })
            }
        }
    }

    // Exchange Requests
    fun sendExchangeRequest(receiverUser: User, offeredSkill: String, requestedSkill: String, customMessage: String) {
        val user = _currentUser.value
        val newReq = ExchangeRequest(
            id = "req_${System.currentTimeMillis()}",
            senderId = user.id,
            senderName = user.name,
            senderAvatarColorHex = user.avatarColorHex,
            receiverId = receiverUser.id,
            receiverName = receiverUser.name,
            receiverAvatarColorHex = receiverUser.avatarColorHex,
            offeredSkill = offeredSkill,
            requestedSkill = requestedSkill,
            status = RequestStatus.PENDING,
            message = customMessage.ifBlank { "Hi ${receiverUser.name}! I'd love to exchange $offeredSkill for $requestedSkill with you on SkillXchanger." },
            timestamp = "Just now"
        )
        _exchangeRequests.update { listOf(newReq) + it }

        addNotification(
            title = "Request Sent 📤",
            description = "Exchange request sent to ${receiverUser.name} for $offeredSkill ↔ $requestedSkill.",
            type = NotificationType.REQUEST
        )

        // Simulate automatic peer acceptance for an engaging demo after 4 seconds
        scope.launch {
            delay(4000)
            _exchangeRequests.update { list ->
                list.map {
                    if (it.id == newReq.id) it.copy(status = RequestStatus.ACCEPTED) else it
                }
            }
            addNotification(
                title = "Request Accepted! 🎉",
                description = "${receiverUser.name} accepted your exchange request for $offeredSkill ↔ $requestedSkill! Chat and scheduling are now unlocked.",
                type = NotificationType.ACCEPTED
            )
            // Seed a welcome message in chat
            sendPeerMessage(
                receiverUser.id,
                "Hey ${user.name}! I accepted your exchange request. Excited to swap $offeredSkill and $requestedSkill with you!"
            )
        }
    }

    fun acceptRequest(requestId: String) {
        var partnerName = "Peer"
        var offered = ""
        var requested = ""
        var senderId = ""
        _exchangeRequests.update { list ->
            list.map {
                if (it.id == requestId) {
                    partnerName = it.senderName
                    offered = it.offeredSkill
                    requested = it.requestedSkill
                    senderId = it.senderId
                    it.copy(status = RequestStatus.ACCEPTED)
                } else it
            }
        }
        addNotification(
            title = "Exchange Started 🤝",
            description = "You accepted $partnerName's request. You can now chat and schedule sessions!",
            type = NotificationType.ACCEPTED
        )
        if (senderId.isNotEmpty()) {
            sendPeerMessage(senderId, "Hi! I just accepted your request for $requested ↔ $offered. When is a good time for our first session?")
        }
    }

    fun rejectRequest(requestId: String) {
        _exchangeRequests.update { list ->
            list.map {
                if (it.id == requestId) it.copy(status = RequestStatus.REJECTED) else it
            }
        }
    }

    fun cancelRequest(requestId: String) {
        _exchangeRequests.update { list ->
            list.filterNot { it.id == requestId }
        }
    }

    fun completeExchange(requestId: String) {
        _exchangeRequests.update { list ->
            list.map {
                if (it.id == requestId) it.copy(status = RequestStatus.COMPLETED) else it
            }
        }
        _currentUser.update { it.copy(completedExchanges = it.completedExchanges + 1) }
        addNotification(
            title = "Exchange Completed 🏆",
            description = "Congratulations on completing your skill exchange! Leave a review to help the community.",
            type = NotificationType.REVIEW
        )
    }

    // Chat Operations
    fun sendMessage(otherUserId: String, text: String) {
        if (text.isBlank()) return
        val current = _currentUser.value
        val newMsg = ChatMessage(
            id = "m_${System.currentTimeMillis()}",
            conversationId = otherUserId,
            senderId = current.id,
            text = text,
            timestamp = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()),
            isRead = true
        )
        _messages.update { currentMap ->
            val list = currentMap[otherUserId] ?: emptyList()
            currentMap + (otherUserId to (list + newMsg))
        }

        // Simulate intelligent automated response from the other user after 1.5 seconds
        val otherUser = _allUsers.value.find { it.id == otherUserId }
        if (otherUser != null) {
            scope.launch {
                delay(1600)
                val reply = when {
                    text.contains("session", ignoreCase = true) || text.contains("time", ignoreCase = true) || text.contains("schedule", ignoreCase = true) ->
                        "That sounds great! Saturday evening works best for me. Feel free to send a calendar invite on the Sessions tab."
                    text.contains("hi", ignoreCase = true) || text.contains("hello", ignoreCase = true) || text.contains("hey", ignoreCase = true) ->
                        "Hello ${current.name}! Great connecting with you. I'm ready whenever you want to begin our exchange."
                    text.contains("python", ignoreCase = true) ->
                        "For Python, we will start with clean scripts, list comprehensions, and then build a cool real-world project together."
                    text.contains("design", ignoreCase = true) || text.contains("figma", ignoreCase = true) ->
                        "I'm super thrilled to learn your visual design tips and see how you approach layout balance!"
                    else -> "Got it! Looking forward to learning together. Let's make this exchange awesome."
                }
                sendPeerMessage(otherUserId, reply)
            }
        }
    }

    private fun sendPeerMessage(peerId: String, text: String) {
        val peer = _allUsers.value.find { it.id == peerId } ?: return
        val msg = ChatMessage(
            id = "m_peer_${System.currentTimeMillis()}",
            conversationId = peerId,
            senderId = peerId,
            text = text,
            timestamp = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()),
            isRead = false
        )
        _messages.update { currentMap ->
            val list = currentMap[peerId] ?: emptyList()
            currentMap + (peerId to (list + msg))
        }
        addNotification(
            title = "New Message from ${peer.name} 💬",
            description = text,
            type = NotificationType.MESSAGE
        )
    }

    // Learning Sessions
    fun scheduleSession(partner: User, skillName: String, title: String, date: String, time: String, description: String, durationMinutes: Int = 60, notes: String = "") {
        val newSession = LearningSession(
            id = "sess_${System.currentTimeMillis()}",
            title = title.ifBlank { "$skillName Learning Session" },
            skillName = skillName,
            partnerId = partner.id,
            partnerName = partner.name,
            partnerAvatarColorHex = partner.avatarColorHex,
            date = date.ifBlank { "Tomorrow" },
            time = time.ifBlank { "06:00 PM" },
            description = description.ifBlank { "Collaborative 1-on-1 peer exchange session for $skillName." },
            isCompleted = false,
            durationMinutes = durationMinutes,
            notes = notes
        )
        _learningSessions.update { listOf(newSession) + it }
        addNotification(
            title = "Session Scheduled 📅",
            description = "New session '$title' with ${partner.name} on $date at $time.",
            type = NotificationType.SESSION
        )
    }

    fun completeSession(sessionId: String) {
        var completedSkill = ""
        _learningSessions.update { list ->
            list.map {
                if (it.id == sessionId) {
                    completedSkill = it.skillName
                    it.copy(isCompleted = true)
                } else it
            }
        }
        // Update user stats
        _currentUser.update { it.copy(learningHours = it.learningHours + 1) }

        // Update progress item
        if (completedSkill.isNotEmpty()) {
            _learningProgress.update { list ->
                list.map {
                    if (it.skillName.contains(completedSkill, ignoreCase = true) || completedSkill.contains(it.skillName, ignoreCase = true)) {
                        val newSessions = it.sessionsCompleted + 1
                        val newHours = it.learningHours + 1
                        val newPct = (it.progressPercentage + 10).coerceAtMost(100)
                        it.copy(sessionsCompleted = newSessions, learningHours = newHours, progressPercentage = newPct)
                    } else it
                }
            }
        }

        addNotification(
            title = "Session Completed! 🌟",
            description = "Great job finishing your session! 1 learning hour added to your progress.",
            type = NotificationType.SESSION
        )
    }

    fun cancelSession(sessionId: String) {
        _learningSessions.update { list ->
            list.filterNot { it.id == sessionId }
        }
    }

    // Reviews & Ratings
    fun addReview(targetUserId: String, rating: Int, comment: String, skillExchanged: String) {
        val current = _currentUser.value
        val newReview = Review(
            id = "rev_${System.currentTimeMillis()}",
            authorId = current.id,
            authorName = current.name,
            authorAvatarColorHex = current.avatarColorHex,
            targetUserId = targetUserId,
            rating = rating,
            comment = comment,
            skillExchanged = skillExchanged,
            date = "Just now"
        )
        _reviews.update { listOf(newReview) + it }

        // Update target user's rating & review count
        _allUsers.update { userList ->
            userList.map { user ->
                if (user.id == targetUserId) {
                    val newCount = user.reviewCount + 1
                    val newRating = String.format(Locale.US, "%.2f", ((user.rating * user.reviewCount) + rating) / newCount).toDouble()
                    user.copy(rating = newRating, reviewCount = newCount)
                } else user
            }
        }

        addNotification(
            title = "Review Published ⭐",
            description = "Thank you for reviewing your exchange experience!",
            type = NotificationType.REVIEW
        )
    }

    // Progress updates
    fun updateProgressItem(progressId: String, addedHours: Int, progressDelta: Int, notes: String) {
        _learningProgress.update { list ->
            list.map {
                if (it.id == progressId) {
                    val newPct = (it.progressPercentage + progressDelta).coerceIn(0, 100)
                    val newHours = it.learningHours + addedHours
                    it.copy(
                        progressPercentage = newPct,
                        learningHours = newHours,
                        notes = if (notes.isNotBlank()) notes else it.notes
                    )
                } else it
            }
        }
        _currentUser.update { it.copy(learningHours = it.learningHours + addedHours) }
    }

    // Notifications
    fun addNotification(title: String, description: String, type: NotificationType) {
        val notif = NotificationItem(
            id = "notif_${System.currentTimeMillis()}",
            title = title,
            description = description,
            type = type,
            timestamp = "Just now",
            isRead = false
        )
        _notifications.update { listOf(notif) + it }
    }

    fun markNotificationsRead() {
        _notifications.update { list ->
            list.map { it.copy(isRead = true) }
        }
    }

    fun clearNotifications() {
        _notifications.update { emptyList() }
    }

    // User Profile Edit
    fun updateProfile(name: String, title: String, location: String, bio: String, availability: String) {
        _currentUser.update {
            it.copy(
                name = name,
                title = title,
                location = location,
                bio = bio,
                availability = availability
            )
        }
        _allUsers.update { list ->
            list.map {
                if (it.id == _currentUser.value.id) _currentUser.value else it
            }
        }
    }

    // Demo Switcher / Auth
    fun switchUser(userId: String) {
        val user = _allUsers.value.find { it.id == userId }
        if (user != null) {
            _currentUser.value = user
            addNotification(
                title = "Active Profile Switched",
                description = "You are now logged in as ${user.name}.",
                type = NotificationType.MATCH
            )
        }
    }

    fun registerNewUser(name: String, email: String, title: String, location: String, bio: String, teachSkill: String, teachLevel: SkillLevel, learnSkill: String, learnLevel: SkillLevel) {
        val newUser = User(
            id = "user_${System.currentTimeMillis()}",
            name = name,
            email = email,
            title = title.ifBlank { "Skill Enthusiast" },
            location = location.ifBlank { "Global / Remote" },
            bio = bio.ifBlank { "Passionate about peer learning and skill exchanging." },
            avatarColorHex = 0xFF7C3AED,
            rating = 5.0,
            reviewCount = 0,
            completedExchanges = 0,
            learningHours = 0,
            availability = "Flexible",
            isOnline = true,
            skillsTeaching = listOf(
                SkillItem("st_${System.currentTimeMillis()}", teachSkill, "General", teachLevel, true, 2, "Ready to teach $teachSkill")
            ),
            skillsLearning = listOf(
                SkillItem("sl_${System.currentTimeMillis()}", learnSkill, "General", learnLevel, false, 0, "Looking forward to mastering $learnSkill")
            )
        )
        _allUsers.update { it + newUser }
        _currentUser.value = newUser
        _learningProgress.update {
            listOf(
                LearningProgressItem(
                    id = "prog_${System.currentTimeMillis()}",
                    skillName = learnSkill,
                    currentLevel = learnLevel,
                    targetLevel = SkillLevel.ADVANCED,
                    progressPercentage = 15,
                    sessionsCompleted = 0,
                    learningHours = 0,
                    notes = "Welcome to your learning journey for $learnSkill!"
                )
            )
        }
        addNotification(
            title = "Welcome to SkillXchanger! 🎉",
            description = "Your account is created. Check out your smart matches below!",
            type = NotificationType.MATCH
        )
    }
}
