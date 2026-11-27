package com.lexicon.app.data.repository

import android.content.Context
import com.lexicon.app.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.ZoneId

/**
 * Single source of truth for all Lexicon data.
 * Uses:
 *  - Free Dictionary API over HttpURLConnection for word lookups
 *  - JSON file on internal storage for Word Bank + Points persistence
 */
class LexiconRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    // ─── Persistence file ────────────────────────────────────────────────────
    private val dataFile: File get() = File(context.filesDir, "lexicon_data.json")

    private fun loadStore(): AppStore {
        return try {
            if (dataFile.exists()) json.decodeFromString(dataFile.readText())
            else AppStore()
        } catch (e: Exception) {
            AppStore()
        }
    }

    private fun saveStore(store: AppStore) {
        dataFile.writeText(json.encodeToString(store))
    }

    // ─── Reactive state ──────────────────────────────────────────────────────
    private val _store = MutableStateFlow(loadStore())
    val store: StateFlow<AppStore> = _store.asStateFlow()

    private fun mutate(block: AppStore.() -> AppStore) {
        val updated = _store.value.block()
        _store.value = updated
        saveStore(updated)
    }

    // ─── Word of the Day ─────────────────────────────────────────────────────
    fun todayWotdWord(): String {
        val epoch = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        return CURATED_WORDS[(epoch % CURATED_WORDS.size).toInt()]
    }

    // ─── API Lookup ──────────────────────────────────────────────────────────
    suspend fun fetchWord(word: String): Result<WordEntry> = withContext(Dispatchers.IO) {
        try {
            val urlStr = "https://api.dictionaryapi.dev/api/v2/entries/en/$word"
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
            }
            if (conn.responseCode != 200) {
                return@withContext Result.failure(Exception("Word not found"))
            }
            val body = conn.inputStream.bufferedReader().readText()
            conn.disconnect()

            val entries: List<ApiWordEntry> = json.decodeFromString(body)
            val entry = entries.firstOrNull()
                ?: return@withContext Result.failure(Exception("No data"))

            val ipa = entry.phonetics.firstOrNull { !it.text.isNullOrBlank() }?.text
                ?: entry.phonetic ?: ""
            val firstMeaning = entry.meanings.firstOrNull()
            val pos = firstMeaning?.partOfSpeech ?: ""
            val firstDef = firstMeaning?.definitions?.firstOrNull()
            val definition = firstDef?.definition ?: ""
            val example = firstDef?.example ?: ""
            val synonyms = (firstMeaning?.synonyms ?: emptyList()) +
                    (firstDef?.synonyms ?: emptyList())
            val antonyms = (firstMeaning?.antonyms ?: emptyList()) +
                    (firstDef?.antonyms ?: emptyList())

            Result.success(
                WordEntry(
                    word = entry.word,
                    ipa = ipa,
                    phoneticGuide = buildPhoneticGuide(entry.word),
                    partOfSpeech = pos,
                    definition = definition,
                    example = example,
                    synonyms = synonyms.distinct().take(5),
                    antonyms = antonyms.distinct().take(5)
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun buildPhoneticGuide(word: String): String {
        // Simple syllable-chunker for display (approximate, not NLP-grade)
        val vowels = setOf('a', 'e', 'i', 'o', 'u')
        val sb = StringBuilder()
        var vowelCount = 0
        for ((i, ch) in word.withIndex()) {
            sb.append(ch)
            if (ch.lowercaseChar() in vowels) vowelCount++
            if (vowelCount == 2 && i < word.length - 2) {
                sb.append('-')
                vowelCount = 0
            }
        }
        return sb.toString().uppercase()
    }

    // ─── Word Bank CRUD ───────────────────────────────────────────────────────
    fun addToWordBank(entry: WordEntry) = mutate {
        val stored = entry.copy(dateAdded = System.currentTimeMillis()).toStored()
        copy(wordBank = wordBank + stored)
    }

    fun removeFromWordBank(word: String) = mutate {
        copy(wordBank = wordBank.filterNot { it.word.equals(word, ignoreCase = true) })
    }

    // ─── Points ───────────────────────────────────────────────────────────────
    fun addPoints(label: String, pts: Int) = mutate {
        val newEvent = StoredPointEvent(label, pts, System.currentTimeMillis())
        copy(
            totalPoints = totalPoints + pts,
            pointEvents = (listOf(newEvent) + pointEvents).take(50)
        )
    }

    // ─── Daily Challenge tracking ─────────────────────────────────────────────
    fun markDailyChallengeCompleted(dateKey: String) = mutate {
        copy(completedDailyChallenges = completedDailyChallenges + dateKey)
    }

    fun isDailyChallengeCompleted(dateKey: String): Boolean =
        _store.value.completedDailyChallenges.contains(dateKey)

    // ─── Sentence Grading Logic ───────────────────────────────────────────────
    fun gradeSentenceChallenge(sentence: String, wotd: String, wordBank: List<WordEntry>): GradeResult {
        val lower = sentence.lowercase()
        val wotdPresent = lower.contains(wotd.lowercase())
        if (!wotdPresent) {
            return GradeResult(
                totalPoints = 0,
                breakdown = mapOf("WOTD Usage" to 0),
                feedback = "⚠️ Your sentence must include today's Word of the Day: \"$wotd\". Try again!",
                wotdPresent = false
            )
        }

        // Base points
        val wotdPts = 20
        // Sophistication heuristic
        val wordCount = sentence.trim().split("\\s+".toRegex()).size
        val sophisticationPts = when {
            wordCount >= 20 -> 20
            wordCount >= 12 -> 14
            wordCount >= 7  -> 8
            else            -> 4
        }
        // Bonus for word bank words
        val usedBankWords = wordBank.filter {
            lower.contains(it.word.lowercase()) && !it.word.equals(wotd, ignoreCase = true)
        }
        val bonusPts = usedBankWords.size * 10

        val total = wotdPts + sophisticationPts + bonusPts
        val breakdown = buildMap {
            put("WOTD Usage", wotdPts)
            put("Sophistication", sophisticationPts)
            if (bonusPts > 0) put("Word Bank Bonus (×${usedBankWords.size})", bonusPts)
        }

        val feedbackLines = buildList {
            add("✅ Great — \"$wotd\" is used accurately.")
            if (usedBankWords.isNotEmpty()) {
                add("🌟 Bonus words woven in: ${usedBankWords.joinToString { "\"${it.word}\"" }}.")
            }
            if (wordCount < 10) add("💡 Try a longer, more complex sentence to earn more sophistication points.")
        }

        return GradeResult(
            totalPoints = total,
            breakdown = breakdown,
            feedback = feedbackLines.joinToString("\n"),
            wotdPresent = true
        )
    }

    fun gradeFreeformText(title: String, text: String): GradeResult {
        val sentences = text.trim().split("[.!?]+".toRegex()).filter { it.isNotBlank() }
        val wordCount = text.trim().split("\\s+".toRegex()).size

        // Grammar heuristic
        val grammarPts = when {
            wordCount >= 100 -> 30
            wordCount >= 50  -> 22
            wordCount >= 20  -> 16
            else             -> 10
        }
        val craftPts = when {
            sentences.size >= 8 -> 30
            sentences.size >= 4 -> 22
            sentences.size >= 2 -> 14
            else                -> 8
        }
        val total = grammarPts + craftPts
        val breakdown = mapOf(
            "Grammar & Mechanics" to grammarPts,
            "Storytelling & Craft" to craftPts
        )
        val feedback = buildList {
            add("📝 Submission: \"$title\" (${wordCount} words, ${sentences.size} sentences).")
            if (wordCount < 30) add("💡 Expand your writing — more words let the tutor assess structure and voice more deeply.")
            else add("✅ Good length. Focus on varying sentence rhythm for more impact.")
        }.joinToString("\n")

        return GradeResult(
            totalPoints = total,
            breakdown = breakdown,
            feedback = feedback
        )
    }

    fun gradePromptWriting(prompt: String, text: String): GradeResult {
        val wordCount = text.trim().split("\\s+".toRegex()).size
        val sentences = text.trim().split("[.!?]+".toRegex()).filter { it.isNotBlank() }

        val engPts = when {
            wordCount >= 80 -> 30
            wordCount >= 40 -> 22
            wordCount >= 15 -> 14
            else -> 8
        }
        val clarityPts = when {
            sentences.size >= 6 -> 25
            sentences.size >= 3 -> 18
            else -> 10
        }
        val storyPts = when {
            wordCount >= 60 && sentences.size >= 5 -> 25
            wordCount >= 30 -> 18
            else -> 10
        }

        val total = engPts + clarityPts + storyPts
        val breakdown = mapOf(
            "English Use" to engPts,
            "Clarity" to clarityPts,
            "Storytelling" to storyPts
        )
        val feedback = buildList {
            add("📖 Prompt: \"$prompt\"")
            if (wordCount < 20) add("💡 Aim for at least 50+ words to show range and structure.")
            else add("✅ Good attempt. Vary your sentence length for better rhythm.")
            if (storyPts >= 25) add("🌟 Strong narrative pull — excellent work!")
        }.joinToString("\n")

        return GradeResult(
            totalPoints = total,
            breakdown = breakdown,
            feedback = feedback
        )
    }

    // ─── Freeform Logs ───────────────────────────────────────────────────────
    fun saveLog(log: FreeformLog) = mutate {
        val existing = freeformLogs.indexOfFirst { it.id == log.id }
        val updated = if (existing >= 0) {
            freeformLogs.toMutableList().also { it[existing] = log }
        } else {
            listOf(log) + freeformLogs
        }
        copy(freeformLogs = updated.take(100))
    }

    fun deleteLog(id: String) = mutate {
        copy(freeformLogs = freeformLogs.filterNot { it.id == id })
    }

    // ─── Streaks ─────────────────────────────────────────────────────────────
    fun updateStreak() {
        val today = LocalDate.now(ZoneId.systemDefault()).toString()
        mutate {
            if (lastActivityDate == today) this
            else {
                val yesterday = LocalDate.now(ZoneId.systemDefault()).minusDays(1).toString()
                val newStreak = if (lastActivityDate == yesterday) streakDays + 1 else 1
                copy(streakDays = newStreak, lastActivityDate = today)
            }
        }
    }
}

// ─── Persistent Store Model ───────────────────────────────────────────────────

@kotlinx.serialization.Serializable
data class AppStore(
    val wordBank: List<StoredWordEntry> = emptyList(),
    val totalPoints: Int = 0,
    val pointEvents: List<StoredPointEvent> = emptyList(),
    val completedDailyChallenges: Set<String> = emptySet(),
    val freeformLogs: List<FreeformLog> = emptyList(),
    val streakDays: Int = 0,
    val lastActivityDate: String = "",
    val username: String = "Lexicophile"
)

@kotlinx.serialization.Serializable
data class StoredWordEntry(
    val word: String,
    val ipa: String,
    val phoneticGuide: String,
    val partOfSpeech: String,
    val definition: String,
    val example: String,
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList(),
    val pointsEarned: Int = 0,
    val dateAdded: Long = 0L
)

@kotlinx.serialization.Serializable
data class StoredPointEvent(
    val label: String,
    val points: Int,
    val timestamp: Long = 0L
)

@kotlinx.serialization.Serializable
data class FreeformLog(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val originalText: String,
    val totalPoints: Int,
    val breakdown: Map<String, Int>,
    val tutorNotes: String,
    val timestamp: Long = System.currentTimeMillis()
)

// Extension helpers for conversion
fun StoredWordEntry.toDomain() = WordEntry(
    word, ipa, phoneticGuide, partOfSpeech, definition, example,
    synonyms, antonyms, pointsEarned, dateAdded
)

fun WordEntry.toStored() = StoredWordEntry(
    word, ipa, phoneticGuide, partOfSpeech, definition, example,
    synonyms, antonyms, pointsEarned, dateAdded
)

fun StoredPointEvent.toDomain() = PointEvent(label, points, timestamp)
fun PointEvent.toStored() = StoredPointEvent(label, points, timestamp)
