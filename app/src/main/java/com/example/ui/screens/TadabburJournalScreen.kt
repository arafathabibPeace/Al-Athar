package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.DateStreakUtils
import com.example.data.QuranCatalog
import com.example.data.StreakStats
import com.example.data.SurahInfo
import com.example.data.TadabburReflection
import com.example.data.UiState

data class ReflectionDraftRequest(
    val existing: TadabburReflection? = null,
    val dateKey: String = DateStreakUtils.todayKey(),
    val initialSurah: SurahInfo = QuranCatalog.surahs.first(),
    val initialAyahRange: String = "1-7"
)

@Composable
fun TadabburJournalScreen(
    reflectionsState: UiState<List<TadabburReflection>>,
    streakStats: StreakStats,
    defaultTafsir: String,
    isSaving: Boolean,
    pendingDraft: ReflectionDraftRequest?,
    onOpenDraft: (ReflectionDraftRequest) -> Unit,
    onDismissDraft: () -> Unit,
    onSaveReflection: (
        existingId: String?,
        dateKey: String,
        surahNumber: Int,
        surahName: String,
        ayahRange: String,
        tafsirReference: String,
        promptMeaning: String,
        promptAqidah: String,
        promptGuidance: String,
        promptAction: String,
        personalNotes: String?,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteReflection: (String) -> Unit
) {
    val todayKey = remember { DateStreakUtils.todayKey() }
    val initialYm = remember { DateStreakUtils.currentYearMonth() }
    var visibleYear by remember { mutableIntStateOf(initialYm.first) }
    var visibleMonth by remember { mutableIntStateOf(initialYm.second) }
    var selectedDateKey by remember { mutableStateOf(todayKey) }
    var filterBySelectedDay by remember { mutableStateOf(false) }
    var deletingEntry by remember { mutableStateOf<TadabburReflection?>(null) }

    val reflections = (reflectionsState as? UiState.Success)?.data.orEmpty()
    val reflectedDates = remember(reflections) { reflections.map { it.dateKey }.toSet() }
    val monthCells = remember(visibleYear, visibleMonth) {
        DateStreakUtils.buildMonthCells(visibleYear, visibleMonth)
    }

    val displayedEntries = remember(reflections, filterBySelectedDay, selectedDateKey) {
        if (filterBySelectedDay) {
            reflections.filter { it.dateKey == selectedDateKey }
        } else {
            reflections
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Streak Metrics Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StreakStatTile(
                        icon = Icons.Filled.LocalFireDepartment,
                        value = "${streakStats.currentStreak}",
                        label = "Current Streak",
                        highlighted = streakStats.currentStreak > 0,
                        modifier = Modifier.weight(1f)
                    )
                    StreakStatTile(
                        icon = Icons.Filled.EmojiEvents,
                        value = "${streakStats.longestStreak}",
                        label = "Longest Streak",
                        highlighted = false,
                        modifier = Modifier.weight(1f)
                    )
                    StreakStatTile(
                        icon = Icons.Filled.CalendarMonth,
                        value = "${streakStats.totalDays}",
                        label = "Days Reflected",
                        highlighted = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 2. Interactive Monthly Streak Calendar
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    val (y, m) = DateStreakUtils.shiftMonth(visibleYear, visibleMonth, -1)
                                    visibleYear = y
                                    visibleMonth = m
                                },
                                modifier = Modifier.testTag("calendar_prev_month")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = stringResource(R.string.cd_previous_month)
                                )
                            }
                            Text(
                                text = DateStreakUtils.formatMonthYear(visibleYear, visibleMonth),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(
                                onClick = {
                                    val (y, m) = DateStreakUtils.shiftMonth(visibleYear, visibleMonth, 1)
                                    visibleYear = y
                                    visibleMonth = m
                                },
                                modifier = Modifier.testTag("calendar_next_month")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = stringResource(R.string.cd_next_month)
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        val dayHeaders = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                        Row(modifier = Modifier.fillMaxWidth()) {
                            dayHeaders.forEach { label ->
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        monthCells.chunked(7).forEach { week ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                week.forEach { cell ->
                                    val key = cell.dateKey
                                    val dayNum = cell.dayOfMonth
                                    if (key == null || dayNum == null) {
                                        Spacer(Modifier.weight(1f).aspectRatio(1f))
                                    } else {
                                        val hasEntry = reflectedDates.contains(key)
                                        val isToday = key == todayKey
                                        val isSelected = key == selectedDateKey && filterBySelectedDay

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .padding(2.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        hasEntry -> MaterialTheme.colorScheme.primary
                                                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                                                        else -> MaterialTheme.colorScheme.surface
                                                    }
                                                )
                                                .then(
                                                    when {
                                                        isSelected -> Modifier.border(
                                                            2.dp,
                                                            MaterialTheme.colorScheme.secondary,
                                                            CircleShape
                                                        )
                                                        isToday -> Modifier.border(
                                                            1.5.dp,
                                                            MaterialTheme.colorScheme.secondary,
                                                            CircleShape
                                                        )
                                                        else -> Modifier
                                                    }
                                                )
                                                .clickable {
                                                    selectedDateKey = key
                                                    filterBySelectedDay = true
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = dayNum.toString(),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (hasEntry || isToday) FontWeight.Bold else FontWeight.Normal,
                                                color = when {
                                                    hasEntry -> MaterialTheme.colorScheme.onPrimary
                                                    isToday -> MaterialTheme.colorScheme.secondary
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = !filterBySelectedDay,
                                    onClick = { filterBySelectedDay = false },
                                    label = { Text("All (${reflections.size})") }
                                )
                                FilterChip(
                                    selected = filterBySelectedDay,
                                    onClick = { filterBySelectedDay = true },
                                    label = { Text(if (selectedDateKey == todayKey) "Today" else selectedDateKey) }
                                )
                            }
                            TextButton(
                                onClick = {
                                    onOpenDraft(
                                        ReflectionDraftRequest(
                                            dateKey = if (filterBySelectedDay) selectedDateKey else todayKey
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("journal_new_entry_inline")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reflect")
                            }
                        }
                    }
                }
            }

            // 3. Entries List / Loading / Error / Empty State
            when (reflectionsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = reflectionsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    if (displayedEntries.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_empty_journal_1796693922518),
                                        contentDescription = stringResource(R.string.cd_empty_journal),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(160.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                    )
                                    Spacer(Modifier.height(16.dp))
                                    Text(
                                        text = if (filterBySelectedDay)
                                            "No reflection logged for ${DateStreakUtils.formatDisplayDate(selectedDateKey)}"
                                        else "Begin Your Tadabbur Journal",
                                        style = MaterialTheme.typography.titleLarge,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "\"This is a blessed Book which We have revealed to you, that they might reflect upon its verses.\" (Sad 38:29)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(16.dp))
                                    Button(
                                        onClick = {
                                            onOpenDraft(
                                                ReflectionDraftRequest(
                                                    dateKey = if (filterBySelectedDay) selectedDateKey else todayKey
                                                )
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.testTag("journal_empty_add_button")
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Write Daily Reflection")
                                    }
                                }
                            }
                        }
                    } else {
                        items(displayedEntries, key = { it.id }) { entry ->
                            ReflectionEntryCard(
                                entry = entry,
                                onEdit = {
                                    onOpenDraft(
                                        ReflectionDraftRequest(
                                            existing = entry,
                                            dateKey = entry.dateKey,
                                            initialSurah = QuranCatalog.getByNumber(entry.surahNumber),
                                            initialAyahRange = entry.ayahRange
                                        )
                                    )
                                },
                                onDelete = { deletingEntry = entry }
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(76.dp)) }
        }
    }

    pendingDraft?.let { draft ->
        ReflectionEditorDialog(
            draft = draft,
            defaultTafsir = defaultTafsir,
            isSaving = isSaving,
            onDismiss = onDismissDraft,
            onSave = { dateKey, surah, ayahRange, tafsir, meaning, aqidah, guidance, action, notes ->
                onSaveReflection(
                    draft.existing?.id,
                    dateKey,
                    surah.number,
                    surah.englishName,
                    ayahRange,
                    tafsir,
                    meaning,
                    aqidah,
                    guidance,
                    action,
                    notes
                ) {
                    onDismissDraft()
                }
            }
        )
    }

    deletingEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { deletingEntry = null },
            title = { Text("Delete Reflection?") },
            text = {
                Text("Remove your Tadabbur entry for ${entry.surahName} (${entry.surahNumber}:${entry.ayahRange}) on ${entry.dateKey}?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteReflection(entry.id)
                        deletingEntry = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingEntry = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun StreakStatTile(
    icon: ImageVector,
    value: String,
    label: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (highlighted) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (highlighted) MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlighted) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ReflectionEntryCard(
    entry: TadabburReflection,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reflection_card_${entry.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${entry.surahName} (${entry.surahNumber}:${entry.ayahRange})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${DateStreakUtils.formatDisplayDate(entry.dateKey)} · ${entry.tafsirReference}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(40.dp)) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = stringResource(R.string.cd_edit),
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete),
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(10.dp))

            PromptDisplaySection("Meaning & Tafsir", entry.promptMeaning)
            PromptDisplaySection("'Aqidah & Names of Allah", entry.promptAqidah)
            PromptDisplaySection("Commands, Warnings & Guidance", entry.promptGuidance)
            PromptDisplaySection("Practical Action ('Amal)", entry.promptAction)
            if (!entry.personalNotes.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "PERSONAL NOTES & FAWA'ID",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = entry.personalNotes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PromptDisplaySection(title: String, body: String) {
    if (body.isBlank()) return
    Column(modifier = Modifier.padding(bottom = 10.dp)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReflectionEditorDialog(
    draft: ReflectionDraftRequest,
    defaultTafsir: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        dateKey: String,
        surah: SurahInfo,
        ayahRange: String,
        tafsir: String,
        meaning: String,
        aqidah: String,
        guidance: String,
        action: String,
        notes: String?
    ) -> Unit
) {
    var selectedSurah by remember { mutableStateOf(draft.initialSurah) }
    var surahMenuExpanded by remember { mutableStateOf(false) }
    var ayahRange by remember { mutableStateOf(draft.existing?.ayahRange ?: draft.initialAyahRange) }
    var tafsir by remember { mutableStateOf(draft.existing?.tafsirReference ?: defaultTafsir) }
    var promptMeaning by remember { mutableStateOf(draft.existing?.promptMeaning.orEmpty()) }
    var promptAqidah by remember { mutableStateOf(draft.existing?.promptAqidah.orEmpty()) }
    var promptGuidance by remember { mutableStateOf(draft.existing?.promptGuidance.orEmpty()) }
    var promptAction by remember { mutableStateOf(draft.existing?.promptAction.orEmpty()) }
    var personalNotes by remember { mutableStateOf(draft.existing?.personalNotes.orEmpty()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    var meaningTipIndex by remember { mutableIntStateOf(0) }
    var aqidahTipIndex by remember { mutableIntStateOf(0) }
    var guidanceTipIndex by remember { mutableIntStateOf(0) }
    var actionTipIndex by remember { mutableIntStateOf(0) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler(onBack = onDismiss)
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header Bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onDismiss) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back)
                                )
                            }
                            Column {
                                Text(
                                    text = if (draft.existing == null) "New Tadabbur Entry" else "Edit Reflection",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = DateStreakUtils.formatDisplayDate(draft.dateKey),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Button(
                            onClick = {
                                val hasAnyText = listOf(
                                    promptMeaning, promptAqidah, promptGuidance, promptAction, personalNotes
                                ).any { it.isNotBlank() }
                                if (!hasAnyText) {
                                    validationError = "Please answer at least one reflection prompt or add a personal note."
                                    return@Button
                                }
                                validationError = null
                                onSave(
                                    draft.dateKey,
                                    selectedSurah,
                                    ayahRange.trim().ifBlank { "1" },
                                    tafsir,
                                    promptMeaning,
                                    promptAqidah,
                                    promptGuidance,
                                    promptAction,
                                    personalNotes.ifBlank { null }
                                )
                            },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("reflection_save_button")
                        ) {
                            Text(if (isSaving) "Saving..." else "Save")
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .align(Alignment.CenterHorizontally)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (validationError != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = validationError ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // Surah Dropdown + Ayah Range
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ExposedDropdownMenuBox(
                            expanded = surahMenuExpanded,
                            onExpandedChange = { surahMenuExpanded = !surahMenuExpanded },
                            modifier = Modifier.weight(1.7f)
                        ) {
                            OutlinedTextField(
                                value = "${selectedSurah.number}. ${selectedSurah.englishName}",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Surah") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = surahMenuExpanded) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = surahMenuExpanded,
                                onDismissRequest = { surahMenuExpanded = false }
                            ) {
                                QuranCatalog.surahs.forEach { surah ->
                                    DropdownMenuItem(
                                        text = { Text("${surah.number}. ${surah.englishName} (${surah.arabicName})") },
                                        onClick = {
                                            selectedSurah = surah
                                            ayahRange = if (surah.ayahCount <= 10) "1-${surah.ayahCount}" else "1-5"
                                            surahMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = ayahRange,
                            onValueChange = { if (it.length <= 30) ayahRange = it },
                            label = { Text("Ayahs") },
                            placeholder = { Text("1-7") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reflection_ayah_input")
                        )
                    }

                    // Classical Tafsir selector
                    Column {
                        Text("Tafsir Consulted", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            QuranCatalog.classicalTafsirs.forEach { source ->
                                FilterChip(
                                    selected = tafsir == source,
                                    onClick = { tafsir = source },
                                    label = { Text(source) }
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    StructuredPromptField(
                        title = "1. Understanding & Meaning (Tafsir)",
                        tips = QuranCatalog.tadabburPromptTips["meaning"].orEmpty(),
                        tipIndex = meaningTipIndex,
                        onCycleTip = { meaningTipIndex++ },
                        value = promptMeaning,
                        onValueChange = { if (it.length <= 2000) promptMeaning = it },
                        testTag = "reflection_prompt_meaning"
                    )

                    StructuredPromptField(
                        title = "2. 'Aqidah & Names of Allah",
                        tips = QuranCatalog.tadabburPromptTips["aqidah"].orEmpty(),
                        tipIndex = aqidahTipIndex,
                        onCycleTip = { aqidahTipIndex++ },
                        value = promptAqidah,
                        onValueChange = { if (it.length <= 2000) promptAqidah = it },
                        testTag = "reflection_prompt_aqidah"
                    )

                    StructuredPromptField(
                        title = "3. Commands, Warnings & Guidance",
                        tips = QuranCatalog.tadabburPromptTips["guidance"].orEmpty(),
                        tipIndex = guidanceTipIndex,
                        onCycleTip = { guidanceTipIndex++ },
                        value = promptGuidance,
                        onValueChange = { if (it.length <= 2000) promptGuidance = it },
                        testTag = "reflection_prompt_guidance"
                    )

                    StructuredPromptField(
                        title = "4. Practical Action ('Amal) & Du'a",
                        tips = QuranCatalog.tadabburPromptTips["action"].orEmpty(),
                        tipIndex = actionTipIndex,
                        onCycleTip = { actionTipIndex++ },
                        value = promptAction,
                        onValueChange = { if (it.length <= 2000) promptAction = it },
                        testTag = "reflection_prompt_action"
                    )

                    Column {
                        Text(
                            text = "Personal Notes & Scholarly Fawa'id (Optional)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = personalNotes,
                            onValueChange = { if (it.length <= 4000) personalNotes = it },
                            placeholder = { Text("Heart reflections, Arabic gems, quotes from the Salaf...") },
                            minLines = 3,
                            maxLines = 8,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reflection_personal_notes")
                        )
                    }

                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun StructuredPromptField(
    title: String,
    tips: List<String>,
    tipIndex: Int,
    onCycleTip: () -> Unit,
    value: String,
    onValueChange: (String) -> Unit,
    testTag: String
) {
    val activeTip = if (tips.isNotEmpty()) tips[tipIndex % tips.size] else ""
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            if (tips.size > 1) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onCycleTip)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Icon(
                        Icons.Filled.Lightbulb,
                        contentDescription = "Cycle prompt suggestion",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "New prompt",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
        if (activeTip.isNotEmpty()) {
            Text(
                text = activeTip,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            minLines = 2,
            maxLines = 6,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}
