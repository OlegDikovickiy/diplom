package ru.netology.nework.model

data class Job(
    val id: Long,
    val userId: Long,
    val company: String,
    val position: String,
    val start: Long,
    val finish: Long?,
    val link: String?,
)