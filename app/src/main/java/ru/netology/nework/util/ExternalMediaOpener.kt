package ru.netology.nework.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import ru.netology.nework.R
import ru.netology.nework.model.Attachment
import ru.netology.nework.model.AttachmentType

object ExternalMediaOpener {

    fun open(
        context: Context,
        attachment: Attachment?,
    ) {
        val url = MediaUrlResolver.resolve(attachment?.url)

        if (url.isNullOrBlank()) {
            Toast.makeText(
                context,
                R.string.media_open_error,
                Toast.LENGTH_SHORT,
            ).show()
            return
        }

        val mimeType = when (attachment?.type) {
            AttachmentType.IMAGE -> "image/*"
            AttachmentType.VIDEO -> "video/*"
            AttachmentType.AUDIO -> "audio/*"
            null -> "*/*"
        }

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(Uri.parse(url), mimeType)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        runCatching {
            context.startActivity(intent)
        }.onFailure { error ->
            if (error is ActivityNotFoundException) {
                Toast.makeText(
                    context,
                    R.string.media_open_error,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }
}