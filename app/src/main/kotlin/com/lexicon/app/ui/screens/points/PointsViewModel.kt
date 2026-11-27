package com.lexicon.app.ui.screens.points

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.lexicon.app.data.repository.AppStore
import com.lexicon.app.data.repository.LexiconRepository
import kotlinx.coroutines.flow.StateFlow

class PointsViewModel(private val repository: LexiconRepository) : ViewModel() {
    val store: StateFlow<AppStore> = repository.store

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory {
            val app = context.applicationContext as com.lexicon.app.LexiconApplication
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    PointsViewModel(app.repository) as T
            }
        }
    }
}
