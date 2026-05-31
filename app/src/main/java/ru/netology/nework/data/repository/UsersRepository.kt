package ru.netology.nework.data.repository

import ru.netology.nework.data.api.ApiService
import ru.netology.nework.data.api.dto.UserDto
import ru.netology.nework.model.User

class UsersRepository(
    private val apiService: ApiService,
) {

    private var cachedUsers: List<User> = emptyList()

    suspend fun getUsers(): List<User> {
        cachedUsers = apiService.getUsers().map { it.toModel() }
        return cachedUsers
    }

    suspend fun getUserById(id: Long): User? {
        val cachedUser = cachedUsers.firstOrNull { it.id == id }

        if (cachedUser != null) {
            return cachedUser
        }

        return getUsers().firstOrNull { it.id == id }
    }

    private fun UserDto.toModel(): User {
        return User(
            id = id,
            login = login,
            name = name,
            avatar = avatar,
        )
    }
}