package com.voleitech.domain.usecase

import com.voleitech.domain.repository.PlayerRepository
import javax.inject.Inject

class DeletePlayerUseCase @Inject constructor(
    private val repository: PlayerRepository
) {
    suspend operator fun invoke(playerId: Long) = repository.delete(playerId)
}
