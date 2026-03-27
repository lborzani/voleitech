package com.voleitech.domain.usecase

import com.voleitech.domain.model.Team
import com.voleitech.domain.repository.TeamRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTeamsUseCase @Inject constructor(
    private val repository: TeamRepository
) {
    operator fun invoke(): Flow<List<Team>> = repository.observeAll()
}
