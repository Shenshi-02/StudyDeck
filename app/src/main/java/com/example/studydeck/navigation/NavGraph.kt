package com.example.studydeck.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studydeck.ui.screens.AddEditCardScreen
import com.example.studydeck.ui.screens.HomeScreen
import com.example.studydeck.ui.screens.ReviewScreen
import com.example.studydeck.viewmodel.FlashcardViewModel


sealed class Screen(val route: String) {
    object Home : Screen("home")

    // "cardId = -1" is used as the sentinel for "no id" -> Add mode.
    object AddEditCard : Screen("add_edit_card?cardId={cardId}") {
        fun createRoute(cardId: Int = -1) = "add_edit_card?cardId=$cardId"
    }

    object Review : Screen("review")
}

@Composable
fun StudyDeckNavGraph(
    viewModel: FlashcardViewModel,
    navController: NavHostController = rememberNavController()
) {
    NavHost(navController = navController, startDestination = Screen.Home.route) {

        composable(Screen.Home.route) {
            HomeScreen(
                flashcards = viewModel.flashcards,
                onAddCardClick = {
                    navController.navigate(Screen.AddEditCard.createRoute())
                },
                onCardClick = { cardId ->
                    navController.navigate(Screen.AddEditCard.createRoute(cardId))
                },
                onDeleteCard = { cardId -> viewModel.deleteCard(cardId) },
                onReviewClick = {
                    navController.navigate(Screen.Review.route)
                }
            )
        }


        composable(
            route = Screen.AddEditCard.route,
            arguments = listOf(
                navArgument("cardId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val cardId = backStackEntry.arguments?.getInt("cardId") ?: -1
            val existingCard = if (cardId != -1) viewModel.getCardById(cardId) else null

            AddEditCardScreen(
                existingCard = existingCard,
                onSave = { question, answer, subject ->
                    if (existingCard != null) {
                        viewModel.updateCard(
                            id = existingCard.id,
                            question = question,
                            answer = answer,
                            subject = subject
                        )
                    } else {
                        viewModel.addCard(
                            question = question,
                            answer = answer,
                            subject = subject
                        )
                    }
                    navController.popBackStack()
                },
                onCancel = { navController.popBackStack() }
            )
        }


        composable(Screen.Review.route) {
            ReviewScreen(
                flashcards = viewModel.flashcards,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
