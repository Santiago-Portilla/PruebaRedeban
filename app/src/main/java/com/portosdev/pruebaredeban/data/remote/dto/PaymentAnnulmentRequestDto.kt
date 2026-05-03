package com.portosdev.pruebaredeban.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Body enviado al endpoint POST /api/payments/annulment.
 */
data class PaymentAnnulmentRequestDto(
    @SerializedName("receiptId")
    val receiptId: String
)
