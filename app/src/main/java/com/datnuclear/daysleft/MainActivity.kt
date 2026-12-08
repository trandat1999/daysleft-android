package com.datnuclear.daysleft

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.datnuclear.daysleft.ui.DaysLeftRoot
import com.datnuclear.daysleft.ui.theme.DaysLeftTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val deepLink = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        deepLink.value = intent.routeHint()
        setContent {
            DaysLeftTheme {
                DaysLeftRoot(deepLink = deepLink.value)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLink.value = intent.routeHint()
    }
}

private fun Intent.routeHint(): String? = data?.let { uri ->
    when (uri.host) {
        "event" -> uri.lastPathSegment?.let { "detail/$it" }
        "paywall" -> "paywall"
        else -> null
    }
}
