package com.datnuclear.daysleft.ui.editor

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.datnuclear.daysleft.R
import com.datnuclear.daysleft.data.EventRepository
import com.datnuclear.daysleft.data.ImageStore
import com.datnuclear.daysleft.data.SettingsStore
import com.datnuclear.daysleft.domain.CountMode
import com.datnuclear.daysleft.domain.EventCategory
import com.datnuclear.daysleft.domain.EventSnapshot
import com.datnuclear.daysleft.domain.FreeTier
import com.datnuclear.daysleft.domain.RepeatRule
import com.datnuclear.daysleft.domain.Theme
import com.datnuclear.daysleft.ui.themes.ThemePickerDialog
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import javax.inject.Inject

data class EditorForm(
    val loaded: Boolean = false,
    val existing: Boolean = false,
    val title: String = "",
    val emoji: String = "",
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime = LocalTime.of(9, 0),
    val includesTime: Boolean = false,
    val category: EventCategory = EventCategory.LOVE,
    val mode: CountMode = CountMode.AUTO,
    val repeatRule: RepeatRule = RepeatRule.NONE,
    val offsets: Set<Int> = setOf(1, 0),
    val themeId: String = Theme.DEFAULT_ID,
    val photoPath: String? = null,
    val pinned: Boolean = false,
    val titleError: Boolean = false,
    val isPro: Boolean = false,
)

@HiltViewModel
class EventEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: EventRepository,
    private val settings: SettingsStore,
    private val images: ImageStore,
) : ViewModel() {
    private val eventId: String? = savedStateHandle.get<String>("eventId")?.takeUnless { it == "new" }
    private val zone = ZoneId.systemDefault()
    private val _form = MutableStateFlow(EditorForm())
    val form = _form.asStateFlow()

    init {
        viewModelScope.launch {
            val pro = settings.isPro.first()
            val existing = eventId?.let { repository.get(it) }
            _form.value = if (existing == null) {
                EditorForm(loaded = true, isPro = pro)
            } else {
                val zoned = existing.targetDate.atZone(zone)
                EditorForm(
                    loaded = true,
                    existing = true,
                    title = existing.title,
                    emoji = existing.emoji.orEmpty(),
                    date = zoned.toLocalDate(),
                    time = zoned.toLocalTime(),
                    includesTime = existing.includesTime,
                    category = existing.category,
                    mode = existing.mode,
                    repeatRule = existing.repeatRule,
                    offsets = existing.notifyOffsets.toSet(),
                    themeId = existing.themeId,
                    photoPath = existing.backgroundImagePath,
                    pinned = existing.isPinned,
                    isPro = pro,
                )
            }
        }
    }

    fun update(block: (EditorForm) -> EditorForm) {
        _form.value = block(_form.value)
    }

    fun attachPhoto(uri: Uri) {
        viewModelScope.launch {
            val path = withContext(Dispatchers.IO) { images.saveBackground(uri) } ?: return@launch
            val previous = _form.value.photoPath
            _form.value = _form.value.copy(photoPath = path)
            if (previous != null && previous != path) withContext(Dispatchers.IO) { images.delete(previous) }
        }
    }

    fun save(onSaved: () -> Unit, onPaywall: () -> Unit) {
        val current = _form.value
        if (current.title.isBlank()) {
            _form.value = current.copy(titleError = true)
            return
        }
        viewModelScope.launch {
            val pro = settings.isPro.first()
            val theme = Theme.byId(current.themeId)
            if (!FreeTier.canUseTheme(theme.isPremium, pro)) {
                onPaywall()
                return@launch
            }
            if (eventId == null && !FreeTier.canCreateEvent(repository.count(), pro)) {
                onPaywall()
                return@launch
            }
            val instant = if (current.includesTime) {
                current.date.atTime(current.time).atZone(zone).toInstant()
            } else {
                current.date.atStartOfDay(zone).toInstant()
            }
            val previous = eventId?.let { repository.get(it) }
            repository.upsert(
                EventSnapshot(
                    id = eventId ?: EventSnapshot.newId(),
                    title = current.title.trim(),
                    targetDate = instant,
                    zoneId = zone.id,
                    includesTime = current.includesTime,
                    mode = current.mode,
                    category = current.category,
                    emoji = current.emoji.trim().take(16).ifBlank { null },
                    themeId = current.themeId,
                    backgroundImagePath = current.photoPath,
                    repeatRule = current.repeatRule,
                    notifyOffsets = current.offsets.sortedDescending(),
                    isPinned = current.pinned,
                    sortOrder = previous?.sortOrder ?: repository.count(),
                    createdAt = previous?.createdAt ?: Instant.now(),
                ),
            )
            onSaved()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EventEditorScreen(
    onBack: () -> Unit,
    onPaywall: () -> Unit,
    viewModel: EventEditorViewModel = hiltViewModel(),
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    if (!form.loaded) return
    var showDate by rememberSaveable { mutableStateOf(false) }
    var showTime by rememberSaveable { mutableStateOf(false) }
    var showThemes by rememberSaveable { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.attachPhoto(uri)
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (form.existing) R.string.editor_edit_title else R.string.editor_new_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = form.title,
                onValueChange = { viewModel.update { form -> form.copy(title = it, titleError = false) } },
                label = { Text(stringResource(R.string.editor_name)) },
                isError = form.titleError,
                supportingText = if (form.titleError) {
                    { Text(stringResource(R.string.editor_name_error)) }
                } else {
                    null
                },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = form.emoji,
                onValueChange = { viewModel.update { form -> form.copy(emoji = it.take(16)) } },
                label = { Text(stringResource(R.string.editor_emoji)) },
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(onClick = { showDate = true }) {
                Text("${stringResource(R.string.editor_date)}: ${form.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))}")
            }
            RowSwitch(stringResource(R.string.editor_include_time), form.includesTime) {
                viewModel.update { form -> form.copy(includesTime = it) }
            }
            if (form.includesTime) {
                TextButton(onClick = { showTime = true }) {
                    Text("${stringResource(R.string.editor_time)}: ${form.time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))}")
                }
            }
            Text(stringResource(R.string.editor_category), style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EventCategory.entries.forEach { category ->
                    FilterChip(
                        selected = form.category == category,
                        onClick = { viewModel.update { it.copy(category = category) } },
                        label = { Text(categoryLabel(category)) },
                    )
                }
            }
            Text(stringResource(R.string.editor_mode))
            ModeRow(form.mode) { viewModel.update { form -> form.copy(mode = it) } }
            Text(stringResource(R.string.editor_repeat))
            RepeatRow(form.repeatRule) { viewModel.update { form -> form.copy(repeatRule = it) } }
            Text(stringResource(R.string.editor_reminders))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(7 to R.string.reminder_week, 1 to R.string.reminder_day, 0 to R.string.reminder_same_day).forEach { (offset, label) ->
                    FilterChip(
                        selected = offset in form.offsets,
                        onClick = {
                            viewModel.update { current ->
                                val next = current.offsets.toMutableSet()
                                if (!next.add(offset)) next.remove(offset)
                                current.copy(offsets = next)
                            }
                        },
                        label = { Text(stringResource(label)) },
                    )
                }
            }
            TextButton(onClick = { showThemes = true }) {
                Text("${stringResource(R.string.editor_theme)}: ${themeLabel(form.themeId)}")
            }
            TextButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                Text(stringResource(R.string.editor_photo))
            }
            if (form.photoPath != null) {
                TextButton(onClick = { viewModel.update { it.copy(photoPath = null) } }) {
                    Text(stringResource(R.string.editor_photo_remove))
                }
            }
            RowSwitch(stringResource(R.string.editor_pin), form.pinned) { viewModel.update { form -> form.copy(pinned = it) } }
            Button(onClick = { viewModel.save(onBack, onPaywall) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.editor_save))
            }
        }
    }
    if (showDate) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = form.date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            yearRange = 1970..2100,
        )
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        viewModel.update { it.copy(date = date) }
                    }
                    showDate = false
                }) { Text(stringResource(R.string.editor_ok)) }
            },
        ) { DatePicker(state = state) }
    }
    if (showTime) {
        val state = rememberTimePickerState(form.time.hour, form.time.minute, is24Hour = false)
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showTime = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.update { it.copy(time = LocalTime.of(state.hour, state.minute)) }
                    showTime = false
                }) { Text(stringResource(R.string.editor_ok)) }
            },
            text = { TimePicker(state) },
        )
    }
    if (showThemes) {
        ThemePickerDialog(
            selectedId = form.themeId,
            isPro = form.isPro,
            onDismiss = { showThemes = false },
            onSelect = { theme ->
                if (!FreeTier.canUseTheme(theme.isPremium, form.isPro)) onPaywall()
                else viewModel.update { it.copy(themeId = theme.id) }
                showThemes = false
            },
        )
    }
}

@Composable
private fun RowSwitch(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, modifier = Modifier.weight(1f).padding(end = 12.dp))
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModeRow(selected: CountMode, onSelect: (CountMode) -> Unit) {
    val items = CountMode.entries
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        items.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = selected == mode,
                onClick = { onSelect(mode) },
                shape = SegmentedButtonDefaults.itemShape(index, items.size),
            ) { Text(modeLabel(mode)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RepeatRow(selected: RepeatRule, onSelect: (RepeatRule) -> Unit) {
    val items = RepeatRule.entries
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        items.forEachIndexed { index, rule ->
            SegmentedButton(
                selected = selected == rule,
                onClick = { onSelect(rule) },
                shape = SegmentedButtonDefaults.itemShape(index, items.size),
            ) { Text(repeatLabel(rule)) }
        }
    }
}

@Composable
private fun categoryLabel(category: EventCategory): String = stringResource(
    when (category) {
        EventCategory.LOVE -> R.string.category_love
        EventCategory.FAMILY -> R.string.category_family
        EventCategory.SCHOOL -> R.string.category_school
        EventCategory.TRAVEL -> R.string.category_travel
        EventCategory.HOLIDAY -> R.string.category_holiday
        EventCategory.PERSONAL -> R.string.category_personal
        EventCategory.OTHER -> R.string.category_other
    },
)

@Composable
private fun modeLabel(mode: CountMode): String = stringResource(
    when (mode) {
        CountMode.COUNTDOWN -> R.string.mode_countdown
        CountMode.COUNT_UP -> R.string.mode_count_up
        CountMode.AUTO -> R.string.mode_auto
    },
)

@Composable
private fun repeatLabel(rule: RepeatRule): String = stringResource(
    when (rule) {
        RepeatRule.NONE -> R.string.repeat_none
        RepeatRule.YEARLY -> R.string.repeat_yearly
        RepeatRule.MONTHLY -> R.string.repeat_monthly
    },
)

@Composable
fun themeLabel(id: String): String = stringResource(
    when (id) {
        "minimal-light" -> R.string.theme_minimal_light
        "minimal-dark" -> R.string.theme_minimal_dark
        "polaroid" -> R.string.theme_polaroid
        "poster" -> R.string.theme_poster
        "progress" -> R.string.theme_progress
        "calendar" -> R.string.theme_calendar
        "neon" -> R.string.theme_neon
        else -> R.string.theme_sunset
    },
)
