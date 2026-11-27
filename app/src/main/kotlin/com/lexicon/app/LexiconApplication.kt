package com.lexicon.app

import android.app.Application
import com.lexicon.app.data.repository.LexiconRepository

class LexiconApplication : Application() {
    lateinit var repository: LexiconRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = LexiconRepository(applicationContext)
    }
}
