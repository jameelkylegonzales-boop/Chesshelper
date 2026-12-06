package com.jameelkyle.chesshelper

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.abs

class BoardDiffDetector {
    private var lastGridColors: IntArray? = null

    fun reset() {
        lastGridColors = null
    }

    // Divides the cropped chessboard Bitmap into 64 squares and returns changed indices (0..63)
    fun detectChangedSquares(boardBitmap: Bitmap, threshold: Int = 25): List<Int> {
        if (boardBitmap.width < 8 || boardBitmap.height < 8) return emptyList()

        val currentColors = IntArray(64)
        val sqW = boardBitmap.width / 8
        val sqH = boardBitmap.height / 8

        for (row in 0 until 8) {
            for (col in 0 until 8) {
                val centerX = (col * sqW + sqW / 2).coerceIn(0, boardBitmap.width - 1)
                val centerY = (row * sqH + sqH / 2).coerceIn(0, boardBitmap.height - 1)
                currentColors[row * 8 + col] = boardBitmap.getPixel(centerX, centerY)
            }
        }

        val previous = lastGridColors
        lastGridColors = currentColors
        if (previous == null) return emptyList()

        val changed = mutableListOf<Int>()
        for (i in 0 until 64) {
            val c1 = previous[i]
            val c2 = currentColors[i]
            val diff = abs(Color.red(c1) - Color.red(c2)) +
                abs(Color.green(c1) - Color.green(c2)) +
                abs(Color.blue(c1) - Color.blue(c2))
            if (diff > threshold) {
                changed.add(i)
            }
        }
        return changed
    }
}
