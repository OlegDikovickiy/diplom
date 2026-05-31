package ru.netology.nework.util

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.tan

object StaticMapTileUrlResolver {

    fun resolve(
        latitude: Double,
        longitude: Double,
        zoom: Int = DEFAULT_ZOOM,
    ): String {
        val tileCount = 1 shl zoom

        val x = ((longitude + 180.0) / 360.0 * tileCount).toInt()

        val latRad = latitude * PI / 180.0
        val y = ((1.0 - ln(tan(latRad) + 1.0 / cos(latRad)) / PI) / 2.0 * tileCount).toInt()

        return "https://tile.openstreetmap.org/$zoom/$x/$y.png"
    }

    private const val DEFAULT_ZOOM = 16
}