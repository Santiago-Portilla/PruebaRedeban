package com.portosdev.pruebaredeban.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Respuesta remota del flujo de anulación.
 */
data class PaymentAnnulmentResponseDto(
    @SerializedName("statusCode")
    val statusCode: String?,
    @SerializedName("statusDescription")
    val statusDescription: String?
)
