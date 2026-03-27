package com.voleitech.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

enum class BottomNavTab(
    val label: String,
    val icon: ImageVector,
    val rootRoute: String
) {
    ROSTER("Elenco", Icons.Default.Group, Screen.TeamList.route),
    FORMATIONS("Formacoes", Icons.Default.ViewModule, Screen.Formations.route),
    TACTICS("Prancheta", Icons.Default.Edit, Screen.Tactics.route),
    GAME("Jogo", Icons.Default.PlayArrow, Screen.Game.route)
}

@Composable
fun BottomNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    val activeTab = currentTab(currentRoute)

    NavigationBar {
        BottomNavTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == activeTab,
                onClick = { onNavigate(tab.rootRoute) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label) }
            )
        }
    }
}
