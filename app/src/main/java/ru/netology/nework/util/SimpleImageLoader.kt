package ru.netology.nework.util

import android.graphics.BitmapFactory
import android.widget.ImageView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import ru.netology.nework.R

object SimpleImageLoader {

    private val okHttpClient = OkHttpClient()

    fun load(
        imageView: ImageView,
        url: String?,
    ) {
        val resolvedUrl = MediaUrlResolver.resolve(url)

        imageView.tag = resolvedUrl
        imageView.setImageResource(R.drawable.bg_attachment)

        if (resolvedUrl.isNullOrBlank()) {
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
            val bitmap = withContext(Dispatchers.IO) {
                runCatching {
                    val request = Request.Builder()
                        .url(resolvedUrl)
                        .build()

                    okHttpClient.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) {
                            return@runCatching null
                        }

                        val bytes = response.body?.bytes() ?: return@runCatching null
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    }
                }.getOrNull()
            }

            if (imageView.tag == resolvedUrl && bitmap != null) {
                imageView.setImageBitmap(bitmap)
            }
        }
    }
}