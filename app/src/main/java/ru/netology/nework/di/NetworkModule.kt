package ru.netology.nework.di

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ru.netology.nework.BuildConfig
import ru.netology.nework.data.api.ApiService
import ru.netology.nework.data.api.AuthInterceptor
import ru.netology.nework.data.auth.AuthTokenStorage
import ru.netology.nework.data.repository.AuthRepository
import ru.netology.nework.data.repository.EventsRepository
import ru.netology.nework.data.repository.JobsRepository
import ru.netology.nework.data.repository.MediaRepository
import ru.netology.nework.data.repository.PostsRepository
import ru.netology.nework.data.repository.UsersRepository
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideAuthTokenStorage(
        @ApplicationContext context: Context,
    ): AuthTokenStorage {
        return AuthTokenStorage(context)
    }

    @Provides
    @Singleton
    fun provideAuthInterceptor(
        authTokenStorage: AuthTokenStorage,
    ): AuthInterceptor {
        return AuthInterceptor(authTokenStorage)
    }

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .create()
    }

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        loggingInterceptor: HttpLoggingInterceptor,
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        gson: Gson,
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(
        retrofit: Retrofit,
    ): ApiService {
        return retrofit.create(ApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        apiService: ApiService,
        authTokenStorage: AuthTokenStorage,
    ): AuthRepository {
        return AuthRepository(
            apiService = apiService,
            authTokenStorage = authTokenStorage,
        )
    }

    @Provides
    @Singleton
    fun provideUsersRepository(
        apiService: ApiService,
    ): UsersRepository {
        return UsersRepository(apiService)
    }

    @Provides
    @Singleton
    fun providePostsRepository(
        apiService: ApiService,
    ): PostsRepository {
        return PostsRepository(apiService)
    }

    @Provides
    @Singleton
    fun provideEventsRepository(
        apiService: ApiService,
    ): EventsRepository {
        return EventsRepository(apiService)
    }

    @Provides
    @Singleton
    fun provideJobsRepository(
        apiService: ApiService,
    ): JobsRepository {
        return JobsRepository(apiService)
    }

    @Provides
    @Singleton
    fun provideMediaRepository(
        apiService: ApiService,
    ): MediaRepository {
        return MediaRepository(apiService)
    }

    private const val NETWORK_TIMEOUT_SECONDS = 30L
}