package com.example.studydeck.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.example.studydeck.ui.components.ScreenHeader
import androidx.compose.ui.unit.dp
import com.example.studydeck.ui.components.PasswordField
import com.example.studydeck.ui.components.PillButton
import com.example.studydeck.ui.components.StudyTextField
import com.example.studydeck.ui.components.blobBackground
import com.example.studydeck.util.InputValidator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    onRegister: (fullName: String, email: String, password: String, onError: (String) -> Unit) -> Unit,
    onBackClick: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().blobBackground()) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = "Create Account", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            StudyTextField(
                value = fullName,
                onValueChange = { fullName = it; nameError = null },
                placeholder = "Full name",
                leadingIcon = Icons.Outlined.Person,
                error = nameError
            )

            StudyTextField(
                value = email,
                onValueChange = { email = it; emailError = null },
                placeholder = "Email",
                leadingIcon = Icons.Outlined.Email,
                error = emailError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            PasswordField(
                value = password,
                onValueChange = { password = it; passwordError = null },
                label = "Password",
                error = passwordError,
                hint = "At least ${InputValidator.MIN_PASSWORD_LENGTH} characters, with letters and numbers"
            )

            PasswordField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it; confirmError = null },
                label = "Confirm password",
                error = confirmError
            )

            Spacer(modifier = Modifier.height(8.dp))

            PillButton(
                text = if (isLoading) "Creating account..." else "Sign Up",
                enabled = !isLoading,
                onClick = {
                    nameError = InputValidator.validateName(fullName)
                    emailError = InputValidator.validateEmail(email)
                    passwordError = InputValidator.validatePassword(password)
                    confirmError = if (confirmPassword != password) "Passwords do not match" else null

                    val valid = listOf(nameError, emailError, passwordError, confirmError).all { it == null }
                    if (valid) {
                        isLoading = true
                        onRegister(fullName, email, password) { message ->
                            isLoading = false
                            emailError = message
                        }
                    }
                }
            )

            Text(
                text = "Your flashcards are saved to your account in the cloud (Firebase).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
    }
}
