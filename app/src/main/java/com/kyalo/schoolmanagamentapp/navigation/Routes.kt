package com.kyalo.schoolmanagamentapp.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")
    object Dashboard : Screen("dashboard")
    object Students : Screen("students")
    object Teachers : Screen("teachers")
    object RegisteredUsers : Screen("registered_users")
    object Profile : Screen("profile")
    object Gallery : Screen("gallery")
    object AdminDashboard : Screen("admin_dashboard")
    object AddNotice : Screen("add_notice")
    object TableExplorer : Screen("table_explorer")
}
