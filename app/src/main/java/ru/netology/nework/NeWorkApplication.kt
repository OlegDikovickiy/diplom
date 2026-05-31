package ru.netology.nework

import android.app.Application
import android.util.Log
import dagger.hilt.android.HiltAndroidApp
import ru.netology.nework.data.api.NetworkProvider

@HiltAndroidApp
class NeWorkApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        runCatching {
            NetworkProvider.init(this)
            NetworkProvider.authRepository.restoreSession()
        }.onFailure { error ->
            Log.e("NeWorkApplication", "Network initialization error", error)
        }
    }
}