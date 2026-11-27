package com.example.lab4_m1__leap_ammnat

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.lab4_m1__leap_ammnat.ui.theme.Lab4M1LeapAmmnatTheme
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

private const val TAG = "ExpenseTracker"   // change to your own app name

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Log.d(TAG, "onCreate")
        setContent { Lab4M1LeapAmmnatTheme { ExpenseApp() } }
    }
    override fun onStart() { super.onStart(); Log.d(TAG, "onStart") }
    override fun onResume() { super.onResume(); Log.d(TAG, "onResume") }
    override fun onPause() { super.onPause(); Log.d(TAG, "onPause") }
    override fun onStop() { super.onStop(); Log.d(TAG, "onStop") }
    override fun onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy") }
}

private val samples = listOf(
    Triple("food", 12500.0, "KHR"), Triple("transport", 3.5, "USD"),
    Triple("bills", 25.0, "USD"), Triple("shopping", 80000.0, "KHR"),
    Triple("health", 9.0, "USD")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseApp() {
    val expenses = remember { mutableStateListOf<Expense>() }   // or seed with your Lab 3 samples
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var addCount by remember { mutableIntStateOf(0) }
    val deletedMsg = stringResource(R.string.expense_deleted)
    val undoLabel = stringResource(R.string.undo)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                val (cat, amt, cur) = samples[addCount++ % samples.size]
                val e = Expense(UUID.randomUUID().toString(), amt, cur, cat, LocalDate.now())
                expenses.add(0, e)
                Log.d(TAG, "Added ${e.id} $cat $amt $cur")
            }) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_expense))
            }
        }
    ) { padding ->
        DashboardScreen(
            expenses = expenses,
            modifier = Modifier.padding(padding),
            onDelete = { e ->
                val index = expenses.indexOf(e)
                if (index >= 0) {
                    expenses.removeAt(index)
                    Log.d(TAG, "Deleted ${e.id}")
                    scope.launch {
                        snackbar.currentSnackbarData?.dismiss()
                        val result = snackbar.showSnackbar(
                            message = deletedMsg, actionLabel = undoLabel,
                            duration = SnackbarDuration.Long
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            expenses.add(index.coerceAtMost(expenses.size), e)
                            Log.d(TAG, "Undo delete ${e.id}")
                        }
                    }
                }
            }
        )
    }
}