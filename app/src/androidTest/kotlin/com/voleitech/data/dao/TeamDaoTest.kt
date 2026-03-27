package com.voleitech.data.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.voleitech.data.db.VoleiTechDatabase
import com.voleitech.data.entity.TeamEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TeamDaoTest {

    private lateinit var database: VoleiTechDatabase
    private lateinit var dao: TeamDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            VoleiTechDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.teamDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndObserveTeam() = runTest {
        val entity = TeamEntity(name = "Time A", createdAt = 0L)
        val id = dao.upsert(entity)

        val teams = dao.observeAll().first()
        assertEquals(1, teams.size)
        assertEquals("Time A", teams[0].name)
        assertEquals(id, teams[0].id)
    }

    @Test
    fun deleteTeamById() = runTest {
        val id = dao.upsert(TeamEntity(name = "Para excluir", createdAt = 0L))
        dao.deleteById(id)

        val teams = dao.observeAll().first()
        assertEquals(0, teams.size)
    }

    @Test
    fun getById_retornaNull_quandoNaoExiste() = runTest {
        val result = dao.getById(999L)
        assertNull(result)
    }

    @Test
    fun upsert_atualizaQuandoIdJaExiste() = runTest {
        val id = dao.upsert(TeamEntity(name = "Original", createdAt = 0L))
        dao.upsert(TeamEntity(id = id, name = "Atualizado", createdAt = 0L))

        val teams = dao.observeAll().first()
        assertEquals(1, teams.size)
        assertEquals("Atualizado", teams[0].name)
    }
}
