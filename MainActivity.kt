package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.database.AppDatabase
import com.example.data.repository.AuthRepository
import com.example.data.repository.ProjectRepository
import com.example.data.repository.TemplateRepository
import com.example.ui.auth.AuthViewModel
import com.example.ui.auth.ForgotPasswordScreen
import com.example.ui.auth.LoginScreen
import com.example.ui.auth.RegisterScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.dashboard.DashboardViewModel
import com.example.ui.templates.TemplateViewModel
import com.example.ui.templates.TemplatesScreen
import com.example.ui.templates.TemplateDetailScreen
import com.example.ui.aigenerate.AIGenerateViewModel
import com.example.ui.aigenerate.AIGenerateScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Core Local SQLite Database Infrastructure
        val database = AppDatabase.getDatabase(this)
        val authRepository = AuthRepository(database.userDao(), database.sessionDao())
        val projectRepository = ProjectRepository(database.designProjectDao())
        val templateRepository = TemplateRepository(database.templateDao())

        // ViewModel Declarations with Factory injections
        val authViewModel: AuthViewModel by viewModels {
            AuthViewModel.Factory(authRepository)
        }
        val dashboardViewModel: DashboardViewModel by viewModels {
            DashboardViewModel.Factory(authRepository, projectRepository)
        }
        val templateViewModel: TemplateViewModel by viewModels {
            TemplateViewModel.Factory(authRepository, projectRepository, templateRepository)
        }
        val aiGenerateViewModel: AIGenerateViewModel by viewModels {
            AIGenerateViewModel.Factory(authRepository, projectRepository)
        }

        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                val session by authViewModel.activeSession.collectAsStateWithLifecycle()
                val navController = rememberNavController()

                // Global route protection controller
                LaunchedEffect(session) {
                    if (session != null) {
                        navController.navigate("dashboard") {
                            popUpTo("login") { inclusive = true }
                        }
                    } else {
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = if (session != null) "dashboard" else "login",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("login") {
                            LoginScreen(
                                viewModel = authViewModel,
                                onNavigateToRegister = { navController.navigate("register") },
                                onNavigateToForgotPassword = { navController.navigate("forgot_password") }
                            )
                        }
                        
                        composable("register") {
                            RegisterScreen(
                                viewModel = authViewModel,
                                onNavigateToLogin = { navController.navigate("login") }
                            )
                        }
                        
                        composable("forgot_password") {
                            ForgotPasswordScreen(
                                viewModel = authViewModel,
                                onNavigateToLogin = { navController.navigate("login") }
                            )
                        }
                        
                        composable("dashboard") {
                            DashboardScreen(
                                dashboardViewModel = dashboardViewModel,
                                authViewModel = authViewModel,
                                onNavigateToTemplates = { navController.navigate("templates") },
                                onNavigateToAIGenerate = { navController.navigate("ai_generate") }
                            )
                        }

                        composable("templates") {
                            TemplatesScreen(
                                templateViewModel = templateViewModel,
                                onNavigateBack = { navController.navigateUp() },
                                onNavigateToDetail = { id -> navController.navigate("template_detail/$id") }
                            )
                        }

                        composable("template_detail/{id}") { backStackEntry ->
                            val idStr = backStackEntry.arguments?.getString("id")
                            val id = idStr?.toIntOrNull() ?: 1
                            TemplateDetailScreen(
                                templateId = id,
                                templateViewModel = templateViewModel,
                                onNavigateBack = { navController.navigateUp() },
                                onNavigateToDashboard = {
                                    navController.navigate("dashboard") {
                                        popUpTo("dashboard") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("ai_generate") {
                            AIGenerateScreen(
                                aiGenerateViewModel = aiGenerateViewModel,
                                onNavigateBack = { navController.navigateUp() },
                                onNavigateToDashboard = {
                                    navController.navigate("dashboard") {
                                        popUpTo("dashboard") { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
