package com.portosdev.pruebaredeban.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.portosdev.pruebaredeban.domain.model.Transaction
import com.portosdev.pruebaredeban.domain.model.TransactionStatus
import com.portosdev.pruebaredeban.presentation.ui.theme.AnnulGayText
import com.portosdev.pruebaredeban.presentation.ui.theme.AnnulGrayBg
import com.portosdev.pruebaredeban.presentation.ui.theme.ErrorRedBg
import com.portosdev.pruebaredeban.presentation.ui.theme.ErrorRedText
import com.portosdev.pruebaredeban.presentation.ui.theme.Gray100
import com.portosdev.pruebaredeban.presentation.ui.theme.Gray400
import com.portosdev.pruebaredeban.presentation.ui.theme.Gray50
import com.portosdev.pruebaredeban.presentation.ui.theme.Gray500
import com.portosdev.pruebaredeban.presentation.ui.theme.Gray900
import com.portosdev.pruebaredeban.presentation.ui.theme.SuccessGreenBg
import com.portosdev.pruebaredeban.presentation.ui.theme.SuccessGreenText
import com.portosdev.pruebaredeban.presentation.ui.theme.WarningOrangeBg
import com.portosdev.pruebaredeban.presentation.ui.theme.WarningOrangeText
import java.text.NumberFormat
import java.util.Locale

@Composable
fun TransactionCard(
    transaction: Transaction,
    onAnnulClick: () -> Unit
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Gray100, RoundedCornerShape(16.dp)) // Gray 100
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Fila 1: Monto y Estado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = formatCurrency(transaction.amount),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gray900
                    )
                    Text(
                        text = "💳 ${transaction.maskedCard}",
                        fontSize = 12.sp,
                        color = Gray500,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                StatusChip(status = transaction.status)
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Gray50)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = transaction.date,
                    fontSize = 12.sp,
                    color = Gray400
                )

                if (transaction.status == TransactionStatus.APROBADA) {
                    AnnulButton(onClick = onAnnulClick)
                }
            }
        }
    }
}

@Composable
private fun StatusChip(status: TransactionStatus) {
    val (backgroundColor, textColor, text) = when (status) {
        TransactionStatus.APROBADA -> Triple(SuccessGreenBg, SuccessGreenText, "Aprobada")
        TransactionStatus.RECHAZADA -> Triple(ErrorRedBg, ErrorRedText, "Rechazada")
        TransactionStatus.ANULADA -> Triple(AnnulGrayBg, AnnulGayText, "Anulada")
    }

    Box(
        modifier = Modifier
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun AnnulButton(onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(WarningOrangeBg)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "Anular",
            tint = WarningOrangeText,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "Anular",
            color = WarningOrangeText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun formatCurrency(amount: Int): String {
    val format = NumberFormat.getCurrencyInstance(Locale("es", "CO"))
    format.maximumFractionDigits = 0
    return format.format(amount)
}