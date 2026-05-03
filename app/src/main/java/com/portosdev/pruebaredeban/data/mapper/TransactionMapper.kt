package com.portosdev.pruebaredeban.data.mapper

import com.portosdev.pruebaredeban.data.local.entity.TransactionEntity
import com.portosdev.pruebaredeban.domain.model.Transaction
import com.portosdev.pruebaredeban.domain.model.TransactionStatus
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun TransactionEntity.toDomain(): Transaction {
    return Transaction(
        id = id,
        receiptId = receiptId,
        amount = amount,
        maskedCard = maskedCard,
        statusCode = statusCode,
        statusDescription = statusDescription,
        date = createdAtMillis.toReadableDate(),
        status = status.toTransactionStatus()
    )
}

fun TransactionStatus.toEntityValue(): String = name

fun String.toTransactionStatus(): TransactionStatus {
    return runCatching { TransactionStatus.valueOf(this.uppercase()) }
        .getOrDefault(TransactionStatus.RECHAZADA)
}

fun Int.toCurrencyText(): String {
    return NumberFormat.getCurrencyInstance(Locale("es", "CO")).format(this)
}

private fun Long.toReadableDate(): String {
    val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("es", "CO"))
    return formatter.format(Date(this))
}
