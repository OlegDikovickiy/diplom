package ru.netology.nework.data.api.dto

data class EventDto(
    val id: Long,
    val authorId: Long?,
    val author: String?,
    val authorAvatar: String?,
    val authorJob: String?,
    val content: String?,
    val datetime: String?,
    val published: String?,
    val coords: CoordinatesDto?,
    val type: String?,
    val link: String?,
    val likeOwnerIds: List<Long>?,
    val likedByMe: Boolean?,
    val speakerIds: List<Long>?,
    val participantsIds: List<Long>?,
    val attachment: AttachmentDto?,
    val ownedByMe: Boolean?,
)