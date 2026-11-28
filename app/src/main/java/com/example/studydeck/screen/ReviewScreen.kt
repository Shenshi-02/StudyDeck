package com.example.studydeck.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.studydeck.R
import com.example.studydeck.models.Flashcard
import com.example.studydeck.ui.components.RoundIconButton
import com.example.studydeck.ui.components.blobBackground
import com.example.studydeck.ui.theme.Hairline
import com.example.studydeck.ui.theme.Ink
import com.example.studydeck.ui.theme.PaperWhite
import com.example.studydeck.ui.theme.Tile
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ReviewScreen(
    flashcards: List<Flashcard>,
    subject: String,
    onBackClick: () -> Unit,
    deckTitle: String = "",
    onSessionEnd: (Int, Long) -> Unit = { _, _ -> }
) {
    val pagerState = rememberPagerState(pageCount = { flashcards.size })
    val scope = rememberCoroutineScope()
    val startedAt = remember { System.currentTimeMillis() }
    var cardsViewed by remember { mutableIntStateOf(0) }
    val latestOnSessionEnd by rememberUpdatedState(onSessionEnd)
    // which cards are currently showing their answer (page index -> flipped)
    val flipped = remember { mutableStateMapOf<Int, Boolean>() }
    // multiple choice cards: page index -> index of the option the user picked
    val picked = remember { mutableStateMapOf<Int, Int>() }
    val hasChoices = flashcards.any { it.choices.isNotEmpty() }

    LaunchedEffect(pagerState.currentPage, flashcards.size) {
        if (flashcards.isNotEmpty()) {
            cardsViewed = maxOf(cardsViewed, pagerState.currentPage + 1)
        }
    }
    DisposableEffect(Unit) {
        onDispose { latestOnSessionEnd(cardsViewed, startedAt) }
    }

    Box(modifier = Modifier.fillMaxSize().blobBackground()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            RoundIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                onClick = onBackClick,
                size = 44
            )

            if (flashcards.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(400.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Add a flashcard first to start studying.")
                }
            } else {
                val currentPage = pagerState.currentPage
                val total = flashcards.size

                Image(
                    painter = painterResource(R.drawable.ill_study),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(if (hasChoices) 110.dp else 200.dp)
                )
                Text(
                    text = deckTitle.ifBlank { "Study Mode" },
                    style = if (hasChoices) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                if (subject.isNotBlank()) {
                    Text(
                        text = subject,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LinearProgressIndicator(
                        progress = { (currentPage + 1).toFloat() / total },
                        color = Ink,
                        trackColor = Tile,
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = "${currentPage + 1}/$total",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }

                if (hasChoices) {
                    val choiceTotal = flashcards.count { it.choices.isNotEmpty() }
                    val score = picked.count { (page, index) ->
                        val c = flashcards.getOrNull(page)
                        c != null && c.choices.getOrNull(index) == c.answer
                    }
                    Text(
                        text = "Score: $score/$choiceTotal",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        textAlign = TextAlign.End
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth().height(if (hasChoices) 480.dp else 240.dp),
                    pageSpacing = 16.dp
                ) { page ->
                    val card = flashcards[page]
                    if (card.choices.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().height(240.dp)) {
                            FlipCard(
                                card = card,
                                showAnswer = flipped[page] == true,
                                onToggle = { flipped[page] = flipped[page] != true }
                            )
                        }
                    } else {
                        ChoiceCard(
                            card = card,
                            pickedIndex = picked[page],
                            onPick = { index ->
                                if (picked[page] == null) {
                                    picked[page] = index
                                    // show the result for a moment, then go to the next question
                                    scope.launch {
                                        delay(1200)
                                        if (page < flashcards.size - 1) {
                                            pagerState.animateScrollToPage(page + 1)
                                        }
                                    }
                                }
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoundIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Previous card",
                        enabled = currentPage > 0,
                        onClick = { scope.launch { pagerState.animateScrollToPage(currentPage - 1) } },
                        size = 52
                    )
                    val currentCard = flashcards[currentPage]
                    if (currentCard.choices.isEmpty()) {
                        OutlinedButton(
                            onClick = { flipped[currentPage] = flipped[currentPage] != true },
                            shape = CircleShape,
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = PaperWhite, contentColor = Ink),
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) {
                            Icon(Icons.Filled.Autorenew, contentDescription = null)
                            Text("  Flip Card", style = MaterialTheme.typography.titleMedium)
                        }
                    } else {
                        // result label for multiple choice cards
                        val pickedIndex = picked[currentPage]
                        val isCorrect = pickedIndex != null &&
                            currentCard.choices.getOrNull(pickedIndex) == currentCard.answer
                        OutlinedButton(
                            onClick = {},
                            enabled = false,
                            shape = CircleShape,
                            colors = ButtonDefaults.outlinedButtonColors(
                                disabledContainerColor = PaperWhite,
                                disabledContentColor = Ink
                            ),
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) {
                            if (pickedIndex != null) {
                                Icon(
                                    if (isCorrect) Icons.Filled.Check else Icons.Filled.Close,
                                    contentDescription = null
                                )
                            }
                            Text(
                                text = when {
                                    pickedIndex == null -> "Pick an answer"
                                    isCorrect -> "  Correct!"
                                    else -> "  Wrong"
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                    RoundIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Next card",
                        enabled = currentPage < total - 1,
                        onClick = { scope.launch { pagerState.animateScrollToPage(currentPage + 1) } },
                        size = 52
                    )
                }
            }
        }
    }
}

// Question + options. After picking: correct option turns solid black, a wrong pick is crossed out.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChoiceCard(card: Flashcard, pickedIndex: Int?, onPick: (Int) -> Unit) {
    val answered = pickedIndex != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = PaperWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "QUESTION",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = card.question,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
            }
        }

        card.choices.forEachIndexed { index, choice ->
            val isCorrect = choice == card.answer
            val isPicked = pickedIndex == index
            val showAsCorrect = answered && isCorrect
            val textColor = if (showAsCorrect) PaperWhite else Ink

            Card(
                onClick = { if (!answered) onPick(index) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = if (showAsCorrect) Ink else PaperWhite),
                border = BorderStroke(
                    width = if (isPicked) 2.dp else 1.dp,
                    color = if (isPicked || showAsCorrect) Ink else Hairline
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ('A' + index).toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = textColor
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = choice,
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor,
                        textDecoration = if (answered && isPicked && !isCorrect) {
                            TextDecoration.LineThrough
                        } else null,
                        modifier = Modifier.weight(1f)
                    )
                    if (showAsCorrect) {
                        Icon(Icons.Filled.Check, contentDescription = "Correct", tint = textColor)
                    } else if (answered && isPicked) {
                        Icon(Icons.Filled.Close, contentDescription = "Wrong", tint = textColor)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun FlipCard(card: Flashcard, showAnswer: Boolean, onToggle: () -> Unit) {
    val rotation by animateFloatAsState(
        targetValue = if (showAnswer) 180f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "cardFlip"
    )
    val isBackVisible = rotation > 90f

    Card(
        onClick = onToggle,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PaperWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                // the back side would be mirrored, so flip it back
                .graphicsLayer { rotationY = if (isBackVisible) 180f else 0f },
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isBackVisible) "ANSWER" else "QUESTION",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isBackVisible) card.answer else card.question,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isBackVisible) "(tap to see question)" else "(tap card to flip)",
                style = MaterialTheme.typography.labelLarge,
                color = Hairline
            )
        }
    }
}
