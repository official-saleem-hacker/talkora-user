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
