package ru.netology.nework.data

object AppSession {
    var isAuthenticated: Boolean = false
    var userId: Long = 0L

    fun signIn(userId: Long) {
        this.userId = userId
        isAuthenticated = true
    }

    fun signOut() {
        userId = 0L
        isAuthenticated = false
    }
}