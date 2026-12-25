#!/bin/bash
set -e
echo "=================================================="
echo "    🚀 TALKORA USER APP AUTO-GENERATOR STARTED     "
echo "=================================================="

# 1. Project Directory Structure
mkdir -p app/src/main/java/com/talkora/chat/data/local
mkdir -p app/src/main/java/com/talkora/chat/data/remote
mkdir -p app/src/main/java/com/talkora/chat/data/model
mkdir -p app/src/main/java/com/talkora/chat/ui/screens
mkdir -p app/src/main/java/com/talkora/chat/ui/theme
mkdir -p app/src/main/res/values
mkdir -p app/src/main/res/drawable
mkdir -p app/src/main/res/xml
mkdir -p gradle/wrapper

# 2. settings.gradle.kts
cat << 'SETTINGS_EOF' > settings.gradle.kts
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "TalkoraChat"
include(":app")
SETTINGS_EOF

# 3. Root build.gradle.kts
cat << 'ROOT_BUILD_EOF' > build.gradle.kts
plugins {
    id("com.android.application") version "8.2.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.22" apply false
    id("com.google.gms.google-services") version "4.4.1" apply false
    id("com.google.devtools.ksp") version "1.9.22-1.0.17" apply false
}
ROOT_BUILD_EOF

# 4. gradle.properties
cat << 'PROPS_EOF' > gradle.properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
android.nonTransitiveRClass=true
kotlin.code.style=official
PROPS_EOF

# 5. App build.gradle.kts
cat << 'APP_BUILD_EOF' > app/build.gradle.kts
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.gms.google-services")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.talkora.chat"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.talkora.chat"
        minSdk = 26
        targetSdk = 34
        versionCode = 101
        versionName = "1.0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")

    // Jetpack Compose Material 3
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.biometric:biometric:1.2.0-alpha05")

    // Firebase BoM
    implementation(platform("com.google.firebase:firebase-bom:32.7.2"))
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-storage-ktx")
    implementation("com.google.firebase:firebase-messaging-ktx")

    // Room DB
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")

    // Coroutines & Networking (ImgBB & Gateway)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("io.coil-kt:coil-compose:2.5.0")
}
APP_BUILD_EOF

# 6. Embed User google-services.json
cat << 'GS_EOF' > app/google-services.json
{
  "project_info": {
    "project_number": "32423665530",
    "project_id": "talkora-6b85b",
    "storage_bucket": "talkora-6b85b.firebasestorage.app"
  },
  "client": [
    {
      "client_info": {
        "mobilesdk_app_id": "1:32423665530:android:17e15fafea047bb5fe80c3",
        "android_client_info": {
          "package_name": "com.talkora.chat"
        }
      },
      "oauth_client": [],
      "api_key": [
        {
          "current_key": "AIzaSyDs-nhO3vFFo8_fKe7Qf-eROmNPBtecx0w"
        }
      ],
      "services": {
        "appinvite_service": {
          "other_platform_oauth_client": []
        }
      }
    }
  ],
  "configuration_version": "1"
}
GS_EOF

# 7. AndroidManifest.xml
cat << 'MANIFEST_EOF' > app/src/main/AndroidManifest.xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <uses-permission android:name="android.permission.CAMERA" />
    <uses-permission android:name="android.permission.RECORD_AUDIO" />
    <uses-permission android:name="android.permission.VIBRATE" />
    <uses-permission android:name="android.permission.USE_BIOMETRIC" />
    <uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
    <uses-permission android:name="android.permission.READ_MEDIA_AUDIO" />

    <application
        android:name=".TalkoraApplication"
        android:allowBackup="true"
        android:icon="@android:drawable/sym_def_app_icon"
        android:label="Talkora"
        android:roundIcon="@android:drawable/sym_def_app_icon"
        android:supportsRtl="true"
        android:theme="@style/Theme.Talkora">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize"
            android:theme="@style/Theme.Talkora">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
MANIFEST_EOF

# 8. strings.xml & styles.xml
cat << 'STRINGS_EOF' > app/src/main/res/values/strings.xml
<resources>
    <string name="app_name">Talkora</string>
</resources>
STRINGS_EOF

cat << 'THEMES_EOF' > app/src/main/res/values/themes.xml
<resources>
    <style name="Theme.Talkora" parent="android:Theme.Material.Light.NoActionBar">
        <item name="android:statusBarColor">#075E54</item>
        <item name="android:navigationBarColor">#128C7E</item>
    </style>
</resources>
THEMES_EOF

# 9. Kotlin Application Class
cat << 'APP_CLASS_EOF' > app/src/main/java/com/talkora/chat/TalkoraApplication.kt
package com.talkora.chat

import android.app.Application
import com.google.firebase.FirebaseApp
import com.talkora.chat.data.local.TalkoraDatabase
import com.talkora.chat.data.remote.FirebaseShardManager

class TalkoraApplication : Application() {
    lateinit var database: TalkoraDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        database = TalkoraDatabase.getDatabase(this)
        
        // Gateway listener se dynamic Shards initialize karega
        FirebaseShardManager.initGatewayListener(this)
    }
}
APP_CLASS_EOF

# 10. Local Room Entities & DAO
cat << 'LOCAL_DB_EOF' > app/src/main/java/com/talkora/chat/data/local/Entities.kt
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
LOCAL_DB_EOF

# 11. ImgBB Uploader Integration
cat << 'IMGBB_EOF' > app/src/main/java/com/talkora/chat/data/remote/ImgBBUploader.kt
package com.talkora.chat.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File

object ImgBBUploader {
    private const val API_KEY = "4f38972579278a8ed030ea57fbddc6cd"
    private val client = OkHttpClient()

    suspend fun uploadImage(file: File): Result<String> = withContext(Dispatchers.IO) {
        try {
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("image", file.name, file.asRequestBody())
                .build()

            val request = Request.Builder()
                .url("https://api.imgbb.com/1/upload?key=$API_KEY")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""
            val json = JSONObject(responseBody)

            if (json.getBoolean("success")) {
                val url = json.getJSONObject("data").getString("url")
                Result.success(url)
            } else {
                Result.failure(Exception("ImgBB Upload Failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
IMGBB_EOF

# 12. Dynamic Firebase Shard Manager
cat << 'SHARD_EOF' > app/src/main/java/com/talkora/chat/data/remote/FirebaseShardManager.kt
package com.talkora.chat.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.ConcurrentHashMap

data class ShardNode(
    val shardId: String = "",
    val projectId: String = "",
    val apiKey: String = "",
    val applicationId: String = "",
    val storageBucket: String = "",
    val isAcceptingNewUsers: Boolean = true
)

object FirebaseShardManager {
    private val shardFirestoreInstances = ConcurrentHashMap<String, FirebaseFirestore>()
    var activeShardId: String = "shard_alpha"

    fun initGatewayListener(context: Context) {
        val defaultFirestore = FirebaseFirestore.getInstance()
        // Listen to Admin Central Config
        defaultFirestore.collection("system_config").document("gateway")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || !snapshot.exists()) return@addSnapshotListener
                
                // Read Active Shards defined by Admin
                val shardsList = snapshot.get("active_shards") as? List<Map<String, Any>> ?: return@addSnapshotListener
                for (shardMap in shardsList) {
                    val shard = ShardNode(
                        shardId = shardMap["shard_id"] as? String ?: "",
                        projectId = shardMap["project_id"] as? String ?: "",
                        apiKey = shardMap["api_key"] as? String ?: "",
                        applicationId = shardMap["application_id"] as? String ?: "",
                        storageBucket = shardMap["storage_bucket"] as? String ?: "",
                        isAcceptingNewUsers = shardMap["is_accepting_new_users"] as? Boolean ?: false
                    )
                    registerShard(context, shard)
                }
            }
    }

    private fun registerShard(context: Context, shard: ShardNode) {
        if (shardFirestoreInstances.containsKey(shard.shardId) || shard.projectId.isEmpty()) return

        try {
            val options = FirebaseOptions.Builder()
                .setProjectId(shard.projectId)
                .setApiKey(shard.apiKey)
                .setApplicationId(shard.applicationId)
                .setStorageBucket(shard.storageBucket)
                .build()

            val customApp = FirebaseApp.initializeApp(context, options, shard.shardId)
            val firestoreInstance = FirebaseFirestore.getInstance(customApp)
            shardFirestoreInstances[shard.shardId] = firestoreInstance
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getFirestore(shardId: String = activeShardId): FirebaseFirestore {
        return shardFirestoreInstances[shardId] ?: FirebaseFirestore.getInstance()
    }
}
SHARD_EOF

# 13. Theme Colors & Styling
cat << 'THEME_EOF' > app/src/main/java/com/talkora/chat/ui/theme/Theme.kt
package com.talkora.chat.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TalkoraGreen = Color(0xFF075E54)
val TalkoraLightGreen = Color(0xFF25D366)
val TalkoraTeal = Color(0xFF128C7E)
val TalkoraBackground = Color(0xFFECE5DD)
val BubbleOutgoing = Color(0xFFE7FFDB)
val BubbleIncoming = Color(0xFFFFFFFF)

private val DarkColorScheme = darkColorScheme(
    primary = TalkoraTeal,
    secondary = TalkoraLightGreen,
    background = Color(0xFF121B22),
    surface = Color(0xFF1F2C34)
)

private val LightColorScheme = lightColorScheme(
    primary = TalkoraGreen,
    secondary = TalkoraLightGreen,
    background = Color(0xFFF0F2F5),
    surface = Color.White
)

@Composable
fun TalkoraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography(),
        content = content
    )
}
THEME_EOF

# 14. UI Screens (Auth, Chat List, Chat Detail, Settings)
cat << 'SCREENS_EOF' > app/src/main/java/com/talkora/chat/ui/screens/Screens.kt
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
SCREENS_EOF

# 15. MainActivity.kt
cat << 'MAIN_ACT_EOF' > app/src/main/java/com/talkora/chat/MainActivity.kt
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
MAIN_ACT_EOF

echo ""
echo "=================================================="
echo "  ✅ TALKORA USER APP PROJECT GENERATED SUCCESSFULLY!"
echo "=================================================="
echo "Project Path: $(pwd)"
echo "Package: com.talkora.chat"
echo "ImgBB API Key: 4f38972579278a8ed030ea57fbddc6cd [Configured]"
echo "Firebase Sharding: talkora-6b85b [Configured]"
echo "=================================================="
