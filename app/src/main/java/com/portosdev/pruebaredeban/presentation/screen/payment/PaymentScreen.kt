package com.portosdev.pruebaredeban.presentation.screen.payment

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.portosdev.pruebaredeban.core.PaymentOperationResult
import com.portosdev.pruebaredeban.domain.model.Transaction
import com.portosdev.pruebaredeban.presentation.components.AuthorizeButton
import com.portosdev.pruebaredeban.presentation.components.NumPad
import com.portosdev.pruebaredeban.presentation.state.PaymentUiState
import com.portosdev.pruebaredeban.presentation.ui.theme.Blue300
import com.portosdev.pruebaredeban.presentation.ui.theme.BluePrimary
import com.portosdev.pruebaredeban.presentation.ui.theme.ErrorRedBg
import com.portosdev.pruebaredeban.presentation.ui.theme.ErrorRedText
import com.portosdev.pruebaredeban.presentation.ui.theme.Gray100
import com.portosdev.pruebaredeban.presentation.ui.theme.Gray400
import com.portosdev.pruebaredeban.presentation.ui.theme.Gray50
import com.portosdev.pruebaredeban.presentation.ui.theme.Gray500
import com.portosdev.pruebaredeban.presentation.ui.theme.Gray900
import com.portosdev.pruebaredeban.presentation.ui.theme.SuccessGreenBg
import com.portosdev.pruebaredeban.presentation.ui.theme.SuccessGreenText
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PaymentScreen(
    uiState: PaymentUiState,
    onNumberClick: (Int) -> Unit,
    onClearClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onAuthorizeClick: () -> Unit,
    onNewTransactionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White,
        modifier = modifier.fillMaxSize()
    ) {
        when (val result = uiState.operationResult) {
            PaymentOperationResult.Loading -> PaymentLoadingContent()
            is PaymentOperationResult.Success -> PaymentResultContent(
                transaction = result.transaction,
                isApproved = true,
                onNewTransactionClick = onNewTransactionClick
            )
            is PaymentOperationResult.Rejected -> PaymentResultContent(
                transaction = result.transaction,
                isApproved = false,
                onNewTransactionClick = onNewTransactionClick
            )
            is PaymentOperationResult.NetworkError -> PaymentErrorContent(
                message = result.message,
                onNewTransactionClick = onNewTransactionClick
            )
            null -> PaymentInputContent(
                amount = uiState.amount,
                canAuthorize = uiState.canAuthorize,
                onNumberClick = onNumberClick,
                onClearClick = onClearClick,
                onDeleteClick = onDeleteClick,
                onAuthorizeClick = onAuthorizeClick
            )
        }
    }
}

@Composable
private fun PaymentInputContent(
    amount: String,
    canAuthorize: Boolean,
    onNumberClick: (Int) -> Unit,
    onClearClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onAuthorizeClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .padding(top = 40.dp, bottom = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.AccountBalanceWallet,
                contentDescription = null,
                tint = BluePrimary,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = "Redeban POS",
                color = BluePrimary,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Monto a cobrar",
            color = Gray500,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = formatCurrency(amount.toIntOrNull() ?: 0),
            color = Gray900,
            fontSize = 46.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Tip: Ingresa $99.999 para simular rechazo",
            color = Gray400,
            fontSize = 12.sp,
            modifier = Modifier
                .background(Gray100, RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        )

        NumPad(
            modifier = Modifier.padding(top = 8.dp),
            onNumberClick = onNumberClick,
            onClearClick = onClearClick,
            onDeleteClick = onDeleteClick
        )

        Spacer(modifier = Modifier.weight(1f))

        AuthorizeButton(
            amount = if (canAuthorize) amount else "0",
            onClick = onAuthorizeClick
        )
    }
}

@Composable
private fun PaymentLoadingContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .padding(bottom = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center) {
            Surface(
                color = Blue300.copy(alpha = 0.35f),
                shape = CircleShape,
                modifier = Modifier.size(108.dp)
            ) {}
            Surface(
                color = BluePrimary,
                shape = CircleShape,
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.CreditCard,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        CircularProgressIndicator(color = BluePrimary, modifier = Modifier.size(32.dp))
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Procesando...",
            color = Gray900,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Conectando con el servidor de autorización",
            color = Gray500,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun PaymentResultContent(
    transaction: Transaction,
    isApproved: Boolean,
    onNewTransactionClick: () -> Unit
) {
    val icon = if (isApproved) Icons.Default.CheckCircle else Icons.Default.Close
    val backgroundColor = if (isApproved) SuccessGreenBg else ErrorRedBg
    val contentColor = if (isApproved) SuccessGreenText else ErrorRedText
    val title = if (isApproved) "¡Aprobada!" else "Rechazada"
    val message = if (isApproved) {
        transaction.statusDescription.ifBlank { "La transacción ha sido procesada exitosamente." }
    } else {
        transaction.statusDescription.ifBlank { "La transacción fue declinada por la entidad financiera." }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .padding(top = 48.dp, bottom = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Surface(
            color = backgroundColor,
            shape = CircleShape,
            modifier = Modifier.size(104.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(64.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = title,
            color = contentColor,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = message,
            color = Gray500,
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
        )

        TransactionReceipt(transaction = transaction)

        Spacer(modifier = Modifier.weight(1f))
        PrimaryActionButton(
            text = "Nueva Transacción",
            onClick = onNewTransactionClick
        )
    }
}

@Composable
private fun PaymentErrorContent(
    message: String,
    onNewTransactionClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .padding(bottom = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            color = ErrorRedBg,
            shape = CircleShape,
            modifier = Modifier.size(104.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = ErrorRedText,
                    modifier = Modifier.size(58.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Error de red",
            color = ErrorRedText,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = message,
            color = Gray500,
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
        )
        PrimaryActionButton(
            text = "Intentar nuevamente",
            onClick = onNewTransactionClick
        )
    }
}

@Composable
private fun TransactionReceipt(transaction: Transaction) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Gray50, RoundedCornerShape(20.dp))
            .padding(22.dp)
    ) {
        ReceiptRow(label = "Monto", value = formatCurrency(transaction.amount), boldValue = true)
        Spacer(modifier = Modifier.height(16.dp))
        ReceiptRow(label = "Tarjeta", value = transaction.maskedCard)
        Spacer(modifier = Modifier.height(16.dp))
        ReceiptRow(
            label = "Recibo No.",
            value = transaction.receiptId?.let { "#${it.uppercase().take(12)}" } ?: "No disponible"
        )
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    value: String,
    boldValue: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = Gray500, fontSize = 14.sp)
        Text(
            text = value,
            color = Gray900,
            fontSize = if (boldValue) 18.sp else 14.sp,
            fontWeight = if (boldValue) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = BluePrimary,
            contentColor = Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
    ) {
        Text(text = text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}

private fun formatCurrency(amount: Int): String {
    val format = NumberFormat.getCurrencyInstance(Locale("es", "CO"))
    format.maximumFractionDigits = 0
    return format.format(amount)
}

