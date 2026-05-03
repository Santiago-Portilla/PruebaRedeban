package com.portosdev.pruebaredeban.domain.usecases

import com.portosdev.pruebaredeban.core.PaymentOperationResult
import com.portosdev.pruebaredeban.domain.repository.PaymentRepository
import javax.inject.Inject

class AuthorizePaymentUseCase @Inject constructor(
    private val repository: PaymentRepository
) {
    suspend operator fun invoke(amount: String): PaymentOperationResult {
        return repository.authorizePayment(amount)
    }
}
