package com.voleitech.ui.roster

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.voleitech.domain.model.Dominance
import com.voleitech.domain.model.Player
import com.voleitech.domain.model.PlayerPosition
import com.voleitech.ui.theme.LiberoColor
import com.voleitech.ui.theme.MiddleBlockerColor
import com.voleitech.ui.theme.OppositeColor
import com.voleitech.ui.theme.OutsideHitterColor
import com.voleitech.ui.theme.SetterColor
import com.voleitech.ui.theme.VoleiTechTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerListScreen(
    teamId: Long,
    onPlayerClick: (Long) -> Unit,
    onAddPlayer: () -> Unit,
    onBack: () -> Unit,
    viewModel: PlayerListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Jogadores") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddPlayer) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar jogador")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                uiState.players.isEmpty() -> EmptyPlayersMessage(Modifier.align(Alignment.Center))
                else -> PlayerList(
                    players = uiState.players,
                    onPlayerClick = onPlayerClick,
                    onDeletePlayer = viewModel::onDeletePlayer
                )
            }
        }
    }
}

@Composable
private fun PlayerList(
    players: List<Player>,
    onPlayerClick: (Long) -> Unit,
    onDeletePlayer: (Long) -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(players, key = { it.id }) { player ->
            PlayerItem(
                player = player,
                onClick = { onPlayerClick(player.id) },
                onDelete = { onDeletePlayer(player.id) }
            )
        }
    }
}

@Composable
private fun PlayerItem(
    player: Player,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PlayerToken(player = player)
                Column {
                    Text(player.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${player.position.label} • #${player.number}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun PlayerToken(player: Player, modifier: Modifier = Modifier) {
    val color = when (player.position) {
        PlayerPosition.SETTER -> SetterColor
        PlayerPosition.OPPOSITE -> OppositeColor
        PlayerPosition.OUTSIDE_HITTER -> OutsideHitterColor
        PlayerPosition.MIDDLE_BLOCKER -> MiddleBlockerColor
        PlayerPosition.LIBERO -> LiberoColor
    }
    Surface(
        modifier = modifier.size(40.dp),
        shape = CircleShape,
        color = color
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "${player.number}",
                style = MaterialTheme.typography.labelLarge,
                color = androidx.compose.ui.graphics.Color.White
            )
        }
    }
}

@Composable
private fun EmptyPlayersMessage(modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
        Text(
            "Nenhum jogador cadastrado.\nToque em + para adicionar o primeiro jogador.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PlayerItemPreview() {
    VoleiTechTheme {
        PlayerItem(
            player = Player(
                id = 1, teamId = 1, name = "Joao Silva", number = 10,
                position = PlayerPosition.SETTER
            ),
            onClick = {},
            onDelete = {}
        )
    }
}
