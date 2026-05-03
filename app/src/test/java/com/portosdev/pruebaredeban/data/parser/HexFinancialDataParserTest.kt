package com.portosdev.pruebaredeban.data.parser

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class HexFinancialDataParserTest {

    private val parser = HexFinancialDataParser(CardMasker())

    @Test
    fun `parse converts hex data extracts card number and masks it`() {
        val hexData = "313233343536373839303132333435364431323132323031"

        val result = parser.parse(hexData)

        assertThat(result.asciiData).isEqualTo("1234567890123456D1212201")
        assertThat(result.cardNumber).isEqualTo("1234567890123456")
        assertThat(result.maskedCardNumber).isEqualTo("123456******3456")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `parse throws exception when hex data has invalid characters`() {
        parser.parse("313233ZZ")
    }
}
