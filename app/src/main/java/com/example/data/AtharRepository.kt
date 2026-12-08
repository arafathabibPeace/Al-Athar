package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AtharRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Please sign in with Google to access your study records.")
        }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    // --- SURAH PROGRESS ---

    fun observeSurahProgress(): Flow<List<SurahProgress>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/surahProgress"
        emitAll(
            userDoc(uid).collection("surahProgress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SurahProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreException(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveSurahProgress(
        surahNumber: Int,
        status: StudyStatus,
        lastAyahRead: Int,
        memorizedAyahs: Int,
        tafsirSource: String,
        studyNote: String?,
        isExisting: Boolean
    ): Result<Unit> {
        val uidPreview = auth.currentUser?.uid ?: "unauthenticated"
        val docId = "surah_$surahNumber"
        var docPath = "users/$uidPreview/surahProgress/$docId"
        return try {
            val uid = requireUserId()
            val surah = QuranCatalog.getByNumber(surahNumber)
            require(surahNumber in 1..114) { "Invalid Surah number" }
            val safeLastAyah = lastAyahRead.coerceIn(0, surah.ayahCount)
            val safeMemorized = memorizedAyahs.coerceIn(0, surah.ayahCount)
            val safeTafsir = tafsirSource.trim().ifBlank { "Tafsir as-Sa'di" }.take(60)
            val safeNote = studyNote?.trim()?.takeIf { it.isNotEmpty() }?.take(1000)

            val docRef = userDoc(uid).collection("surahProgress").document(docId)
            docPath = docRef.path

            if (isExisting) {
                val updateMap = mutableMapOf<String, Any?>(
                    "status" to status.name,
                    "lastAyahRead" to safeLastAyah,
                    "memorizedAyahs" to safeMemorized,
                    "tafsirSource" to safeTafsir,
                    "studyNote" to safeNote,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updateMap).await()
            } else {
                val createMap = mapOf<String, Any?>(
                    "surahNumber" to surahNumber,
                    "status" to status.name,
                    "lastAyahRead" to safeLastAyah,
                    "memorizedAyahs" to safeMemorized,
                    "tafsirSource" to safeTafsir,
                    "studyNote" to safeNote,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isExisting) OperationType.UPDATE else OperationType.CREATE,
                docPath
            )
            Result.failure(e)
        }
    }

    // --- TADABBUR REFLECTIONS ---

    fun observeReflections(): Flow<List<TadabburReflection>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/reflections"
        emitAll(
            userDoc(uid).collection("reflections")
                .orderBy("dateKey", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TadabburReflection::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreException(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveReflection(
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
        personalNotes: String?
    ): Result<Unit> {
        val uidPreview = auth.currentUser?.uid ?: "unauthenticated"
        var docPath = "users/$uidPreview/reflections/${existingId ?: "new"}"
        return try {
            val uid = requireUserId()
            require(DateStreakUtils.isValidDateKey(dateKey)) { "Date must be formatted as YYYY-MM-DD." }
            require(surahNumber in 1..114) { "Invalid Surah selection." }
            val safeSurahName = surahName.trim().ifBlank { QuranCatalog.getByNumber(surahNumber).englishName }.take(60)
            val safeAyahRange = ayahRange.trim().ifBlank { "1" }.take(30)
            val safeTafsir = tafsirReference.trim().ifBlank { "Tafsir as-Sa'di" }.take(60)
            val safeMeaning = promptMeaning.trim().take(2000)
            val safeAqidah = promptAqidah.trim().take(2000)
            val safeGuidance = promptGuidance.trim().take(2000)
            val safeAction = promptAction.trim().take(2000)
            val safeNotes = personalNotes?.trim()?.takeIf { it.isNotEmpty() }?.take(4000)

            require(
                safeMeaning.isNotEmpty() || safeAqidah.isNotEmpty() ||
                    safeGuidance.isNotEmpty() || safeAction.isNotEmpty() ||
                    !safeNotes.isNullOrEmpty()
            ) { "Please write at least one reflection prompt or personal note." }

            val col = userDoc(uid).collection("reflections")
            if (!existingId.isNullOrBlank()) {
                val docRef = col.document(existingId)
                docPath = docRef.path
                val updateMap = mapOf<String, Any?>(
                    "dateKey" to dateKey,
                    "surahNumber" to surahNumber,
                    "surahName" to safeSurahName,
                    "ayahRange" to safeAyahRange,
                    "tafsirReference" to safeTafsir,
                    "promptMeaning" to safeMeaning,
                    "promptAqidah" to safeAqidah,
                    "promptGuidance" to safeGuidance,
                    "promptAction" to safeAction,
                    "personalNotes" to safeNotes,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updateMap).await()
            } else {
                val docRef = col.document()
                docPath = docRef.path
                val createMap = mapOf<String, Any?>(
                    "dateKey" to dateKey,
                    "surahNumber" to surahNumber,
                    "surahName" to safeSurahName,
                    "ayahRange" to safeAyahRange,
                    "tafsirReference" to safeTafsir,
                    "promptMeaning" to safeMeaning,
                    "promptAqidah" to safeAqidah,
                    "promptGuidance" to safeGuidance,
                    "promptAction" to safeAction,
                    "personalNotes" to safeNotes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (existingId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE,
                docPath
            )
            Result.failure(e)
        }
    }

    suspend fun deleteReflection(reflectionId: String): Result<Unit> {
        val uidPreview = auth.currentUser?.uid ?: "unauthenticated"
        var docPath = "users/$uidPreview/reflections/$reflectionId"
        return try {
            val uid = requireUserId()
            require(reflectionId.isNotBlank()) { "Reflection ID cannot be blank." }
            val docRef = userDoc(uid).collection("reflections").document(reflectionId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- STUDY SESSIONS ---

    fun observeStudySessions(): Flow<List<StudySession>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/studySessions"
        emitAll(
            userDoc(uid).collection("studySessions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudySession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreException(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addStudySession(
        dateKey: String,
        sessionType: SessionType,
        surahName: String,
        pagesRead: Int,
        minutesSpent: Int,
        note: String?
    ): Result<Unit> {
        val uidPreview = auth.currentUser?.uid ?: "unauthenticated"
        var docPath = "users/$uidPreview/studySessions"
        return try {
            val uid = requireUserId()
            require(DateStreakUtils.isValidDateKey(dateKey)) { "Invalid date key." }
            val safeSurah = surahName.trim().ifBlank { "Al-Fatihah" }.take(60)
            val safePages = pagesRead.coerceIn(0, 604)
            val safeMinutes = minutesSpent.coerceIn(1, 600)
            val safeNote = note?.trim()?.takeIf { it.isNotEmpty() }?.take(500)

            val docRef = userDoc(uid).collection("studySessions").document()
            docPath = docRef.path
            val payload = mapOf<String, Any?>(
                "dateKey" to dateKey,
                "sessionType" to sessionType.name,
                "surahName" to safeSurah,
                "pagesRead" to safePages,
                "minutesSpent" to safeMinutes,
                "note" to safeNote,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteStudySession(sessionId: String): Result<Unit> {
        val uidPreview = auth.currentUser?.uid ?: "unauthenticated"
        var docPath = "users/$uidPreview/studySessions/$sessionId"
        return try {
            val uid = requireUserId()
            require(sessionId.isNotBlank()) { "Session ID cannot be blank." }
            val docRef = userDoc(uid).collection("studySessions").document(sessionId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- FAVORITE HADITHS ---

    fun observeFavoriteHadiths(): Flow<Set<String>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/favoriteHadiths"
        emitAll(
            userDoc(uid).collection("favoriteHadiths")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FavoriteHadith::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.hadithKey.ifBlank { it.id } }.toSet()
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreException(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun toggleFavoriteHadith(hadith: AuthenticHadith, currentlyFavorite: Boolean): Result<Unit> {
        val uidPreview = auth.currentUser?.uid ?: "unauthenticated"
        var docPath = "users/$uidPreview/favoriteHadiths/${hadith.key}"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("favoriteHadiths").document(hadith.key)
            docPath = docRef.path
            if (currentlyFavorite) {
                docRef.delete().await()
            } else {
                val payload = mapOf(
                    "hadithKey" to hadith.key.take(64),
                    "source" to hadith.source.take(120),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (currentlyFavorite) OperationType.DELETE else OperationType.CREATE,
                docPath
            )
            Result.failure(e)
        }
    }

    // --- USER PREFERENCES ---

    fun observePreferences(): Flow<UserPreferences?> = flow {
        val uid = requireUserId()
        val path = "users/$uid/preferences/main"
        emitAll(
            userDoc(uid).collection("preferences").document("main")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserPreferences::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreException(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun savePreferences(
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        dailyPageGoal: Int,
        preferredTafsir: String,
        isExisting: Boolean
    ): Result<Unit> {
        val uidPreview = auth.currentUser?.uid ?: "unauthenticated"
        var docPath = "users/$uidPreview/preferences/main"
        return try {
            val uid = requireUserId()
            val safeHour = reminderHour.coerceIn(0, 23)
            val safeMinute = reminderMinute.coerceIn(0, 59)
            val safeGoal = dailyPageGoal.coerceIn(1, 100)
            val safeTafsir = preferredTafsir.trim().ifBlank { "Tafsir as-Sa'di" }.take(60)
            val docRef = userDoc(uid).collection("preferences").document("main")
            docPath = docRef.path

            if (isExisting) {
                docRef.update(
                    mapOf(
                        "reminderEnabled" to reminderEnabled,
                        "reminderHour" to safeHour,
                        "reminderMinute" to safeMinute,
                        "dailyPageGoal" to safeGoal,
                        "preferredTafsir" to safeTafsir,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "reminderEnabled" to reminderEnabled,
                        "reminderHour" to safeHour,
                        "reminderMinute" to safeMinute,
                        "dailyPageGoal" to safeGoal,
                        "preferredTafsir" to safeTafsir,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isExisting) OperationType.UPDATE else OperationType.CREATE,
                docPath
            )
            Result.failure(e)
        }
    }
}
