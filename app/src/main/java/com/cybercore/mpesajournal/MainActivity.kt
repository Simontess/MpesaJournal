package com.cybercore.mpesajournal

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cybercore.mpesajournal.ui.JournalScreen
import com.cybercore.mpesajournal.ui.SummaryScreen
import com.cybercore.mpesajournal.viewmodel.JournalViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.shouldShowRationale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AppRoot()
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun AppRoot() {
    val permissionsState = rememberMultiplePermissionsState(
        permissions = listOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS)
    )

    if (!permissionsState.allPermissionsGranted) {
        PermissionRequestScreen(
            shouldShowRationale = permissionsState.shouldShowRationale,
            onRequest = { permissionsState.launchMultiplePermissionRequest() }
        )
    } else {
        val viewModel: JournalViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
        val navController = rememberNavController()

        NavHost(navController = navController, startDestination = "journal") {
            composable("journal") {
                JournalScreen(viewModel = viewModel, onOpenSummary = { navController.navigate("summary") })
            }
            composable("summary") {
                SummaryScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
        }
    }
}

@Composable
fun PermissionRequestScreen(shouldShowRationale: Boolean, onRequest: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "M-Pesa Journal needs SMS access",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (shouldShowRationale)
                    "Without this permission, transactions can't be logged automatically. " +
                    "The app only reads M-Pesa confirmation messages — nothing else is read or sent anywhere."
                else
                    "This lets the app detect M-Pesa confirmation SMS the instant they arrive " +
                    "and add them to your journal automatically. All data stays on your phone.",
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(onClick = onRequest) {
                Text("Grant SMS Access")
            }
        }
    }
}
