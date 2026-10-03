package com.example.studydeck.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.studydeck.model.Flashcard


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCardScreen(
    existingCard: Flashcard?,
    onSave: (question: String, answer: String, subject: String) -> Unit,
    onCancel: () -> Unit
) {
    var question by remember { mutableStateOf(existingCard?.question ?: "") }
    var answer by remember { mutableStateOf(existingCard?.answer ?: "") }
    var subject by remember { mutableStateOf(existingCard?.subject ?: "") }

    var questionError by remember { mutableStateOf(false) }
    var answerError by remember { mutableStateOf(false) }

    val isEditing = existingCard != null

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(if (isEditing) "Edit Card" else "Add Card") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = question,
                onValueChange = { question = it; questionError = false },
                label = { Text("Question") },
                isError = questionError,
                supportingText = { if (questionError) Text("Question is required") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = answer,
                onValueChange = { answer = it; answerError = false },
                label = { Text("Answer") },
                isError = answerError,
                supportingText = { if (answerError) Text("Answer is required") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("Subject / Tag") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        questionError = question.isBlank()
                        answerError = answer.isBlank()
                        if (!questionError && !answerError) {
                            val finalSubject = subject.trim().ifBlank { "General" }
                            onSave(question.trim(), answer.trim(), finalSubject)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Save")
                }
            }
        }
    }
}
