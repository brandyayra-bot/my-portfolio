package com.kyalo.schoolmanagamentapp.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")
    object Dashboard : Screen("dashboard")
    object Students : Screen("students")
    object Teachers : Screen("teachers")
    object RegisteredUsers : Screen("registered_users")
    object Profile : Screen("profile")
    object Gallery : Screen("gallery")
}
