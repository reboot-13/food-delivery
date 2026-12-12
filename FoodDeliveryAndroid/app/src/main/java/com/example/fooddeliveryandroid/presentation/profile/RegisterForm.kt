package com.example.fooddeliveryandroid.presentation.profile

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun RegisterForm(
    viewModel: ProfileViewModel,
    validationState: ProfileValidationState,
    onClickNavigateButton: () -> Unit
) {

    val registerForm by viewModel.registerFormState.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()

    AuthFormContainer (commonError = validationState.commonError){
        AuthTextField(
            value = registerForm.name,
            onValueChange = viewModel::onRegisterNameChanged,
            label = "Имя",
            error = validationState.name,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text
            ),
            imeAction = ImeAction.Next
        )

        AuthTextField(
            value = registerForm.phoneNumber,
            onValueChange = viewModel::onRegisterPhoneChanged,
            label = "Номер телефона",
            error = validationState.phoneNumber,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone
            ),
            imeAction = ImeAction.Next,
            isPhoneNumber = true
        )

        AuthTextField(
            value = registerForm.password,
            onValueChange = viewModel::onRegisterPasswordChanged,
            label = "Пароль",
            error = validationState.password,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            imeAction = ImeAction.Done,
            isPassword = true,
            onImeAction = {
                if (!isSubmitting) viewModel.register()
            }
        )

        if (!validationState.registerError.isNullOrBlank()) {
            Text(
                text = validationState.registerError,
                color = Color(0xFFDB5856),
                style = MaterialTheme.typography.bodySmall
            )
        }


        AuthPrimaryButton(
            text = "Зарегистрироваться",
            onClick = viewModel::register,
            isLoading = isSubmitting
        )

        AuthNavigateButton(
            question = "Уже есть аккаунт?",
            action = "Войти",
            onClick = onClickNavigateButton
        )
    }
}