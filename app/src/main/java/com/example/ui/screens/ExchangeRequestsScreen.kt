package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.example.model.ExchangeRequest
import com.example.model.RequestStatus
import com.example.model.User
import com.example.ui.components.UserAvatar
import com.example.ui.theme.*

@Composable
fun ExchangeRequestsScreen(
    currentUser: User,
    allUsers: List<User>,
    exchangeRequests: List<ExchangeRequest>,
    onAcceptRequest: (String) -> Unit,
    onRejectRequest: (String) -> Unit,
    onCancelRequest: (String) -> Unit,
    onCompleteExchange: (String) -> Unit,
    onOpenChat: (User) -> Unit,
    onScheduleSession: (User) -> Unit,
    onOpenReview: (User) -> Unit,
    onViewProfile: (User) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilterTab by remember { mutableIntStateOf(0) } // 0: All, 1: Received, 2: Sent

    val filteredList = remember(exchangeRequests, selectedFilterTab, currentUser) {
        when (selectedFilterTab) {
            1 -> exchangeRequests.filter { it.receiverId == currentUser.id }
            2 -> exchangeRequests.filter { it.senderId == currentUser.id }
            else -> exchangeRequests
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("exchange_requests_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Tab Row
        TabRow(selectedTabIndex = selectedFilterTab) {
            Tab(
                selected = selectedFilterTab == 0,
                onClick = { selectedFilterTab = 0 },
                text = { Text("All (${exchangeRequests.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedFilterTab == 1,
                onClick = { selectedFilterTab = 1 },
                text = { Text("Received", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedFilterTab == 2,
                onClick = { selectedFilterTab = 2 },
                text = { Text("Sent", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            )
        }

        if (filteredList.isEmpty()) {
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
                        imageVector = Icons.Default.Handshake,
                        contentDescription = null,
                        tint = Slate400,
                        modifier = Modifier.size(48.dp)
                    )
                    Text("No exchange requests here", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Send or receive skill swap proposals to get started.", fontSize = 12.sp, color = Slate500)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredList) { request ->
                    val isIncoming = request.receiverId == currentUser.id
                    val otherUserId = if (isIncoming) request.senderId else request.receiverId
                    val otherUserName = if (isIncoming) request.senderName else request.receiverName
                    val otherAvatarColor = if (isIncoming) request.senderAvatarColorHex else request.receiverAvatarColorHex
                    val otherUser = allUsers.find { it.id == otherUserId } ?: User(
                        id = otherUserId,
                        name = otherUserName,
                        email = "",
                        title = "Member",
                        location = "Remote",
                        bio = "",
                        avatarColorHex = otherAvatarColor
                    )

                    DetailedRequestCard(
                        request = request,
                        isIncoming = isIncoming,
                        otherUser = otherUser,
                        onAccept = { onAcceptRequest(request.id) },
                        onReject = { onRejectRequest(request.id) },
                        onCancel = { onCancelRequest(request.id) },
                        onComplete = { onCompleteExchange(request.id) },
                        onOpenChat = { onOpenChat(otherUser) },
                        onScheduleSession = { onScheduleSession(otherUser) },
                        onOpenReview = { onOpenReview(otherUser) },
                        onViewProfile = { onViewProfile(otherUser) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailedRequestCard(
    request: ExchangeRequest,
    isIncoming: Boolean,
    otherUser: User,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onCancel: () -> Unit,
    onComplete: () -> Unit,
    onOpenChat: () -> Unit,
    onScheduleSession: () -> Unit,
    onOpenReview: () -> Unit,
    onViewProfile: () -> Unit
) {
    val (statusBg, statusColor) = when (request.status) {
        RequestStatus.PENDING -> StatusPending.copy(alpha = 0.15f) to StatusPending
        RequestStatus.ACCEPTED -> StatusAccepted.copy(alpha = 0.15f) to StatusAccepted
        RequestStatus.REJECTED -> StatusRejected.copy(alpha = 0.15f) to StatusRejected
        RequestStatus.COMPLETED -> StatusCompleted.copy(alpha = 0.15f) to StatusCompleted
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UserAvatar(name = otherUser.name, avatarColorHex = otherUser.avatarColorHex, size = 42.dp)
                    Column {
                        Text(otherUser.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            text = if (isIncoming) "Incoming Request • ${request.timestamp}" else "Sent Request • ${request.timestamp}",
                            fontSize = 11.sp,
                            color = Slate500
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusBg
                ) {
                    Text(
                        text = request.status.label.uppercase(),
                        color = statusColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Swap details
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = PrimaryIndigoLight,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (isIncoming) "OFFERING YOU" else "YOU OFFER", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigo)
                        Text(request.offeredSkill, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigoDark)
                    }
                    Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = AccentViolet, modifier = Modifier.size(20.dp))
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text(if (isIncoming) "REQUESTING YOUR" else "THEY TEACH", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = AccentViolet)
                        Text(request.requestedSkill, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF581C87))
                    }
                }
            }

            // Custom note
            if (request.message.isNotBlank()) {
                Text(
                    text = "\"${request.message}\"",
                    fontSize = 12.sp,
                    color = Slate600,
                    lineHeight = 16.sp
                )
            }

            // Action Buttons based on status & incoming/outgoing
            when (request.status) {
                RequestStatus.PENDING -> {
                    if (isIncoming) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onReject,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejected)
                            ) {
                                Text("Reject")
                            }
                            Button(
                                onClick = onAccept,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald)
                            ) {
                                Text("Accept")
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onCancel,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel Request")
                            }
                            Button(
                                onClick = onViewProfile,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("View Profile")
                            }
                        }
                    }
                }
                RequestStatus.ACCEPTED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = onOpenChat,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Chat", fontSize = 11.sp)
                        }
                        Button(
                            onClick = onScheduleSession,
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentViolet)
                        ) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Schedule", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = onComplete,
                            modifier = Modifier.weight(1.1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Complete", fontSize = 11.sp)
                        }
                    }
                }
                RequestStatus.COMPLETED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenReview,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B))
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Leave Review")
                        }
                        OutlinedButton(
                            onClick = onOpenChat,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Message")
                        }
                    }
                }
                RequestStatus.REJECTED -> {
                    OutlinedButton(
                        onClick = onViewProfile,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("View Profile")
                    }
                }
            }
        }
    }
}
