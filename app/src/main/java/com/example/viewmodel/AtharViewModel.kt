package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AtharRepository
import com.example.data.AuthenticHadith
import com.example.data.DateStreakUtils
import com.example.data.SessionType
import com.example.data.StreakStats
import com.example.data.StudySession
import com.example.data.StudyStatus
import com.example.data.SurahProgress
import com.example.data.TadabburReflection
import com.example.data.UiState
import com.example.data.UserPreferences
import com.example.data.unwrapFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AtharViewModel(
    private val repository: AtharRepository
) : ViewModel() {

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    val surahProgressState: StateFlow<UiState<Map<Int, SurahProgress>>> =
        repository.observeSurahProgress()
            .map<List<SurahProgress>, UiState<Map<Int, SurahProgress>>> { list ->
                UiState.Success(list.associateBy { it.surahNumber })
            }
            .catch { error ->
                val fsErr = unwrapFirestoreException(error)
                if (fsErr == null && error is CancellationException) throw error
                emit(UiState.Error((fsErr ?: error).message ?: "Unable to load Qur'an progress."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val reflectionsState: StateFlow<UiState<List<TadabburReflection>>> =
        repository.observeReflections()
            .map<List<TadabburReflection>, UiState<List<TadabburReflection>>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = unwrapFirestoreException(error)
                if (fsErr == null && error is CancellationException) throw error
                emit(UiState.Error((fsErr ?: error).message ?: "Unable to load reflections."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val streakStats: StateFlow<StreakStats> = reflectionsState
        .map { state ->
            when (state) {
                is UiState.Success -> DateStreakUtils.calculateStreaks(
                    state.data.map { it.dateKey }.toSet()
                )
                else -> StreakStats(0, 0, 0)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = StreakStats(0, 0, 0)
        )

    val studySessionsState: StateFlow<UiState<List<StudySession>>> =
        repository.observeStudySessions()
            .map<List<StudySession>, UiState<List<StudySession>>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = unwrapFirestoreException(error)
                if (fsErr == null && error is CancellationException) throw error
                emit(UiState.Error((fsErr ?: error).message ?: "Unable to load study sessions."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val favoriteHadithsState: StateFlow<Set<String>> =
        repository.observeFavoriteHadiths()
            .catch { error ->
                val fsErr = unwrapFirestoreException(error)
                if (fsErr == null && error is CancellationException) throw error
                emit(emptySet())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptySet()
            )

    private val _hasSavedPreferencesDoc = MutableStateFlow(false)

    val preferencesState: StateFlow<UserPreferences> =
        repository.observePreferences()
            .map { prefs ->
                _hasSavedPreferencesDoc.value = prefs != null
                prefs ?: UserPreferences()
            }
            .catch { error ->
                val fsErr = unwrapFirestoreException(error)
                if (fsErr == null && error is CancellationException) throw error
                emit(UserPreferences())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UserPreferences()
            )

    fun saveSurahProgress(
        surahNumber: Int,
        status: StudyStatus,
        lastAyahRead: Int,
        memorizedAyahs: Int,
        tafsirSource: String,
        studyNote: String?,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val existing = (surahProgressState.value as? UiState.Success)?.data?.containsKey(surahNumber) == true
            val result = repository.saveSurahProgress(
                surahNumber = surahNumber,
                status = status,
                lastAyahRead = lastAyahRead,
                memorizedAyahs = memorizedAyahs,
                tafsirSource = tafsirSource,
                studyNote = studyNote,
                isExisting = existing
            )
            _isSaving.value = false
            result.fold(
                onSuccess = {
                    _snackbarMessages.tryEmit("Surah progress saved.")
                    onDone()
                },
                onFailure = {
                    _snackbarMessages.tryEmit(it.message ?: "Failed to save progress.")
                }
            )
        }
    }

    fun saveReflection(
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
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveReflection(
                existingId = existingId,
                dateKey = dateKey,
                surahNumber = surahNumber,
                surahName = surahName,
                ayahRange = ayahRange,
                tafsirReference = tafsirReference,
                promptMeaning = promptMeaning,
                promptAqidah = promptAqidah,
                promptGuidance = promptGuidance,
                promptAction = promptAction,
                personalNotes = personalNotes
            )
            _isSaving.value = false
            result.fold(
                onSuccess = {
                    _snackbarMessages.tryEmit(
                        if (existingId.isNullOrBlank()) "Tadabbur reflection saved." else "Reflection updated."
                    )
                    onDone()
                },
                onFailure = {
                    _snackbarMessages.tryEmit(it.message ?: "Failed to save reflection.")
                }
            )
        }
    }

    fun deleteReflection(reflectionId: String) {
        viewModelScope.launch {
            val result = repository.deleteReflection(reflectionId)
            result.fold(
                onSuccess = { _snackbarMessages.tryEmit("Reflection deleted.") },
                onFailure = { _snackbarMessages.tryEmit(it.message ?: "Failed to delete reflection.") }
            )
        }
    }

    fun logStudySession(
        dateKey: String,
        sessionType: SessionType,
        surahName: String,
        pagesRead: Int,
        minutesSpent: Int,
        note: String?,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.addStudySession(
                dateKey = dateKey,
                sessionType = sessionType,
                surahName = surahName,
                pagesRead = pagesRead,
                minutesSpent = minutesSpent,
                note = note
            )
            _isSaving.value = false
            result.fold(
                onSuccess = {
                    _snackbarMessages.tryEmit("Study session logged. BaarakAllahu feek.")
                    onDone()
                },
                onFailure = {
                    _snackbarMessages.tryEmit(it.message ?: "Failed to log study session.")
                }
            )
        }
    }

    fun deleteStudySession(sessionId: String) {
        viewModelScope.launch {
            val result = repository.deleteStudySession(sessionId)
            result.fold(
                onSuccess = { _snackbarMessages.tryEmit("Session removed.") },
                onFailure = { _snackbarMessages.tryEmit(it.message ?: "Could not remove session.") }
            )
        }
    }

    fun toggleFavoriteHadith(hadith: AuthenticHadith) {
        val currentlyFav = favoriteHadithsState.value.contains(hadith.key)
        viewModelScope.launch {
            val result = repository.toggleFavoriteHadith(hadith, currentlyFav)
            result.fold(
                onSuccess = {
                    _snackbarMessages.tryEmit(
                        if (currentlyFav) "Removed from favorites." else "Saved to favorite Hadith."
                    )
                },
                onFailure = {
                    _snackbarMessages.tryEmit(it.message ?: "Could not update favorite.")
                }
            )
        }
    }

    fun updatePreferences(
        reminderEnabled: Boolean = preferencesState.value.reminderEnabled,
        reminderHour: Int = preferencesState.value.reminderHour,
        reminderMinute: Int = preferencesState.value.reminderMinute,
        dailyPageGoal: Int = preferencesState.value.dailyPageGoal,
        preferredTafsir: String = preferencesState.value.preferredTafsir,
        successMessage: String? = "Settings saved.",
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.savePreferences(
                reminderEnabled = reminderEnabled,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute,
                dailyPageGoal = dailyPageGoal,
                preferredTafsir = preferredTafsir,
                isExisting = _hasSavedPreferencesDoc.value
            )
            result.fold(
                onSuccess = {
                    _hasSavedPreferencesDoc.value = true
                    if (!successMessage.isNullOrBlank()) {
                        _snackbarMessages.tryEmit(successMessage)
                    }
                    onDone()
                },
                onFailure = {
                    _snackbarMessages.tryEmit(it.message ?: "Failed to update settings.")
                }
            )
        }
    }

    fun showMessage(message: String) {
        _snackbarMessages.tryEmit(message)
    }
}
