package com.example.studydeck.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StudyDeckColors = lightColorScheme(
    primary = Ink,
    onPrimary = PaperWhite,
    secondary = InkSoft,
    onSecondary = PaperWhite,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Tile,
    onSurfaceVariant = Muted,
    secondaryContainer = Tile,
    onSecondaryContainer = Ink,
    outline = Hairline,
    outlineVariant = Hairline
)

// extraSmall is what OutlinedTextField uses, so every text field in the app gets rounded corners
private val StudyDeckShapes = Shapes(
    extraSmall = RoundedCornerShape(18.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun StudyDeckTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StudyDeckColors,
        typography = Typography,
        shapes = StudyDeckShapes,
        content = content
    )
}
