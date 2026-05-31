package ru.netology.nework.data

import ru.netology.nework.model.Attachment
import ru.netology.nework.model.AttachmentType
import ru.netology.nework.model.Coordinates
import ru.netology.nework.model.Event
import ru.netology.nework.model.EventType
import ru.netology.nework.model.Job
import ru.netology.nework.model.Post
import ru.netology.nework.model.User

object FakeRepository {

    private const val CURRENT_USER_ID = 1L

    private val postsData = mutableListOf(
        Post(
            id = 1,
            author = "Алексей Смирнов",
            authorAvatar = null,
            published = 1_714_204_800_000,
            content = "Ищу Android-разработчика в команду. Стек: Kotlin, Retrofit, Coroutines, Hilt.",
            likedByMe = false,
            likes = 12,
            attachment = Attachment(
                url = "https://example.com/image.jpg",
                type = AttachmentType.IMAGE,
            ),
            link = "https://developer.android.com",
            ownedByMe = true,
            mentionedUsers = listOf("@maria_kotlin", "@ivan_dev"),
            authorJob = "Android Team Lead в Netology",
            coordinates = Coordinates(55.751244, 37.618423),
        ),
        Post(
            id = 2,
            author = "Мария Иванова",
            authorAvatar = null,
            published = 1_714_118_400_000,
            content = "Поделилась подборкой полезных материалов по собеседованиям для Android-разработчиков.",
            likedByMe = true,
            likes = 34,
            attachment = Attachment(
                url = "https://example.com/audio.mp3",
                type = AttachmentType.AUDIO,
            ),
            link = null,
            ownedByMe = false,
            mentionedUsers = emptyList(),
            authorJob = "Kotlin Developer в Kotlin School",
            coordinates = null,
        ),
        Post(
            id = 3,
            author = "Алексей Смирнов",
            authorAvatar = null,
            published = 1_714_032_000_000,
            content = "Сегодня разбирал Navigation Component и переходы между фрагментами.",
            likedByMe = false,
            likes = 8,
            attachment = null,
            link = "https://developer.android.com/guide/navigation",
            ownedByMe = true,
            mentionedUsers = listOf("@maria_kotlin"),
            authorJob = "Android Team Lead в Netology",
            coordinates = null,
        ),
        Post(
            id = 4,
            author = "Мария Иванова",
            authorAvatar = null,
            published = 1_713_945_600_000,
            content = "Проверяю локальную стену пользователя. Позже эти данные будут загружаться с сервера через API.",
            likedByMe = false,
            likes = 15,
            attachment = null,
            link = "https://kotlinlang.org",
            ownedByMe = false,
            mentionedUsers = listOf("@alex_android"),
            authorJob = "Kotlin Developer в Kotlin School",
            coordinates = Coordinates(59.938630, 30.314130),
        ),
        Post(
            id = 5,
            author = "Иван Петров",
            authorAvatar = null,
            published = 1_713_859_200_000,
            content = "Готовлю доклад про архитектуру Android-приложений: Repository, ViewModel, UI State и обработку ошибок.",
            likedByMe = false,
            likes = 21,
            attachment = Attachment(
                url = "https://example.com/video.mp4",
                type = AttachmentType.VIDEO,
            ),
            link = null,
            ownedByMe = false,
            mentionedUsers = listOf("@alex_android", "@maria_kotlin"),
            authorJob = "Senior Android Developer",
            coordinates = Coordinates(55.751244, 37.618423),
        ),
        Post(
            id = 6,
            author = "Иван Петров",
            authorAvatar = null,
            published = 1_713_772_800_000,
            content = "В локальной версии уже можно проверять стену пользователя и список работ без подключения сервера.",
            likedByMe = true,
            likes = 9,
            attachment = null,
            link = "https://developer.android.com",
            ownedByMe = false,
            mentionedUsers = emptyList(),
            authorJob = "Senior Android Developer",
            coordinates = null,
        ),
    )

    private val eventsData = mutableListOf(
        Event(
            id = 1,
            author = "Команда NeWork",
            authorAvatar = null,
            published = 1_714_204_800_000,
            datetime = 1_715_155_200_000,
            type = EventType.ONLINE,
            content = "Приглашаем вас на увлекательную лекцию о том, как правильно дрессировать котиков!",
            likedByMe = false,
            likes = 27,
            attachment = Attachment(
                url = "https://example.com/video.mp4",
                type = AttachmentType.IMAGE,
            ),
            link = "https://netology.ru",
            ownedByMe = true,
            authorJob = "Образовательная платформа",
            participants = listOf("Алексей Смирнов", "Мария Иванова"),
            speakers = listOf("Сергей Android", "Анна Kotlin", "Иван Петров"),
            coordinates = Coordinates(55.751244, 37.618423),
        ),
        Event(
            id = 2,
            author = "Иван Петров",
            authorAvatar = null,
            published = 1_713_945_600_000,
            datetime = 1_715_760_000_000,
            type = EventType.OFFLINE,
            content = "Митап Android-разработчиков в Москве.",
            likedByMe = true,
            likes = 18,
            attachment = null,
            link = null,
            ownedByMe = false,
            authorJob = "Senior Android Developer",
            participants = listOf("Мария Иванова", "Алексей Смирнов"),
            speakers = listOf("Иван Петров"),
            coordinates = Coordinates(55.751244, 37.618423),
        ),
    )

    private val jobsData = mutableListOf(
        Job(
            id = 1,
            userId = 1,
            company = "Netology",
            position = "Android Team Lead",
            start = 1_609_459_200_000,
            finish = null,
            link = "https://netology.ru",
        ),
        Job(
            id = 2,
            userId = 1,
            company = "Android Lab",
            position = "Android Developer",
            start = 1_546_300_800_000,
            finish = 1_609_372_800_000,
            link = "https://developer.android.com",
        ),
        Job(
            id = 3,
            userId = 2,
            company = "Kotlin School",
            position = "Kotlin Developer",
            start = 1_640_995_200_000,
            finish = null,
            link = "https://kotlinlang.org",
        ),
        Job(
            id = 4,
            userId = 2,
            company = "Mobile Studio",
            position = "Junior Android Developer",
            start = 1_577_836_800_000,
            finish = 1_640_908_800_000,
            link = "https://developer.android.com",
        ),
        Job(
            id = 5,
            userId = 3,
            company = "Android Experts",
            position = "Senior Android Developer",
            start = 1_672_531_200_000,
            finish = null,
            link = "https://developer.android.com",
        ),
        Job(
            id = 6,
            userId = 3,
            company = "Tech Meetup",
            position = "Android Speaker",
            start = 1_609_459_200_000,
            finish = 1_672_444_800_000,
            link = "https://kotlinlang.org",
        ),
    )

    val users = listOf(
        User(
            id = 1,
            login = "alex_android",
            name = "Алексей Смирнов",
            avatar = null,
        ),
        User(
            id = 2,
            login = "maria_kotlin",
            name = "Мария Иванова",
            avatar = null,
        ),
        User(
            id = 3,
            login = "ivan_dev",
            name = "Иван Петров",
            avatar = null,
        ),
    )

    val posts: List<Post>
        get() = postsData.toList()

    val events: List<Event>
        get() = eventsData.toList()

    val jobs: List<Job>
        get() = jobsData.toList()

    fun getCurrentUser(): User {
        return users.first { it.id == CURRENT_USER_ID }
    }

    fun getPostById(id: Long): Post? = postsData.find { it.id == id }

    fun getEventById(id: Long): Event? = eventsData.find { it.id == id }

    fun getUserById(id: Long): User? = users.find { it.id == id }

    fun getJobById(id: Long): Job? = jobsData.find { it.id == id }

    fun getJobsByUserId(userId: Long): List<Job> {
        return jobsData.filter { it.userId == userId }
    }

    fun getPostsByAuthorName(authorName: String): List<Post> {
        return postsData.filter { it.author == authorName }
    }

    fun likePost(id: Long): List<Post> {
        val index = postsData.indexOfFirst { it.id == id }
        if (index == -1) return posts

        val post = postsData[index]
        postsData[index] = post.copy(
            likedByMe = !post.likedByMe,
            likes = if (post.likedByMe) post.likes - 1 else post.likes + 1,
        )

        return posts
    }

    fun savePost(
        id: Long,
        content: String,
        link: String?,
        attachment: Attachment?,
        mentionedUsers: List<String>,
        coordinates: Coordinates?,
    ): List<Post> {
        val currentUser = getCurrentUser()

        if (id == 0L) {
            val newId = (postsData.maxOfOrNull { it.id } ?: 0L) + 1L

            postsData.add(
                0,
                Post(
                    id = newId,
                    author = currentUser.name,
                    authorAvatar = null,
                    published = System.currentTimeMillis(),
                    content = content,
                    likedByMe = false,
                    likes = 0,
                    attachment = attachment,
                    link = link,
                    ownedByMe = true,
                    mentionedUsers = mentionedUsers,
                    authorJob = "Android Developer",
                    coordinates = coordinates,
                ),
            )

            return posts
        }

        val index = postsData.indexOfFirst { it.id == id }

        if (index == -1) {
            return posts
        }

        val post = postsData[index]

        postsData[index] = post.copy(
            content = content,
            attachment = attachment,
            link = link,
            mentionedUsers = mentionedUsers,
            coordinates = coordinates,
        )

        return posts
    }

    fun addTestPost(): List<Post> {
        return savePost(
            id = 0L,
            content = "Новый тестовый пост. Позже здесь будет полноценный экран создания поста.",
            link = "https://developer.android.com",
            attachment = null,
            mentionedUsers = listOf("@alex_android"),
            coordinates = Coordinates(55.751244, 37.618423),
        )
    }

    fun editPost(id: Long): List<Post> {
        val index = postsData.indexOfFirst { it.id == id }
        if (index == -1) return posts

        val post = postsData[index]
        postsData[index] = post.copy(
            content = "${post.content}\n\n[Отредактировано локально]",
        )

        return posts
    }

    fun removePost(id: Long): List<Post> {
        postsData.removeAll { it.id == id }
        return posts
    }

    fun likeEvent(id: Long): List<Event> {
        val index = eventsData.indexOfFirst { it.id == id }
        if (index == -1) return events

        val event = eventsData[index]
        eventsData[index] = event.copy(
            likedByMe = !event.likedByMe,
            likes = if (event.likedByMe) event.likes - 1 else event.likes + 1,
        )

        return events
    }

    fun saveEvent(
        id: Long,
        content: String,
        datetime: Long,
        type: EventType,
        link: String?,
        attachment: Attachment?,
        speakers: List<String>,
        coordinates: Coordinates?,
    ): List<Event> {
        if (id == 0L) {
            val newId = (eventsData.maxOfOrNull { it.id } ?: 0L) + 1L

            eventsData.add(
                0,
                Event(
                    id = newId,
                    author = getCurrentUser().name,
                    authorAvatar = null,
                    published = System.currentTimeMillis(),
                    datetime = datetime,
                    type = type,
                    content = content,
                    likedByMe = false,
                    likes = 0,
                    attachment = attachment,
                    link = link,
                    ownedByMe = true,
                    authorJob = "Android Developer",
                    participants = listOf(getCurrentUser().name),
                    speakers = speakers,
                    coordinates = coordinates,
                ),
            )

            return events
        }

        val index = eventsData.indexOfFirst { it.id == id }

        if (index == -1) {
            return events
        }

        val event = eventsData[index]

        eventsData[index] = event.copy(
            datetime = datetime,
            type = type,
            content = content,
            attachment = attachment,
            link = link,
            speakers = speakers,
            coordinates = coordinates,
        )

        return events
    }

    fun addTestEvent(): List<Event> {
        return saveEvent(
            id = 0L,
            content = "Новое тестовое событие. Позже здесь будет полноценный экран создания события.",
            datetime = System.currentTimeMillis() + 86_400_000,
            type = EventType.ONLINE,
            link = "https://netology.ru",
            attachment = null,
            speakers = listOf("Текущий пользователь"),
            coordinates = Coordinates(55.751244, 37.618423),
        )
    }

    fun editEvent(id: Long): List<Event> {
        val index = eventsData.indexOfFirst { it.id == id }
        if (index == -1) return events

        val event = eventsData[index]
        eventsData[index] = event.copy(
            content = "${event.content}\n\n[Отредактировано локально]",
        )

        return events
    }

    fun removeEvent(id: Long): List<Event> {
        eventsData.removeAll { it.id == id }
        return events
    }

    fun saveJob(job: Job): List<Job> {
        if (job.id == 0L) {
            val newId = (jobsData.maxOfOrNull { it.id } ?: 0L) + 1L
            jobsData.add(
                0,
                job.copy(id = newId),
            )

            return jobs
        }

        val index = jobsData.indexOfFirst { it.id == job.id }

        if (index == -1) {
            return jobs
        }

        jobsData[index] = job
        return jobs
    }

    fun removeJob(id: Long): List<Job> {
        jobsData.removeAll { it.id == id }
        return jobs
    }
}