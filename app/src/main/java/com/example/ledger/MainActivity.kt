package com.example.ledger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: LedgerViewModel = viewModel()
            val settings by vm.settings.collectAsStateWithLifecycle()
            val dark = resolveDark(settings.mode)
            // Status and navigation bar icons follow the chosen mode, not only the phone's.
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT
                    ) { dark },
                    navigationBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT
                    ) { dark }
                )
                onDispose { }
            }
            HisabTheme(settings) { App(vm) }
        }
    }
}

@Composable
fun App(vm: LedgerViewModel) {
    val nav = rememberNavController()
    val back: () -> Unit = { nav.popBackStack() }
    val longArg = { name: String, default: Long ->
        navArgument(name) {
            type = NavType.LongType
            defaultValue = default
        }
    }

    NavHost(navController = nav, startDestination = "home") {
        composable("home") {
            HomeScreen(
                vm = vm,
                onAddEntry = { nav.navigate("entry") },
                onNewTrip = { nav.navigate("newTrip") },
                onPerson = { nav.navigate("person/$it") },
                onTrip = { nav.navigate("trip/$it") },
                onSettings = { nav.navigate("settings") }
            )
        }
        composable("person/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
            val id = e.arguments?.getLong("id") ?: -1L
            PersonScreen(
                vm = vm,
                personId = id,
                onBack = back,
                onAddEntry = { nav.navigate("entry?personId=$id&entryId=-1") },
                onEditEntry = { eid -> nav.navigate("entry?personId=$id&entryId=$eid") },
                onTrip = { nav.navigate("trip/$it") }
            )
        }
        composable(
            "entry?personId={personId}&entryId={entryId}",
            arguments = listOf(longArg("personId", -1L), longArg("entryId", -1L))
        ) { e ->
            EntryScreen(
                vm = vm,
                presetPersonId = e.arguments?.getLong("personId") ?: -1L,
                entryId = e.arguments?.getLong("entryId") ?: -1L,
                onBack = back
            )
        }
        composable("newTrip") {
            NewTripScreen(
                vm = vm,
                onBack = back,
                onCreated = { id ->
                    nav.navigate("trip/$id") { popUpTo("newTrip") { inclusive = true } }
                }
            )
        }
        composable("trip/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
            val id = e.arguments?.getLong("id") ?: -1L
            TripScreen(
                vm = vm,
                tripId = id,
                onBack = back,
                onPerson = { nav.navigate("person/$it") },
                onAddExpense = { nav.navigate("newExpense/$id") },
                onExpense = { eid -> nav.navigate("expense/$id/$eid") }
            )
        }
        composable("newExpense/{tripId}", arguments = listOf(navArgument("tripId") { type = NavType.LongType })) { e ->
            NewExpenseScreen(vm = vm, tripId = e.arguments?.getLong("tripId") ?: -1L, onBack = back)
        }
        composable(
            "expense/{tripId}/{expenseId}",
            arguments = listOf(
                navArgument("tripId") { type = NavType.LongType },
                navArgument("expenseId") { type = NavType.LongType }
            )
        ) { e ->
            ExpenseScreen(
                vm = vm,
                tripId = e.arguments?.getLong("tripId") ?: -1L,
                expenseId = e.arguments?.getLong("expenseId") ?: -1L,
                onBack = back
            )
        }
        composable("settings") { SettingsScreen(vm = vm, onBack = back) }
    }
}
