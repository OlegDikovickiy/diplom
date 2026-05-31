package ru.netology.nework.data.api.dto

data class EventRequestDto(
    val id: Long = 0L,
    val content: String,
    val datetime: String,
    val coords: CoordinatesDto?,
    val type: String,
    val link: String?,
    val attachment: AttachmentDto?,
    val speakerIds: List<Long> = emptyList(),
)