package com.portosdev.pruebaredeban.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Respuesta remota del flujo de autorización.
 */

data class PaymentAuthorizationResponseDto(
    @SerializedName("receiptId")
    val receiptId: String?,

    @SerializedName("statusCode")
    val statusCode: String?,

    @SerializedName("statusDescription")
    val statusDescription: String?,

    @SerializedName("hexData")
    val hexData: String?
)
