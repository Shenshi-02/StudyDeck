package com.example.studydeck.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.studydeck.model.Flashcard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(
    flashcards: List<Flashcard>,
    onBackClick: () -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    var showAnswer by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study Mode") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back to My Flashcards")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (flashcards.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Add a flashcard first to start studying.")
            }
            return@Scaffold
        }


        val safeIndex = currentIndex.coerceIn(0, flashcards.size - 1)
        val card = flashcards[safeIndex]

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Card ${safeIndex + 1} of ${flashcards.size}",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clickable { showAnswer = !showAnswer },
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AssistChip(onClick = {}, label = { Text(card.subject) })
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = if (showAnswer) card.answer else card.question,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = if (showAnswer) "(tap to see question)" else "(tap card to flip)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        if (safeIndex > 0) {
                            currentIndex = safeIndex - 1
                            showAnswer = false
                        }
                    },
                    enabled = safeIndex > 0,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("< Previous")
                }
                Button(
                    onClick = {
                        if (safeIndex < flashcards.size - 1) {
                            currentIndex = safeIndex + 1
                            showAnswer = false
                        }
                    },
                    enabled = safeIndex < flashcards.size - 1,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Next >")
                }
            }
        }
    }
}
