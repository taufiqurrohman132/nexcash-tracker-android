package com.monic.app.core.domain.model

import android.content.res.Resources
import android.os.Build
import androidx.annotation.StringRes
import com.monic.app.R
import java.util.Locale

/**
 * Mata uang yang bisa dipilih di layar pengaturan Mata Uang.
 *
 * [displayNameRes] adalah satu-satunya sumber **tampilan** — teksnya di-resolve lewat
 * `stringResource(...)` di layar, jadi ikut berbahasa. [displayName] hanya kunci pencarian
 * (dan dipakai unit test); simbol mata uang (`Rp`, `US$`, ...) bukan terjemahan sehingga
 * dibiarkan apa adanya.
 *
 * [prefix] adalah simbol siap tempel untuk format nominal ("Rp " pakai spasi seperti
 * konvensi Rupiah, simbol lain tanpa spasi: "$1,000"). Dipakai formatter tampilan yang
 * membaca `AppCurrencyHolder`.
 */
enum class AppCurrency(
    val code: String,
    val displayName: String,
    val symbol: String,
    val prefix: String,
    @StringRes val displayNameRes: Int,
) {
    IDR("IDR", "Rupiah Indonesia", "Rp", "Rp ", R.string.settings_currency_idr),
    USD("USD", "Dolar Amerika Serikat", "$", "$", R.string.settings_currency_usd),
    EUR("EUR", "Euro", "€", "€", R.string.settings_currency_eur),
    SGD("SGD", "Dolar Singapura", "S$", "S$", R.string.settings_currency_sgd),
    JPY("JPY", "Yen Jepang", "¥", "¥", R.string.settings_currency_jpy),
    MYR("MYR", "Ringgit Malaysia", "RM", "RM", R.string.settings_currency_myr),
    GBP("GBP", "Poundsterling Inggris", "£", "£", R.string.settings_currency_gbp),
    AUD("AUD", "Dolar Australia", "A$", "A$", R.string.settings_currency_aud);

    companion object {
        fun fromCode(code: String): AppCurrency =
            entries.find { it.code.equals(code, ignoreCase = true) } ?: IDR

        /**
         * Mendeteksi mata uang default berdasarkan locale perangkat.
         * Memprioritaskan [Resources.getSystem] agar tidak terpengaruh oleh bahasa aplikasi
         * yang diatur melalui [Locale.setDefault].
         * Jika mata uang negara perangkat didukung di [AppCurrency], pakai mata uang tersebut.
         * Jika tidak didukung atau tidak ada info negara, fallback ke USD.
         */
        fun defaultCurrency(): AppCurrency {
            // 1. Coba deteksi dari konfigurasi sistem perangkat asli (Android runtime)
            val systemResult = runCatching {
                val systemLocale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    Resources.getSystem().configuration.locales[0]
                } else {
                    @Suppress("DEPRECATION")
                    Resources.getSystem().configuration.locale
                }
                matchLocale(systemLocale)
            }.getOrNull()

            if (systemResult != null) return systemResult

            // 2. Fallback ke Locale.getDefault() (misalnya saat berjalan di JVM unit test)
            return runCatching {
                matchLocale(Locale.getDefault())
            }.getOrNull() ?: USD
        }

        private fun matchLocale(locale: Locale): AppCurrency? {
            val byJavaCurrency = runCatching {
                val javaCurrency = java.util.Currency.getInstance(locale)
                entries.find { it.code.equals(javaCurrency?.currencyCode, ignoreCase = true) }
            }.getOrNull()

            if (byJavaCurrency != null) return byJavaCurrency

            return when (locale.country.uppercase()) {
                "ID" -> IDR
                "US" -> USD
                "SG" -> SGD
                "MY" -> MYR
                "JP" -> JPY
                "GB", "UK" -> GBP
                "AU" -> AUD
                "DE", "FR", "ES", "IT", "NL", "BE", "AT", "PT", "IE", "FI", "GR" -> EUR
                else -> null
            }
        }
    }
}
