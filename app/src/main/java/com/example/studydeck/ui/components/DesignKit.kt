package com.example.studydeck.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.studydeck.ui.theme.Blob
import com.example.studydeck.ui.theme.Hairline
import com.example.studydeck.ui.theme.Ink
import com.example.studydeck.ui.theme.PaperWhite

/** Soft grey blobs in the top-left and bottom-right corners, like the design. */
fun Modifier.blobBackground(): Modifier = drawBehind {
    val w = size.width
    val h = size.height

    val top = Path().apply {
        moveTo(0f, 0f)
        lineTo(w * 0.52f, 0f)
        cubicTo(w * 0.48f, h * 0.07f, w * 0.26f, h * 0.08f, w * 0.14f, h * 0.17f)
        cubicTo(w * 0.07f, h * 0.22f, w * 0.02f, h * 0.22f, 0f, h * 0.24f)
        close()
    }
    drawPath(top, Blob)

    val bottom = Path().apply {
        moveTo(w, h * 0.84f)
        cubicTo(w * 0.86f, h * 0.86f, w * 0.80f, h * 0.95f, w * 0.64f, h)
        lineTo(w, h)
        close()
    }
    drawPath(bottom, Blob)
}

/** Rounded text field with a leading icon and a placeholder instead of a floating label. */
@Composable
fun StudyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    error: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null,
    hint: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = MaterialTheme.colorScheme.onSurfaceVariant) },
        leadingIcon = { Icon(leadingIcon, contentDescription = null, tint = Ink) },
        trailingIcon = trailingIcon,
        singleLine = true,
        isError = error != null,
        supportingText = {
            when {
                error != null -> Text(error)
                hint != null -> Text(hint)
            }
        },
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        shape = MaterialTheme.shapes.extraSmall,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = PaperWhite,
            unfocusedContainerColor = PaperWhite,
            unfocusedBorderColor = Hairline,
            focusedBorderColor = Ink,
            cursorColor = Ink
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/** Black pill button with centred text and an arrow on the right ("Log In  ->"). */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showArrow: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = PaperWhite),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.Center)
            )
            if (showArrow) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }
        }
    }
}

/** Small round icon button with a hairline border (back / previous / next). */
@Composable
fun RoundIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Int = 48
) {
    Box(
        modifier = modifier
            .size(size.dp)
            .background(PaperWhite, CircleShape)
            .border(1.dp, Hairline, CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = if (enabled) Ink else Hairline
        )
    }
}
