package com.datnuclear.daysleft.ui.eventlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.datnuclear.daysleft.R
import com.datnuclear.daysleft.data.EventRepository
import com.datnuclear.daysleft.data.ImageStore
import com.datnuclear.daysleft.data.SettingsStore
import com.datnuclear.daysleft.domain.CountCopy
import com.datnuclear.daysleft.domain.DateMath
import com.datnuclear.daysleft.domain.EventSnapshot
import com.datnuclear.daysleft.domain.EventSorting
import com.datnuclear.daysleft.domain.FreeTier
import com.datnuclear.daysleft.domain.Theme
import com.datnuclear.daysleft.domain.parseHexColor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class EventListViewModel @Inject constructor(
    private val repository: EventRepository,
    private val settings: SettingsStore,
    private val images: ImageStore,
) : ViewModel() {
    private val ticker = flow {
        while (true) {
            emit(Instant.now())
            delay(60_000)
        }
    }
    val events = ticker.flatMapLatest { now ->
        repository.observeAll().map { EventSorting.nearestFirst(it, now, ZoneId.systemDefault()) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var pendingDelete: EventSnapshot? = null

    fun requestCreate(onAllowed: () -> Unit, onPaywall: () -> Unit) {
        viewModelScope.launch {
            val pro = settings.isPro.first()
            val count = repository.count()
            if (FreeTier.canCreateEvent(count, pro)) onAllowed() else onPaywall()
        }
    }

    fun delete(event: EventSnapshot) {
        pendingDelete = event
        viewModelScope.launch { repository.delete(event.id) }
    }

    fun undo() {
        val event = pendingDelete ?: return
        pendingDelete = null
        viewModelScope.launch { repository.upsert(event) }
    }

    fun commitDelete() {
        images.delete(pendingDelete?.backgroundImagePath)
        pendingDelete = null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventListScreen(
    onAdd: () -> Unit,
    onOpen: (String) -> Unit,
    onSettings: () -> Unit,
    onPaywall: () -> Unit,
    viewModel: EventListViewModel = hiltViewModel(),
) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val deleted = stringResource(R.string.list_deleted)
    val undo = stringResource(R.string.action_undo)
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.list_title)) },
                actions = {
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.list_settings_content_description))
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.requestCreate(onAdd, onPaywall) }) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.list_add_content_description))
            }
        },
    ) { padding ->
        if (events.isEmpty()) {
            Column(
                Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(stringResource(R.string.list_empty_title), style = MaterialTheme.typography.headlineLarge)
                Text(stringResource(R.string.list_empty_body), modifier = Modifier.padding(top = 8.dp))
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(padding)) {
                items(events, key = { it.id }) { event ->
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { value ->
                            if (value == SwipeToDismissBoxValue.EndToStart) {
                                viewModel.delete(event)
                                scope.launch {
                                    val result = snackbar.showSnackbar(deleted, undo)
                                    if (result == SnackbarResult.ActionPerformed) viewModel.undo() else viewModel.commitDelete()
                                }
                                true
                            } else {
                                false
                            }
                        },
                    )
                    SwipeToDismissBox(
                        state = dismissState,
                        enableDismissFromStartToEnd = false,
                        backgroundContent = {},
                    ) {
                        EventCard(event, onClick = { onOpen(event.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun EventCard(event: EventSnapshot, onClick: () -> Unit) {
    val zone = ZoneId.systemDefault()
    val result = DateMath.evaluate(event, Instant.now(), zone)
    val theme = Theme.byId(event.themeId)
    val description = CountCopy.accessibility(event, result)
    val brush = Brush.linearGradient(theme.backgroundHexes.map { Color(parseHexColor(it)) })
    Column(
        Modifier
            .fillMaxWidth()
            .background(brush, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = description }
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                listOfNotNull(event.emoji, event.title).joinToString(" "),
                color = Color(parseHexColor(theme.secondaryHex)),
                maxLines = 2,
            )
        }
        Text(
            CountCopy.heroNumber(result),
            color = Color(parseHexColor(theme.primaryHex)),
            fontSize = 56.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Text(CountCopy.unitText(result, event.category), color = Color(parseHexColor(theme.secondaryHex)))
    }
}
