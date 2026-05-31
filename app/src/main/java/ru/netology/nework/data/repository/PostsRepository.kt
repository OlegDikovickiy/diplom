package ru.netology.nework.data.repository

import ru.netology.nework.data.AppSession
import ru.netology.nework.data.api.ApiService
import ru.netology.nework.data.api.dto.AttachmentDto
import ru.netology.nework.data.api.dto.CoordinatesDto
import ru.netology.nework.data.api.dto.PostDto
import ru.netology.nework.data.api.dto.PostRequestDto
import ru.netology.nework.model.Attachment
import ru.netology.nework.model.AttachmentType
import ru.netology.nework.model.Coordinates
import ru.netology.nework.model.Post
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class PostsRepository(
    private val apiService: ApiService,
) {

    private var cachedPosts: List<Post> = emptyList()

    suspend fun getPosts(): List<Post> {
        cachedPosts = apiService.getPosts().map { it.toModel() }
        return cachedPosts
    }

    suspend fun getPostById(id: Long): Post {
        val cachedPost = cachedPosts.firstOrNull { it.id == id }

        if (cachedPost != null) {
            return cachedPost
        }

        return apiService.getPostById(id).toModel()
    }

    suspend fun savePost(
        id: Long,
        content: String,
        link: String?,
        attachment: Attachment?,
        mentionedUsers: List<String>,
        coordinates: Coordinates?,
    ): Post {
        val request = PostRequestDto(
            id = id,
            content = content,
            coords = coordinates?.let {
                CoordinatesDto(
                    lat = it.latitude,
                    long = it.longitude,
                )
            },
            link = link,
            attachment = attachment?.let {
                AttachmentDto(
                    url = it.url,
                    type = it.type.name,
                )
            },
            mentionIds = mentionedUsers.mapNotNull { mentionedUser ->
                mentionedUser
                    .removePrefix("@user")
                    .removePrefix("user")
                    .toLongOrNull()
            },
        )

        val savedPost = apiService.savePost(request).toModel()

        cachedPosts = if (id == 0L) {
            listOf(savedPost) + cachedPosts
        } else {
            cachedPosts.map { post ->
                if (post.id == savedPost.id) savedPost else post
            }
        }

        return savedPost
    }

    suspend fun likePost(post: Post): Post {
        val updatedPost = if (post.likedByMe) {
            apiService.unlikePostById(post.id).toModel()
        } else {
            apiService.likePostById(post.id).toModel()
        }

        updateCachedPost(updatedPost)

        return updatedPost
    }

    suspend fun removePost(id: Long): List<Post> {
        apiService.removePostById(id)

        cachedPosts = cachedPosts.filter { post ->
            post.id != id
        }

        return cachedPosts
    }

    private fun updateCachedPost(updatedPost: Post) {
        cachedPosts = cachedPosts.map { post ->
            if (post.id == updatedPost.id) {
                updatedPost
            } else {
                post
            }
        }
    }

    fun getCachedPosts(): List<Post> {
        return cachedPosts
    }

    private fun PostDto.toModel(): Post {
        val isOwnedByMe = ownedByMe == true || authorId == AppSession.userId

        return Post(
            id = id,
            author = author.orEmpty(),
            authorAvatar = authorAvatar,
            published = parseDateToMillis(published),
            content = content.orEmpty(),
            likedByMe = likedByMe == true,
            likes = likeOwnerIds?.size ?: 0,
            attachment = attachment?.let { attachmentDto ->
                val url = attachmentDto.url
                val type = attachmentDto.type

                if (url.isNullOrBlank() || type.isNullOrBlank()) {
                    null
                } else {
                    Attachment(
                        url = url,
                        type = type.toAttachmentType(),
                    )
                }
            },
            link = link,
            ownedByMe = isOwnedByMe,
            mentionedUsers = mentionIds.orEmpty().map { "@user$it" },
            authorJob = authorJob,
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

    private companion object {
        val DATE_FORMATS = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS",
            "yyyy-MM-dd'T'HH:mm:ss",
        )
    }
}