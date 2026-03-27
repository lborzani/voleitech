package com.voleitech.data.repository

import com.voleitech.data.dao.PlayerDao
import com.voleitech.data.entity.PlayerEntity
import com.voleitech.domain.model.Dominance
import com.voleitech.domain.model.Player
import com.voleitech.domain.model.PlayerPosition
import com.voleitech.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PlayerRepositoryImpl @Inject constructor(
    private val dao: PlayerDao
) : PlayerRepository {

    override fun observeByTeam(teamId: Long): Flow<List<Player>> =
        dao.observeByTeam(teamId).map { list -> list.map { it.toDomain() } }

    override suspend fun getById(playerId: Long): Player? =
        dao.getById(playerId)?.toDomain()

    override suspend fun save(player: Player): Long =
        dao.upsert(player.toEntity())

    override suspend fun delete(playerId: Long) =
        dao.deleteById(playerId)

    override suspend fun countByTeam(teamId: Long): Int =
        dao.countByTeam(teamId)
}

private fun PlayerEntity.toDomain() = Player(
    id = id,
    teamId = teamId,
    name = name,
    number = number,
    photoUri = photoUri,
    position = PlayerPosition.valueOf(position),
    dominance = Dominance.valueOf(dominance),
    attackRating = attackRating,
    blockRating = blockRating,
    receptionRating = receptionRating,
    serveRating = serveRating,
    defenseRating = defenseRating,
    settingRating = settingRating,
    isCaptain = isCaptain
)

private fun Player.toEntity() = PlayerEntity(
    id = id,
    teamId = teamId,
    name = name,
    number = number,
    photoUri = photoUri,
    position = position.name,
    dominance = dominance.name,
    attackRating = attackRating,
    blockRating = blockRating,
    receptionRating = receptionRating,
    serveRating = serveRating,
    defenseRating = defenseRating,
    settingRating = settingRating,
    isCaptain = isCaptain
)
