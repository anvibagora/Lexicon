package com.lexicon.app.ui.screens.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lexicon.app.data.model.*
import com.lexicon.app.data.repository.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

class HomeViewModel(private val repository: LexiconRepository) : ViewModel() {

    private val _wotdEntry = MutableStateFlow<WordEntry?>(null)
    val wotdEntry: StateFlow<WordEntry?> = _wotdEntry.asStateFlow()

    private val _wotdLoading = MutableStateFlow(true)
    val wotdLoading: StateFlow<Boolean> = _wotdLoading.asStateFlow()

    private val _wotdError = MutableStateFlow<String?>(null)
    val wotdError: StateFlow<String?> = _wotdError.asStateFlow()

    // Sentence challenge state
    private val _sentenceInput = MutableStateFlow("")
    val sentenceInput: StateFlow<String> = _sentenceInput.asStateFlow()

    private val _gradeResult = MutableStateFlow<GradeResult?>(null)
    val gradeResult: StateFlow<GradeResult?> = _gradeResult.asStateFlow()

    private val _challengeSubmitted = MutableStateFlow(false)
    val challengeSubmitted: StateFlow<Boolean> = _challengeSubmitted.asStateFlow()

    // Freeform / My Space
    private val _mySpaceLogs = MutableStateFlow<List<FreeformLog>>(emptyList())
    val mySpaceLogs: StateFlow<List<FreeformLog>> = _mySpaceLogs.asStateFlow()

    private val _mySpaceInput = MutableStateFlow("")
    val mySpaceInput: StateFlow<String> = _mySpaceInput.asStateFlow()

    private val _mySpaceTitle = MutableStateFlow("")
    val mySpaceTitle: StateFlow<String> = _mySpaceTitle.asStateFlow()

    private val _mySpaceGrade = MutableStateFlow<GradeResult?>(null)
    val mySpaceGrade: StateFlow<GradeResult?> = _mySpaceGrade.asStateFlow()

    private val _showMySpace = MutableStateFlow(false)
    val showMySpace: StateFlow<Boolean> = _showMySpace.asStateFlow()

    // Prompt writing
    private val _showPrompt = MutableStateFlow(false)
    val showPrompt: StateFlow<Boolean> = _showPrompt.asStateFlow()

    private val _promptText = MutableStateFlow("")
    val promptText: StateFlow<String> = _promptText.asStateFlow()

    private val _promptGrade = MutableStateFlow<GradeResult?>(null)
    val promptGrade: StateFlow<GradeResult?> = _promptGrade.asStateFlow()

    private val _currentPrompt = MutableStateFlow(WRITING_PROMPTS.random())
    val currentPrompt: StateFlow<String> = _currentPrompt.asStateFlow()

    // Store state
    val store: StateFlow<AppStore> = repository.store

    val todayKey: String = LocalDate.now(ZoneId.systemDefault()).toString()

    init {
        loadWotd()
        viewModelScope.launch {
            repository.store.collect { s ->
                _mySpaceLogs.value = s.freeformLogs
                _challengeSubmitted.value = repository.isDailyChallengeCompleted(todayKey)
            }
        }
    }

    fun loadWotd() {
        viewModelScope.launch {
            _wotdLoading.value = true
            _wotdError.value = null
            val word = repository.todayWotdWord()
            repository.fetchWord(word).fold(
                onSuccess = {
                    _wotdEntry.value = it
                    _wotdLoading.value = false
                },
                onFailure = {
                    _wotdError.value = "Could not load today's word. Check your connection."
                    _wotdLoading.value = false
                }
            )
        }
    }

    fun setSentenceInput(s: String) { _sentenceInput.value = s }

    fun submitSentenceChallenge() {
        val wotd = _wotdEntry.value?.word ?: return
        val sentence = _sentenceInput.value.trim()
        if (sentence.isBlank()) return

        val wordBank = repository.store.value.wordBank.map { it.toDomain() }
        val result = repository.gradeSentenceChallenge(sentence, wotd, wordBank)
        _gradeResult.value = result

        if (result.wotdPresent) {
            repository.addPoints("Daily sentence", result.totalPoints)
            repository.markDailyChallengeCompleted(todayKey)
            repository.updateStreak()
            _challengeSubmitted.value = true
        }
    }

    // My Space
    fun toggleMySpace() { _showMySpace.value = !_showMySpace.value }
    fun setMySpaceTitle(s: String) { _mySpaceTitle.value = s }
    fun setMySpaceInput(s: String) { _mySpaceInput.value = s }

    fun submitMySpace() {
        val text = _mySpaceInput.value.trim()
        val title = _mySpaceTitle.value.ifBlank { "Untitled" }
        if (text.isBlank()) return

        val result = repository.gradeFreeformText(title, text)
        _mySpaceGrade.value = result
        repository.addPoints("My Space: $title", result.totalPoints)
        repository.updateStreak()

        val log = FreeformLog(
            title = title,
            originalText = text,
            totalPoints = result.totalPoints,
            breakdown = result.breakdown,
            tutorNotes = result.feedback
        )
        repository.saveLog(log)
        _mySpaceInput.value = ""
        _mySpaceTitle.value = ""
    }

    // Prompt Writing
    fun togglePrompt() { _showPrompt.value = !_showPrompt.value; _currentPrompt.value = WRITING_PROMPTS.random() }
    fun setPromptText(s: String) { _promptText.value = s }

    fun submitPrompt() {
        val text = _promptText.value.trim()
        if (text.isBlank()) return
        val prompt = _currentPrompt.value
        val result = repository.gradePromptWriting(prompt, text)
        _promptGrade.value = result
        repository.addPoints("Prompt: ${prompt.take(30)}…", result.totalPoints)
        repository.updateStreak()
        _promptText.value = ""
    }

    fun refreshPrompt() { _currentPrompt.value = WRITING_PROMPTS.random(); _promptGrade.value = null }

    // Factory
    companion object {
        fun factory(context: Context): ViewModelProvider.Factory {
            val app = context.applicationContext as com.lexicon.app.LexiconApplication
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    HomeViewModel(app.repository) as T
            }
        }
    }
}

val WRITING_PROMPTS = listOf(
    "Describe a walk through an ancient city at dawn.",
    "Argue for or against the value of solitude.",
    "Write the opening scene of a tense negotiation.",
    "Describe the feeling of encountering an old photograph.",
    "Write a speech defending intellectual humility.",
    "Describe rain from the perspective of the earth.",
    "Argue: is ambition a virtue or a vice?",
    "Write a letter to your past self about language.",
    "Describe the moment before a storm breaks.",
    "Defend the importance of beauty in everyday life."
)
