package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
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
import com.example.model.ChatMessage
import com.example.model.User
import com.example.ui.components.UserAvatar
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    currentUser: User,
    allUsers: List<User>,
    messagesMap: Map<String, List<ChatMessage>>,
    activeChatUser: User?,
    onSelectChatUser: (User) -> Unit,
    onCloseChatDetail: () -> Unit,
    onSendMessage: (String) -> Unit,
    onScheduleSession: (User) -> Unit,
    onViewProfile: (User) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchConversationQuery by remember { mutableStateOf("") }

    // If activeChatUser is null, show conversation list. If selected, show message thread.
    if (activeChatUser == null) {
        // Conversation List View
        val availablePartners = allUsers.filter { it.id != currentUser.id }
        val filteredPartners = remember(availablePartners, searchConversationQuery) {
            if (searchConversationQuery.isBlank()) availablePartners
            else availablePartners.filter { it.name.contains(searchConversationQuery, ignoreCase = true) }
        }

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp)
                .testTag("chat_conversation_list"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Messages & Skill Chats",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = searchConversationQuery,
                onValueChange = { searchConversationQuery = it },
                placeholder = { Text("Search conversations...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredPartners) { user ->
                    val userMessages = messagesMap[user.id] ?: emptyList()
                    val lastMsg = userMessages.lastOrNull()
                    val unreadCount = userMessages.count { !it.isRead && it.senderId != currentUser.id }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectChatUser(user) }
                            .testTag("chat_user_item_${user.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            UserAvatar(
                                name = user.name,
                                avatarColorHex = user.avatarColorHex,
                                size = 46.dp,
                                isOnline = user.isOnline
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = user.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = lastMsg?.timestamp ?: "Active",
                                        fontSize = 11.sp,
                                        color = Slate400
                                    )
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = lastMsg?.text ?: "Tap to start skill exchange chat...",
                                        fontSize = 12.sp,
                                        color = if (unreadCount > 0) MaterialTheme.colorScheme.onSurface else Slate500,
                                        fontWeight = if (unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                                        maxLines = 1,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (unreadCount > 0) {
                                        Surface(
                                            shape = CircleShape,
                                            color = PrimaryIndigo
                                        ) {
                                            Text(
                                                text = "$unreadCount",
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Individual Conversation Thread
        val messages = messagesMap[activeChatUser.id] ?: emptyList()
        var typedText by remember { mutableStateOf("") }
        val listState = rememberLazyListState()
        val coroutineScope = rememberCoroutineScope()

        LaunchedEffect(messages.size) {
            if (messages.isNotEmpty()) {
                listState.animateScrollToItem(messages.size - 1)
            }
        }

        Column(
            modifier = modifier
                .fillMaxSize()
                .testTag("chat_thread_view")
        ) {
            // Chat Header
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = onCloseChatDetail) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }

                        UserAvatar(
                            name = activeChatUser.name,
                            avatarColorHex = activeChatUser.avatarColorHex,
                            size = 38.dp,
                            isOnline = activeChatUser.isOnline
                        )

                        Column(modifier = Modifier.clickable { onViewProfile(activeChatUser) }) {
                            Text(
                                text = activeChatUser.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = if (activeChatUser.isOnline) "Online • Teaches ${activeChatUser.skillsTeaching.firstOrNull()?.name ?: "Skills"}" else "Offline",
                                fontSize = 11.sp,
                                color = if (activeChatUser.isOnline) AccentEmerald else Slate500
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { onScheduleSession(activeChatUser) }) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = "Schedule Session", tint = PrimaryIndigo)
                        }
                        IconButton(onClick = { onViewProfile(activeChatUser) }) {
                            Icon(Icons.Default.Info, contentDescription = "View Profile", tint = Slate600)
                        }
                    }
                }
            }

            // Message Bubble Stream
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    // Exchange context card at top of chat
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PrimaryIndigoLight,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Handshake, contentDescription = null, tint = PrimaryIndigo, modifier = Modifier.size(20.dp))
                            Text(
                                text = "Skill Exchange Active: You are connected to learn & share skills with ${activeChatUser.name}.",
                                fontSize = 12.sp,
                                color = PrimaryIndigoDark,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                items(messages) { msg ->
                    val isMe = msg.senderId == currentUser.id
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isMe) 16.dp else 4.dp,
                                bottomEnd = if (isMe) 4.dp else 16.dp
                            ),
                            color = if (isMe) PrimaryIndigo else Slate100,
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    text = msg.text,
                                    color = if (isMe) Color.White else Slate900,
                                    fontSize = 14.sp,
                                    lineHeight = 19.sp
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = msg.timestamp,
                                    color = if (isMe) Color.White.copy(alpha = 0.7f) else Slate500,
                                    fontSize = 10.sp,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                }
            }

            // Message Input Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = typedText,
                        onValueChange = { typedText = it },
                        placeholder = { Text("Type a message to ${activeChatUser.name}...") },
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input"),
                        maxLines = 3
                    )

                    IconButton(
                        onClick = {
                            if (typedText.isNotBlank()) {
                                onSendMessage(typedText.trim())
                                typedText = ""
                            }
                        },
                        enabled = typedText.isNotBlank(),
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (typedText.isNotBlank()) PrimaryIndigo else Slate300)
                            .testTag("chat_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
