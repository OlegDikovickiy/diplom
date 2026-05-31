package ru.netology.nework.data.repository

import ru.netology.nework.data.AppSession
import ru.netology.nework.data.api.ApiService
import ru.netology.nework.data.api.dto.JobDto
import ru.netology.nework.data.api.dto.JobRequestDto
import ru.netology.nework.model.Job
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class JobsRepository(
    private val apiService: ApiService,
) {

    private var cachedMyJobs: List<Job> = emptyList()
    private val cachedUserJobs = mutableMapOf<Long, List<Job>>()

    suspend fun getMyJobs(): List<Job> {
        cachedMyJobs = apiService.getMyJobs().map { jobDto ->
            jobDto.toModel(AppSession.userId)
        }

        return cachedMyJobs
    }

    suspend fun getJobsByUserId(userId: Long): List<Job> {
        val jobs = apiService.getJobsByUserId(userId).map { jobDto ->
            jobDto.toModel(userId)
        }

        cachedUserJobs[userId] = jobs

        if (userId == AppSession.userId) {
            cachedMyJobs = jobs
        }

        return jobs
    }

    suspend fun getMyJobById(id: Long): Job? {
        val cachedJob = cachedMyJobs.firstOrNull { job ->
            job.id == id
        }

        if (cachedJob != null) {
            return cachedJob
        }

        return getMyJobs().firstOrNull { job ->
            job.id == id
        }
    }

    suspend fun saveJob(
        id: Long,
        company: String,
        position: String,
        start: Long,
        finish: Long?,
        link: String?,
    ): Job {
        val request = JobRequestDto(
            id = id,
            name = company,
            position = position,
            start = formatDateForServer(start),
            finish = finish?.let(::formatDateForServer),
            link = link,
        )

        val savedJob = apiService.saveJob(request).toModel(AppSession.userId)

        cachedMyJobs = if (id == 0L) {
            listOf(savedJob) + cachedMyJobs
        } else {
            cachedMyJobs.map { job ->
                if (job.id == savedJob.id) savedJob else job
            }
        }

        cachedUserJobs[AppSession.userId] = cachedMyJobs

        return savedJob
    }

    suspend fun removeJob(id: Long): List<Job> {
        apiService.removeJobById(id)

        cachedMyJobs = cachedMyJobs.filter { job ->
            job.id != id
        }

        cachedUserJobs[AppSession.userId] = cachedMyJobs

        return cachedMyJobs
    }

    private fun JobDto.toModel(userId: Long): Job {
        return Job(
            id = id,
            userId = userId,
            company = name.orEmpty(),
            position = position.orEmpty(),
            start = parseDateToMillis(start),
            finish = finish?.let(::parseDateToMillis),
            link = link,
        )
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
            "yyyy-MM-dd",
        )
    }
}