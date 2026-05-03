package com.portosdev.pruebaredeban.presentation.state

import com.portosdev.pruebaredeban.core.PaymentOperationResult

/**
 * Estado completo de la pantalla de cobro.
 *
 * La UI no conoce DTOs ni procesa respuestas crudas; solamente interpreta
 * este estado producido por el ViewModel.
 */
data class PaymentUiState(
    val amount: String = "0",
    val operationResult: PaymentOperationResult? = null
) {
    val isLoading: Boolean
        get() = operationResult == PaymentOperationResult.Loading

    val canAuthorize: Boolean
        get() = amount.isNotBlank() && amount != "0" && !isLoading
}
