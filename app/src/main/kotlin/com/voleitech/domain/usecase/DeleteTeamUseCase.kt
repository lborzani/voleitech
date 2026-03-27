package com.voleitech.domain.usecase

import com.voleitech.domain.repository.TeamRepository
import javax.inject.Inject

class DeleteTeamUseCase @Inject constructor(
    private val repository: TeamRepository
) {
    suspend operator fun invoke(teamId: Long) = repository.delete(teamId)
}
