package com.example.studydeck.models

data class Flashcard(
    val id: String = "",
    val question: String,
    val answer: String,
    // empty = normal flip card; otherwise the options to pick from (answer is the correct one)
    val choices: List<String> = emptyList(),
    val createdAt: Long = 0L
)
