package com.example.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.Screen
import com.example.ui.screens.AssessmentScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.LiteracyScreen
import com.example.ui.screens.SkillsScreen

import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.HavkarViewModel

@Composable
fun HavkarApp(viewModel: HavkarViewModel = viewModel()) {
    val language by viewModel.language.collectAsState()
    val showProfileDialog by viewModel.showProfileDialog.collectAsState()
    val childName by viewModel.childName.collectAsState()
    val childAge by viewModel.childAge.collectAsState()
    val severityLevel by viewModel.severityLevel.collectAsState()
    val mealTime by viewModel.mealTime.collectAsState()
    val medTime by viewModel.medTime.collectAsState()
    
    // Force RTL for Kurdish layout
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val navController = rememberNavController()
        val screens = listOf(
            Screen.Assessment,
            Screen.Literacy,
            Screen.Skills,
            Screen.Chat
        )

        if (showProfileDialog) {
                ProfileDialog(
                    initialName = childName,
                    initialAge = childAge,
                    initialSeverity = severityLevel,
                    initialMealTime = mealTime,
                    initialMedTime = medTime,
                    onDismiss = { viewModel.setShowProfileDialog(false) },
                    onSave = { name, age, severity, meal, med ->
                        viewModel.updateProfile(name, age, severity, meal, med)
                    }
                )
            }

            Scaffold(
                bottomBar = {
                    NavigationBar {
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentDestination = navBackStackEntry?.destination
                        
                        screens.forEach { screen ->
                            NavigationBarItem(
                                icon = { Icon(screen.icon, contentDescription = screen.title) },
                                label = { Text(screen.title) },
                                selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                                onClick = {
                                    navController.navigate(screen.route) {
                                        // Pop up to the start destination of the graph to
                                        // avoid building up a large stack of destinations
                                        // on the back stack as users select items
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        // Avoid multiple copies of the same destination when
                                        // reselecting the same item
                                        launchSingleTop = true
                                        // Restore state when reselecting a previously selected item
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = Screen.Assessment.route,
                    modifier = Modifier.padding(innerPadding)
                ) {
                    composable(Screen.Assessment.route) { AssessmentScreen(viewModel) }
                    composable(Screen.Literacy.route) { LiteracyScreen(viewModel) }
                    composable(Screen.Skills.route) { SkillsScreen(viewModel) }
                    composable(Screen.Chat.route) { ChatScreen(viewModel) }
                }
        }
    }
}


