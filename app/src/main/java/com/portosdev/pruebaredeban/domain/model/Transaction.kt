package com.portosdev.pruebaredeban.domain.model

data class Transaction(
    val id: String,
    val receiptId: String?,
    val amount: Int,
    val maskedCard: String,
    val statusCode: String,
    val statusDescription: String,
    val date: String,
    val status: TransactionStatus
)

enum class TransactionStatus {
    APROBADA,
    RECHAZADA,
    ANULADA
}
