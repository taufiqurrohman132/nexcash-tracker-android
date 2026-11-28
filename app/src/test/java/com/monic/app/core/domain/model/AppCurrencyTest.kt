package com.monic.app.core.domain.model

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.Locale

class AppCurrencyTest {

    private lateinit var originalLocale: Locale

    @BeforeEach
    fun setUp() {
        originalLocale = Locale.getDefault()
    }

    @AfterEach
    fun tearDown() {
        Locale.setDefault(originalLocale)
    }

    @Test
    fun `fromCode returns correct currency and fallback to IDR for unknown code`() {
        assertEquals(AppCurrency.IDR, AppCurrency.fromCode("IDR"))
        assertEquals(AppCurrency.IDR, AppCurrency.fromCode("idr"))
        assertEquals(AppCurrency.USD, AppCurrency.fromCode("USD"))
        assertEquals(AppCurrency.EUR, AppCurrency.fromCode("eur"))
        assertEquals(AppCurrency.IDR, AppCurrency.fromCode("UNKNOWN"))
        assertEquals(AppCurrency.IDR, AppCurrency.fromCode(""))
    }

    @Test
    fun `defaultCurrency returns IDR when country is ID even with english language`() {
        Locale.setDefault(Locale("en", "ID"))
        assertEquals(AppCurrency.IDR, AppCurrency.defaultCurrency())

        Locale.setDefault(Locale("id", "ID"))
        assertEquals(AppCurrency.IDR, AppCurrency.defaultCurrency())
    }

    @Test
    fun `defaultCurrency returns USD when country is US`() {
        Locale.setDefault(Locale.US)
        assertEquals(AppCurrency.USD, AppCurrency.defaultCurrency())
    }

    @Test
    fun `defaultCurrency returns SGD when country is SG`() {
        Locale.setDefault(Locale("en", "SG"))
        assertEquals(AppCurrency.SGD, AppCurrency.defaultCurrency())
    }

    @Test
    fun `defaultCurrency returns MYR when country is MY`() {
        Locale.setDefault(Locale("ms", "MY"))
        assertEquals(AppCurrency.MYR, AppCurrency.defaultCurrency())
    }

    @Test
    fun `defaultCurrency returns JPY when country is JP`() {
        Locale.setDefault(Locale.JAPAN)
        assertEquals(AppCurrency.JPY, AppCurrency.defaultCurrency())
    }

    @Test
    fun `defaultCurrency returns GBP when country is GB`() {
        Locale.setDefault(Locale.UK)
        assertEquals(AppCurrency.GBP, AppCurrency.defaultCurrency())
    }

    @Test
    fun `defaultCurrency returns EUR for Eurozone countries`() {
        Locale.setDefault(Locale.GERMANY)
        assertEquals(AppCurrency.EUR, AppCurrency.defaultCurrency())

        Locale.setDefault(Locale.FRANCE)
        assertEquals(AppCurrency.EUR, AppCurrency.defaultCurrency())
    }
}
