package com.example.studydeck.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.studydeck.R
import com.example.studydeck.ui.components.blobBackground
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    isLoggedIn: () -> Boolean,
    onGoToMenu: () -> Unit,
    onGoToLogin: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(1200)
        if (isLoggedIn()) onGoToMenu() else onGoToLogin()
    }

    Column(
        modifier = Modifier.fillMaxSize().blobBackground().padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.ill_login),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("StudyDeck", style = MaterialTheme.typography.displaySmall)
        Text(
            "Your flashcards, everywhere",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
