package com.portosdev.pruebaredeban.data.parser

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CardMaskerTest {

    private val masker = CardMasker()

    @Test
    fun `mask keeps first six and last four digits visible`() {
        val result = masker.mask("1234567890123456")

        assertThat(result).isEqualTo("123456******3456")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `mask throws exception when card number is too short`() {
        masker.mask("12345")
    }
}
