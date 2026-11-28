package com.example.studydeck

import android.app.Application
import com.example.studydeck.repository.AuthRepository
import com.example.studydeck.models.DeckRepository

class StudyDeckApplication : Application() {
    val authRepository by lazy { AuthRepository() }
    val repository by lazy { DeckRepository() }
}
