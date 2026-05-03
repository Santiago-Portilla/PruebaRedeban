package com.portosdev.pruebaredeban.domain.repository

import com.portosdev.pruebaredeban.core.PaymentOperationResult
import com.portosdev.pruebaredeban.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface PaymentRepository {
    fun observeTransactions(): Flow<List<Transaction>>
    suspend fun authorizePayment(amount: String): PaymentOperationResult
    suspend fun annulTransaction(transactionId: String): PaymentOperationResult
}
