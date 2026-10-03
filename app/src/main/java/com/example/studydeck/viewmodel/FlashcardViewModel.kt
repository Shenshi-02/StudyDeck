package com.example.studydeck.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.studydeck.model.Flashcard

class FlashcardViewModel : ViewModel() {

    private val _flashcards = mutableStateListOf<Flashcard>()
    val flashcards: List<Flashcard> get() = _flashcards

    private var nextId = 1

    init {

        addCard(
            question = "What is the capital of Japan?",
            answer = "Tokyo",
            subject = "Geography"
        )
        addCard(
            question = "Define polymorphism.",
            answer = "The ability of different classes to be treated as instances of the same superclass, each responding to a shared method in its own way.",
            subject = "OOP"
        )
        addCard(
            question = "What are the main products of photosynthesis?",
            answer = "Glucose and oxygen.",
            subject = "Biology"
        )
        addCard(
            question = "What year did World War II end?",
            answer = "1945",
            subject = "History"
        )
    }

    fun addCard(question: String, answer: String, subject: String) {
        _flashcards.add(
            Flashcard(
                id = nextId++,
                question = question,
                answer = answer,
                subject = subject
            )
        )
    }


    fun getCardById(id: Int): Flashcard? = _flashcards.find { it.id == id }


    fun updateCard(id: Int, question: String, answer: String, subject: String) {
        val index = _flashcards.indexOfFirst { it.id == id }
        if (index != -1) {
            _flashcards[index] = _flashcards[index].copy(
                question = question,
                answer = answer,
                subject = subject
            )
        }
    }


    fun deleteCard(id: Int) {
        _flashcards.removeAll { it.id == id }
    }
}
