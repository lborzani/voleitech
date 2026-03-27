package com.voleitech.data.repository

import com.voleitech.data.dao.TeamDao
import com.voleitech.data.entity.TeamEntity
import com.voleitech.domain.model.Team
import com.voleitech.domain.repository.TeamRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TeamRepositoryImpl @Inject constructor(
    private val dao: TeamDao
) : TeamRepository {

    override fun observeAll(): Flow<List<Team>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(teamId: Long): Team? =
        dao.getById(teamId)?.toDomain()

    override suspend fun save(team: Team): Long =
        dao.upsert(team.toEntity())

    override suspend fun delete(teamId: Long) =
        dao.deleteById(teamId)
}

private fun TeamEntity.toDomain() = Team(id = id, name = name, createdAt = createdAt)
private fun Team.toEntity() = TeamEntity(id = id, name = name, createdAt = createdAt)
