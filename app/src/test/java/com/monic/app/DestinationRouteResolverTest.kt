package com.monic.app

import com.monic.app.core.navigations.Route
import com.monic.app.core.notification.NotificationHelper
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class DestinationRouteResolverTest {

    @Test
    fun `null atau tujuan tidak dikenal menghasilkan null`() {
        assertNull(resolveDestinationRoute(null))
        assertNull(resolveDestinationRoute(""))
        assertNull(resolveDestinationRoute("unknown_destination"))
    }

    @Test
    fun `DEST_NOTIFICATIONS memetakan ke Route NotificationRoute Main`() {
        val route = resolveDestinationRoute(NotificationHelper.DEST_NOTIFICATIONS)
        assertEquals(Route.NotificationRoute.Main, route)
    }

    @Test
    fun `DEST_ADD_TRANSACTION memetakan ke Route TransactionRoute AddEdit`() {
        val route = resolveDestinationRoute(NotificationHelper.DEST_ADD_TRANSACTION)
        assertEquals(Route.TransactionRoute.AddEdit(), route)
    }

    @Test
    fun `DEST_CATEGORY_DETAIL dengan categoryId valid memetakan ke Route CategoryRoute Detail`() {
        val route = resolveDestinationRoute(
            destination = NotificationHelper.DEST_CATEGORY_DETAIL,
            categoryId = "cat-food-123",
        )
        assertEquals(Route.CategoryRoute.Detail(categoryId = "cat-food-123"), route)
    }

    @Test
    fun `DEST_CATEGORY_DETAIL dengan categoryId kosong fallback ke NotificationRoute Main`() {
        val routeNull = resolveDestinationRoute(
            destination = NotificationHelper.DEST_CATEGORY_DETAIL,
            categoryId = null,
        )
        assertEquals(Route.NotificationRoute.Main, routeNull)

        val routeBlank = resolveDestinationRoute(
            destination = NotificationHelper.DEST_CATEGORY_DETAIL,
            categoryId = "   ",
        )
        assertEquals(Route.NotificationRoute.Main, routeBlank)
    }

    @Test
    fun `DEST_BUDGET_DETAIL dengan budgetId valid memetakan ke Route BudgetRoute AddEdit`() {
        val route = resolveDestinationRoute(
            destination = NotificationHelper.DEST_BUDGET_DETAIL,
            budgetId = "budget-999",
        )
        assertEquals(Route.BudgetRoute.AddEdit(budgetId = "budget-999"), route)
    }

    @Test
    fun `DEST_BUDGET_DETAIL dengan budgetId kosong fallback ke NotificationRoute Main`() {
        val routeNull = resolveDestinationRoute(
            destination = NotificationHelper.DEST_BUDGET_DETAIL,
            budgetId = null,
        )
        assertEquals(Route.NotificationRoute.Main, routeNull)

        val routeBlank = resolveDestinationRoute(
            destination = NotificationHelper.DEST_BUDGET_DETAIL,
            budgetId = "",
        )
        assertEquals(Route.NotificationRoute.Main, routeBlank)
    }

    @Test
    fun `DEST_TRANSACTIONS memetakan ke Route TransactionRoute Main`() {
        val route = resolveDestinationRoute(NotificationHelper.DEST_TRANSACTIONS)
        assertEquals(Route.TransactionRoute.Main, route)
    }
}
