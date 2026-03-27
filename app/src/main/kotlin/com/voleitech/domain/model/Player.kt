package com.voleitech.domain.model

data class Player(
    val id: Long = 0,
    val teamId: Long,
    val name: String,
    val number: Int,
    val photoUri: String? = null,
    val position: PlayerPosition,
    val dominance: Dominance = Dominance.RIGHT,
    val attackRating: Int = 5,
    val blockRating: Int = 5,
    val receptionRating: Int = 5,
    val serveRating: Int = 5,
    val defenseRating: Int = 5,
    val settingRating: Int = 5,
    val isCaptain: Boolean = false
) {
    fun isValid(): Boolean =
        name.isNotBlank() &&
        number in 1..99 &&
        allRatings().all { it in 1..10 }

    fun allRatings(): List<Int> =
        listOf(attackRating, blockRating, receptionRating, serveRating, defenseRating, settingRating)

    fun overallRating(): Float = allRatings().average().toFloat()
}
