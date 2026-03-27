package com.voleitech.ui.roster

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.voleitech.domain.model.Player
import com.voleitech.domain.usecase.DeletePlayerUseCase
import com.voleitech.domain.usecase.GetPlayersUseCase
import com.voleitech.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlayerListUiState(
    val players: List<Player> = emptyList(),
    val isLoading: Boolean = true,
    val teamName: String = ""
)

@HiltViewModel
class PlayerListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPlayers: GetPlayersUseCase,
    private val deletePlayer: DeletePlayerUseCase
) : ViewModel() {

    private val teamId: Long = checkNotNull(savedStateHandle[Screen.PlayerList.ARG_TEAM_ID])

    private val _uiState = MutableStateFlow(PlayerListUiState())
    val uiState: StateFlow<PlayerListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getPlayers(teamId).collect { players ->
                _uiState.update { it.copy(players = players, isLoading = false) }
            }
        }
    }

    fun onDeletePlayer(playerId: Long) {
        viewModelScope.launch { deletePlayer(playerId) }
    }
}
