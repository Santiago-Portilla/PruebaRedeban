package com.portosdev.pruebaredeban.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Registro local de una transacción.
 *
 * El id es local porque las transacciones rechazadas no tienen receiptId real.
 * El receiptId se conserva para ejecutar anulaciones contra la API cuando la
 * transacción fue aprobada.
 */
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey
    val id: String,
    val receiptId: String?,
    val amount: Int,
    val maskedCard: String,
    val statusCode: String,
    val statusDescription: String,
    val status: String,
    val createdAtMillis: Long
)
