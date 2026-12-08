package com.datnuclear.daysleft.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.lifecycle.lifecycleScope
import com.datnuclear.daysleft.MainActivity
import com.datnuclear.daysleft.R
import com.datnuclear.daysleft.data.DaysLeftDatabase
import com.datnuclear.daysleft.data.SettingsStore
import com.datnuclear.daysleft.data.WidgetBindingEntity
import com.datnuclear.daysleft.data.toSnapshot
import com.datnuclear.daysleft.domain.EventSorting
import com.datnuclear.daysleft.domain.EventSnapshot
import com.datnuclear.daysleft.domain.FreeTier
import com.datnuclear.daysleft.ui.theme.DaysLeftTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

@AndroidEntryPoint
class WidgetConfigActivity : ComponentActivity() {
    @Inject lateinit var database: DaysLeftDatabase
    @Inject lateinit var settings: SettingsStore

    private var events by mutableStateOf<List<EventSnapshot>>(emptyList())
    private var isPro by mutableStateOf(false)

    private val appWidgetId: Int by lazy {
        intent?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            ?: AppWidgetManager.INVALID_APPWIDGET_ID
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED, resultIntent())
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }
        lifecycleScope.launch {
            val zone = ZoneId.systemDefault()
            events = EventSorting.nearestFirst(
                database.events().getAll().map { it.toSnapshot() },
                Instant.now(),
                zone,
            )
            isPro = settings.isPro.first()
        }
        setContent {
            DaysLeftTheme {
                ConfigScreen(
                    large = isLargeProvider(),
                    events = events,
                    isPro = isPro,
                    onPick = { choose(it.id) },
                    onAddLarge = { choose(events.firstOrNull()?.id) },
                    onOpenApp = { openApp(null) },
                    onPaywall = { openApp("daysleft://paywall") },
                )
            }
        }
    }

    private fun isLargeProvider(): Boolean {
        val info = AppWidgetManager.getInstance(this).getAppWidgetInfo(appWidgetId)
        return info?.provider?.className?.endsWith("LargeWidgetReceiver") == true
    }

    private fun choose(eventId: String?) {
        if (isLargeProvider() && !FreeTier.canUseLargeWidget(isPro)) {
            openApp("daysleft://paywall")
            return
        }
        lifecycleScope.launch {
            if (eventId != null) {
                database.widgets().upsert(WidgetBindingEntity(appWidgetId, eventId))
            }
            setResult(RESULT_OK, resultIntent())
            try {
                updateWidget()
            } catch (_: Exception) {
                // The launcher still binds the widget, and the next update reads the binding.
            }
            finish()
        }
    }

    private suspend fun updateWidget() {
        val glanceId = GlanceAppWidgetManager(this).getGlanceIdBy(appWidgetId)
        val widget = when {
            isLargeProvider() -> LargeGlanceWidget()
            callingProviderEndsWith("MediumWidgetReceiver") -> MediumGlanceWidget()
            else -> SmallGlanceWidget()
        }
        widget.update(this, glanceId)
    }

    private fun callingProviderEndsWith(suffix: String): Boolean {
        val info = AppWidgetManager.getInstance(this).getAppWidgetInfo(appWidgetId)
        return info?.provider?.className?.endsWith(suffix) == true
    }

    private fun openApp(uri: String?) {
        startActivity(Intent(this, MainActivity::class.java).apply {
            if (uri != null) data = android.net.Uri.parse(uri)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        })
        finish()
    }

    private fun resultIntent() = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConfigScreen(
    large: Boolean,
    events: List<EventSnapshot>,
    isPro: Boolean,
    onPick: (EventSnapshot) -> Unit,
    onAddLarge: () -> Unit,
    onOpenApp: () -> Unit,
    onPaywall: () -> Unit,
) {
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(if (large) R.string.config_large_title else R.string.config_title)) }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            if (large && !FreeTier.canUseLargeWidget(isPro)) {
                Text(stringResource(R.string.config_large_body))
                Button(onClick = onPaywall, modifier = Modifier.padding(top = 16.dp)) {
                    Text(stringResource(R.string.config_see_plans))
                }
                return@Column
            }
            if (events.isEmpty()) {
                Text(stringResource(R.string.config_empty))
                Button(onClick = onOpenApp, modifier = Modifier.padding(top = 16.dp)) {
                    Text(stringResource(R.string.config_open_app))
                }
                return@Column
            }
            if (large) {
                Text(stringResource(R.string.config_large_body))
                Button(onClick = onAddLarge, modifier = Modifier.padding(top = 16.dp)) {
                    Text(stringResource(R.string.config_large_add))
                }
            }
            LazyColumn {
                items(events, key = { it.id }) { event ->
                    ListItem(
                        headlineContent = { Text(listOfNotNull(event.emoji, event.title).joinToString(" ")) },
                        modifier = Modifier.clickable { onPick(event) },
                    )
                }
            }
        }
    }
}
