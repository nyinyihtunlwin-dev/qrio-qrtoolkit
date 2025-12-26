package com.nyinyihtunlwin.qrtoolkit.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import com.nyinyihtunlwin.qrtoolkit.data.QrRepository
import com.nyinyihtunlwin.qrtoolkit.ui.components.FancyBackground
import com.nyinyihtunlwin.qrtoolkit.ui.nav.Dest
import com.nyinyihtunlwin.qrtoolkit.ui.nav.bottomTabs
import com.nyinyihtunlwin.qrtoolkit.ui.screens.CreateScreen
import com.nyinyihtunlwin.qrtoolkit.ui.screens.HistoryScreen
import com.nyinyihtunlwin.qrtoolkit.ui.screens.ScanScreen

@Composable
fun AppScaffold(repo: QrRepository) {
    val nav = rememberNavController()

    FancyBackground {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            bottomBar = {
                NavigationBar {
                    val backStack by nav.currentBackStackEntryAsState()
                    val route = backStack?.destination?.route

                    bottomTabs.forEach { d ->
                        NavigationBarItem(
                            selected = route == d.route,
                            onClick = {
                                nav.navigate(d.route) {
                                    popUpTo(nav.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(d.icon, contentDescription = d.label) },
                            label = { Text(d.label, maxLines = 2) }
                        )
                    }
                }
            }
        ) { padding ->
            NavHost(
                navController = nav,
                startDestination = Dest.Scan.route,
                modifier = Modifier.padding(padding)
            ) {
                composable(Dest.Scan.route) { ScanScreen(repo) }
                composable(Dest.Create.route) { CreateScreen(repo) }
                composable(Dest.History.route) { HistoryScreen(repo) }
            }
        }
    }
}