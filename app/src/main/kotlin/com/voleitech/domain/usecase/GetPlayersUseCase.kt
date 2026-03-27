package com.voleitech.domain.usecase

import com.voleitech.domain.model.Player
import com.voleitech.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPlayersUseCase @Inject constructor(
    private val repository: PlayerRepository
) {
    operator fun invoke(teamId: Long): Flow<List<Player>> = repository.observeByTeam(teamId)
}
