package com.example.combining_composables

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.combining_composables.presentation.AppDrawer
import com.example.combining_composables.presentation.NotesScreen
import com.example.combining_composables.presentation.SaveNoteScreen
import com.example.combining_composables.presentation.TrashScreen
import com.example.combining_composables.routing.Screen
import com.example.combining_composables.ui.theme.Compose_UI_ExamplesTheme
import com.example.combining_composables.viewmodel.MainViewModel
import com.example.combining_composables.viewmodel.MainViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels(factoryProducer = {
        MainViewModelFactory(
            this,
            (application as JetNotesApplication).di.repository)
    })

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(R.style.Theme_Compose_UI_Examples)
        setContent {
            Compose_UI_ExamplesTheme {
                val coroutineScope = rememberCoroutineScope()
                val drawerState = rememberDrawerState(DrawerValue.Closed)
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        AppDrawer(
                            currentScreen = Screen.fromRoute(
                                navBackStackEntry?.destination?.route
                            ),
                            onScreenSelected = { screen ->
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                                coroutineScope.launch {
                                    drawerState.close()
                                }
                            })
                    },
                    content = {
                        MainActivityScreen(
                            navController = navController,
                            viewModel = viewModel,
                            openNavigationDrawer = {
                                coroutineScope.launch {
                                    drawerState.open()
                                }
                            }
                        )
                    }
                )
            }
        }
    }

    @Composable
    private fun MainActivityScreen(
        navController: NavHostController,
        viewModel: MainViewModel,
        openNavigationDrawer: ()-> Unit
    ) {
        NavHost(
            navController = navController,
            startDestination = Screen.Notes.route
        ){
            composable(Screen.Notes.route) {
                NotesScreen(
                    viewModel,
                    openNavigationDrawer
                ) { navController.navigate(Screen.SaveNote.route) }
            }
            composable(Screen.SaveNote.route) {
                SaveNoteScreen(
                    viewModel
                ) { navController.popBackStack() }
            }
            composable(Screen.Trash.route) {
                TrashScreen(viewModel,openNavigationDrawer)
            }
        }
    }
}