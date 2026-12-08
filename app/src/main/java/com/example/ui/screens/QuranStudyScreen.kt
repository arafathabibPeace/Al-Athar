package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DateStreakUtils
import com.example.data.QuranCatalog
import com.example.data.SessionType
import com.example.data.StudyStatus
import com.example.data.SurahInfo
import com.example.data.SurahProgress
import com.example.data.UiState
import com.example.ui.theme.ArabicScriptFamily
import kotlin.math.roundToInt

private enum class SurahFilter(val label: String) {
    ALL("All"),
    ACTIVE("In Progress"),
    COMPLETED("Completed"),
    MAKKI("Makki"),
    MADANI("Madani")
}

@Composable
fun QuranStudyScreen(
    surahProgressState: UiState<Map<Int, SurahProgress>>,
    defaultTafsir: String,
    isSaving: Boolean,
    showLogSessionDialog: Boolean,
    onDismissLogSession: () -> Unit,
    onOpenLogSession: () -> Unit,
    onSaveSurahProgress: (
        surahNumber: Int,
        status: StudyStatus,
        lastAyahRead: Int,
        memorizedAyahs: Int,
        tafsirSource: String,
        studyNote: String?,
        onDone: () -> Unit
    ) -> Unit,
    onLogSession: (
        dateKey: String,
        sessionType: SessionType,
        surahName: String,
        pagesRead: Int,
        minutesSpent: Int,
        note: String?,
        onDone: () -> Unit
    ) -> Unit,
    onReflectOnSurah: (SurahInfo, String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(SurahFilter.ALL) }
    var editingSurah by remember { mutableStateOf<SurahInfo?>(null) }

    val progressMap = (surahProgressState as? UiState.Success)?.data.orEmpty()

    val filteredSurahs = remember(searchQuery, selectedFilter, progressMap) {
        val q = searchQuery.trim().lowercase()
        QuranCatalog.surahs.filter { surah ->
            val prog = progressMap[surah.number]
            val matchesFilter = when (selectedFilter) {
                SurahFilter.ALL -> true
                SurahFilter.ACTIVE -> prog != null && prog.parsedStatus != StudyStatus.NOT_STARTED && prog.parsedStatus != StudyStatus.COMPLETED
                SurahFilter.COMPLETED -> prog?.parsedStatus == StudyStatus.COMPLETED
                SurahFilter.MAKKI -> surah.revelationType == "Makki"
                SurahFilter.MADANI -> surah.revelationType == "Madani"
            }
            val matchesQuery = q.isEmpty() ||
                surah.englishName.lowercase().contains(q) ||
                surah.meaning.lowercase().contains(q) ||
                surah.arabicName.contains(searchQuery.trim()) ||
                surah.number.toString() == q
            matchesFilter && matchesQuery
        }
    }

    val totalReadAyahs = remember(progressMap) { progressMap.values.sumOf { it.lastAyahRead } }
    val totalMemorizedAyahs = remember(progressMap) { progressMap.values.sumOf { it.memorizedAyahs } }
    val completedSurahs = remember(progressMap) {
        progressMap.values.count { it.parsedStatus == StudyStatus.COMPLETED }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Summary Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Qur'an Study Tracker",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "$completedSurahs / 114 Surahs completed",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                            Button(
                                onClick = onOpenLogSession,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("quran_log_session_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Log Session", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        val overallFraction = (totalReadAyahs.toFloat() / QuranCatalog.totalAyahs).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { overallFraction },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Read: $totalReadAyahs / ${QuranCatalog.totalAyahs} ayahs",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Hifz: $totalMemorizedAyahs ayahs",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Search Field
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search Surah by name, meaning, or number...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("surah_search_input")
                )
            }

            // Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SurahFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter.label) },
                            modifier = Modifier.testTag("surah_filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            if (surahProgressState is UiState.Loading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (surahProgressState is UiState.Error) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = surahProgressState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            if (filteredSurahs.isEmpty()) {
                item {
                    Text(
                        text = "No Surahs match your current filter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 28.dp)
                    )
                }
            } else {
                items(filteredSurahs, key = { it.number }) { surah ->
                    val progress = progressMap[surah.number]
                    SurahRowCard(
                        surah = surah,
                        progress = progress,
                        onClick = { editingSurah = surah }
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    editingSurah?.let { surah ->
        SurahProgressDialog(
            surah = surah,
            existing = progressMap[surah.number],
            defaultTafsir = defaultTafsir,
            isSaving = isSaving,
            onDismiss = { editingSurah = null },
            onSave = { status, lastAyah, memorized, tafsir, note ->
                onSaveSurahProgress(surah.number, status, lastAyah, memorized, tafsir, note) {
                    editingSurah = null
                }
            },
            onReflect = { ayahRange ->
                editingSurah = null
                onReflectOnSurah(surah, ayahRange)
            }
        )
    }

    if (showLogSessionDialog) {
        LogStudySessionDialog(
            isSaving = isSaving,
            onDismiss = onDismissLogSession,
            onSave = { type, surahName, pages, minutes, note ->
                onLogSession(DateStreakUtils.todayKey(), type, surahName, pages, minutes, note) {
                    onDismissLogSession()
                }
            }
        )
    }
}

@Composable
private fun SurahRowCard(
    surah: SurahInfo,
    progress: SurahProgress?,
    onClick: () -> Unit
) {
    val status = progress?.parsedStatus ?: StudyStatus.NOT_STARTED
    val lastRead = progress?.lastAyahRead ?: 0
    val memorized = progress?.memorizedAyahs ?: 0
    val readFraction = (lastRead.toFloat() / surah.ayahCount.coerceAtLeast(1)).coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (status == StudyStatus.COMPLETED)
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("surah_card_${surah.number}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (status == StudyStatus.COMPLETED) MaterialTheme.colorScheme.secondaryContainer
                            else MaterialTheme.colorScheme.primaryContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = surah.number.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (status == StudyStatus.COMPLETED) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = surah.englishName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${surah.meaning} · ${surah.ayahCount} ayahs · ${surah.revelationType}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = surah.arabicName,
                        fontFamily = ArabicScriptFamily,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (status != StudyStatus.NOT_STARTED) {
                        Text(
                            text = status.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (status == StudyStatus.COMPLETED) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            if (lastRead > 0 || memorized > 0) {
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { readFraction },
                    color = if (status == StudyStatus.COMPLETED) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Ayah $lastRead/${surah.ayahCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (memorized > 0) {
                        Text(
                            text = "Hifz: $memorized/${surah.ayahCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahProgressDialog(
    surah: SurahInfo,
    existing: SurahProgress?,
    defaultTafsir: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (StudyStatus, Int, Int, String, String?) -> Unit,
    onReflect: (String) -> Unit
) {
    var status by remember { mutableStateOf(existing?.parsedStatus ?: StudyStatus.READING) }
    var lastAyah by remember { mutableFloatStateOf((existing?.lastAyahRead ?: 0).toFloat()) }
    var memorized by remember { mutableFloatStateOf((existing?.memorizedAyahs ?: 0).toFloat()) }
    var tafsir by remember { mutableStateOf(existing?.tafsirSource ?: defaultTafsir) }
    var note by remember { mutableStateOf(existing?.studyNote.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${surah.number}. ${surah.englishName}",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "${surah.meaning} · Juz ${surah.startJuz} · ${surah.revelationType}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = surah.arabicName,
                    fontFamily = ArabicScriptFamily,
                    fontSize = 24.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Study Status", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StudyStatus.entries.forEach { option ->
                        FilterChip(
                            selected = status == option,
                            onClick = {
                                status = option
                                if (option == StudyStatus.COMPLETED) {
                                    lastAyah = surah.ayahCount.toFloat()
                                }
                            },
                            label = { Text(option.label) }
                        )
                    }
                }

                Column {
                    Text(
                        text = "Last Ayah Studied: ${lastAyah.roundToInt()} / ${surah.ayahCount}",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = lastAyah,
                        onValueChange = { lastAyah = it },
                        valueRange = 0f..surah.ayahCount.toFloat()
                    )
                }

                Column {
                    Text(
                        text = "Memorized (Hifz): ${memorized.roundToInt()} / ${surah.ayahCount}",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = memorized,
                        onValueChange = { memorized = it },
                        valueRange = 0f..surah.ayahCount.toFloat()
                    )
                }

                Text("Classical Tafsir Reference", style = MaterialTheme.typography.labelLarge)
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

                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 1000) note = it },
                    label = { Text("Brief Study Note (Optional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = {
                        val endAyah = lastAyah.roundToInt().coerceAtLeast(1)
                        val range = if (endAyah == 1) "1" else "1-$endAyah"
                        onReflect(range)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("surah_reflect_button")
                ) {
                    Icon(Icons.Filled.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Write Tadabbur on ${surah.englishName}")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        status,
                        lastAyah.roundToInt(),
                        memorized.roundToInt(),
                        tafsir,
                        note.ifBlank { null }
                    )
                },
                enabled = !isSaving,
                modifier = Modifier.testTag("surah_save_progress_button")
            ) {
                Text(if (isSaving) "Saving..." else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun LogStudySessionDialog(
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (SessionType, String, Int, Int, String?) -> Unit
) {
    var sessionType by remember { mutableStateOf(SessionType.TILAWAH) }
    var surahName by remember { mutableStateOf("Al-Baqarah") }
    var pagesText by remember { mutableStateOf("4") }
    var minutesText by remember { mutableStateOf("20") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Qur'an Study Session", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Study Type", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SessionType.entries.forEach { type ->
                        FilterChip(
                            selected = sessionType == type,
                            onClick = { sessionType = type },
                            label = { Text(type.label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = surahName,
                    onValueChange = { if (it.length <= 60) surahName = it },
                    label = { Text("Surah Studied") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = pagesText,
                        onValueChange = { pagesText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Pages") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minutesText,
                        onValueChange = { minutesText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Minutes") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 500) note = it },
                    label = { Text("Note (Optional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pages = (pagesText.toIntOrNull() ?: 0).coerceIn(0, 604)
                    val mins = (minutesText.toIntOrNull() ?: 15).coerceIn(1, 600)
                    onSave(sessionType, surahName.ifBlank { "Al-Fatihah" }, pages, mins, note.ifBlank { null })
                },
                enabled = !isSaving,
                modifier = Modifier.testTag("session_save_button")
            ) {
                Text(if (isSaving) "Saving..." else "Log Session")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
