package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class StudyStatus(val label: String) {
    NOT_STARTED("Not Started"),
    READING("Reading"),
    MEMORIZING("Hifz"),
    TAFSIR("Tafsir"),
    COMPLETED("Completed");

    companion object {
        fun fromRaw(raw: String?): StudyStatus =
            entries.firstOrNull { it.name == raw } ?: NOT_STARTED
    }
}

enum class SessionType(val label: String, val arabic: String) {
    TILAWAH("Tilawah", "تلاوة"),
    HIFZ("Hifz", "حفظ"),
    MURAJAAH("Muraja'ah", "مراجعة"),
    TAFSIR("Tafsir", "تفسير");

    companion object {
        fun fromRaw(raw: String?): SessionType =
            entries.firstOrNull { it.name == raw } ?: TILAWAH
    }
}

data class SurahInfo(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val meaning: String,
    val ayahCount: Int,
    val revelationType: String, // "Makki" or "Madani"
    val startJuz: Int
)

data class AuthenticHadith(
    val key: String,
    val arabicText: String,
    val translation: String,
    val narrator: String,
    val source: String,
    val grading: String,
    val topic: String,
    val benefit: String
)

@Keep
@IgnoreExtraProperties
data class SurahProgress(
    @DocumentId val id: String = "",
    val surahNumber: Int = 1,
    val status: String = StudyStatus.NOT_STARTED.name,
    val lastAyahRead: Int = 0,
    val memorizedAyahs: Int = 0,
    val tafsirSource: String = "Tafsir as-Sa'di",
    val studyNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: StudyStatus get() = StudyStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class TadabburReflection(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val surahNumber: Int = 1,
    val surahName: String = "Al-Fatihah",
    val ayahRange: String = "1-7",
    val tafsirReference: String = "Tafsir as-Sa'di",
    val promptMeaning: String = "",
    val promptAqidah: String = "",
    val promptGuidance: String = "",
    val promptAction: String = "",
    val personalNotes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudySession(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val sessionType: String = SessionType.TILAWAH.name,
    val surahName: String = "",
    val pagesRead: Int = 0,
    val minutesSpent: Int = 15,
    val note: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val parsedType: SessionType get() = SessionType.fromRaw(sessionType)
}

@Keep
@IgnoreExtraProperties
data class FavoriteHadith(
    @DocumentId val id: String = "",
    val hadithKey: String = "",
    val source: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserPreferences(
    @DocumentId val id: String = "",
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 6,
    val reminderMinute: Int = 0,
    val dailyPageGoal: Int = 4,
    val preferredTafsir: String = "Tafsir as-Sa'di",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
