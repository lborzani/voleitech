package com.voleitech.ui.roster

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.voleitech.domain.model.Team
import com.voleitech.domain.usecase.DeleteTeamUseCase
import com.voleitech.domain.usecase.GetTeamsUseCase
import com.voleitech.domain.usecase.SaveTeamUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TeamListUiState(
    val teams: List<Team> = emptyList(),
    val isLoading: Boolean = true,
    val showCreateDialog: Boolean = false,
    val newTeamName: String = "",
    val error: String? = null
)

@HiltViewModel
class TeamListViewModel @Inject constructor(
    private val getTeams: GetTeamsUseCase,
    private val saveTeam: SaveTeamUseCase,
    private val deleteTeam: DeleteTeamUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TeamListUiState())
    val uiState: StateFlow<TeamListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getTeams().collect { teams ->
                _uiState.update { it.copy(teams = teams, isLoading = false) }
            }
        }
    }

    fun onCreateTeamClick() {
        _uiState.update { it.copy(showCreateDialog = true, newTeamName = "") }
    }

    fun onTeamNameChange(name: String) {
        _uiState.update { it.copy(newTeamName = name) }
    }

    fun onConfirmCreate() {
        val name = _uiState.value.newTeamName
        viewModelScope.launch {
            saveTeam(Team(name = name))
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
            _uiState.update { it.copy(showCreateDialog = false, newTeamName = "") }
        }
    }

    fun onDismissDialog() {
        _uiState.update { it.copy(showCreateDialog = false) }
    }

    fun onDeleteTeam(teamId: Long) {
        viewModelScope.launch { deleteTeam(teamId) }
    }

    fun onClearError() {
        _uiState.update { it.copy(error = null) }
    }
}
