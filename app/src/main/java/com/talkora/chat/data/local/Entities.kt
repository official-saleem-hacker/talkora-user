package com.talkora.chat.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val phone: String,
    val email: String,
    val name: String,
    val avatar: String,
    val shardId: String,
    val isBanned: Boolean = false,
    val authToken: String = ""
)

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val chatId: String,
    val recipientName: String,
    val recipientAvatar: String,
    val lastMessage: String,
    val timestamp: Long,
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val messageId: String,
    val chatId: String,
    val senderId: String,
    val text: String,
    val type: String, // TEXT, IMAGE, AUDIO
    val mediaUrl: String = "",
    val status: String, // PENDING, SENT, DELIVERED, READ
    val timestamp: Long,
    val replyMessageId: String? = null
)

@Dao
interface TalkoraDao {
    @Query("SELECT * FROM conversations ORDER BY isPinned DESC, timestamp DESC")
    fun getAllConversations(): Flow<List<ConversationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: ConversationEntity)

    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY timestamp ASC")
    fun getMessagesForChat(chatId: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Query("UPDATE messages SET status = :status WHERE messageId = :messageId")
    suspend fun updateMessageStatus(messageId: String, status: String)

    @Query("SELECT * FROM users LIMIT 1")
    suspend fun getCurrentUser(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCurrentUser(user: UserEntity)
}

@Database(entities = [UserEntity::class, ConversationEntity::class, MessageEntity::class], version = 1, exportSchema = false)
abstract class TalkoraDatabase : RoomDatabase() {
    abstract fun talkoraDao(): TalkoraDao

    companion object {
        @Volatile
        private var INSTANCE: TalkoraDatabase? = null

        fun getDatabase(context: android.content.Context): TalkoraDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TalkoraDatabase::class.java,
                    "talkora_local_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
