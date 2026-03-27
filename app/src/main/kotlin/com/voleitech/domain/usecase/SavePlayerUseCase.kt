package com.voleitech.domain.usecase

import com.voleitech.domain.model.Player
import com.voleitech.domain.repository.PlayerRepository
import javax.inject.Inject

class SavePlayerUseCase @Inject constructor(
    private val repository: PlayerRepository
) {
    suspend operator fun invoke(player: Player): Result<Long> {
        if (!player.isValid()) {
            return Result.failure(
                IllegalArgumentException("Jogador invalido: verifique nome, numero (1-99) e ratings (1-10)")
            )
        }
        return runCatching { repository.save(player) }
    }
}
