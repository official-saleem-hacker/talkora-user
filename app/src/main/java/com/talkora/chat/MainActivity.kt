package com.talkora.chat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.google.firebase.auth.FirebaseAuth
import com.talkora.chat.data.repository.ChatRepository
import com.talkora.chat.ui.screens.*
import com.talkora.chat.ui.theme.TalkoraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TalkoraTheme {
                val isUserLoggedIn = remember { FirebaseAuth.getInstance().currentUser != null }
                var currentScreen by remember { mutableStateOf(if (isUserLoggedIn) "chats" else "auth") }
                var activeChatId by remember { mutableStateOf("") }
                var activeChatName by remember { mutableStateOf("") }

                when (currentScreen) {
                    "auth" -> AuthScreen(
                        onLoginSuccess = { currentScreen = "chats" }
                    )
                    "chats" -> MainChatListScreen(
                        onOpenChat = { chatId, recipientName ->
                            activeChatId = chatId
                            activeChatName = recipientName
                            currentScreen = "detail"
                        },
                        onLogout = {
                            ChatRepository.logout()
                            currentScreen = "auth"
                        }
                    )
                    "detail" -> RealChatConversationScreen(
                        chatId = activeChatId,
                        recipientName = activeChatName,
                        onBack = { currentScreen = "chats" }
                    )
                }
            }
        }
    }
}
