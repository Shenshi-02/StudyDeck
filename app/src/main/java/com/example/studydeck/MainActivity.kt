package com.example.studydeck

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.studydeck.navigation.StudyDeckNavGraph
import com.example.studydeck.ui.theme.StudyDeckTheme
import com.example.studydeck.viewmodel.FlashcardViewModel

class MainActivity : ComponentActivity() {


    private val flashcardViewModel: FlashcardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StudyDeckApp(viewModel = flashcardViewModel)
        }
    }
}

@Composable
fun StudyDeckApp(viewModel: FlashcardViewModel) {
    StudyDeckTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            StudyDeckNavGraph(viewModel = viewModel)
        }
    }
}
