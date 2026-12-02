package com.example.wif.ui.login

import com.example.wif.ui.AppViewModel

import androidx.compose.runtime.Composable

@Composable
fun LoginRoute(viewModel: AppViewModel) {
    com.example.wif.ui.login.LoginScreen(
        errorMessage = null,
        onLoginSubmit = { registration, password ->
            viewModel.execute {
                viewModel.container.auth.login(
                    registration,
                    password
                )
            }
        },
        onClearError = {})
}
