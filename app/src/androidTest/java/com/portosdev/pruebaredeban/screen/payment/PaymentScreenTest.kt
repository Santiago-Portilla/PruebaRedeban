package com.portosdev.pruebaredeban.screen.payment

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.portosdev.pruebaredeban.core.PaymentOperationResult
import com.portosdev.pruebaredeban.domain.model.Transaction
import com.portosdev.pruebaredeban.domain.model.TransactionStatus
import com.portosdev.pruebaredeban.presentation.screen.payment.PaymentScreen
import com.portosdev.pruebaredeban.presentation.state.PaymentUiState
import com.portosdev.pruebaredeban.presentation.ui.theme.PruebaRedebanTheme
import org.junit.Rule
import org.junit.Test

class PaymentScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun paymentScreen_displaysAmountAfterNumpadInput() {
        composeRule.setContent {
            PruebaRedebanTheme {
                var uiState by remember { mutableStateOf(PaymentUiState()) }

                PaymentScreen(
                    uiState = uiState,
                    onNumberClick = { number ->
                        val newAmount = when (uiState.amount) {
                            "0" -> number.toString()
                            else -> uiState.amount + number.toString()
                        }
                        uiState = uiState.copy(amount = newAmount)
                    },
                    onClearClick = { uiState = PaymentUiState() },
                    onDeleteClick = {
                        uiState = uiState.copy(
                            amount = uiState.amount.dropLast(1).ifBlank { "0" }
                        )
                    },
                    onAuthorizeClick = {},
                    onNewTransactionClick = {}
                )
            }
        }

        composeRule.onNodeWithText("1").performClick()
        composeRule.onNodeWithText("2").performClick()

        composeRule.onNodeWithText("12", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Autorizar Pago").assertIsDisplayed()
    }

    @Test
    fun paymentScreen_displaysApprovedResult() {
        composeRule.setContent {
            PruebaRedebanTheme {
                PaymentScreen(
                    uiState = PaymentUiState(
                        operationResult = PaymentOperationResult.Success(approvedTransaction())
                    ),
                    onNumberClick = {},
                    onClearClick = {},
                    onDeleteClick = {},
                    onAuthorizeClick = {},
                    onNewTransactionClick = {}
                )
            }
        }

        composeRule.onNodeWithText("¡Aprobada!").assertIsDisplayed()
        composeRule.onNodeWithText("Aprobada").assertIsDisplayed()
        composeRule.onNodeWithText("123456******3456").assertIsDisplayed()
        composeRule.onNodeWithText("Nueva Transacción").assertIsDisplayed()
    }

    @Test
    fun paymentScreen_displaysRejectedResult() {
        composeRule.setContent {
            PruebaRedebanTheme {
                PaymentScreen(
                    uiState = PaymentUiState(
                        operationResult = PaymentOperationResult.Rejected(rejectedTransaction())
                    ),
                    onNumberClick = {},
                    onClearClick = {},
                    onDeleteClick = {},
                    onAuthorizeClick = {},
                    onNewTransactionClick = {}
                )
            }
        }

        composeRule.onNodeWithText("Rechazada").assertIsDisplayed()
        composeRule.onNodeWithText("Fondos Insuficientes").assertIsDisplayed()
        composeRule.onNodeWithText("No disponible").assertIsDisplayed()
        composeRule.onNodeWithText("Nueva Transacción").assertIsDisplayed()
    }

    private fun approvedTransaction(): Transaction {
        return Transaction(
            id = "local-approved-id",
            receiptId = "8f72-4b0b-886b",
            amount = 10000,
            maskedCard = "123456******3456",
            statusCode = "00",
            statusDescription = "Aprobada",
            date = "2026-05-03 12:00",
            status = TransactionStatus.APROBADA
        )
    }

    private fun rejectedTransaction(): Transaction {
        return Transaction(
            id = "local-rejected-id",
            receiptId = null,
            amount = 99999,
            maskedCard = "",
            statusCode = "51",
            statusDescription = "Fondos Insuficientes",
            date = "2026-05-03 12:01",
            status = TransactionStatus.RECHAZADA
        )
    }
}
