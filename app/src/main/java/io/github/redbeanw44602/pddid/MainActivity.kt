package io.github.redbeanw44602.pddid

import android.os.Bundle

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import io.github.redbeanw44602.pddid.ui.IDCodeView
import io.github.redbeanw44602.pddid.ui.LoginWebView
import io.github.redbeanw44602.pddid.ui.theme.Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Theme {
                NavScaffold()
            }
        }
    }
}

@Composable
fun NavScaffold() {
    val navController = rememberNavController()
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        NavColumn(navController, innerPadding)
    }
}

@Composable
fun NavColumn(navController: NavHostController, innerPadding: PaddingValues) {
    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = Modifier.padding(innerPadding)
    ) {
        composable("login") {
            LoginWebView(
                onLogin = {
                    navController.navigate("id_code") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onBackPressed = {}
            )
        }
        composable("id_code") {
            IDCodeView(
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("id_code") { inclusive = true }
                    }
                }
            )
        }
    }
}
