package com.voleitech.ui.roster

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.voleitech.domain.model.Dominance
import com.voleitech.domain.model.Player
import com.voleitech.domain.model.PlayerPosition
import com.voleitech.domain.usecase.GetPlayersUseCase
import com.voleitech.domain.usecase.SavePlayerUseCase
import com.voleitech.domain.repository.PlayerRepository
import com.voleitech.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlayerEditUiState(
    val name: String = "",
    val number: String = "",
    val position: PlayerPosition = PlayerPosition.OUTSIDE_HITTER,
    val dominance: Dominance = Dominance.RIGHT,
    val attackRating: Int = 5,
    val blockRating: Int = 5,
    val receptionRating: Int = 5,
    val serveRating: Int = 5,
    val defenseRating: Int = 5,
    val settingRating: Int = 5,
    val isCaptain: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
) {
    fun toPlayer(teamId: Long, playerId: Long = 0) = Player(
        id = playerId,
        teamId = teamId,
        name = name.trim(),
        number = number.toIntOrNull() ?: 0,
        position = position,
        dominance = dominance,
        attackRating = attackRating,
        blockRating = blockRating,
        receptionRating = receptionRating,
        serveRating = serveRating,
        defenseRating = defenseRating,
        settingRating = settingRating,
        isCaptain = isCaptain
    )
}

@HiltViewModel
class PlayerEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val playerRepository: PlayerRepository,
    private val savePlayer: SavePlayerUseCase
) : ViewModel() {

    private val teamId: Long = checkNotNull(savedStateHandle[Screen.PlayerEdit.ARG_TEAM_ID])
    private val playerId: Long? = savedStateHandle.get<Long>(Screen.PlayerEdit.ARG_PLAYER_ID)
        ?.takeIf { it != -1L }

    private val _uiState = MutableStateFlow(PlayerEditUiState())
    val uiState: StateFlow<PlayerEditUiState> = _uiState.asStateFlow()

    init {
        playerId?.let { loadPlayer(it) }
    }

    private fun loadPlayer(id: Long) {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            playerRepository.getById(id)?.let { player ->
                _uiState.update {
                    it.copy(
                        name = player.name,
                        number = player.number.toString(),
                        position = player.position,
                        dominance = player.dominance,
                        attackRating = player.attackRating,
                        blockRating = player.blockRating,
                        receptionRating = player.receptionRating,
                        serveRating = player.serveRating,
                        defenseRating = player.defenseRating,
                        settingRating = player.settingRating,
                        isCaptain = player.isCaptain,
                        isLoading = false
                    )
                }
            } ?: _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value) }
    fun onNumberChange(value: String) = _uiState.update { it.copy(number = value.filter(Char::isDigit).take(2)) }
    fun onPositionChange(value: PlayerPosition) = _uiState.update { it.copy(position = value) }
    fun onDominanceChange(value: Dominance) = _uiState.update { it.copy(dominance = value) }
    fun onAttackRatingChange(value: Int) = _uiState.update { it.copy(attackRating = value) }
    fun onBlockRatingChange(value: Int) = _uiState.update { it.copy(blockRating = value) }
    fun onReceptionRatingChange(value: Int) = _uiState.update { it.copy(receptionRating = value) }
    fun onServeRatingChange(value: Int) = _uiState.update { it.copy(serveRating = value) }
    fun onDefenseRatingChange(value: Int) = _uiState.update { it.copy(defenseRating = value) }
    fun onSettingRatingChange(value: Int) = _uiState.update { it.copy(settingRating = value) }
    fun onCaptainChange(value: Boolean) = _uiState.update { it.copy(isCaptain = value) }
    fun onClearError() = _uiState.update { it.copy(error = null) }

    fun onSave() {
        viewModelScope.launch {
            val player = _uiState.value.toPlayer(teamId = teamId, playerId = playerId ?: 0L)
            savePlayer(player)
                .onSuccess { _uiState.update { it.copy(isSaved = true) } }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
        }
    }
}
