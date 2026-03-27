package com.voleitech.domain.usecase

import com.voleitech.domain.model.Team
import com.voleitech.domain.repository.TeamRepository
import javax.inject.Inject

class SaveTeamUseCase @Inject constructor(
    private val repository: TeamRepository
) {
    suspend operator fun invoke(team: Team): Result<Long> {
        if (!team.isValid()) {
            return Result.failure(IllegalArgumentException("Nome do time nao pode ser vazio"))
        }
        return runCatching { repository.save(team) }
    }
}
