package com.example.studydeck.models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.studydeck.models.viewmodel.AuthViewModel
import com.example.studydeck.models.viewmodel.DeckViewModel
import com.example.studydeck.models.viewmodel.FlashcardViewModel
import com.example.studydeck.repository.AuthRepository

class StudyDeckFactory(
    private val authRepository: AuthRepository,
    private val repository: DeckRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(authRepository) as T
            modelClass.isAssignableFrom(DeckViewModel::class.java) ->
                DeckViewModel(repository) as T
            modelClass.isAssignableFrom(FlashcardViewModel::class.java) ->
                FlashcardViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
