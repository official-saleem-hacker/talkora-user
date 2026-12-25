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
