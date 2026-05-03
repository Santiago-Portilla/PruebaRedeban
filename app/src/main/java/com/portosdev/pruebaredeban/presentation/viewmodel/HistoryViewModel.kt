package com.portosdev.pruebaredeban.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portosdev.pruebaredeban.core.PaymentOperationResult
import com.portosdev.pruebaredeban.domain.model.Transaction
import com.portosdev.pruebaredeban.domain.model.TransactionStatus
import com.portosdev.pruebaredeban.domain.usecases.AnnulTransactionUseCase
import com.portosdev.pruebaredeban.domain.usecases.ObserveTransactionsUseCase
import com.portosdev.pruebaredeban.presentation.state.HistoryUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    observeTransactionsUseCase: ObserveTransactionsUseCase,
    private val annulTransactionUseCase: AnnulTransactionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeTransactionsUseCase().collect { transactions ->
                _uiState.update { it.copy(transactions = transactions) }
            }
        }
    }

    fun requestAnnulment(transaction: Transaction) {
        if (transaction.status != TransactionStatus.APROBADA) return
        if (transaction.receiptId.isNullOrBlank()) {
            _uiState.update { it.copy(message = "La transacción no tiene recibo válido para anulación.") }
            return
        }
        _uiState.update {
            it.copy(
                selectedTransactionToAnnul = transaction,
                message = null
            )
        }
    }

    fun dismissAnnulmentDialog() {
        if (_uiState.value.isAnnulLoading) return
        _uiState.update { it.copy(selectedTransactionToAnnul = null) }
    }

    fun confirmAnnulment() {
        val transaction = _uiState.value.selectedTransactionToAnnul ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isAnnulLoading = true, message = null) }

            when (val result = annulTransactionUseCase(transaction.id)) {
                is PaymentOperationResult.Success -> {
                    _uiState.update {
                        it.copy(
                            selectedTransactionToAnnul = null,
                            isAnnulLoading = false,
                            message = "Transacción anulada correctamente."
                        )
                    }
                }

                is PaymentOperationResult.NetworkError -> {
                    _uiState.update {
                        it.copy(
                            isAnnulLoading = false,
                            message = result.message
                        )
                    }
                }

                PaymentOperationResult.Loading,
                is PaymentOperationResult.Rejected -> {
                    _uiState.update {
                        it.copy(
                            isAnnulLoading = false,
                            message = "No fue posible anular la transacción."
                        )
                    }
                }
            }
        }
    }

    fun consumeMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
