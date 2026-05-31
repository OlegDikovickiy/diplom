package ru.netology.nework.util

import ru.netology.nework.BuildConfig

object MediaUrlResolver {

    fun resolve(url: String?): String? {
        if (url.isNullOrBlank()) {
            return null
        }

        if (url.startsWith("http://") || url.startsWith("https://")) {
            return url
        }

        val baseUrl = BuildConfig.BASE_URL.trimEnd('/')

        return when {
            url.startsWith("/") -> "$baseUrl$url"
            url.startsWith("media/") -> "$baseUrl/$url"
            url.startsWith("api/media/") -> "$baseUrl/$url"
            else -> "$baseUrl/media/$url"
        }
    }
}