package com.talkora.chat.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.talkora.chat.data.model.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

object ChatRepository {
    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    val currentUserId: String? get() = auth.currentUser?.uid

    // Live Gateway Configuration Listener (Maintenance Mode & OTP)
    fun getGatewayConfig(): Flow<GatewaySettings> = callbackFlow {
        val listener = firestore.collection("system_config").document("gateway")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && snapshot.exists()) {
                    val appSettings = snapshot.get("app_settings") as? Map<String, Any>
                    val smtpSettings = snapshot.get("smtp_settings") as? Map<String, Any>
                    trySend(
                        GatewaySettings(
                            maintenanceMode = appSettings?.get("maintenance_mode") as? Boolean ?: false,
                            maintenanceMessage = appSettings?.get("maintenance_message") as? String ?: "Maintenance in progress.",
                            requireOtp = smtpSettings?.get("require_email_otp") as? Boolean ?: true
                        )
                    )
                }
            }
        awaitClose { listener.remove() }
    }

    // Real Registration
    suspend fun registerUser(name: String, phone: String, email: String, pass: String): Result<UserProfile> = try {
        val authResult = auth.createUserWithEmailAndPassword(email, pass).await()
        val uid = authResult.user?.uid ?: throw Exception("Auth failed")

        val profile = UserProfile(
            uid = uid,
            name = name,
            phone = phone,
            email = email,
            status = "ACTIVE",
            isOnline = true,
            lastSeen = Timestamp.now()
        )
        firestore.collection("users").document(uid).set(profile).await()
        Result.success(profile)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // Real Login
    suspend fun loginUser(email: String, pass: String): Result<UserProfile> = try {
        val authResult = auth.signInWithEmailAndPassword(email, pass).await()
        val uid = authResult.user?.uid ?: throw Exception("Auth failed")
        val snapshot = firestore.collection("users").document(uid).get().await()
        val profile = snapshot.toObject(UserProfile::class.java) ?: UserProfile(uid = uid, email = email)
        Result.success(profile)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // Real-Time Conversations of current user
    fun getConversationsLive(): Flow<List<Conversation>> = callbackFlow {
        val uid = currentUserId ?: return@callbackFlow
        val listener = firestore.collection("conversations")
            .whereArrayContains("participantIds", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = mutableListOf<Conversation>()
                snapshot?.documents?.forEach { doc ->
                    val participants = doc.get("participantIds") as? List<String> ?: emptyList()
                    val otherId = participants.firstOrNull { it != uid } ?: ""
                    val lastMsg = doc.getString("lastMessage") ?: ""
                    val ts = doc.getTimestamp("lastTimestamp") ?: Timestamp.now()
                    val recipientName = doc.getString("recipientName_${otherId}") ?: "Talkora User"

                    list.add(
                        Conversation(
                            chatId = doc.id,
                            participantIds = participants,
                            recipientName = recipientName,
                            lastMessage = lastMsg,
                            lastTimestamp = ts
                        )
                    )
                }
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    // Real-Time Messages in Chat
    fun getMessagesLive(chatId: String): Flow<List<ChatMessage>> = callbackFlow {
        val listener = firestore.collection("conversations")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val messages = mutableListOf<ChatMessage>()
                snapshot?.documents?.forEach { doc ->
                    doc.toObject(ChatMessage::class.java)?.let { messages.add(it) }
                }
                trySend(messages)
            }
        awaitClose { listener.remove() }
    }

    // Send Message Real-Time
    suspend fun sendMessage(chatId: String, text: String, mediaUrl: String = "", type: String = "TEXT"): Result<Unit> = try {
        val uid = currentUserId ?: throw Exception("Not logged in")
        val msgId = firestore.collection("conversations").document(chatId).collection("messages").document().id

        val message = ChatMessage(
            messageId = msgId,
            senderId = uid,
            text = text,
            mediaUrl = mediaUrl,
            type = type,
            timestamp = Timestamp.now(),
            status = "SENT"
        )

        // 1. Save to messages subcollection
        firestore.collection("conversations").document(chatId).collection("messages").document(msgId).set(message).await()

        // 2. Update conversation header
        val headerUpdate = mapOf(
            "lastMessage" to if (type == "IMAGE") "📷 Photo" else text,
            "lastTimestamp" to Timestamp.now()
        )
        firestore.collection("conversations").document(chatId).set(headerUpdate, SetOptions.merge()).await()

        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // Find User by Phone/Email to Start Real Chat
    suspend fun startChatWith(query: String): Result<String> = try {
        val myUid = currentUserId ?: throw Exception("Please login first")
        val snapshot = firestore.collection("users")
            .whereEqualTo("phone", query.trim())
            .get().await()

        val otherDoc = snapshot.documents.firstOrNull() 
            ?: firestore.collection("users").whereEqualTo("email", query.trim()).get().await().documents.firstOrNull()
            ?: throw Exception("User not found with this Phone/Email")

        val otherUid = otherDoc.id
        val otherName = otherDoc.getString("name") ?: "Talkora User"

        // Generate deterministic chatId so duplicate chats are not created
        val chatId = if (myUid < otherUid) "${myUid}_${otherUid}" else "${otherUid}_${myUid}"

        val chatData = mapOf(
            "participantIds" to listOf(myUid, otherUid),
            "recipientName_${otherUid}" to otherName,
            "recipientName_${myUid}" to (auth.currentUser?.displayName ?: "Talkora User"),
            "lastMessage" to "Chat started",
            "lastTimestamp" to Timestamp.now()
        )
        firestore.collection("conversations").document(chatId).set(chatData, SetOptions.merge()).await()

        Result.success(chatId)
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun logout() {
        auth.signOut()
    }
}
