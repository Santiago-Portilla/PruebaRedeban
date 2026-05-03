package com.portosdev.pruebaredeban.presentation.state

import com.portosdev.pruebaredeban.domain.model.Transaction

/**
 * Estado de la pantalla de historial.
 *
 * Las transacciones vienen desde Room por Flow, por eso cualquier cambio local
 * se refleja automáticamente en Compose.
 */
data class HistoryUiState(
    val transactions: List<Transaction> = emptyList(),
    val selectedTransactionToAnnul: Transaction? = null,
    val isAnnulLoading: Boolean = false,
    val message: String? = null
)
