package com.example.studydeck.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.example.studydeck.ui.components.ScreenHeader
import androidx.compose.ui.unit.dp
import com.example.studydeck.models.Flashcard
import com.example.studydeck.ui.components.ConfirmDeleteDialog
import com.example.studydeck.ui.components.ErrorView
import com.example.studydeck.ui.components.LoadingView
import com.example.studydeck.ui.theme.FlashcardListState
import com.example.studydeck.ui.theme.Hairline
import com.example.studydeck.ui.theme.Ink
import com.example.studydeck.ui.theme.Muted
import com.example.studydeck.ui.theme.Tile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// The flashcards inside one deck
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckScreen(
    deckTitle: String,
    uiState: FlashcardListState,
    actionError: String?,
    onActionErrorShown: () -> Unit,
    onRetry: () -> Unit,
    onBackClick: () -> Unit,
    onAddCardClick: () -> Unit,
    onCardClick: (String) -> Unit,
    onDeleteCard: (Flashcard) -> Unit,
    onReviewClick: () -> Unit
) {
    var cardToDelete by remember { mutableStateOf<Flashcard?>(null) }
    val context = LocalContext.current

    LaunchedEffect(actionError) {
        if (actionError != null) {
            Toast.makeText(context, actionError, Toast.LENGTH_SHORT).show()
            onActionErrorShown()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(title = deckTitle, onBackClick = onBackClick) {
                IconButton(onClick = onReviewClick, enabled = uiState.cards.isNotEmpty()) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Study")
                }
            }
            when {
                uiState.isLoading -> LoadingView()

                uiState.error != null -> ErrorView(uiState.error, onRetry)

                uiState.cards.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No flashcards in this deck yet.\nTap + to add your first card!",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.cards, key = { it.id }) { card ->
                            FlashcardRow(
                                card = card,
                                onClick = { onCardClick(card.id) },
                                onDelete = { cardToDelete = card }
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddCardClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add flashcard")
        }
    }

    cardToDelete?.let { card ->
        ConfirmDeleteDialog(
            title = "Delete flashcard?",
            message = "This card will be removed permanently.",
            onConfirm = {
                onDeleteCard(card)
                cardToDelete = null
            },
            onDismiss = { cardToDelete = null }
        )
    }
}

// Notes-style row in black and white: dark stripe = multiple choice, light stripe = flip card
@Composable
private fun FlashcardRow(card: Flashcard, onClick: () -> Unit, onDelete: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    val isChoice = card.choices.isNotEmpty()
    val date = remember(card.createdAt) {
        if (card.createdAt > 0L) {
            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(card.createdAt))
        } else ""
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Tile),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(if (isChoice) Ink else Hairline)
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = card.question,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isChoice) "Multiple choice · ${card.choices.size} options" else card.answer,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    if (date.isNotEmpty()) {
                        Text(
                            text = date,
                            style = MaterialTheme.typography.labelMedium,
                            color = Muted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "More options")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("Edit") },
                            onClick = { menuOpen = false; onClick() }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete") },
                            onClick = { menuOpen = false; onDelete() }
                        )
                    }
                }
            }
        }
    }
}
