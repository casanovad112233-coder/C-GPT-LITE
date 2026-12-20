package com.cgptlite.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cgptlite.app.ai.AiConversationViewModel
import com.cgptlite.app.ai.AiConversationViewModelFactory
import com.cgptlite.app.home.HomeScreen
import com.cgptlite.app.home.HomeViewModel
import com.cgptlite.app.home.HomeViewModelFactory
import com.cgptlite.app.settings.AiHubScreen
import com.cgptlite.app.settings.SettingsScreen
import com.cgptlite.app.workspace.KnowledgeScreen
import com.cgptlite.app.workspace.ResearchScreen
import com.cgptlite.app.workspace.WorkspaceViewModel
import com.cgptlite.app.workspace.WorkspaceViewModelFactory

private enum class AppTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    AI_HUB("AI Hub", Icons.Default.Bolt),
    R_AND_D("R&D", Icons.Default.Science),
    KNOWLEDGE("Knowledge", Icons.Default.Storage),
    SETTINGS("Settings", Icons.Default.Settings)
}

@Composable
internal fun CgptLiteApp() {
    val appContext = LocalContext.current.applicationContext
    val homeViewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(appContext))
    val aiConversationViewModel: AiConversationViewModel = viewModel(factory = AiConversationViewModelFactory(appContext))
    val workspaceViewModel: WorkspaceViewModel = viewModel(factory = WorkspaceViewModelFactory(appContext))
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.HOME.name) }
    val themeStore = androidx.compose.runtime.remember { ThemePreferenceStore(appContext) }
    var selectedTheme by rememberSaveable { mutableStateOf(themeStore.read().name) }
    var themeSaveError by rememberSaveable { mutableStateOf<String?>(null) }

    CgptLiteTheme(choice = AppThemeChoice.valueOf(selectedTheme)) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Scaffold(
                bottomBar = {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        AppTab.entries.forEach { tab ->
                            NavigationBarItem(
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                selected = selectedTab == tab.name,
                                onClick = {
                                    if (tab == AppTab.HOME) homeViewModel.refresh()
                                    selectedTab = tab.name
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }
            ) { padding ->
                val screenModifier = Modifier.fillMaxSize().padding(padding)
                when (AppTab.valueOf(selectedTab)) {
                    AppTab.HOME -> HomeScreen(homeViewModel, aiConversationViewModel, screenModifier)
                    AppTab.AI_HUB -> AiHubScreen(screenModifier)
                    AppTab.R_AND_D -> ResearchScreen(workspaceViewModel, screenModifier)
                    AppTab.KNOWLEDGE -> KnowledgeScreen(workspaceViewModel, screenModifier)
                    AppTab.SETTINGS -> SettingsScreen(
                        viewModel = workspaceViewModel,
                        modifier = screenModifier,
                        selectedTheme = AppThemeChoice.valueOf(selectedTheme),
                        themeSaveError = themeSaveError,
                        onThemeSelected = { choice ->
                            runCatching { themeStore.write(choice) }
                                .onSuccess {
                                    selectedTheme = choice.name
                                    themeSaveError = null
                                }
                                .onFailure {
                                    themeSaveError = it.message ?: "Could not save theme preference."
                                }
                        }
                    )
                }
            }
        }
    }
}
