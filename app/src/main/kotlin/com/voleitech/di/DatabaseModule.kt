package com.voleitech.di

import android.content.Context
import androidx.room.Room
import com.voleitech.data.dao.PlayerDao
import com.voleitech.data.dao.TeamDao
import com.voleitech.data.db.VoleiTechDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): VoleiTechDatabase =
        Room.databaseBuilder(context, VoleiTechDatabase::class.java, "voleitech.db")
            .build()

    @Provides
    fun provideTeamDao(db: VoleiTechDatabase): TeamDao = db.teamDao()

    @Provides
    fun providePlayerDao(db: VoleiTechDatabase): PlayerDao = db.playerDao()
}
