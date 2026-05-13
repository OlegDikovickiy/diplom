package ru.netology.nework.model

data class Post(
    val id: Long,
    val author: String,
    val authorAvatar: String?,
    val published: Long,
    val content: String,
    val likedByMe: Boolean,
    val likes: Int,
    val attachment: Attachment?,
    val link: String?,
    val ownedByMe: Boolean,
    val mentionedUsers: List<String>,
    val authorJob: String?,
    val coordinates: Coordinates?,
)