package com.voleitech.domain.model

data class Team(
    val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun isValid(): Boolean = name.isNotBlank()
}
