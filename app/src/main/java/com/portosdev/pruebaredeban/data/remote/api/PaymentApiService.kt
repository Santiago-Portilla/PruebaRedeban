package com.portosdev.pruebaredeban.data.remote.api

import com.portosdev.pruebaredeban.data.remote.dto.PaymentAnnulmentRequestDto
import com.portosdev.pruebaredeban.data.remote.dto.PaymentAnnulmentResponseDto
import com.portosdev.pruebaredeban.data.remote.dto.PaymentAuthorizationResponseDto
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Contrato HTTP de la API de pruebas de Redeban.
 */
interface PaymentApiService {

    @POST("api/payments/authorization")
    suspend fun authorizePayment(
        @Body request: RequestBody
    ): PaymentAuthorizationResponseDto

    @POST("api/payments/annulment")
    suspend fun annulPayment(
        @Body request: PaymentAnnulmentRequestDto
    ): PaymentAnnulmentResponseDto
}
