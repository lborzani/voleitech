package com.voleitech.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.voleitech.data.dao.PlayerDao
import com.voleitech.data.dao.TeamDao
import com.voleitech.data.entity.PlayerEntity
import com.voleitech.data.entity.TeamEntity

@Database(
    entities = [TeamEntity::class, PlayerEntity::class],
    version = 1,
    exportSchema = true
)
abstract class VoleiTechDatabase : RoomDatabase() {
    abstract fun teamDao(): TeamDao
    abstract fun playerDao(): PlayerDao
}
