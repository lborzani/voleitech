package com.voleitech.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "players",
    foreignKeys = [
        ForeignKey(
            entity = TeamEntity::class,
            parentColumns = ["id"],
            childColumns = ["teamId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("teamId")]
)
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val teamId: Long,
    val name: String,
    val number: Int,
    val photoUri: String?,
    val position: String,   // PlayerPosition.name()
    val dominance: String,  // Dominance.name()
    val attackRating: Int,
    val blockRating: Int,
    val receptionRating: Int,
    val serveRating: Int,
    val defenseRating: Int,
    val settingRating: Int,
    val isCaptain: Boolean
)
