package com.portosdev.pruebaredeban.data.repository

import android.util.Log
import com.portosdev.pruebaredeban.core.PaymentOperationResult
import com.portosdev.pruebaredeban.data.local.dao.TransactionDao
import com.portosdev.pruebaredeban.data.local.entity.TransactionEntity
import com.portosdev.pruebaredeban.data.mapper.toDomain
import com.portosdev.pruebaredeban.data.mapper.toEntityValue
import com.portosdev.pruebaredeban.data.parser.HexFinancialDataParser
import com.portosdev.pruebaredeban.data.remote.api.PaymentApiService
import com.portosdev.pruebaredeban.data.remote.dto.PaymentAnnulmentRequestDto
import com.portosdev.pruebaredeban.domain.model.Transaction
import com.portosdev.pruebaredeban.domain.model.TransactionStatus
import com.portosdev.pruebaredeban.domain.repository.PaymentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentRepositoryImpl @Inject constructor(
    private val apiService: PaymentApiService,
    private val transactionDao: TransactionDao,
    private val hexFinancialDataParser: HexFinancialDataParser
) : PaymentRepository {

    override fun observeTransactions(): Flow<List<Transaction>> {
        return transactionDao.observeTransactions()
            .map { transactions -> transactions.map { it.toDomain() } }
    }

    override suspend fun authorizePayment(amount: String): PaymentOperationResult {
        return runCatching {
            val requestBody = buildAuthorizationRequestBody(amount)

            Log.d(
                TAG,
                "AUTHORIZATION -> sending request to API. amount=$amount, " +
                        "bodyMode=beeceptor-compatible-pretty-json"
            )

            val response = apiService.authorizePayment(
                request = requestBody
            )

            Log.d(
                TAG,
                "AUTHORIZATION <- API response. receiptId=${response.receiptId}, " +
                        "statusCode=${response.statusCode}, " +
                        "statusDescription=${response.statusDescription}, " +
                        "hexDataLength=${response.hexData.orEmpty().length}"
            )

            val status = response.statusCode.toTransactionStatusFromRemote()
            val normalizedReceiptId = response.receiptId.normalizeReceiptId()
            val localTransactionId = normalizedReceiptId ?: UUID.randomUUID().toString()
            val maskedCard = if (status == TransactionStatus.APROBADA) {
                response.hexData.toMaskedCardOrDefault()
            } else {
                DEFAULT_MASKED_CARD
            }

            val entity = TransactionEntity(
                id = localTransactionId,
                receiptId = normalizedReceiptId,
                amount = amount.toIntOrNull().orZero(),
                maskedCard = maskedCard,
                statusCode = response.statusCode.orEmpty(),
                statusDescription = response.statusDescription.orEmpty(),
                status = status.toEntityValue(),
                createdAtMillis = System.currentTimeMillis()
            )

            transactionDao.upsertTransaction(entity)

            Log.d(
                TAG,
                "AUTHORIZATION -> saved locally. localId=${entity.id}, " +
                        "receiptId=${entity.receiptId}, status=${entity.status}, " +
                        "statusCode=${entity.statusCode}"
            )

            val transaction = entity.toDomain()
            when (status) {
                TransactionStatus.APROBADA -> PaymentOperationResult.Success(transaction)
                TransactionStatus.RECHAZADA -> PaymentOperationResult.Rejected(transaction)
                TransactionStatus.ANULADA -> PaymentOperationResult.Success(transaction)
            }
        }.getOrElse { error ->
            Log.e(TAG, "AUTHORIZATION -> failed", error)
            error.toNetworkErrorResult()
        }
    }

    override suspend fun annulTransaction(transactionId: String): PaymentOperationResult {
        return runCatching {
            val localTransaction = transactionDao.getTransactionById(transactionId)
                ?: return PaymentOperationResult.NetworkError("No se encontró la transacción en la base local.")

            val receiptId = localTransaction.receiptId.normalizeReceiptId()
                ?: return PaymentOperationResult.NetworkError("La transacción no tiene recibo válido para anulación.")

            Log.d(TAG, "ANNULMENT -> sending request to API. receiptId=$receiptId")

            val response = apiService.annulPayment(
                request = PaymentAnnulmentRequestDto(receiptId = receiptId)
            )

            Log.d(
                TAG,
                "ANNULMENT <- API response. statusCode=${response.statusCode}, " +
                        "statusDescription=${response.statusDescription}"
            )

            if (response.statusCode != SUCCESS_STATUS_CODE) {
                return PaymentOperationResult.NetworkError(
                    "No fue posible anular la transacción. " +
                            "Código: ${response.statusCode.orEmpty()} " +
                            response.statusDescription.orEmpty()
                )
            }

            transactionDao.updateTransactionAfterAnnulment(
                transactionId = transactionId,
                status = TransactionStatus.ANULADA.toEntityValue(),
                statusCode = response.statusCode.orEmpty(),
                statusDescription = response.statusDescription ?: ANNULLED_DESCRIPTION
            )

            val updatedTransaction = transactionDao.getTransactionById(transactionId)?.toDomain()
                ?: return PaymentOperationResult.NetworkError("No se encontró la transacción anulada en la base local.")

            Log.d(
                TAG,
                "ANNULMENT -> updated locally. localId=${updatedTransaction.id}, " +
                        "receiptId=${updatedTransaction.receiptId}, status=${updatedTransaction.status}"
            )

            PaymentOperationResult.Success(updatedTransaction)
        }.getOrElse { error ->
            Log.e(TAG, "ANNULMENT -> failed", error)
            error.toNetworkErrorResult()
        }
    }

    private fun buildAuthorizationRequestBody(amount: String): RequestBody {
        val json = """
            {
                "amount": "$amount"
            }
        """.trimIndent()

        return json.toRequestBody(JSON_MEDIA_TYPE)
    }

    private fun String?.toTransactionStatusFromRemote(): TransactionStatus {
        return when (this?.trim()) {
            SUCCESS_STATUS_CODE -> TransactionStatus.APROBADA
            else -> TransactionStatus.RECHAZADA
        }
    }

    private fun String?.normalizeReceiptId(): String? {
        return this
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?.takeIf { it.lowercase() != "null" }
    }

    private fun String?.toMaskedCardOrDefault(): String {
        val hexData = this.orEmpty()
        if (hexData.isBlank()) return DEFAULT_MASKED_CARD
        return hexFinancialDataParser.parse(hexData).maskedCardNumber
    }

    private fun Throwable.toNetworkErrorResult(): PaymentOperationResult.NetworkError {
        val message = when (this) {
            is IOException -> "No fue posible conectarse con el servidor. Verifica tu conexión."
            is HttpException -> "Error HTTP ${code()} al comunicarse con el servidor."
            is IllegalArgumentException -> message ?: "La respuesta del servidor no tiene una trama válida."
            else -> message ?: "Ocurrió un error inesperado."
        }

        return PaymentOperationResult.NetworkError(message)
    }

    private fun Int?.orZero(): Int = this ?: 0

    private companion object {
        const val TAG = "RedebanRepository"
        const val SUCCESS_STATUS_CODE = "00"
        const val DEFAULT_MASKED_CARD = "No disponible"
        const val ANNULLED_DESCRIPTION = "Anulada"
        val JSON_MEDIA_TYPE = "application/json".toMediaType()
    }
}
