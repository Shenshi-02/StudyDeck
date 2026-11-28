package com.example.studydeck.models

data class Deck(
    val id: String = "",
    val title: String,
    val subject: String,
    val description: String,
    val subjectId: String = ""
)
