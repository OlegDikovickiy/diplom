package ru.netology.nework.data.api

import android.content.Context
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import ru.netology.nework.data.auth.AuthTokenStorage
import ru.netology.nework.data.repository.AuthRepository
import ru.netology.nework.data.repository.EventsRepository
import ru.netology.nework.data.repository.JobsRepository
import ru.netology.nework.data.repository.MediaRepository
import ru.netology.nework.data.repository.PostsRepository
import ru.netology.nework.data.repository.UsersRepository

object NetworkProvider {

    lateinit var authTokenStorage: AuthTokenStorage
        private set

    lateinit var apiService: ApiService
        private set

    lateinit var authRepository: AuthRepository
        private set

    lateinit var usersRepository: UsersRepository
        private set

    lateinit var postsRepository: PostsRepository
        private set

    lateinit var eventsRepository: EventsRepository
        private set

    lateinit var jobsRepository: JobsRepository
        private set

    lateinit var mediaRepository: MediaRepository
        private set

    fun init(context: Context) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            NetworkEntryPoint::class.java,
        )

        authTokenStorage = entryPoint.authTokenStorage()
        apiService = entryPoint.apiService()
        authRepository = entryPoint.authRepository()
        usersRepository = entryPoint.usersRepository()
        postsRepository = entryPoint.postsRepository()
        eventsRepository = entryPoint.eventsRepository()
        jobsRepository = entryPoint.jobsRepository()
        mediaRepository = entryPoint.mediaRepository()
    }

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface NetworkEntryPoint {

        fun authTokenStorage(): AuthTokenStorage

        fun apiService(): ApiService

        fun authRepository(): AuthRepository

        fun usersRepository(): UsersRepository

        fun postsRepository(): PostsRepository

        fun eventsRepository(): EventsRepository

        fun jobsRepository(): JobsRepository

        fun mediaRepository(): MediaRepository
    }
}