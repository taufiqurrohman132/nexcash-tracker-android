package com.example.nexcashapplication.core.extension

import com.example.nexcashapplication.core.currency.AppCurrencyHolder
import com.example.nexcashapplication.core.i18n.LocaleCached
import java.text.NumberFormat
import java.util.Locale

/**
 * Pemisah ribuan/desimal mengikuti bahasa aplikasi saat ini (1.000 di id, 1,000 di en),
 * bukan di-pin ke locale Indonesia. Di-cache per-locale karena bahasa bisa berganti saat
 * runtime — lihat [LocaleCached].
 *
 * Simbol mata uang ("Rp", "$", ...) ikut pilihan di pengaturan Mata Uang lewat
 * [AppCurrencyHolder] — jadi format di sini sudah termasuk prefix siap tampil;
 * pemanggil tidak perlu menambah "Rp" sendiri (baik lewat kode maupun resource).
 *
 * Mendukung nilai negatif:
 * - Format menghasilkan tanda minus di depan simbol (misal: `-Rp 50.000` atau `-$50,000`).
 * - Parsing mendeteksi tanda minus ASCII (`-`), Unicode minus (`−`), atau tanda kurung akuntansi `(...)`.
 */
private val numberFormatter = LocaleCached { locale: Locale -> NumberFormat.getNumberInstance(locale) }

fun Long.formatCurrency(): String {
    val isNegative = this < 0
    val absValue = when {
        this == Long.MIN_VALUE -> Long.MAX_VALUE
        this < 0 -> -this
        else -> this
    }
    val formatted = numberFormatter.get().format(absValue)
    val prefix = AppCurrencyHolder.value.prefix
    return if (isNegative) "-$prefix$formatted" else "$prefix$formatted"
}

// Untuk currency formatted string
fun String.parseCurrency(): Long {
    val trimmed = this.trim()
    val isNegative = trimmed.contains('-') || trimmed.contains('−') || (trimmed.startsWith("(") && trimmed.endsWith(")"))
    val digits = trimmed.replace("[^\\d]".toRegex(), "")
    val value = digits.toLongOrNull() ?: 0L
    return if (isNegative && value != 0L) -value else value
}

// Untuk compact formatted string
fun String.parseCurrencyCompact(): Long {
    return try {
        val trimmed = this.trim()
        val isNegative = trimmed.contains('-') || trimmed.contains('−') || (trimmed.startsWith("(") && trimmed.endsWith(")"))
        val upper = trimmed.uppercase()
        val (multiplier, rawNumeric) = when {
            upper.endsWith("JT") -> 1_000_000.0 to upper.removeSuffix("JT")
            upper.endsWith("T") -> 1_000_000_000_000.0 to upper.removeSuffix("T")
            upper.endsWith("M") -> 1_000_000_000.0 to upper.removeSuffix("M")
            upper.endsWith("K") -> 1_000.0 to upper.removeSuffix("K")
            else -> 1.0 to upper
        }

        if (multiplier == 1.0) {
            val digits = rawNumeric.replace("[^\\d]".toRegex(), "")
            val value = digits.toLongOrNull() ?: 0L
            if (isNegative && value != 0L) -value else value
        } else {
            val numberString = rawNumeric.replace("[^\\d.,]".toRegex(), "").replace(",", ".")
            val numericValue = numberString.toDoubleOrNull() ?: 0.0
            val result = (numericValue * multiplier).toLong()
            if (isNegative && result != 0L) -result else result
        }
    } catch (e: Exception) {
        0L
    }
}

fun Long.formatCompact(): String {
    val isNegative = this < 0
    val absValue = when {
        this == Long.MIN_VALUE -> Long.MAX_VALUE
        this < 0 -> -this
        else -> this
    }
    val compact = when {
        absValue >= 1_000_000_000_000 -> {
            val value = absValue / 1_000_000_000_000.0
            "${formatDecimal(value)}T"
        }

        absValue >= 1_000_000_000 -> {
            val value = absValue / 1_000_000_000.0
            "${formatDecimal(value)}M"
        }

        absValue >= 1_000_000 -> {
            val value = absValue / 1_000_000.0
            "${formatDecimal(value)}Jt"
        }

        absValue >= 1_000 -> {
            val value = absValue / 1_000.0
            "${formatDecimal(value)}K"
        }

        else -> absValue.toString()
    }
    val prefix = AppCurrencyHolder.value.prefix
    return if (isNegative) "-$prefix$compact" else "$prefix$compact"
}

private fun formatDecimal(value: Double): String {
    // Pemisah desimal mengikuti bahasa aplikasi; parseCurrencyCompact sudah menampung
    // pemisah koma maupun titik.
    return String.format(Locale.getDefault(), "%.2f", value)
            .trimEnd('0')  // hapus 0 di belakang → 1.50 jadi 1.5
            .trimEnd('.', ',')  // hapus titik/koma kalau tidak ada desimal → 1. / 1, jadi 1
}

// visibilty
fun Long.toFormatCurrencyVisibility(isVisible: Boolean, isTotalSaldoOverflow: Boolean = false): String {
    return if (!isVisible) {
        AppCurrencyHolder.value.prefix + "••••••••"
    } else if (isTotalSaldoOverflow) {
        this.formatCompact()
    } else {
        this.formatCurrency()
    }
}
