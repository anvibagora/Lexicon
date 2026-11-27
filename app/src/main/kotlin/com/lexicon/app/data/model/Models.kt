package com.lexicon.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ─── Free Dictionary API Response ────────────────────────────────────────────

@Serializable
data class ApiWordEntry(
    val word: String = "",
    val phonetic: String? = null,
    val phonetics: List<ApiPhonetic> = emptyList(),
    val meanings: List<ApiMeaning> = emptyList(),
    val sourceUrls: List<String> = emptyList()
)

@Serializable
data class ApiPhonetic(
    val text: String? = null,
    val audio: String? = null
)

@Serializable
data class ApiMeaning(
    val partOfSpeech: String = "",
    val definitions: List<ApiDefinition> = emptyList(),
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList()
)

@Serializable
data class ApiDefinition(
    val definition: String = "",
    val example: String? = null,
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList()
)

// ─── App Domain Models ────────────────────────────────────────────────────────

data class WordEntry(
    val word: String,
    val ipa: String,
    val phoneticGuide: String,          // e.g. "per-spi-KAY-shus"
    val partOfSpeech: String,
    val definition: String,
    val example: String,
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList(),
    val pointsEarned: Int = 0,
    val dateAdded: Long = System.currentTimeMillis()
)

// ─── Points / Medal System ────────────────────────────────────────────────────

enum class Medal(val label: String, val threshold: Int, val colorHex: String) {
    BRONZE("Bronze Lexicographer", 0, "#F26B3A"),
    SILVER("Silver Stylist", 500, "#BFC47A"),
    GOLD("Gold Rhetorician", 1500, "#F2D16B"),
    PLATINUM("Platinum Laureate", 3000, "#B6A2F0")
}

fun Medal.next(): Medal? = Medal.entries.firstOrNull { it.threshold > this.threshold }

fun medalForPoints(pts: Int): Medal =
    Medal.entries.filter { pts >= it.threshold }.maxByOrNull { it.threshold } ?: Medal.BRONZE

// ─── WOTD Curated List ────────────────────────────────────────────────────────

val CURATED_WORDS = listOf(
    "perspicacious", "ephemeral", "laconic", "obfuscate", "sanguine",
    "mellifluous", "equanimity", "sesquipedalian", "loquacious", "serendipity",
    "sophistry", "verisimilitude", "quixotic", "inveterate", "recalcitrant",
    "perfidious", "peripatetic", "tendentious", "propitious", "sagacious",
    "lugubrious", "mendacious", "pellucid", "desultory", "trenchant",
    "garrulous", "fatuous", "inimical", "vociferous", "querulous",
    "circumspect", "dilettante", "enervate", "fastidious", "grandiloquent",
    "impecunious", "insolent", "labyrinthine", "magnanimous", "nefarious",
    "obstreperous", "pernicious", "punctilious", "redoubtable", "sardonic",
    "taciturn", "unctuous", "vapid", "winsome", "zealous"
)

// ─── Sentence Challenge / Freeform Feedback ───────────────────────────────────

data class GradeResult(
    val totalPoints: Int,
    val breakdown: Map<String, Int>,
    val feedback: String,
    val correctedVersion: String? = null,
    val wotdPresent: Boolean = true
)

data class PointEvent(
    val label: String,
    val points: Int,
    val timestamp: Long = System.currentTimeMillis()
)
