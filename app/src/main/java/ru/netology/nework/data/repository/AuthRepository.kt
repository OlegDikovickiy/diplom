package ru.netology.nework.data.repository

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import ru.netology.nework.data.AppSession
import ru.netology.nework.data.api.ApiService
import ru.netology.nework.data.auth.AuthTokenStorage

class AuthRepository(
    private val apiService: ApiService,
    private val authTokenStorage: AuthTokenStorage,
) {

    suspend fun signIn(
        login: String,
        password: String,
    ) {
        val auth = apiService.signIn(
            login = login,
            password = password,
        )

        authTokenStorage.saveToken(auth.token)
        authTokenStorage.saveUserId(auth.id)

        AppSession.signIn(auth.id)
    }

    suspend fun signUp(
        login: String,
        password: String,
        name: String,
        avatar: MultipartBody.Part?,
    ) {
        val auth = apiService.signUp(
            login = login.toPlainTextRequestBody(),
            password = password.toPlainTextRequestBody(),
            name = name.toPlainTextRequestBody(),
            file = avatar,
        )

        authTokenStorage.saveToken(auth.token)
        authTokenStorage.saveUserId(auth.id)

        AppSession.signIn(auth.id)
    }

    fun restoreSession() {
        val token = authTokenStorage.getToken()
        val userId = authTokenStorage.getUserId()

        if (!token.isNullOrBlank() && userId != 0L) {
            AppSession.signIn(userId)
        } else {
            AppSession.signOut()
        }
    }

    fun signOut() {
        authTokenStorage.clearAuth()
        AppSession.signOut()
    }

    private fun String.toPlainTextRequestBody() =
        toRequestBody(TEXT_PLAIN_MEDIA_TYPE)

    private companion object {
        val TEXT_PLAIN_MEDIA_TYPE = "text/plain".toMediaType()
    }
}