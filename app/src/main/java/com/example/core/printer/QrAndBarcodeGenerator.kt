package com.example.core.printer

import android.graphics.Bitmap
import android.graphics.Color

/**
 * Pure-Kotlin deterministic QR-style opaque matrix & Code-128 style barcode bitmap generator.
 * Generates high-contrast monochrome bitmaps for thermal labels, receipts, and on-screen scanning.
 */
object QrAndBarcodeGenerator {

    fun generateOpaqueQrBitmap(payload: String, sizePx: Int = 360): Bitmap {
        val gridSize = 25
        val matrix = Array(gridSize) { BooleanArray(gridSize) }

        fun drawFinder(top: Int, left: Int) {
            for (r in 0..6) {
                for (c in 0..6) {
                    val border = r == 0 || r == 6 || c == 0 || c == 6
                    val center = r in 2..4 && c in 2..4
                    matrix[top + r][left + c] = border || center
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, gridSize - 7)
        drawFinder(gridSize - 7, 0)

        // Timing patterns
        for (i in 8 until gridSize - 8) {
            matrix[6][i] = i % 2 == 0
            matrix[i][6] = i % 2 == 0
        }

        // Deterministic payload hash bits into data cells
        val bytes = payload.toByteArray(Charsets.UTF_8)
        var seed = 0x811C9DC5.toInt()
        for (b in bytes) {
            seed = (seed xor (b.toInt() and 0xFF)) * 0x01000193
        }
        var bitIdx = 0
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                val inTopLeft = r < 8 && c < 8
                val inTopRight = r < 8 && c >= gridSize - 8
                val inBottomLeft = r >= gridSize - 8 && c < 8
                val inTiming = r == 6 || c == 6
                if (!inTopLeft && !inTopRight && !inBottomLeft && !inTiming) {
                    val byteVal = if (bytes.isNotEmpty()) bytes[bitIdx % bytes.size].toInt() else 0
                    val shift = bitIdx % 8
                    val mixed = (byteVal xor (seed shr (bitIdx % 24))) ushr shift
                    matrix[r][c] = (mixed and 1) == 1
                    bitIdx++
                }
            }
        }

        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val cellPx = (sizePx - 16) / gridSize
        val offset = (sizePx - cellPx * gridSize) / 2
        val pixels = IntArray(sizePx * sizePx) { Color.WHITE }

        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                if (matrix[r][c]) {
                    val startY = offset + r * cellPx
                    val startX = offset + c * cellPx
                    for (y in startY until (startY + cellPx).coerceAtMost(sizePx)) {
                        for (x in startX until (startX + cellPx).coerceAtMost(sizePx)) {
                            pixels[y * sizePx + x] = Color.BLACK
                        }
                    }
                }
            }
        }
        bitmap.setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
        return bitmap
    }

    fun generateBarcodeBitmap(code: String, widthPx: Int = 420, heightPx: Int = 110): Bitmap {
        val bars = mutableListOf<Boolean>()
        // Start guard
        bars.addAll(listOf(true, true, false, true, false, false, true))
        for (ch in code) {
            val v = ch.code and 0x7F
            for (bit in 6 downTo 0) {
                bars.add(((v shr bit) and 1) == 1)
                bars.add(((v shr bit) and 1) == 0 && (bit % 2 == 0))
            }
            bars.add(false)
        }
        // Stop guard
        bars.addAll(listOf(true, true, false, false, true, false, true, true))

        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(widthPx * heightPx) { Color.WHITE }
        val usableW = (widthPx - 24).coerceAtLeast(1)
        val barW = (usableW.toFloat() / bars.size.coerceAtLeast(1)).coerceAtLeast(1f)
        val topMargin = 8
        val bottomMargin = heightPx - 12

        bars.forEachIndexed { idx, isBlack ->
            if (isBlack) {
                val xStart = (12 + idx * barW).toInt().coerceIn(0, widthPx - 1)
                val xEnd = (12 + (idx + 1) * barW).toInt().coerceIn(xStart + 1, widthPx)
                for (y in topMargin until bottomMargin) {
                    for (x in xStart until xEnd) {
                        pixels[y * widthPx + x] = Color.BLACK
                    }
                }
            }
        }
        bitmap.setPixels(pixels, 0, widthPx, 0, 0, widthPx, heightPx)
        return bitmap
    }
}
