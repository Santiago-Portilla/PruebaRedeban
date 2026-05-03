package com.portosdev.pruebaredeban.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portosdev.pruebaredeban.core.PaymentOperationResult
import com.portosdev.pruebaredeban.domain.usecases.AuthorizePaymentUseCase
import com.portosdev.pruebaredeban.presentation.state.PaymentUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val authorizePaymentUseCase: AuthorizePaymentUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentUiState())
    val uiState: StateFlow<PaymentUiState> = _uiState.asStateFlow()

    fun onNumberClick(number: Int) {
        _uiState.update { currentState ->
            if (currentState.isLoading) return@update currentState

            val currentAmount = currentState.amount
            val newAmount = when {
                currentAmount == "0" -> number.toString()
                currentAmount.length >= MAX_AMOUNT_LENGTH -> currentAmount
                else -> currentAmount + number.toString()
            }

            currentState.copy(
                amount = newAmount,
                operationResult = null
            )
        }
    }

    fun onClearClick() {
        _uiState.update { currentState ->
            if (currentState.isLoading) currentState else PaymentUiState()
        }
    }

    fun onDeleteClick() {
        _uiState.update { currentState ->
            if (currentState.isLoading) return@update currentState

            val newAmount = when {
                currentState.amount.length <= 1 -> "0"
                else -> currentState.amount.dropLast(1)
            }

            currentState.copy(
                amount = newAmount,
                operationResult = null
            )
        }
    }

    fun authorizePayment() {
        val amount = _uiState.value.amount
        if (!_uiState.value.canAuthorize) return

        viewModelScope.launch {
            _uiState.update { it.copy(operationResult = PaymentOperationResult.Loading) }

            val result = authorizePaymentUseCase(amount)

            _uiState.update {
                it.copy(
                    amount = "0",
                    operationResult = result
                )
            }
        }
    }

    fun startNewTransaction() {
        _uiState.value = PaymentUiState()
    }

    private companion object {
        const val MAX_AMOUNT_LENGTH = 9
    }
}
