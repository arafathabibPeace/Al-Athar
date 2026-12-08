package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOut
import com.example.data.AtharRepository
import com.example.data.DateStreakUtils
import com.example.data.QuranCatalog
import com.example.data.UserPreferences
import com.example.notifications.HadithReminderScheduler
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HadithScreen
import com.example.ui.screens.LogStudySessionDialog
import com.example.ui.screens.QuranStudyScreen
import com.example.ui.screens.ReflectionDraftRequest
import com.example.ui.screens.TadabburJournalScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.ArabicScriptFamily
import com.example.ui.theme.AtharTheme
import com.example.viewmodel.AtharViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

enum class AtharTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TODAY("today", R.string.nav_today, Icons.Filled.Home, Icons.Outlined.Home),
    QURAN("quran", R.string.nav_quran, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    JOURNAL("journal", R.string.nav_journal, Icons.Filled.EditNote, Icons.Outlined.EditNote),
    HADITH("hadith", R.string.nav_hadith, Icons.Filled.AutoStories, Icons.Outlined.AutoStories)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        HadithReminderScheduler.ensureNotificationChannel(this)
        setContent {
            AtharTheme {
                AtharAppRoot()
            }
        }
    }
}

@Composable
private fun AtharAppRoot() {
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedAtharShell(
                user = user,
                onSignedOut = { currentUser = null }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedAtharShell(
    user: FirebaseUser,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: AtharViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                AtharViewModel(AtharRepository(context.applicationContext))
            }
        }
    )

    val surahProgressState by viewModel.surahProgressState.collectAsStateWithLifecycle()
    val reflectionsState by viewModel.reflectionsState.collectAsStateWithLifecycle()
    val sessionsState by viewModel.studySessionsState.collectAsStateWithLifecycle()
    val streakStats by viewModel.streakStats.collectAsStateWithLifecycle()
    val favoriteHadiths by viewModel.favoriteHadithsState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferencesState.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AtharTab.TODAY) }
    var pendingDraft by remember { mutableStateOf<ReflectionDraftRequest?>(null) }
    var showLogSessionDialog by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Keep local AlarmManager schedule aligned with synced Firestore preferences
    LaunchedEffect(preferences.reminderEnabled, preferences.reminderHour, preferences.reminderMinute) {
        if (preferences.reminderEnabled && HadithReminderScheduler.hasNotificationPermission(context)) {
            HadithReminderScheduler.scheduleDailyReminder(
                context,
                preferences.reminderHour,
                preferences.reminderMinute
            )
        }
    }

    BackHandler(enabled = currentTab != AtharTab.TODAY) {
        currentTab = AtharTab.TODAY
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.app_arabic_title),
                        fontFamily = ArabicScriptFamily,
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(20.dp))
                    AtharTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = stringResource(tab.labelRes)
                                )
                            },
                            label = { Text(stringResource(tab.labelRes)) },
                            modifier = Modifier.testTag("nav_${tab.route}")
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.onBackground
                        ),
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.app_arabic_title),
                                    fontFamily = ArabicScriptFamily,
                                    fontSize = 22.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { showAccountDialog = true },
                                modifier = Modifier.testTag("account_settings_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val initial = user.displayName?.firstOrNull()?.uppercaseChar()?.toString()
                                    if (initial != null) {
                                        Text(
                                            text = initial,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    } else {
                                        Icon(
                                            Icons.Filled.Person,
                                            contentDescription = stringResource(R.string.cd_account),
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            AtharTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (currentTab == AtharTab.JOURNAL) {
                        FloatingActionButton(
                            onClick = {
                                pendingDraft = ReflectionDraftRequest(dateKey = DateStreakUtils.todayKey())
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("journal_fab_add")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Write daily reflection")
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentTab) {
                        AtharTab.TODAY -> TodayScreen(
                            userName = user.displayName,
                            surahProgressState = surahProgressState,
                            reflectionsState = reflectionsState,
                            sessionsState = sessionsState,
                            streakStats = streakStats,
                            favoriteHadithKeys = favoriteHadiths,
                            preferences = preferences,
                            onWriteReflection = {
                                currentTab = AtharTab.JOURNAL
                                pendingDraft = ReflectionDraftRequest(dateKey = DateStreakUtils.todayKey())
                            },
                            onLogSession = { showLogSessionDialog = true },
                            onToggleFavoriteHadith = viewModel::toggleFavoriteHadith,
                            onOpenHadithTab = { currentTab = AtharTab.HADITH },
                            onOpenJournalTab = { currentTab = AtharTab.JOURNAL }
                        )

                        AtharTab.QURAN -> QuranStudyScreen(
                            surahProgressState = surahProgressState,
                            defaultTafsir = preferences.preferredTafsir,
                            isSaving = isSaving,
                            showLogSessionDialog = false,
                            onDismissLogSession = { showLogSessionDialog = false },
                            onOpenLogSession = { showLogSessionDialog = true },
                            onSaveSurahProgress = viewModel::saveSurahProgress,
                            onLogSession = viewModel::logStudySession,
                            onReflectOnSurah = { surah, range ->
                                currentTab = AtharTab.JOURNAL
                                pendingDraft = ReflectionDraftRequest(
                                    dateKey = DateStreakUtils.todayKey(),
                                    initialSurah = surah,
                                    initialAyahRange = range
                                )
                            }
                        )

                        AtharTab.JOURNAL -> TadabburJournalScreen(
                            reflectionsState = reflectionsState,
                            streakStats = streakStats,
                            defaultTafsir = preferences.preferredTafsir,
                            isSaving = isSaving,
                            pendingDraft = pendingDraft,
                            onOpenDraft = { pendingDraft = it },
                            onDismissDraft = { pendingDraft = null },
                            onSaveReflection = viewModel::saveReflection,
                            onDeleteReflection = viewModel::deleteReflection
                        )

                        AtharTab.HADITH -> HadithScreen(
                            favoriteKeys = favoriteHadiths,
                            preferences = preferences,
                            onToggleFavorite = viewModel::toggleFavoriteHadith,
                            onUpdateReminder = { enabled, hour, minute ->
                                val timeStr = HadithReminderScheduler.formatTime(hour, minute)
                                viewModel.updatePreferences(
                                    reminderEnabled = enabled,
                                    reminderHour = hour,
                                    reminderMinute = minute,
                                    successMessage = if (enabled) "Daily Hadith reminder set for $timeStr."
                                    else "Daily Hadith reminder paused."
                                )
                            },
                            onShowMessage = viewModel::showMessage
                        )
                    }
                }
            }
        }
    }

    if (showLogSessionDialog) {
        LogStudySessionDialog(
            isSaving = isSaving,
            onDismiss = { showLogSessionDialog = false },
            onSave = { type, surahName, pages, minutes, note ->
                viewModel.logStudySession(
                    dateKey = DateStreakUtils.todayKey(),
                    sessionType = type,
                    surahName = surahName,
                    pagesRead = pages,
                    minutesSpent = minutes,
                    note = note
                ) {
                    showLogSessionDialog = false
                }
            }
        )
    }

    if (showAccountDialog) {
        AccountSettingsDialog(
            user = user,
            preferences = preferences,
            onDismiss = { showAccountDialog = false },
            onSaveGoals = { dailyGoal, preferredTafsir ->
                viewModel.updatePreferences(
                    dailyPageGoal = dailyGoal,
                    preferredTafsir = preferredTafsir,
                    successMessage = "Study preferences updated."
                ) {
                    showAccountDialog = false
                }
            },
            onSignOut = {
                showAccountDialog = false
                signOut(
                    credentialManager = credentialManager,
                    scope = scope,
                    onSignOutComplete = onSignedOut
                )
            }
        )
    }
}

@Composable
private fun AccountSettingsDialog(
    user: FirebaseUser,
    preferences: UserPreferences,
    onDismiss: () -> Unit,
    onSaveGoals: (Int, String) -> Unit,
    onSignOut: () -> Unit
) {
    var goalText by remember { mutableStateOf(preferences.dailyPageGoal.toString()) }
    var preferredTafsir by remember { mutableStateOf(preferences.preferredTafsir) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = user.displayName?.takeIf { it.isNotBlank() } ?: "Student of Knowledge",
                    style = MaterialTheme.typography.headlineSmall
                )
                user.email?.let { email ->
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                OutlinedTextField(
                    value = goalText,
                    onValueChange = { goalText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Daily Mushaf Page Goal (1–100)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Default Classical Tafsir", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QuranCatalog.classicalTafsirs.forEach { source ->
                        FilterChip(
                            selected = preferredTafsir == source,
                            onClick = { preferredTafsir = source },
                            label = { Text(source) }
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.sign_out))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val goal = (goalText.toIntOrNull() ?: 4).coerceIn(1, 100)
                    onSaveGoals(goal, preferredTafsir)
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
