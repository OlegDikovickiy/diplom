package ru.netology.nework.data.api.dto

data class PostDto(
    val id: Long,
    val authorId: Long?,
    val author: String?,
    val authorAvatar: String?,
    val authorJob: String?,
    val content: String?,
    val published: String?,
    val coords: CoordinatesDto?,
    val link: String?,
    val likeOwnerIds: List<Long>?,
    val mentionIds: List<Long>?,
    val mentionedMe: Boolean?,
    val likedByMe: Boolean?,
    val attachment: AttachmentDto?,
    val ownedByMe: Boolean?,
)

data class AttachmentDto(
    val url: String?,
    val type: String?,
)

data class CoordinatesDto(
    val lat: Double?,
    val long: Double?,
)