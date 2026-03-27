package com.voleitech.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.voleitech.ui.roster.PlayerEditScreen
import com.voleitech.ui.roster.PlayerListScreen
import com.voleitech.ui.roster.TeamListScreen

@Composable
fun VoleiTechNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.TeamList.route,
        modifier = modifier
    ) {
        composable(Screen.TeamList.route) {
            TeamListScreen(
                onTeamClick = { teamId ->
                    navController.navigate(Screen.PlayerList.route(teamId))
                }
            )
        }

        composable(
            route = Screen.PlayerList.route,
            arguments = listOf(
                navArgument(Screen.PlayerList.ARG_TEAM_ID) { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val teamId = backStackEntry.arguments?.getLong(Screen.PlayerList.ARG_TEAM_ID) ?: return@composable
            PlayerListScreen(
                teamId = teamId,
                onPlayerClick = { playerId ->
                    navController.navigate(Screen.PlayerEdit.route(teamId, playerId))
                },
                onAddPlayer = {
                    navController.navigate(Screen.PlayerEdit.route(teamId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.PlayerEdit.route,
            arguments = listOf(
                navArgument(Screen.PlayerEdit.ARG_TEAM_ID) { type = NavType.LongType },
                navArgument(Screen.PlayerEdit.ARG_PLAYER_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val teamId = backStackEntry.arguments?.getLong(Screen.PlayerEdit.ARG_TEAM_ID) ?: return@composable
            val playerIdArg = backStackEntry.arguments?.getLong(Screen.PlayerEdit.ARG_PLAYER_ID) ?: -1L
            val playerId = if (playerIdArg == -1L) null else playerIdArg
            PlayerEditScreen(
                teamId = teamId,
                playerId = playerId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Formations.route) {
            PlaceholderScreen("Formacoes — em breve")
        }

        composable(Screen.Tactics.route) {
            PlaceholderScreen("Prancheta Tatica — em breve")
        }

        composable(Screen.Game.route) {
            PlaceholderScreen("Modo Jogo — em breve")
        }
    }
}

@Composable
private fun PlaceholderScreen(message: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(message)
    }
}
