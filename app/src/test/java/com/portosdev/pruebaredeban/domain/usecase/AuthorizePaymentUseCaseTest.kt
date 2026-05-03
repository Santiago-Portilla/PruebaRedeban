package com.portosdev.pruebaredeban.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.portosdev.pruebaredeban.core.PaymentOperationResult
import com.portosdev.pruebaredeban.domain.model.Transaction
import com.portosdev.pruebaredeban.domain.model.TransactionStatus
import com.portosdev.pruebaredeban.domain.repository.PaymentRepository
import com.portosdev.pruebaredeban.domain.usecases.AuthorizePaymentUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AuthorizePaymentUseCaseTest {

    private val repository: PaymentRepository = mockk()
    private val useCase = AuthorizePaymentUseCase(repository)

    @Test
    fun `invoke returns success result when repository authorizes approved payment`() = runTest {
        val transaction = approvedTransaction(amount = 10000)
        val expectedResult = PaymentOperationResult.Success(transaction)

        coEvery { repository.authorizePayment("10000") } returns expectedResult

        val result = useCase("10000")

        assertThat(result).isEqualTo(expectedResult)
        coVerify(exactly = 1) { repository.authorizePayment("10000") }
    }

    @Test
    fun `invoke returns rejected result when repository rejects payment`() = runTest {
        val transaction = rejectedTransaction(amount = 99999)
        val expectedResult = PaymentOperationResult.Rejected(transaction)

        coEvery { repository.authorizePayment("99999") } returns expectedResult

        val result = useCase("99999")

        assertThat(result).isEqualTo(expectedResult)
        coVerify(exactly = 1) { repository.authorizePayment("99999") }
    }

    @Test
    fun `invoke returns network error when repository fails`() = runTest {
        val expectedResult = PaymentOperationResult.NetworkError("Sin conexión")

        coEvery { repository.authorizePayment("50000") } returns expectedResult

        val result = useCase("50000")

        assertThat(result).isEqualTo(expectedResult)
        coVerify(exactly = 1) { repository.authorizePayment("50000") }
    }

    private fun approvedTransaction(amount: Int): Transaction {
        return Transaction(
            id = "local-approved-id",
            receiptId = "8f72-4b0b-886b",
            amount = amount,
            maskedCard = "123456******3456",
            statusCode = "00",
            statusDescription = "Aprobada",
            date = "2026-05-03 12:00",
            status = TransactionStatus.APROBADA
        )
    }

    private fun rejectedTransaction(amount: Int): Transaction {
        return Transaction(
            id = "local-rejected-id",
            receiptId = null,
            amount = amount,
            maskedCard = "",
            statusCode = "51",
            statusDescription = "Fondos Insuficientes",
            date = "2026-05-03 12:01",
            status = TransactionStatus.RECHAZADA
        )
    }
}
