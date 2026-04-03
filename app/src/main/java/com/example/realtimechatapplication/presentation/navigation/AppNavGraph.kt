package com.example.realtimechatapplication.presentation.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.realtimechatapplication.presentation.screens.chat.ChatScreen
import com.example.realtimechatapplication.presentation.screens.chatlist.ChatListScreen
import com.example.realtimechatapplication.presentation.screens.login.LoginScreen
import com.example.realtimechatapplication.presentation.screens.otp.OtpScreen
import com.example.realtimechatapplication.presentation.screens.register.RegisterScreen

@Composable
fun AppNavGraph(startDestination: String) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onGoRegister = { navController.navigate(Routes.REGISTER) },
                onGoOtp = { email -> navController.navigate(Routes.otp(email)) },
                onLoggedIn = { navController.navigate(Routes.CHAT_LIST) { popUpTo(Routes.LOGIN) { inclusive = true } } },
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onBack = { navController.popBackStack() },
                onRegistered = { email -> navController.navigate(Routes.otp(email)) },
            )
        }
        composable(
            route = Routes.OTP,
            arguments = listOf(navArgument("email") { type = NavType.StringType; defaultValue = "" }),
        ) { backStack ->
            val email = backStack.arguments?.getString("email").orEmpty()
            OtpScreen(
                email = email,
                onBack = { navController.popBackStack() },
                onVerified = { navController.navigate(Routes.LOGIN) { popUpTo(Routes.LOGIN) { inclusive = true } } },
            )
        }
        composable(Routes.CHAT_LIST) {
            ChatListScreen(
                onOpenChat = { chatId, peerId, peerName ->
                    navController.navigate(Routes.chat(chatId, peerId, peerName))
                },
                onLoggedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(
            route = Routes.CHAT,
            arguments = listOf(
                navArgument("chatId") { type = NavType.StringType; defaultValue = "" },
                navArgument("peerId") { type = NavType.StringType; defaultValue = "" },
                navArgument("peerName") { type = NavType.StringType; defaultValue = "" },
            ),
        ) { backStack ->
            ChatScreen(
                chatId = Uri.decode(backStack.arguments?.getString("chatId").orEmpty()),
                peerId = Uri.decode(backStack.arguments?.getString("peerId").orEmpty()),
                peerName = Uri.decode(backStack.arguments?.getString("peerName").orEmpty()),
                onBack = { navController.popBackStack() },
            )
        }
    }
}

