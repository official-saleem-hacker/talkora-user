package com.talkora.chat.data.model

import com.google.firebase.Timestamp

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val avatar: String = "",
    val status: String = "ACTIVE", // ACTIVE, FROZEN, BANNED
    val isOnline: Boolean = false,
    val lastSeen: Timestamp? = null
)

data class ChatMessage(
    val messageId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val mediaUrl: String = "",
    val type: String = "TEXT", // TEXT, IMAGE
    val timestamp: Timestamp = Timestamp.now(),
    val status: String = "SENT" // SENT, DELIVERED, READ
)

data class Conversation(
    val chatId: String = "",
    val participantIds: List<String> = emptyList(),
    val recipientName: String = "",
    val recipientPhone: String = "",
    val recipientAvatar: String = "",
    val lastMessage: String = "",
    val lastTimestamp: Timestamp = Timestamp.now()
)

data class GatewaySettings(
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "Servers under maintenance.",
    val requireOtp: Boolean = true
)
