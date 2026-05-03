package com.portosdev.pruebaredeban.data.parser

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Procesa la trama financiera simulada recibida desde el backend.
 *
 * Ejemplo del enunciado:
 * hexData = "313233343536373839303132333435364431323132323031"
 * ASCII   = "1234567890123456D1212201"
 * PAN     = "1234567890123456"
 *
 * La tarjeta se toma antes del separador ISO-like 'D'. Si no existe el separador,
 * se usa la primera secuencia larga de dígitos encontrada en la trama.
 */
@Singleton
class HexFinancialDataParser @Inject constructor(
    private val cardMasker: CardMasker
) {

    fun parse(hexData: String): ParsedHexData {
        val asciiData = hexToAscii(hexData)
        val cardNumber = extractCardNumber(asciiData)

        return ParsedHexData(
            asciiData = asciiData,
            cardNumber = cardNumber,
            maskedCardNumber = cardMasker.mask(cardNumber)
        )
    }

    private fun hexToAscii(hexData: String): String {
        val cleanHex = hexData.trim()

        require(cleanHex.isNotBlank()) { "hexData no puede estar vacío." }
        require(cleanHex.length % 2 == 0) { "hexData debe tener una longitud par." }
        require(cleanHex.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) {
            "hexData contiene caracteres que no son hexadecimales."
        }

        return cleanHex.chunked(2)
            .joinToString(separator = "") { byte ->
                byte.toInt(radix = HEX_RADIX).toChar().toString()
            }
    }

    private fun extractCardNumber(asciiData: String): String {
        val beforeSeparator = asciiData.substringBefore(TRACK_2_SEPARATOR)
            .filter { it.isDigit() }

        if (beforeSeparator.length >= MIN_CARD_LENGTH) {
            return beforeSeparator
        }

        return CARD_NUMBER_REGEX.find(asciiData)?.value
            ?: error("No se encontró un número de tarjeta válido en la trama.")
    }

    private companion object {
        const val HEX_RADIX = 16
        const val TRACK_2_SEPARATOR = 'D'
        const val MIN_CARD_LENGTH = 10
        val CARD_NUMBER_REGEX = Regex("\\d{10,19}")
    }
}
