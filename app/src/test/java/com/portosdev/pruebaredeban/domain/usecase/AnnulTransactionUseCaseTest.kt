package com.portosdev.pruebaredeban.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.portosdev.pruebaredeban.core.PaymentOperationResult
import com.portosdev.pruebaredeban.domain.model.Transaction
import com.portosdev.pruebaredeban.domain.model.TransactionStatus
import com.portosdev.pruebaredeban.domain.repository.PaymentRepository
import com.portosdev.pruebaredeban.domain.usecases.AnnulTransactionUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AnnulTransactionUseCaseTest {

    private val repository: PaymentRepository = mockk()
    private val useCase = AnnulTransactionUseCase(repository)

    @Test
    fun `invoke returns success result when repository annuls transaction`() = runTest {
        val transactionId = "local-approved-id"
        val expectedTransaction = Transaction(
            id = transactionId,
            receiptId = "8f72-4b0b-886b",
            amount = 10000,
            maskedCard = "123456******3456",
            statusCode = "00",
            statusDescription = "Anulada",
            date = "2026-05-03 12:00",
            status = TransactionStatus.ANULADA
        )
        val expectedResult = PaymentOperationResult.Success(expectedTransaction)

        coEvery { repository.annulTransaction(transactionId) } returns expectedResult

        val result = useCase(transactionId)

        assertThat(result).isEqualTo(expectedResult)
        coVerify(exactly = 1) { repository.annulTransaction(transactionId) }
    }

    @Test
    fun `invoke returns network error when repository cannot annul transaction`() = runTest {
        val transactionId = "local-approved-id"
        val expectedResult = PaymentOperationResult.NetworkError("No fue posible anular la transacción")

        coEvery { repository.annulTransaction(transactionId) } returns expectedResult

        val result = useCase(transactionId)

        assertThat(result).isEqualTo(expectedResult)
        coVerify(exactly = 1) { repository.annulTransaction(transactionId) }
    }
}
