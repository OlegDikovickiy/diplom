package ru.netology.nework.data.api

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import ru.netology.nework.data.api.dto.AuthDto
import ru.netology.nework.data.api.dto.EventDto
import ru.netology.nework.data.api.dto.EventRequestDto
import ru.netology.nework.data.api.dto.JobDto
import ru.netology.nework.data.api.dto.JobRequestDto
import ru.netology.nework.data.api.dto.MediaDto
import ru.netology.nework.data.api.dto.PostDto
import ru.netology.nework.data.api.dto.PostRequestDto
import ru.netology.nework.data.api.dto.UserDto

interface ApiService {

    @FormUrlEncoded
    @POST("api/users/authentication")
    suspend fun signIn(
        @Field("login") login: String,
        @Field("pass") password: String,
    ): AuthDto

    @Multipart
    @POST("api/users/registration")
    suspend fun signUp(
        @Part("login") login: RequestBody,
        @Part("pass") password: RequestBody,
        @Part("name") name: RequestBody,
        @Part file: MultipartBody.Part?,
    ): AuthDto

    @Multipart
    @POST("api/media")
    suspend fun uploadMedia(
        @Part file: MultipartBody.Part,
    ): MediaDto

    @GET("api/users")
    suspend fun getUsers(): List<UserDto>

    @GET("api/{id}/jobs")
    suspend fun getJobsByUserId(
        @Path("id") userId: Long,
    ): List<JobDto>

    @GET("api/posts")
    suspend fun getPosts(): List<PostDto>

    @GET("api/posts/{id}")
    suspend fun getPostById(
        @Path("id") id: Long,
    ): PostDto

    @POST("api/posts")
    suspend fun savePost(
        @Body post: PostRequestDto,
    ): PostDto

    @POST("api/posts/{id}/likes")
    suspend fun likePostById(
        @Path("id") id: Long,
    ): PostDto

    @DELETE("api/posts/{id}/likes")
    suspend fun unlikePostById(
        @Path("id") id: Long,
    ): PostDto

    @DELETE("api/posts/{id}")
    suspend fun removePostById(
        @Path("id") id: Long,
    )

    @GET("api/events")
    suspend fun getEvents(): List<EventDto>

    @GET("api/events/{id}")
    suspend fun getEventById(
        @Path("id") id: Long,
    ): EventDto

    @POST("api/events")
    suspend fun saveEvent(
        @Body event: EventRequestDto,
    ): EventDto

    @POST("api/events/{id}/likes")
    suspend fun likeEventById(
        @Path("id") id: Long,
    ): EventDto

    @DELETE("api/events/{id}/likes")
    suspend fun unlikeEventById(
        @Path("id") id: Long,
    ): EventDto

    @DELETE("api/events/{id}")
    suspend fun removeEventById(
        @Path("id") id: Long,
    )

    @GET("api/my/jobs")
    suspend fun getMyJobs(): List<JobDto>

    @POST("api/my/jobs")
    suspend fun saveJob(
        @Body job: JobRequestDto,
    ): JobDto

    @DELETE("api/my/jobs/{id}")
    suspend fun removeJobById(
        @Path("id") id: Long,
    )
}