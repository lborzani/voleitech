package com.voleitech.domain.repository

import com.voleitech.domain.model.Player
import kotlinx.coroutines.flow.Flow

interface PlayerRepository {
    fun observeByTeam(teamId: Long): Flow<List<Player>>
    suspend fun getById(playerId: Long): Player?
    suspend fun save(player: Player): Long
    suspend fun delete(playerId: Long)
    suspend fun countByTeam(teamId: Long): Int
}
