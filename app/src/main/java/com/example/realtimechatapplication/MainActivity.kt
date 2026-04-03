

package com.example.realtimechatapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.realtimechatapplication.presentation.navigation.AppNavGraph
import com.example.realtimechatapplication.presentation.navigation.Routes
import com.example.realtimechatapplication.presentation.viewmodel.StartupViewModel
import com.example.realtimechatapplication.ui.theme.RealTimeChatApplicationTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RealTimeChatApplicationTheme {
                val vm: StartupViewModel = hiltViewModel()
                val loggedIn by vm.isLoggedIn.collectAsState()

                AppNavGraph(
                    startDestination = if (loggedIn) Routes.CHAT_LIST else Routes.LOGIN,
                )
            }
        }
    }
}