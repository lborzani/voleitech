package com.voleitech.domain.usecase

import com.voleitech.domain.model.Player
import com.voleitech.domain.model.PlayerPosition
import com.voleitech.domain.repository.PlayerRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class SavePlayerUseCaseTest {

    private lateinit var repository: PlayerRepository
    private lateinit var useCase: SavePlayerUseCase

    @BeforeEach
    fun setUp() {
        repository = mockk()
        useCase = SavePlayerUseCase(repository)
    }

    @Test
    fun `jogador valido e salvo com sucesso`() = runTest {
        val player = Player(teamId = 1L, name = "Ana Costa", number = 7, position = PlayerPosition.SETTER)
        coEvery { repository.save(player) } returns 42L

        val result = useCase(player)

        assertTrue(result.isSuccess)
        assertEquals(42L, result.getOrNull())
        coVerify(exactly = 1) { repository.save(player) }
    }

    @Test
    fun `jogador com nome vazio retorna falha sem chamar repositorio`() = runTest {
        val player = Player(teamId = 1L, name = "", number = 7, position = PlayerPosition.SETTER)

        val result = useCase(player)

        assertTrue(result.isFailure)
        coVerify(exactly = 0) { repository.save(any()) }
    }

    @Test
    fun `jogador com numero invalido retorna falha`() = runTest {
        val player = Player(teamId = 1L, name = "Ana Costa", number = 0, position = PlayerPosition.SETTER)

        val result = useCase(player)

        assertTrue(result.isFailure)
    }

    @Test
    fun `excecao do repositorio e propagada como falha`() = runTest {
        val player = Player(teamId = 1L, name = "Ana Costa", number = 7, position = PlayerPosition.SETTER)
        coEvery { repository.save(player) } throws RuntimeException("DB error")

        val result = useCase(player)

        assertTrue(result.isFailure)
    }
}
