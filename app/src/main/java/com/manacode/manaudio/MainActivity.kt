package com.manacode.manaudio

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.manacode.manaudio.ManaudioRoot
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {

    private val openPlayerRequests = MutableStateFlow(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ManaudioApplication
        setContent {
            ManaudioRoot(app = app, openPlayerRequests = openPlayerRequests)
        }
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action == ACTION_OPEN_PLAYER) {
            openPlayerRequests.value += 1
            intent.action = null
        }
    }

    companion object {
        const val ACTION_OPEN_PLAYER = "com.manacode.manaudio.action.OPEN_PLAYER"
    }
}
