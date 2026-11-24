package com.example.nexcashapplication.feature.transaction.domain.usecase

import com.example.nexcashapplication.feature.transaction.domain.model.RecurrenceFrequency
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime

class ProcessRecurringTransactionsUseCaseTest {

    private val utcZone = ZoneOffset.UTC

    private fun dateToMillis(year: Int, month: Int, day: Int): Long {
        return LocalDate.of(year, month, day)
            .atStartOfDay(utcZone)
            .toInstant()
            .toEpochMilli()
    }

    private fun millisToDate(millis: Long): LocalDate {
        return Instant.ofEpochMilli(millis).atZone(utcZone).toLocalDate()
    }

    @Test
    fun `calculateNextDueDate - daily increments by exactly 1 day`() {
        val startMillis = dateToMillis(2026, 1, 15)
        val nextMillis = ProcessRecurringTransactionsUseCase.calculateNextDueDate(
            startMillis,
            RecurrenceFrequency.DAILY,
            utcZone,
        )

        assertEquals(LocalDate.of(2026, 1, 16), millisToDate(nextMillis))
    }

    @Test
    fun `calculateNextDueDate - weekly increments by exactly 7 days`() {
        val startMillis = dateToMillis(2026, 1, 15)
        val nextMillis = ProcessRecurringTransactionsUseCase.calculateNextDueDate(
            startMillis,
            RecurrenceFrequency.WEEKLY,
            utcZone,
        )

        assertEquals(LocalDate.of(2026, 1, 22), millisToDate(nextMillis))
    }

    @Test
    fun `calculateNextDueDate - monthly increments month and handles month end properly`() {
        val startMillis = dateToMillis(2026, 1, 31)
        val nextMillis = ProcessRecurringTransactionsUseCase.calculateNextDueDate(
            startMillis,
            RecurrenceFrequency.MONTHLY,
            utcZone,
        )

        // 2026 bukan tahun kabisat -> Feb 28
        assertEquals(LocalDate.of(2026, 2, 28), millisToDate(nextMillis))

        val marMillis = ProcessRecurringTransactionsUseCase.calculateNextDueDate(
            nextMillis,
            RecurrenceFrequency.MONTHLY,
            utcZone,
        )
        assertEquals(LocalDate.of(2026, 3, 28), millisToDate(marMillis))
    }

    @Test
    fun `calculateNextDueDate - yearly increments by 1 year`() {
        val startMillis = dateToMillis(2024, 2, 29) // kabisat
        val nextMillis = ProcessRecurringTransactionsUseCase.calculateNextDueDate(
            startMillis,
            RecurrenceFrequency.YEARLY,
            utcZone,
        )

        // 2025 bukan tahun kabisat -> Feb 28
        assertEquals(LocalDate.of(2025, 2, 28), millisToDate(nextMillis))
    }

    @Test
    fun `calculateNextDueDate - year rollover on december`() {
        val startMillis = dateToMillis(2026, 12, 1)
        val nextMillis = ProcessRecurringTransactionsUseCase.calculateNextDueDate(
            startMillis,
            RecurrenceFrequency.MONTHLY,
            utcZone,
        )

        assertEquals(LocalDate.of(2027, 1, 1), millisToDate(nextMillis))
    }
}
