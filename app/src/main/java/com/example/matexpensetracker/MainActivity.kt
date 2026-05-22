package com.example.matexpensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.matexpensetracker.data.ExpenseDatabase
import com.example.matexpensetracker.repository.ExpenseRepository
import com.example.matexpensetracker.ui.screens.AddEditExpenseScreen
import com.example.matexpensetracker.ui.screens.HomeScreen
import com.example.matexpensetracker.ui.theme.MATEXPENSETRACKERTheme
import com.example.matexpensetracker.viewmodel.ExpenseViewModel
import com.example.matexpensetracker.viewmodel.ExpenseViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val database = ExpenseDatabase.getDatabase(this)
        val repository = ExpenseRepository(database.expenseDao())
        val factory = ExpenseViewModelFactory(repository)

        setContent {
            MATEXPENSETRACKERTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    ExpenseApp(factory)
                }
            }
        }
    }
}

@Composable
fun ExpenseApp(factory: ExpenseViewModelFactory) {
    val navController = rememberNavController()
    val viewModel: ExpenseViewModel = viewModel(factory = factory)

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onAddExpenseClick = { navController.navigate("add_edit") },
                onExpenseClick = { id -> navController.navigate("add_edit?expenseId=$id") }
            )
        }
        composable(
            route = "add_edit?expenseId={expenseId}",
            arguments = listOf(
                navArgument("expenseId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val expenseId = backStackEntry.arguments?.getLong("expenseId")
            AddEditExpenseScreen(
                viewModel = viewModel,
                expenseId = if (expenseId == -1L) null else expenseId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
