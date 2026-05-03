package com.portosdev.pruebaredeban.data.parser

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Encapsula la regla de negocio técnica para enmascarar tarjetas.
 */
@Singleton
class CardMasker @Inject constructor() {

    fun mask(cardNumber: String): String {
        val normalizedCardNumber = cardNumber.filter { it.isDigit() }

        require(normalizedCardNumber.length >= MIN_CARD_LENGTH) {
            "El número de tarjeta debe tener al menos $MIN_CARD_LENGTH dígitos."
        }

        val firstDigits = normalizedCardNumber.take(BIN_VISIBLE_DIGITS)
        val lastDigits = normalizedCardNumber.takeLast(LAST_VISIBLE_DIGITS)
        val hiddenDigitsCount = normalizedCardNumber.length - BIN_VISIBLE_DIGITS - LAST_VISIBLE_DIGITS

        return firstDigits + MASK_CHARACTER.toString().repeat(hiddenDigitsCount) + lastDigits
    }

    private companion object {
        const val MIN_CARD_LENGTH = 10
        const val BIN_VISIBLE_DIGITS = 6
        const val LAST_VISIBLE_DIGITS = 4
        const val MASK_CHARACTER = '*'
    }
}
