package com.talkora.chat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.talkora.chat.ui.screens.AuthScreen
import com.talkora.chat.ui.screens.ChatDetailScreen
import com.talkora.chat.ui.screens.ChatListScreen
import com.talkora.chat.ui.theme.TalkoraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TalkoraTheme {
                var currentScreen by remember { mutableStateOf("auth") }
                var activeChatId by remember { mutableStateOf("") }

                when (currentScreen) {
                    "auth" -> AuthScreen(onLoginSuccess = { currentScreen = "chats" })
                    "chats" -> ChatListScreen(
                        onOpenChat = { id ->
                            activeChatId = id
                            currentScreen = "detail"
                        }
                    )
                    "detail" -> ChatDetailScreen(
                        chatId = activeChatId,
                        onBack = { currentScreen = "chats" }
                    )
                }
            }
        }
    }
}
