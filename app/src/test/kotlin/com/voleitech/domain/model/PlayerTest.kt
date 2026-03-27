package com.voleitech.domain.model

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class PlayerTest {

    private fun validPlayer() = Player(
        teamId = 1L,
        name = "Joao Silva",
        number = 10,
        position = PlayerPosition.OUTSIDE_HITTER
    )

    @Test
    fun `jogador valido passa na validacao`() {
        assertTrue(validPlayer().isValid())
    }

    @Test
    fun `nome vazio torna jogador invalido`() {
        assertFalse(validPlayer().copy(name = "").isValid())
        assertFalse(validPlayer().copy(name = "   ").isValid())
    }

    @ParameterizedTest
    @ValueSource(ints = [0, 100, -1, 999])
    fun `numero fora do range 1-99 torna jogador invalido`(number: Int) {
        assertFalse(validPlayer().copy(number = number).isValid())
    }

    @ParameterizedTest
    @ValueSource(ints = [1, 50, 99])
    fun `numero dentro do range 1-99 e valido`(number: Int) {
        assertTrue(validPlayer().copy(number = number).isValid())
    }

    @ParameterizedTest
    @ValueSource(ints = [0, 11, -1])
    fun `rating fora do range 1-10 torna jogador invalido`(rating: Int) {
        assertFalse(validPlayer().copy(attackRating = rating).isValid())
    }

    @Test
    fun `overallRating retorna media dos ratings`() {
        val player = validPlayer().copy(
            attackRating = 8,
            blockRating = 6,
            receptionRating = 7,
            serveRating = 9,
            defenseRating = 5,
            settingRating = 5
        )
        val expected = (8 + 6 + 7 + 9 + 5 + 5) / 6f
        assertTrue(kotlin.math.abs(player.overallRating() - expected) < 0.01f)
    }
}
