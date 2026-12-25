package com.talkora.chat.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.talkora.chat.data.model.ChatMessage
import com.talkora.chat.data.model.Conversation
import com.talkora.chat.data.remote.ImgBBUploader
import com.talkora.chat.data.repository.ChatRepository
import com.talkora.chat.ui.theme.*
import kotlinx.coroutines.launch

// 1. REAL AUTH SCREEN
@Composable
fun AuthScreen(onLoginSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+92") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Chat, contentDescription = "Talkora", tint = TalkoraGreen, modifier = Modifier.size(64.dp))
        Spacer(modifier = Modifier.height(12.dp))
        Text("Talkora Messenger", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TalkoraGreen)
        Text(if (isRegister) "Create your permanent account" else "Welcome back, sign in", fontSize = 14.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(24.dp))

        if (isRegister) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Your Full Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number (+92300...)") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
        }

        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(20.dp))

        if (isLoading) {
            CircularProgressIndicator(color = TalkoraGreen)
        } else {
            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        Toast.makeText(context, "Please fill all details", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isLoading = true
                    scope.launch {
                        val result = if (isRegister) {
                            ChatRepository.registerUser(name.trim(), phone.trim(), email.trim(), password.trim())
                        } else {
                            ChatRepository.loginUser(email.trim(), password.trim())
                        }
                        isLoading = false
                        if (result.isSuccess) {
                            Toast.makeText(context, "Welcome to Talkora!", Toast.LENGTH_SHORT).show()
                            onLoginSuccess()
                        } else {
                            Toast.makeText(context, "Error: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = TalkoraGreen)
            ) {
                Text(if (isRegister) "Register Account" else "Sign In")
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(onClick = { isRegister = !isRegister }) {
                Text(if (isRegister) "Already have an account? Sign In" else "New to Talkora? Create Account", color = TalkoraTeal)
            }
        }
    }
}

// 2. REAL CHAT LIST SCREEN (WITH REAL FIREBASE CONVERSATIONS & MAINTENANCE BARRIER)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainChatListScreen(onOpenChat: (String, String) -> Unit, onLogout: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val gatewaySettings by ChatRepository.getGatewayConfig().collectAsState(initial = null)
    val conversations by ChatRepository.getConversationsLive().collectAsState(initial = emptyList())

    var showNewChatDialog by remember { mutableStateOf(false) }

    // Maintenance Mode Lock
    if (gatewaySettings?.maintenanceMode == true) {
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF1E1E24)).padding(24.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Build, contentDescription = "Maintenance", tint = Color(0xFFFFB300), modifier = Modifier.size(72.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("System Maintenance", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                Text(gatewaySettings?.maintenanceMessage ?: "We are updating servers. Please come back later.", color = Color.LightGray, fontSize = 14.sp)
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Talkora", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TalkoraGreen),
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color.White)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showNewChatDialog = true }, containerColor = TalkoraLightGreen) {
                Icon(Icons.Default.Chat, contentDescription = "New Chat", tint = Color.White)
            }
        }
    ) { padding ->
        if (conversations.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No chats yet!", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                    Text("Tap the green icon below to start a conversation.", fontSize = 13.sp, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                items(conversations) { chat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenChat(chat.chatId, chat.recipientName) }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(TalkoraTeal),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(chat.recipientName.take(1).uppercase(), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(chat.recipientName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(chat.lastMessage, color = Color.Gray, maxLines = 1, fontSize = 14.sp)
                        }
                    }
                    Divider(color = Color(0xFFF2F2F2))
                }
            }
        }
    }

    // Real New Chat Dialog (Search by Phone or Email)
    if (showNewChatDialog) {
        var targetInput by remember { mutableStateOf("") }
        var isSearching by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showNewChatDialog = false },
            title = { Text("Start Real Chat") },
            text = {
                Column {
                    Text("Enter recipient's registered Phone Number (+92300...) or Email:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = targetInput, onValueChange = { targetInput = it }, label = { Text("Phone or Email") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (targetInput.isBlank()) return@Button
                        isSearching = true
                        scope.launch {
                            val res = ChatRepository.startChatWith(targetInput)
                            isSearching = false
                            if (res.isSuccess) {
                                showNewChatDialog = false
                                onOpenChat(res.getOrThrow(), targetInput)
                            } else {
                                Toast.makeText(context, res.exceptionOrNull()?.message ?: "Not found", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TalkoraGreen)
                ) {
                    Text(if (isSearching) "Searching..." else "Open Chat")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewChatDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// 3. REAL CHAT CONVERSATION SCREEN (REAL-TIME MESSAGING + IMGBB MEDIA SHARING)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RealChatConversationScreen(chatId: String, recipientName: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val messages by ChatRepository.getMessagesLive(chatId).collectAsState(initial = emptyList())

    var textMessage by remember { mutableStateOf("") }
    var isUploadingMedia by remember { mutableStateOf(false) }

    // ImgBB Gallery Picker
    val imagePicker = rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            isUploadingMedia = true
            scope.launch {
                val uploadResult = ImgBBUploader.uploadImageFromUri(context, uri)
                isUploadingMedia = false
                if (uploadResult.isSuccess) {
                    val imageUrl = uploadResult.getOrThrow()
                    ChatRepository.sendMessage(chatId, text = "Photo", mediaUrl = imageUrl, type = "IMAGE")
                } else {
                    Toast.makeText(context, "Upload failed: ${uploadResult.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(recipientName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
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
            // Live Message Stream
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { msg ->
                    val isMe = msg.senderId == ChatRepository.currentUserId
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isMe) BubbleOutgoing else BubbleIncoming,
                            shadowElevation = 1.dp
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                if (msg.type == "IMAGE" && msg.mediaUrl.isNotEmpty()) {
                                    AsyncImage(
                                        model = msg.mediaUrl,
                                        contentDescription = "Shared Photo",
                                        modifier = Modifier
                                            .size(220.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                } else {
                                    Text(msg.text, fontSize = 15.sp, color = Color.Black)
                                }

                                Row(
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("Now", fontSize = 10.sp, color = Color.Gray)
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

            if (isUploadingMedia) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = TalkoraGreen)
            }

            // Real Message Input Bar with ImgBB Attachment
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
                        IconButton(onClick = { imagePicker.launch("image/*") }) {
                            Icon(Icons.Default.AttachFile, contentDescription = "Attach Media", tint = Color.Gray)
                        }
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
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                FloatingActionButton(
                    onClick = {
                        if (textMessage.isNotBlank()) {
                            val toSend = textMessage
                            textMessage = ""
                            scope.launch {
                                ChatRepository.sendMessage(chatId, text = toSend.trim())
                            }
                        }
                    },
                    containerColor = TalkoraGreen,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                }
            }
        }
    }
}
