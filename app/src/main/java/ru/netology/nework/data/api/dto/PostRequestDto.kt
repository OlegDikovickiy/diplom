package ru.netology.nework.data.api.dto

data class PostRequestDto(
    val id: Long = 0L,
    val content: String,
    val coords: CoordinatesDto?,
    val link: String?,
    val attachment: AttachmentDto?,
    val mentionIds: List<Long> = emptyList(),
)