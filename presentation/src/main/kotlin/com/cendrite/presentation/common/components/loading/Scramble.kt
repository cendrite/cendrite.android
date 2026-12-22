package com.cendrite.presentation.common.components.loading

import kotlin.math.max
import kotlin.random.Random

private const val GLYPHS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
private const val BAND = 4

internal fun cipherOf(text: String, random: Random = Random.Default): String =
    String(CharArray(text.length) { GLYPHS.random(random) })

internal fun scrambleFrame(from: String, to: String, progress: Float, random: Random = Random.Default): String {
    if (progress >= 1f) return to

    val length = max(from.length, to.length)
    val settled = (progress.coerceIn(0f, 1f) * length).toInt()

    return String(
        CharArray(length) { index ->
            when {
                index < settled -> to.getOrElse(index) { ' ' }
                index < settled + BAND -> GLYPHS.random(random)
                else -> from.getOrElse(index) { ' ' }
            }
        },
    )
}
