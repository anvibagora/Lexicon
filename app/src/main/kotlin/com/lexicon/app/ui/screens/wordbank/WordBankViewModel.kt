package com.lexicon.app.ui.screens.wordbank

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lexicon.app.data.model.WordEntry
import com.lexicon.app.data.repository.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class WordBankViewModel(private val repository: LexiconRepository) : ViewModel() {

    val store: StateFlow<AppStore> = repository.store

    private val _searchInput = MutableStateFlow("")
    val searchInput: StateFlow<String> = _searchInput.asStateFlow()

    private val _lookupResult = MutableStateFlow<WordEntry?>(null)
    val lookupResult: StateFlow<WordEntry?> = _lookupResult.asStateFlow()

    private val _lookupLoading = MutableStateFlow(false)
    val lookupLoading: StateFlow<Boolean> = _lookupLoading.asStateFlow()

    private val _lookupError = MutableStateFlow<String?>(null)
    val lookupError: StateFlow<String?> = _lookupError.asStateFlow()

    private val _addedConfirmation = MutableStateFlow<String?>(null)
    val addedConfirmation: StateFlow<String?> = _addedConfirmation.asStateFlow()

    fun setSearchInput(s: String) { _searchInput.value = s }

    fun lookupWord() {
        val word = _searchInput.value.trim().lowercase()
        if (word.isBlank()) return
        viewModelScope.launch {
            _lookupLoading.value = true
            _lookupError.value = null
            _lookupResult.value = null
            _addedConfirmation.value = null
            repository.fetchWord(word).fold(
                onSuccess = {
                    _lookupResult.value = it
                    _lookupLoading.value = false
                },
                onFailure = {
                    _lookupError.value = "\"$word\" not found. Try a different spelling."
                    _lookupLoading.value = false
                }
            )
        }
    }

    fun addLookupToWordBank() {
        val entry = _lookupResult.value ?: return
        val alreadyIn = repository.store.value.wordBank.any {
            it.word.equals(entry.word, ignoreCase = true)
        }
        if (!alreadyIn) {
            repository.addToWordBank(entry)
            repository.addPoints("Added \"${entry.word}\"", 10)
        }
        _addedConfirmation.value = entry.word
        _lookupResult.value = null
        _searchInput.value = ""
    }

    fun removeWord(word: String) {
        repository.removeFromWordBank(word)
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory {
            val app = context.applicationContext as com.lexicon.app.LexiconApplication
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    WordBankViewModel(app.repository) as T
            }
        }
    }
}
