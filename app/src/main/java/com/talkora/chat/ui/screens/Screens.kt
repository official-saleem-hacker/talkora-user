package com.talkora.chat.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talkora.chat.data.local.ConversationEntity
import com.talkora.chat.data.local.MessageEntity
import com.talkora.chat.ui.theme.BubbleIncoming
import com.talkora.chat.ui.theme.BubbleOutgoing
import com.talkora.chat.ui.theme.TalkoraGreen
import com.talkora.chat.ui.theme.TalkoraLightGreen

// 1. AUTH SCREEN
@Composable
fun AuthScreen(onLoginSuccess: () -> Unit) {
    var phone by remember { mutableStateOf("+92 ") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var step by remember { mutableIntStateOf(1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Talkora Messenger", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TalkoraGreen)
        Spacer(modifier = Modifier.height(16.dp))

        if (step == 1) {
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { step = 2 },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = TalkoraGreen)
            ) {
                Text("Get Dynamic OTP")
            }
        } else {
            Text("Enter 6-digit verification code sent via dynamic SMTP", fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = otp, onValueChange = { otp = it }, label = { Text("6-Digit OTP") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onLoginSuccess,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = TalkoraLightGreen)
            ) {
                Text("Verify & Enter Talkora")
            }
        }
    }
}

// 2. CHAT LIST SCREEN
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(onOpenChat: (String) -> Unit) {
    val dummyChats = remember {
        listOf(
            ConversationEntity("1", "Ali Khan", "", "Salam bhai! Kahan ho?", System.currentTimeMillis(), unreadCount = 2, isPinned = true),
            ConversationEntity("2", "Talkora Support", "", "Your dynamic shard is ready.", System.currentTimeMillis() - 100000)
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Talkora", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TalkoraGreen),
                actions = {
                    IconButton(onClick = {}) { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White) }
                    IconButton(onClick = {}) { Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = Color.White) }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {}, containerColor = TalkoraLightGreen) {
                Icon(Icons.Default.Chat, contentDescription = "New Chat", tint = Color.White)
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(dummyChats) { chat ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenChat(chat.chatId) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color.Gray),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(chat.recipientName.take(1), color = Color.White, fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(chat.recipientName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(chat.lastMessage, color = Color.Gray, maxLines = 1, fontSize = 14.sp)
                    }
                    if (chat.unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(TalkoraLightGreen)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("${chat.unreadCount}", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
                Divider(color = Color(0xFFF0F0F0))
            }
        }
    }
}

// 3. CHAT DETAIL SCREEN
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(chatId: String, onBack: () -> Unit) {
    var textMessage by remember { mutableStateOf("") }
    val messages = remember {
        mutableStateListOf(
            MessageEntity("m1", chatId, "other", "Salam, Talkora check karo!", "TEXT", status = "READ", timestamp = System.currentTimeMillis() - 60000),
            MessageEntity("m2", chatId, "me", "Walekum Salam! Sharding & ImgBB working great.", "TEXT", status = "READ", timestamp = System.currentTimeMillis())
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ali Khan", color = Color.White, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TalkoraGreen)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFEFE7DE))
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { msg ->
                    val isMe = msg.senderId == "me"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isMe) BubbleOutgoing else BubbleIncoming,
                            shadowElevation = 1.dp
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(msg.text, fontSize = 15.sp)
                                Row(
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("10:45 PM", fontSize = 10.sp, color = Color.Gray)
                                    if (isMe) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            Icons.Default.DoneAll,
                                            contentDescription = "Read",
                                            tint = Color(0xFF34B7F1),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Input Bar with Voice & ImgBB Media Attachment
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        IconButton(onClick = {}) { Icon(Icons.Default.AttachFile, contentDescription = "ImgBB", tint = Color.Gray) }
                        TextField(
                            value = textMessage,
                            onValueChange = { textMessage = it },
                            placeholder = { Text("Message...") },
                            modifier = Modifier.weight(1f),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            )
                        )
                        IconButton(onClick = {}) { Icon(Icons.Default.CameraAlt, contentDescription = "Camera", tint = Color.Gray) }
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                FloatingActionButton(
                    onClick = {
                        if (textMessage.isNotBlank()) {
                            messages.add(
                                MessageEntity(
                                    messageId = System.currentTimeMillis().toString(),
                                    chatId = chatId,
                                    senderId = "me",
                                    text = textMessage,
                                    type = "TEXT",
                                    status = "SENT",
                                    timestamp = System.currentTimeMillis()
                                )
                            )
                            textMessage = ""
                        }
                    },
                    containerColor = TalkoraGreen,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        if (textMessage.isNotBlank()) Icons.Default.Send else Icons.Default.Mic,
                        contentDescription = "Send",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
