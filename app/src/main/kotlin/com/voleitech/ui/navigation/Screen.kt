package com.voleitech.ui.navigation

sealed class Screen(val route: String) {

    // Aba Elenco
    data object TeamList : Screen("team_list")

    data object PlayerList : Screen("player_list/{teamId}") {
        const val ARG_TEAM_ID = "teamId"
        fun route(teamId: Long) = "player_list/$teamId"
    }

    data object PlayerEdit : Screen("player_edit/{teamId}?playerId={playerId}") {
        const val ARG_TEAM_ID = "teamId"
        const val ARG_PLAYER_ID = "playerId"
        fun route(teamId: Long, playerId: Long? = null) =
            if (playerId != null) "player_edit/$teamId?playerId=$playerId"
            else "player_edit/$teamId"
    }

    // Abas placeholder (implementadas nos proximos planos)
    data object Formations : Screen("formations")
    data object Tactics : Screen("tactics")
    data object Game : Screen("game")
}

// Rotas raiz de cada aba — usadas para selecionar o item ativo no BottomNav
val bottomNavRoutes = setOf(
    Screen.TeamList.route,
    Screen.Formations.route,
    Screen.Tactics.route,
    Screen.Game.route
)

// Determina qual aba esta ativa com base na rota atual
fun currentTab(route: String?): BottomNavTab {
    return when {
        route == null -> BottomNavTab.ROSTER
        route.startsWith("team") || route.startsWith("player") -> BottomNavTab.ROSTER
        route.startsWith("formations") -> BottomNavTab.FORMATIONS
        route.startsWith("tactics") -> BottomNavTab.TACTICS
        route.startsWith("game") -> BottomNavTab.GAME
        else -> BottomNavTab.ROSTER
    }
}
