package com.kyalo.schoolmanagamentapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.kyalo.schoolmanagamentapp.ui.screens.*

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }
        composable(Screen.Onboarding.route) {
            OnboardingScreen(navController)
        }
        composable(Screen.Login.route) {
            LoginScreen(navController)
        }
        composable(Screen.Register.route) {
            RegisterScreen(navController)
        }
        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(navController)
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController)
        }
        composable(Screen.Students.route) {
            StudentListScreen(navController)
        }
        composable(Screen.Teachers.route) {
            TeacherListScreen(navController)
        }
        composable(Screen.RegisteredUsers.route) {
            RegisteredUsersScreen(navController)
        }
        composable(Screen.Profile.route) {
            ProfileScreen(navController)
        }
        composable(Screen.Gallery.route) {
            GalleryScreen(navController)
        }
        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(navController)
        }
        composable(Screen.AddNotice.route) {
            AddNoticeScreen(navController)
        }
        composable(Screen.TableExplorer.route) {
            TableExplorerScreen(navController)
        }
    }
}
