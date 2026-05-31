package ru.netology.nework.data.repository

import ru.netology.nework.data.AppSession
import ru.netology.nework.data.api.ApiService
import ru.netology.nework.data.api.dto.AttachmentDto
import ru.netology.nework.data.api.dto.CoordinatesDto
import ru.netology.nework.data.api.dto.EventDto
import ru.netology.nework.data.api.dto.EventRequestDto
import ru.netology.nework.model.Attachment
import ru.netology.nework.model.AttachmentType
import ru.netology.nework.model.Coordinates
import ru.netology.nework.model.Event
import ru.netology.nework.model.EventType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class EventsRepository(
    private val apiService: ApiService,
) {

    private var cachedEvents: List<Event> = emptyList()

    suspend fun getEvents(): List<Event> {
        cachedEvents = apiService.getEvents().map { it.toModel() }
        return cachedEvents
    }

    suspend fun getEventById(id: Long): Event {
        val cachedEvent = cachedEvents.firstOrNull { it.id == id }

        if (cachedEvent != null) {
            return cachedEvent
        }

        return apiService.getEventById(id).toModel()
    }

    suspend fun saveEvent(
        id: Long,
        content: String,
        datetime: Long,
        type: EventType,
        link: String?,
        attachment: Attachment?,
        speakers: List<String>,
        coordinates: Coordinates?,
    ): Event {
        val request = EventRequestDto(
            id = id,
            content = content,
            datetime = formatDateForServer(datetime),
            coords = coordinates?.let {
                CoordinatesDto(
                    lat = it.latitude,
                    long = it.longitude,
                )
            },
            type = type.name,
            link = link,
            attachment = attachment?.let {
                AttachmentDto(
                    url = it.url,
                    type = it.type.name,
                )
            },
            speakerIds = speakers.mapNotNull { speaker ->
                speaker
                    .removePrefix("@user")
                    .removePrefix("user")
                    .toLongOrNull()
            },
        )

        val savedEvent = apiService.saveEvent(request).toModel()

        cachedEvents = if (id == 0L) {
            listOf(savedEvent) + cachedEvents
        } else {
            cachedEvents.map { event ->
                if (event.id == savedEvent.id) savedEvent else event
            }
        }

        return savedEvent
    }

    suspend fun likeEvent(event: Event): Event {
        val updatedEvent = if (event.likedByMe) {
            apiService.unlikeEventById(event.id).toModel()
        } else {
            apiService.likeEventById(event.id).toModel()
        }

        updateCachedEvent(updatedEvent)

        return updatedEvent
    }

    suspend fun removeEvent(id: Long): List<Event> {
        apiService.removeEventById(id)

        cachedEvents = cachedEvents.filter { event ->
            event.id != id
        }

        return cachedEvents
    }

    private fun updateCachedEvent(updatedEvent: Event) {
        cachedEvents = cachedEvents.map { event ->
            if (event.id == updatedEvent.id) {
                updatedEvent
            } else {
                event
            }
        }
    }

    fun getCachedEvents(): List<Event> {
        return cachedEvents
    }

    private fun EventDto.toModel(): Event {
        val isOwnedByMe = ownedByMe == true || authorId == AppSession.userId

        return Event(
            id = id,
            author = author.orEmpty(),
            authorAvatar = authorAvatar,
            published = parseDateToMillis(published),
            datetime = parseDateToMillis(datetime),
            type = type.toEventType(),
            content = content.orEmpty(),
            likedByMe = likedByMe == true,
            likes = likeOwnerIds?.size ?: 0,
            attachment = attachment?.let { attachmentDto ->
                val url = attachmentDto.url
                val attachmentType = attachmentDto.type

                if (url.isNullOrBlank() || attachmentType.isNullOrBlank()) {
                    null
                } else {
                    Attachment(
                        url = url,
                        type = attachmentType.toAttachmentType(),
                    )
                }
            },
            link = link,
            ownedByMe = isOwnedByMe,
            authorJob = authorJob,
            participants = participantsIds.orEmpty().map { "user$it" },
            speakers = speakerIds.orEmpty().map { "user$it" },
            coordinates = coords?.let { coordinatesDto ->
                val latitude = coordinatesDto.lat
                val longitude = coordinatesDto.long

                if (latitude == null || longitude == null) {
                    null
                } else {
                    Coordinates(
                        latitude = latitude,
                        longitude = longitude,
                    )
                }
            },
        )
    }

    private fun String?.toEventType(): EventType {
        return when (this?.uppercase()) {
            "OFFLINE" -> EventType.OFFLINE
            else -> EventType.ONLINE
        }
    }

    private fun String.toAttachmentType(): AttachmentType {
        return when (uppercase()) {
            "IMAGE" -> AttachmentType.IMAGE
            "VIDEO" -> AttachmentType.VIDEO
            "AUDIO" -> AttachmentType.AUDIO
            else -> AttachmentType.IMAGE
        }
    }

    private fun parseDateToMillis(value: String?): Long {
        if (value.isNullOrBlank()) {
            return System.currentTimeMillis()
        }

        DATE_FORMATS.forEach { pattern ->
            runCatching {
                SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(value)?.time
            }.getOrNull()?.let { timestamp ->
                return timestamp
            }
        }

        return System.currentTimeMillis()
    }

    private fun formatDateForServer(timestamp: Long): String {
        return SimpleDateFormat(SERVER_DATE_FORMAT, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(timestamp))
    }

    private companion object {
        const val SERVER_DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"

        val DATE_FORMATS = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS",
            "yyyy-MM-dd'T'HH:mm:ss",
        )
    }
}