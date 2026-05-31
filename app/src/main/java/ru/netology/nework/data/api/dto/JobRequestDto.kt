package ru.netology.nework.data.api.dto

data class JobRequestDto(
    val id: Long = 0L,
    val name: String,
    val position: String,
    val start: String,
    val finish: String?,
    val link: String?,
)