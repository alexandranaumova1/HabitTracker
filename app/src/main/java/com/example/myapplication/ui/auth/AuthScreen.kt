
package com.example.myapplication.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.myapplication.ui.MainViewModel

@Composable
fun AuthScreen(
    navController: NavHostController,
    viewModel: MainViewModel
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLogin by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }

    val loading by viewModel.authLoading.observeAsState(false)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = if (isLogin) "Вход" else "Регистрация",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                error = ""
            },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                error = ""
            },
            label = { Text("Пароль") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        if (error.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))

            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                error = ""

                val callback: (Boolean, String?) -> Unit =
                    { success, message ->
                        if (success) {
                            navController.navigate("habits") {
                                popUpTo("auth") {
                                    inclusive = true
                                }
                            }
                        } else {
                            error = message ?: "Произошла ошибка"
                        }
                    }

                if (isLogin) {
                    viewModel.login(email, password, callback)
                } else {
                    viewModel.register(email, password, callback)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    if (isLogin) "Войти"
                    else "Зарегистрироваться"
                )
            }
        }

        TextButton(
            onClick = {
                isLogin = !isLogin
                error = ""
            },
            enabled = !loading
        ) {
            Text(
                if (isLogin)
                    "Нет аккаунта? Зарегистрируйтесь"
                else
                    "Уже есть аккаунт? Войдите"
            )
        }
    }
}
