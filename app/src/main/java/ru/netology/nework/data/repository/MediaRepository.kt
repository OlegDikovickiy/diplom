package ru.netology.nework.data.repository

import okhttp3.MultipartBody
import ru.netology.nework.data.api.ApiService

class MediaRepository(
    private val apiService: ApiService,
) {

    suspend fun uploadMedia(file: MultipartBody.Part): String {
        val media = apiService.uploadMedia(file)

        return media.id
            ?: media.url
            ?: error("Media response does not contain id or url")
    }
}