package ru.netology.nework.model

data class Event(
    val id: Long,
    val author: String,
    val authorAvatar: String?,
    val published: Long,
    val datetime: Long,
    val type: EventType,
    val content: String,
    val likedByMe: Boolean,
    val likes: Int,
    val attachment: Attachment?,
    val link: String?,
    val ownedByMe: Boolean,
    val authorJob: String?,
    val participants: List<String>,
    val speakers: List<String>,
    val coordinates: Coordinates?,
)

enum class EventType {
    ONLINE,
    OFFLINE,
}