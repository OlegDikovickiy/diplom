package ru.netology.nework.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import ru.netology.nework.R
import ru.netology.nework.model.Coordinates

object MapOpener {

    fun open(
        context: Context,
        coordinates: Coordinates?,
    ) {
        if (coordinates == null) {
            Toast.makeText(
                context,
                R.string.no_coordinates,
                Toast.LENGTH_SHORT,
            ).show()
            return
        }

        val url = "https://www.google.com/maps/search/?api=1&query=${coordinates.latitude},${coordinates.longitude}"

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))

        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(
                context,
                R.string.map_open_error,
                Toast.LENGTH_SHORT,
            ).show()
        }
    }
}