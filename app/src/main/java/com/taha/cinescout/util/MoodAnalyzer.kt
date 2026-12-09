package com.taha.cinescout.util

import android.graphics.Bitmap
import kotlin.math.abs

object MoodAnalyzer {

    data class SceneAnalysis(
        val vibeTitle: String,
        val vibeSubtitle: String,
        val genreHint: String,
        val genreIds: List<Int> // for TMDB fetching
    )

    // TMDB genre IDs
    private const val GENRE_ACTION = 28
    private const val GENRE_ADVENTURE = 12
    private const val GENRE_ANIMATION = 16
    private const val GENRE_COMEDY = 35
    private const val GENRE_CRIME = 80
    private const val GENRE_DRAMA = 18
    private const val GENRE_FAMILY = 10751
    private const val GENRE_FANTASY = 14
    private const val GENRE_HORROR = 27
    private const val GENRE_MYSTERY = 9648
    private const val GENRE_ROMANCE = 10749
    private const val GENRE_SCIFI = 878
    private const val GENRE_THRILLER = 53

    fun analyzeScene(bitmap: Bitmap): SceneAnalysis {
        val stepX = (bitmap.width / 60).coerceAtLeast(6)
        val stepY = (bitmap.height / 60).coerceAtLeast(6)

        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0L

        for (x in 0 until bitmap.width step stepX) {
            for (y in 0 until bitmap.height step stepY) {
                val pixel = bitmap.getPixel(x, y)
                rSum += (pixel shr 16) and 0xFF
                gSum += (pixel shr 8) and 0xFF
                bSum += pixel and 0xFF
                count++
            }
        }

        if (count == 0L) {
            return SceneAnalysis(
                vibeTitle = "Neutral scene",
                vibeSubtitle = "Couldn’t read enough pixels.",
                genreHint = "Try: Drama • Mystery",
                genreIds = listOf(GENRE_DRAMA, GENRE_MYSTERY)
            )
        }

        val rAvg = (rSum / count).toInt()
        val gAvg = (gSum / count).toInt()
        val bAvg = (bSum / count).toInt()

        val brightness = (rAvg + gAvg + bAvg) / 3
        val warmth = rAvg - bAvg
        val maxChannel = maxOf(rAvg, gAvg, bAvg)
        val colorDiff = abs(rAvg - gAvg) + abs(gAvg - bAvg) + abs(bAvg - rAvg)

        return when {

            brightness <= 75 -> SceneAnalysis(
                "Dark & moody",
                "Low light detected (night / shadows).",
                "Try: Thriller • Crime • Horror",
                listOf(GENRE_THRILLER, GENRE_CRIME, GENRE_HORROR)
            )

            brightness >= 185 && colorDiff < 90 -> SceneAnalysis(
                "Bright & calm",
                "Soft, bright scene (daylight / minimal colors).",
                "Try: Family • Adventure • Comedy",
                listOf(GENRE_FAMILY, GENRE_ADVENTURE, GENRE_COMEDY)
            )

            warmth >= 30 -> SceneAnalysis(
                "Warm & cozy",
                "Warm lighting detected (sunset / indoor lights).",
                "Try: Romance • Drama • Comedy",
                listOf(GENRE_ROMANCE, GENRE_DRAMA, GENRE_COMEDY)
            )

            maxChannel == bAvg && bAvg >= rAvg + 10 -> SceneAnalysis(
                "Cool & peaceful",
                "Cool tones detected (sky / ocean / blue lights).",
                "Try: Sci-Fi • Mystery • Romance",
                listOf(GENRE_SCIFI, GENRE_MYSTERY, GENRE_ROMANCE)
            )

            maxChannel == gAvg && gAvg >= rAvg + 10 -> SceneAnalysis(
                "Fresh & natural",
                "Green tones detected (nature / parks / plants).",
                "Try: Fantasy • Adventure • Animation",
                listOf(GENRE_FANTASY, GENRE_ADVENTURE, GENRE_ANIMATION)
            )

            colorDiff >= 160 -> SceneAnalysis(
                "Colorful & energetic",
                "High color variation detected (neon / city / busy scene).",
                "Try: Action • Sci-Fi • Comedy",
                listOf(GENRE_ACTION, GENRE_SCIFI, GENRE_COMEDY)
            )

            else -> SceneAnalysis(
                "Neutral vibe",
                "Balanced colors detected.",
                "Try: Drama • Mystery • Comedy",
                listOf(GENRE_DRAMA, GENRE_MYSTERY, GENRE_COMEDY)
            )
        }
    }

    // Backward compatibility
    fun detectMood(bitmap: Bitmap): String {
        val analysis = analyzeScene(bitmap)
        return "${analysis.vibeTitle} — ${analysis.genreHint}"
    }
}
