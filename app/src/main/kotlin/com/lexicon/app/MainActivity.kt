package com.lexicon.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lexicon.app.ui.navigation.LexiconNavGraph
import com.lexicon.app.ui.navigation.Screen
import com.lexicon.app.ui.theme.LexiconTheme
import com.lexicon.app.ui.theme.Coral
import com.lexicon.app.ui.theme.Cream
import com.lexicon.app.ui.theme.Ink

data class BottomNavItem(val screen: Screen, val label: String, val icon: ImageVector)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = (application as LexiconApplication).repository

        val navItems = listOf(
            BottomNavItem(Screen.Home,     "Home",      Icons.Filled.Home),
            BottomNavItem(Screen.WordBank, "Word Bank", Icons.Filled.LibraryBooks),
            BottomNavItem(Screen.Points,   "Points",    Icons.Filled.Stars)
        )

        setContent {
            LexiconTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Cream,
                    bottomBar = {
                        NavigationBar(
                            containerColor = Ink,
                            contentColor = Cream
                        ) {
                            navItems.forEach { item ->
                                val selected = currentDestination?.hierarchy?.any {
                                    it.route == item.screen.route
                                } == true

                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(item.screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Coral,
                                        selectedTextColor = Coral,
                                        unselectedIconColor = Cream.copy(alpha = 0.6f),
                                        unselectedTextColor = Cream.copy(alpha = 0.6f),
                                        indicatorColor = Ink
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    LexiconNavGraph(
                        navController = navController,
                        repository = repository,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
