package com.example.studydeck.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.example.studydeck.ui.components.ScreenHeader
import androidx.compose.ui.unit.dp
import com.example.studydeck.models.Flashcard

import com.example.studydeck.ui.theme.ItemState
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCardScreen(
    cardId: String?,
    cardState: ItemState<Flashcard>,
    onRetryLoad: () -> Unit,
    onSave: (question: String, answer: String, choices: List<String>, onError: (String) -> Unit) -> Unit,
    onCancel: () -> Unit
) {
    val isEditing = cardId != null

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = if (isEditing) "Edit Card" else "Add Card")
        if (!isEditing) {
            CardForm(existingCard = null, onSave = onSave, onCancel = onCancel)
        } else {
            // ignore a stale result that belongs to a different card
            val loaded = when (cardState) {
                is ItemState.Loaded -> cardState.item.takeIf { it.id == cardId }
                else -> null
            }
            when {
                loaded != null ->
                    CardForm(existingCard = loaded, onSave = onSave, onCancel = onCancel)

                cardState is ItemState.Error ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = cardState.message,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Button(onClick = onRetryLoad) { Text("Try again") }
                        OutlinedButton(onClick = onCancel) { Text("Back") }
                    }

                else ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                    }
            }
        }
    }
}

@Composable
private fun CardForm(
    existingCard: Flashcard?,
    onSave: (question: String, answer: String, choices: List<String>, onError: (String) -> Unit) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var question by remember { mutableStateOf(existingCard?.question ?: "") }
    var answer by remember { mutableStateOf(existingCard?.answer ?: "") }

    // multiple choice: 2 to 4 options, one of them marked as the correct answer
    var isMultipleChoice by remember { mutableStateOf(existingCard?.choices?.isNotEmpty() == true) }
    val options = remember {
        mutableStateListOf<String>().apply {
            val saved = existingCard?.choices ?: emptyList()
            if (saved.isNotEmpty()) addAll(saved) else { add(""); add("") }
        }
    }
    var correctIndex by remember {
        mutableIntStateOf(
            existingCard?.let { it.choices.indexOf(it.answer).coerceAtLeast(0) } ?: 0
        )
    }

    var questionError by remember { mutableStateOf(false) }
    var answerError by remember { mutableStateOf(false) }
    var optionsError by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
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
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Multiple choice", style = MaterialTheme.typography.bodyLarge)
            Switch(
                checked = isMultipleChoice,
                onCheckedChange = { isMultipleChoice = it },
                enabled = !isSaving
            )
        }

        if (!isMultipleChoice) {
            OutlinedTextField(
                value = answer,
                onValueChange = { answer = it; answerError = false },
                label = { Text("Answer") },
                isError = answerError,
                supportingText = { if (answerError) Text("Answer is required") },
                minLines = 2,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Text(
                text = "Fill in the options, then tap the circle of the correct one.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            options.forEachIndexed { index, option ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = correctIndex == index,
                        onClick = { correctIndex = index; optionsError = null },
                        enabled = !isSaving
                    )
                    OutlinedTextField(
                        value = option,
                        onValueChange = { options[index] = it; optionsError = null },
                        label = { Text("Option ${'A' + index}") },
                        singleLine = true,
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f)
                    )
                    if (options.size > 2) {
                        IconButton(
                            onClick = {
                                options.removeAt(index)
                                if (correctIndex == index) correctIndex = 0
                                else if (correctIndex > index) correctIndex -= 1
                            },
                            enabled = !isSaving
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Remove option")
                        }
                    }
                }
            }
            if (options.size < 4) {
                TextButton(onClick = { options.add("") }, enabled = !isSaving) {
                    Text("+ Add option")
                }
            }
            optionsError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        saveError?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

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

                    var finalAnswer = answer.trim()
                    var finalChoices = emptyList<String>()

                    if (isMultipleChoice) {
                        val cleaned = options.map { it.trim() }
                        val filled = cleaned.filter { it.isNotEmpty() }
                        optionsError = when {
                            filled.size < 2 -> "Add at least 2 options"
                            cleaned[correctIndex].isEmpty() -> "The correct option can't be empty"
                            filled.distinct().size != filled.size -> "Options must be different"
                            else -> null
                        }
                        answerError = false
                        finalAnswer = cleaned[correctIndex]
                        finalChoices = filled
                    } else {
                        optionsError = null
                        answerError = answer.isBlank()
                    }

                    if (!questionError && !answerError && optionsError == null) {
                        isSaving = true
                        saveError = null
                        onSave(question.trim(), finalAnswer, finalChoices) { message ->
                            isSaving = false
                            saveError = message
                        }
                    }
                },
                enabled = !isSaving,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(if (isSaving) "Saving..." else "Save")
            }
        }
    }
}
