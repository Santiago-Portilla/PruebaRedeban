package com.portosdev.pruebaredeban.presentation.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.portosdev.pruebaredeban.presentation.screen.history.AnnulmentConfirmDialog
import com.portosdev.pruebaredeban.presentation.screen.history.HistoryScreen
import com.portosdev.pruebaredeban.presentation.screen.history.HistoryViewModel
import com.portosdev.pruebaredeban.presentation.screen.payment.PaymentScreen
import com.portosdev.pruebaredeban.presentation.viewmodel.PaymentViewModel

@Composable
fun RedebanApp() {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        bottomBar = { RedebanBottomBar(navController = navController) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = RedebanRoutes.PAYMENT,
            modifier = Modifier.padding(PaddingValues(bottom = innerPadding.calculateBottomPadding()))
        ) {
            composable(RedebanRoutes.PAYMENT) {
                val viewModel: PaymentViewModel = hiltViewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                PaymentScreen(
                    uiState = uiState,
                    onNumberClick = viewModel::onNumberClick,
                    onClearClick = viewModel::onClearClick,
                    onDeleteClick = viewModel::onDeleteClick,
                    onAuthorizeClick = viewModel::authorizePayment,
                    onNewTransactionClick = viewModel::startNewTransaction
                )
            }

            composable(RedebanRoutes.HISTORY) {
                val viewModel: HistoryViewModel = hiltViewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(uiState.message) {
                    val message = uiState.message ?: return@LaunchedEffect
                    snackbarHostState.showSnackbar(message)
                    viewModel.consumeMessage()
                }

                HistoryScreen(
                    transactions = uiState.transactions,
                    onAnnulClick = viewModel::requestAnnulment
                )

                uiState.selectedTransactionToAnnul?.let { transaction ->
                    AnnulmentConfirmDialog(
                        transaction = transaction,
                        isLoading = uiState.isAnnulLoading,
                        onDismiss = viewModel::dismissAnnulmentDialog,
                        onConfirm = viewModel::confirmAnnulment
                    )
                }
            }
        }
    }
}
