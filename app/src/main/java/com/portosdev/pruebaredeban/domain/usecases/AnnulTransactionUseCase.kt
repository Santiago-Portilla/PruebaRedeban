package com.portosdev.pruebaredeban.domain.usecases

import com.portosdev.pruebaredeban.core.PaymentOperationResult
import com.portosdev.pruebaredeban.domain.repository.PaymentRepository
import javax.inject.Inject

class AnnulTransactionUseCase @Inject constructor(
    private val repository: PaymentRepository
) {
    suspend operator fun invoke(transactionId: String): PaymentOperationResult {
        return repository.annulTransaction(transactionId)
    }
}
