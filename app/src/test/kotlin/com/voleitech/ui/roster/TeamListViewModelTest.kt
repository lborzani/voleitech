package com.voleitech.ui.roster

import app.cash.turbine.test
import com.voleitech.domain.model.Team
import com.voleitech.domain.usecase.DeleteTeamUseCase
import com.voleitech.domain.usecase.GetTeamsUseCase
import com.voleitech.domain.usecase.SaveTeamUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TeamListViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var getTeams: GetTeamsUseCase
    private lateinit var saveTeam: SaveTeamUseCase
    private lateinit var deleteTeam: DeleteTeamUseCase

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getTeams = mockk()
        saveTeam = mockk()
        deleteTeam = mockk()
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): TeamListViewModel {
        return TeamListViewModel(getTeams, saveTeam, deleteTeam)
    }

    @Test
    fun `ao inicializar emite lista de times do use case`() = runTest {
        val teams = listOf(Team(id = 1, name = "Time A", createdAt = 0))
        every { getTeams() } returns flowOf(teams)

        val viewModel = createViewModel()

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(teams, state.teams)
            assertFalse(state.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onCreateTeamClick abre dialog com nome vazio`() = runTest {
        every { getTeams() } returns flowOf(emptyList())
        val viewModel = createViewModel()

        viewModel.onCreateTeamClick()

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.showCreateDialog)
            assertEquals("", state.newTeamName)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onConfirmCreate chama saveTeam e fecha dialog`() = runTest {
        every { getTeams() } returns flowOf(emptyList())
        coEvery { saveTeam(any()) } returns Result.success(1L)
        val viewModel = createViewModel()

        viewModel.onCreateTeamClick()
        viewModel.onTeamNameChange("Novo Time")
        viewModel.onConfirmCreate()

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.showCreateDialog)
            coVerify { saveTeam(any()) }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onDeleteTeam chama deleteTeam com id correto`() = runTest {
        every { getTeams() } returns flowOf(emptyList())
        coEvery { deleteTeam(42L) } returns Unit
        val viewModel = createViewModel()

        viewModel.onDeleteTeam(42L)

        coVerify { deleteTeam(42L) }
    }
}
