package com.example.fooddeliveryandroid.presentation.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fooddeliveryandroid.domain.useCase.formatRussianPhoneNumber

@Composable
fun AuthForm(
    viewModel: ProfileViewModel,
    validationState: ProfileValidationState,
    onClickNavigateButton: () -> Unit
) {
    val authForm by viewModel.authFormState.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()

    AuthFormContainer(commonError = validationState.commonError) {
        AuthTextField(
            value = authForm.phoneNumber,
            onValueChange = viewModel::onAuthPhoneChanged,
            label = "Номер телефона",
            error = validationState.phoneNumber,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone
            ),
            imeAction = ImeAction.Next,
            isPhoneNumber = true
        )

        AuthTextField(
            value = authForm.password,
            onValueChange = viewModel::onAuthPasswordChanged,
            label = "Пароль",
            error = validationState.password,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            imeAction = ImeAction.Done,
            isPassword = true,
            onImeAction = {
                if (!isSubmitting) viewModel.auth()
            }
        )

        if (!validationState.authError.isNullOrBlank()) {
            Text(
                text = validationState.authError,
                color = Color(0xFFDB5856),
                style = MaterialTheme.typography.bodySmall
            )
        }


        AuthPrimaryButton(
            text = "Войти",
            onClick = viewModel::auth,
            isLoading = isSubmitting
        )

        AuthNavigateButton(
            question = "Ещё нет аккаунта?",
            action = "Зарегистрироваться",
            onClick = onClickNavigateButton
        )
    }
}

@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    imeAction: ImeAction = ImeAction.Next,
    isPassword: Boolean = false,
    isPhoneNumber: Boolean = false,
    onImeAction: (() -> Unit)? = null
) {

    var textFieldValue by rememberSaveable(
        stateSaver = TextFieldValue.Saver
    ) {
        mutableStateOf(TextFieldValue(value))
    }

    LaunchedEffect(value) {
        if (value != textFieldValue.text) {
            textFieldValue = TextFieldValue(
                text = value,
                selection = TextRange(value.length)
            )
        }
    }

    var passwordVisible by rememberSaveable {
        mutableStateOf(false)
    }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    OutlinedTextField(
        value = textFieldValue,

        onValueChange = { newValue ->
            if (isPhoneNumber) {
                val oldText = textFieldValue.text
                val newText = newValue.text

                val isBackspace =
                    newText.length < oldText.length &&
                            newValue.selection.start < textFieldValue.selection.start

                val input = if (isBackspace) {
                    val oldCursor = textFieldValue.selection.start

                    // Количество цифр до курсора
                    val digitsBeforeCursor = oldText
                        .take(oldCursor)
                        .count { it.isDigit() }

                    // Удаляем предыдущую цифру
                    val digits = oldText.filter { it.isDigit() }
                        .let { currentDigits ->
                            if (digitsBeforeCursor > 1) {
                                currentDigits.removeRange(
                                    digitsBeforeCursor - 1,
                                    digitsBeforeCursor
                                )
                            } else {
                                currentDigits
                            }
                        }

                    "+${digits}"
                } else {
                    newText
                }

                val digitsBeforeCursor = if (isBackspace) {
                    (textFieldValue.text
                        .take(textFieldValue.selection.start)
                        .count { it.isDigit() } - 1).coerceAtLeast(0)
                } else {
                    newValue.text
                        .take(newValue.selection.start)
                        .count { it.isDigit() }
                }

                val formatted = formatRussianPhoneNumber(input)

                val cursorPosition = getCursorPosition(
                    formattedText = formatted,
                    digitsBeforeCursor = digitsBeforeCursor
                )

                textFieldValue = TextFieldValue(
                    text = formatted,
                    selection = TextRange(cursorPosition)
                )

                onValueChange(formatted)
            } else {
                textFieldValue = newValue
                onValueChange(newValue.text)
            }
        },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        keyboardOptions = keyboardOptions.copy(
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onNext = {
                focusManager.moveFocus(FocusDirection.Down)
            },
            onDone = {
                keyboardController?.hide()
                onImeAction?.invoke()
            }
        ),
        visualTransformation = if (isPassword && !passwordVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        trailingIcon = {
            if (isPassword) {
                IconButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    }
                ) {
                    Icon(
                        imageVector = if (passwordVisible) {
                            Icons.Outlined.VisibilityOff
                        } else {
                            Icons.Outlined.Visibility
                        },
                        contentDescription = if (passwordVisible) {
                            "Скрыть пароль"
                        } else {
                            "Показать пароль"
                        },
                        tint = Color(0xFFA99494)
                    )
                }
            }
        },
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFFC48787),
            unfocusedBorderColor = Color(0xFFE9D8D6),
            focusedLabelColor = Color(0xFFC48787),
            unfocusedLabelColor = Color(0xFFA99494),
            focusedContainerColor = Color(0xFFFFFBFA),
            unfocusedContainerColor = Color(0xFFFFFBFA),
            errorBorderColor = Color(0xFFDB5856),
            errorLabelColor = Color(0xFFDB5856),
            errorSupportingTextColor = Color(0xFFDB5856),
            cursorColor = Color(0xFFC48787)
        ),
        supportingText = {
            error?.let {
                Text(it)
            }
        }
    )
}

@Composable
fun AuthFormContainer(
    commonError: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFCF5F4)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.Center,
                content = content
            )
            if (commonError != null) {
                Text(
                    text = commonError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
            }
        }

    }
}

@Composable
fun AuthPrimaryButton(
    text: String,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFC48787),
            contentColor = Color.White,
            disabledContainerColor = Color(0xFFC48787).copy(alpha = 0.7f),
            disabledContentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 1.dp
        )
    ) {
        AnimatedContent(
            targetState = isLoading,
            transitionSpec = {
                fadeIn(tween(150)) togetherWith fadeOut(tween(100))
            },
            label = "button_loading"
        ) { loading ->
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = text,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
fun AuthNavigateButton(
    question: String,
    action: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = question,
            color = Color(0xFF927F7F),
            style = MaterialTheme.typography.bodySmall
        )

        TextButton(
            onClick = onClick,
            contentPadding = PaddingValues(
                start = 6.dp,
                end = 0.dp
            )
        ) {
            Text(
                text = action,
                color = Color(0xFFAD7373),
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
        }
    }
}

fun getCursorPosition(
    formattedText: String,
    digitsBeforeCursor: Int
): Int {
    if (digitsBeforeCursor == 0) return 2

    var digitsCount = 0

    formattedText.forEachIndexed { index, char ->
        if (char.isDigit()) {
            digitsCount++

            if (digitsCount == digitsBeforeCursor + 1) {
                return index + 1
            }
        }
    }

    return formattedText.length
}