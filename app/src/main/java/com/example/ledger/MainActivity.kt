package com.example.ledger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { HisabTheme { App() } }
    }
}

@Composable
fun App() {
    val nav = rememberNavController()
    val vm: LedgerViewModel = viewModel()

    NavHost(navController = nav, startDestination = "home") {
        composable("home") {
            HomeScreen(
                vm = vm,
                onAdd = { nav.navigate("add") },
                onPerson = { nav.navigate("person/$it") }
            )
        }
        composable(
            route = "add?personId={personId}",
            arguments = listOf(navArgument("personId") {
                type = NavType.LongType
                defaultValue = -1L
            })
        ) { entry ->
            AddScreen(
                vm = vm,
                presetPersonId = entry.arguments?.getLong("personId") ?: -1L,
                onBack = { nav.popBackStack() }
            )
        }
        composable(
            route = "person/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            PersonScreen(
                vm = vm,
                personId = entry.arguments?.getLong("id") ?: -1L,
                onBack = { nav.popBackStack() },
                onAdd = { nav.navigate("add?personId=$it") }
            )
        }
    }
}
