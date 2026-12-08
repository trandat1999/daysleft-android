package com.datnuclear.daysleft.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.datnuclear.daysleft.R
import com.datnuclear.daysleft.data.EventRepository
import com.datnuclear.daysleft.data.ImageStore
import com.datnuclear.daysleft.domain.CountCopy
import com.datnuclear.daysleft.domain.DateMath
import com.datnuclear.daysleft.domain.EventSnapshot
import com.datnuclear.daysleft.domain.Theme
import com.datnuclear.daysleft.domain.parseHexColor
import com.datnuclear.daysleft.sharing.ShareRenderer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import javax.inject.Inject

@HiltViewModel
class EventDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: EventRepository,
    private val images: ImageStore,
) : ViewModel() {
    private val eventId: String = savedStateHandle.get<String>("eventId").orEmpty()
    private val _event = MutableStateFlow<EventSnapshot?>(null)
    private val _missing = MutableStateFlow(false)
    val event = _event.asStateFlow()
    val missing = _missing.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                val loaded = repository.get(eventId)
                _event.value = loaded
                _missing.value = loaded == null
                delay(30_000)
            }
        }
    }

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            val current = _event.value
            repository.delete(eventId)
            images.delete(current?.backgroundImagePath)
            onDone()
        }
    }

    fun togglePin() {
        val current = _event.value ?: return
        viewModelScope.launch { repository.upsert(current.copy(isPinned = !current.isPinned)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    viewModel: EventDetailViewModel = hiltViewModel(),
) {
    val event by viewModel.event.collectAsStateWithLifecycle()
    val missing by viewModel.missing.collectAsStateWithLifecycle()
    var confirm by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(event?.title ?: stringResource(R.string.app_name)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
            )
        },
    ) { padding ->
        val current = event
        if (current == null) {
            if (missing) {
                Text(stringResource(R.string.detail_missing), modifier = Modifier.padding(padding).padding(24.dp))
            }
            return@Scaffold
        }
        val zone = ZoneId.systemDefault()
        val now = Instant.now()
        val result = DateMath.evaluate(current, now, zone)
        val theme = Theme.byId(current.themeId)
        val description = CountCopy.accessibility(current, result)
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(theme.backgroundHexes.map { Color(parseHexColor(it)) }),
                        RoundedCornerShape(28.dp),
                    )
                    .semantics { contentDescription = description }
                    .padding(24.dp),
            ) {
                Text(listOfNotNull(current.emoji, current.title).joinToString(" "), color = Color(parseHexColor(theme.secondaryHex)))
                Text(
                    CountCopy.heroNumber(result),
                    color = Color(parseHexColor(theme.primaryHex)),
                    fontSize = 84.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(CountCopy.unitText(result, current.category), color = Color(parseHexColor(theme.secondaryHex)), style = MaterialTheme.typography.titleLarge)
                val breakdown = CountCopy.breakdown(result)
                if (breakdown.isNotBlank()) {
                    Text(breakdown, color = Color(parseHexColor(theme.secondaryHex)), modifier = Modifier.padding(top = 8.dp))
                }
            }
            val formatted = current.targetDate.atZone(zone).format(
                if (current.includesTime) DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
                else DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM),
            )
            Text(formatted)
            Button(onClick = { onEdit(current.id) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.detail_edit))
            }
            OutlinedButton(onClick = { viewModel.togglePin() }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(if (current.isPinned) R.string.action_unpin else R.string.action_pin))
            }
            OutlinedButton(
                onClick = { ShareRenderer.share(context, current, result, story = true) },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.detail_share_story)) }
            OutlinedButton(
                onClick = { ShareRenderer.share(context, current, result, story = false) },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.detail_share_square)) }
            TextButton(onClick = { confirm = true }) { Text(stringResource(R.string.detail_delete)) }
        }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(stringResource(R.string.detail_delete_title)) },
            text = { Text(stringResource(R.string.detail_delete_body)) },
            confirmButton = {
                TextButton(onClick = { viewModel.delete(onBack) }) { Text(stringResource(R.string.detail_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.editor_cancel)) }
            },
        )
    }
}
