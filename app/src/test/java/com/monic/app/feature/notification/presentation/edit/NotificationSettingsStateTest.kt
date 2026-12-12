package com.monic.app.feature.notification.presentation.edit

import com.monic.app.feature.category.presentation.addnew.constant.CategoryIcons
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class NotificationSettingsStateTest {

    @Test
    fun `default values NotificationSettingsState sesuai harapan`() {
        val state = NotificationSettingsState()

        // Default notifikasi nonaktif (commit 5825f2d): pengguna harus mengaktifkan sendiri.
        assertFalse(state.masterEnabled)
        assertFalse(state.remindersActive)
        assertFalse(state.permissionGranted)
        assertTrue(state.budgets.isEmpty())
        assertTrue(state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun `BudgetAlertUi - data class properties dan copy`() {
        val icon = CategoryIcons.fromId("car")
        val alertUi = BudgetAlertUi(
            budgetId = "b1",
            name = "Transportasi",
            icon = icon,
            enabled = true,
            thresholds = setOf(80, 100),
        )

        assertEquals("b1", alertUi.budgetId)
        assertEquals("Transportasi", alertUi.name)
        assertEquals(icon, alertUi.icon)
        assertTrue(alertUi.enabled)
        assertEquals(setOf(80, 100), alertUi.thresholds)

        val updated = alertUi.copy(enabled = false, thresholds = setOf(100))
        assertFalse(updated.enabled)
        assertEquals(setOf(100), updated.thresholds)
    }
}
