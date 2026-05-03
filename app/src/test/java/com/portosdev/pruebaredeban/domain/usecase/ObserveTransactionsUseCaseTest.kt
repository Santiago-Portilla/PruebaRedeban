package com.portosdev.pruebaredeban.domain.usecase

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.portosdev.pruebaredeban.domain.model.Transaction
import com.portosdev.pruebaredeban.domain.model.TransactionStatus
import com.portosdev.pruebaredeban.domain.repository.PaymentRepository
import com.portosdev.pruebaredeban.domain.usecases.ObserveTransactionsUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ObserveTransactionsUseCaseTest {

    private val repository: PaymentRepository = mockk()
    private val useCase = ObserveTransactionsUseCase(repository)

    @Test
    fun `invoke emits transactions from repository flow`() = runTest {
        val transactions = listOf(
            Transaction(
                id = "local-approved-id",
                receiptId = "8f72-4b0b-886b",
                amount = 10000,
                maskedCard = "123456******3456",
                statusCode = "00",
                statusDescription = "Aprobada",
                date = "2026-05-03 12:00",
                status = TransactionStatus.APROBADA
            ),
            Transaction(
                id = "local-rejected-id",
                receiptId = null,
                amount = 99999,
                maskedCard = "",
                statusCode = "51",
                statusDescription = "Fondos Insuficientes",
                date = "2026-05-03 12:01",
                status = TransactionStatus.RECHAZADA
            )
        )

        every { repository.observeTransactions() } returns flowOf(transactions)

        useCase().test {
            val emission = awaitItem()

            assertThat(emission).hasSize(2)
            assertThat(emission.first().status).isEqualTo(TransactionStatus.APROBADA)
            assertThat(emission.last().status).isEqualTo(TransactionStatus.RECHAZADA)

            awaitComplete()
        }

        verify(exactly = 1) { repository.observeTransactions() }
    }
}
