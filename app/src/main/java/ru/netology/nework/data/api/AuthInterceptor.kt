package ru.netology.nework.data.api

import okhttp3.Interceptor
import okhttp3.Response
import ru.netology.nework.BuildConfig
import ru.netology.nework.data.auth.AuthTokenStorage

class AuthInterceptor(
    private val authTokenStorage: AuthTokenStorage,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = authTokenStorage.getToken()

        val request = chain.request()
            .newBuilder()
            .addHeader(API_KEY_HEADER, BuildConfig.API_KEY)
            .apply {
                if (!token.isNullOrBlank()) {
                    addHeader(AUTHORIZATION_HEADER, token)
                }
            }
            .build()

        return chain.proceed(request)
    }

    private companion object {
        const val API_KEY_HEADER = "Api-Key"
        const val AUTHORIZATION_HEADER = "Authorization"
    }
}