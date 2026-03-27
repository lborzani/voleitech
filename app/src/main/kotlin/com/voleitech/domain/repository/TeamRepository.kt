package com.voleitech.domain.repository

import com.voleitech.domain.model.Team
import kotlinx.coroutines.flow.Flow

interface TeamRepository {
    fun observeAll(): Flow<List<Team>>
    suspend fun getById(teamId: Long): Team?
    suspend fun save(team: Team): Long
    suspend fun delete(teamId: Long)
}
