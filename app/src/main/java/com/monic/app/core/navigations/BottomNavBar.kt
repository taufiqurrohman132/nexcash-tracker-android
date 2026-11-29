package com.monic.app.core.navigations

import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.monic.app.R

@Composable
fun BottomNavBar(
    modifier: Modifier = Modifier,
    navController: NavController,
) {

    BottomAppBar(
        modifier = modifier.shadow(
            elevation = 16.dp,
            ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
            spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
            shape = RectangleShape, // bottom nav bar bentuknya kotak
        ),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        TOP_LEVEL_DESTINATION.forEach { item ->
            val selectedRoute = currentDestination
                    ?.hierarchy
                    ?.any { it.hasRoute(item.route::class) } == true

            val title = stringResource(item.titleRes)

            NavigationBarItem(
                selected = selectedRoute,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        restoreState = true
                        launchSingleTop = true
                    }
//                    selectedNavigationIndex = index
//                    navController.navigate(item.route)
                },
                icon = {
                    Icon(
                        imageVector = if (selectedRoute)
                            item.selectedIcon else item.unselectedIcon,
                        contentDescription = title,
                    )
                },
                label = {
                    Text(
                        text = title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        softWrap = false,
                        style = MaterialTheme.typography.labelSmall,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,    // icon aktif
                    selectedTextColor = MaterialTheme.colorScheme.primary,    // label aktif
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,   // icon tidak aktif
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,   // label tidak aktif
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), // bg bulat saat selected
                ),
            )

        }
    }

}