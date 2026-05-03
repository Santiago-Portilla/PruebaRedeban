package com.portosdev.pruebaredeban.data.parser

/**
 * Resultado limpio obtenido desde la trama financiera recibida en hexData.
 *
 * Esta clase vive en data porque representa procesamiento de una respuesta remota.
 * La UI nunca debe recibir el hexData crudo ni conocer cómo se procesa.
 */
data class ParsedHexData(
    val asciiData: String,
    val cardNumber: String,
    val maskedCardNumber: String
)
