package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.HabitListScreen
import com.example.myapplication.ui.MainViewModel
import com.example.myapplication.ui.ProfileScreen
import com.example.myapplication.ui.StatisticsScreen
import com.example.myapplication.ui.auth.AuthScreen
import com.example.myapplication.ui.theme.MyApplicationTheme
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                val notificationPermissionLauncher =
                    rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestPermission()
                    ) { isGranted ->
                        if (isGranted) {
                            android.util.Log.d("NOTIFICATIONS", "Разрешение получено")
                        }
                    }

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val permission = Manifest.permission.POST_NOTIFICATIONS

                        if (ContextCompat.checkSelfPermission(
                                this@MainActivity,
                                permission
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            notificationPermissionLauncher.launch(permission)
                        }
                    }
                }
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = navBackStackEntry?.destination?.route

                    // Создаем ОДНУ ViewModel для всего приложения
                    val mainViewModel: MainViewModel = viewModel()

                    // Показываем нижнюю панель только на основных экранах (не на экране входа)
                    val showBottomBar = currentRoute == "habits" || currentRoute == "stats" || currentRoute == "profile"

                    Scaffold(
                        bottomBar = {
                            if (showBottomBar) {
                                NavigationBar {
                                    NavigationBarItem(
                                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                                        label = { Text("Привычки") },
                                        selected = currentRoute == "habits",
                                        onClick = {
                                            navController.navigate("habits") {
                                                popUpTo("habits") { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                    NavigationBarItem(
                                        icon = { Icon(Icons.Default.Star, contentDescription = null) },
                                        label = { Text("Статистика") },
                                        selected = currentRoute == "stats",
                                        onClick = {
                                            navController.navigate("stats") {
                                                popUpTo("habits") { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                    NavigationBarItem(
                                        icon = { Icon(Icons.Default.Person, contentDescription = null) },
                                        label = { Text("Профиль") },
                                        selected = currentRoute == "profile",
                                        onClick = {
                                            navController.navigate("profile") {
                                                popUpTo("habits") { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = "auth",
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            // ВАЖНО: Передаем mainViewModel во все экраны
                            composable("auth") {
                                AuthScreen(navController, mainViewModel)
                            }

                            composable("habits") {
                                HabitListScreen(navController, mainViewModel)
                            }

                            composable("stats") {
                                StatisticsScreen(mainViewModel)
                            }

                            composable("profile") {
                                ProfileScreen(navController, mainViewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}