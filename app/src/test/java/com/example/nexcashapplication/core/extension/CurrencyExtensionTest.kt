package com.example.nexcashapplication.core.extension

import com.example.nexcashapplication.core.currency.AppCurrencyHolder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.Locale

class CurrencyExtensionTest {

    @BeforeEach
    fun setUp() {
        Locale.setDefault(Locale.forLanguageTag("id-ID"))
        AppCurrencyHolder.set("IDR")
    }

    @Test
    fun `formatCurrency formats positive numbers correctly`() {
        assertEquals("Rp 50.000", 50_000L.formatCurrency())
        assertEquals("Rp 1.500.000", 1_500_000L.formatCurrency())
        assertEquals("Rp 0", 0L.formatCurrency())
    }

    @Test
    fun `formatCurrency formats negative numbers correctly with minus before prefix`() {
        assertEquals("-Rp 50.000", (-50_000L).formatCurrency())
        assertEquals("-Rp 1.500.000", (-1_500_000L).formatCurrency())
        assertEquals("-Rp 1", (-1L).formatCurrency())
    }

    @Test
    fun `formatCurrency works with different currency prefix and locale`() {
        // Pada locale IDR / id-ID:
        AppCurrencyHolder.set("USD")
        assertEquals("$50.000", 50_000L.formatCurrency())
        assertEquals("-$50.000", (-50_000L).formatCurrency())

        // Pada locale en-US:
        Locale.setDefault(Locale.US)
        assertEquals("$50,000", 50_000L.formatCurrency())
        assertEquals("-$50,000", (-50_000L).formatCurrency())
    }

    @Test
    fun `parseCurrency parses positive and negative strings correctly`() {
        assertEquals(50_000L, "Rp 50.000".parseCurrency())
        assertEquals(50_000L, "50000".parseCurrency())
        assertEquals(-50_000L, "-Rp 50.000".parseCurrency())
        assertEquals(-50_000L, "Rp -50.000".parseCurrency())
        assertEquals(-50_000L, "-50000".parseCurrency())
        assertEquals(-50_000L, "−50000".parseCurrency()) // unicode minus
        assertEquals(-50_000L, "(Rp 50.000)".parseCurrency()) // accounting parenthesis
        assertEquals(0L, "".parseCurrency())
        assertEquals(0L, "-".parseCurrency())
        assertEquals(0L, "0".parseCurrency())
        assertEquals(0L, "-0".parseCurrency())
    }

    @Test
    fun `formatCompact formats positive and negative values correctly`() {
        // Positif (pada locale id-ID pemisah desimal adalah koma)
        assertEquals("Rp 500", 500L.formatCompact())
        assertEquals("Rp 50K", 50_000L.formatCompact())
        assertEquals("Rp 1,5Jt", 1_500_000L.formatCompact())
        assertEquals("Rp 2M", 2_000_000_000L.formatCompact())
        assertEquals("Rp 3T", 3_000_000_000_000L.formatCompact())

        // Negatif
        assertEquals("-Rp 500", (-500L).formatCompact())
        assertEquals("-Rp 50K", (-50_000L).formatCompact())
        assertEquals("-Rp 1,5Jt", (-1_500_000L).formatCompact())
        assertEquals("-Rp 2M", (-2_000_000_000L).formatCompact())
        assertEquals("-Rp 3T", (-3_000_000_000_000L).formatCompact())

        // Pada locale US pemisah desimal adalah titik
        Locale.setDefault(Locale.US)
        assertEquals("Rp 1.5Jt", 1_500_000L.formatCompact())
        assertEquals("-Rp 1.5Jt", (-1_500_000L).formatCompact())
    }

    @Test
    fun `parseCurrencyCompact parses positive and negative compact strings correctly`() {
        // Positif
        assertEquals(50_000L, "50K".parseCurrencyCompact())
        assertEquals(50_000L, "Rp 50K".parseCurrencyCompact())
        assertEquals(1_500_000L, "Rp 1.5Jt".parseCurrencyCompact())
        assertEquals(1_500_000L, "1,5JT".parseCurrencyCompact())
        assertEquals(2_000_000_000L, "Rp 2M".parseCurrencyCompact())
        assertEquals(3_000_000_000_000L, "3T".parseCurrencyCompact())

        // Negatif
        assertEquals(-50_000L, "-50K".parseCurrencyCompact())
        assertEquals(-50_000L, "-Rp 50K".parseCurrencyCompact())
        assertEquals(-1_500_000L, "-Rp 1.5Jt".parseCurrencyCompact())
        assertEquals(-1_500_000L, "-1,5JT".parseCurrencyCompact())
        assertEquals(-2_000_000_000L, "-Rp 2M".parseCurrencyCompact())
        assertEquals(-3_000_000_000_000L, "-3T".parseCurrencyCompact())

        // Fallback biasa tanpa compact suffix
        assertEquals(-50_000L, "-Rp 50.000".parseCurrencyCompact())
        assertEquals(0L, "".parseCurrencyCompact())
    }

    @Test
    fun `toFormatCurrencyVisibility handles visibility and negative numbers`() {
        assertEquals("Rp ••••••••", (-50_000L).toFormatCurrencyVisibility(isVisible = false))
        assertEquals("-Rp 50.000", (-50_000L).toFormatCurrencyVisibility(isVisible = true, isTotalSaldoOverflow = false))
        assertEquals("-Rp 50K", (-50_000L).toFormatCurrencyVisibility(isVisible = true, isTotalSaldoOverflow = true))
    }
}
