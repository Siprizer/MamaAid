/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.cloth

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import com.mamaaid.pregnancy.ui.theme.Thread
import kotlin.math.abs
import kotlin.math.max

/**
 * The pattern of the wrap in the home photo, worked out stitch by stitch.
 *
 * The real cloth is made of narrow strips. Each strip is one thread colour and a chain of diamonds,
 * and small two-colour diamonds appear where two strips meet. A diamond here is 18 by 18 stitches.
 */
internal object Weave {
    const val STITCHES = 18

    /** The colour of each strip, repeating. */
    val STRIPS = listOf(Thread.gold, Thread.white, Thread.teal)

    /** How many different rows are drawn before the small irregularities repeat. */
    const val ROWS = 4

    enum class Mark { KEY, TICK }

    /** The little hook in the middle of every diamond on the wrap. */
    private val KEY = listOf(
        "011110",
        "110011",
        "100110",
        "011001",
        "110011",
        "011110",
    )

    /** The same space, worked as a tick, for diamonds that are also checkboxes. */
    private val TICK = listOf(
        "0000000011",
        "0000000110",
        "1100001100",
        "0110011000",
        "0011110000",
        "0001100000",
    )

    /** How far a stitch is from the middle of its diamond, counting steps along the thread. */
    private fun distance(x: Int, y: Int) = (abs(2 * x - 17) + abs(2 * y - 17)) / 2

    /** True where a finished diamond shows its coloured thread instead of the dark ground. */
    fun showsThread(x: Int, y: Int, mark: Mark): Boolean {
        val d = distance(x, y)
        if (d == 7 || d == 9) return true
        // Two lines of stitches with a dark thread running between them
        if (d == 8) return x % 2 == 1
        val shape = if (mark == Mark.KEY) KEY else TICK
        val left = (STITCHES - shape[0].length) / 2
        val top = (STITCHES - shape.size) / 2
        if (x - left in shape[0].indices && y - top in shape.indices) {
            return shape[y - top][x - left] == '1'
        }
        // A quarter of the small diamond where strips meet
        return minOf(x, 17 - x) + minOf(y, 17 - y) <= 2
    }

    /** Chalk marks showing where a diamond will go. */
    private fun isChalk(x: Int, y: Int) = distance(x, y) == 8 && minOf(x, 17 - x) % 2 == 0

    private fun isOutline(x: Int, y: Int) = distance(x, y).let { it == 8 || it == 9 }

    private val atlases = HashMap<String, ImageBitmap>()

    /** Finished diamonds: one column for each strip colour, and [ROWS] rows. */
    fun woven(stitchPx: Int, mark: Mark): ImageBitmap =
        atlas("woven-$stitchPx-$mark", stitchPx, STRIPS.size, ROWS) { column, sx, sy ->
            val thread = STRIPS[column]
            when {
                showsThread(sx % STITCHES, sy % STITCHES, mark) -> thread
                // Now and then the coloured thread shows through the ground, as it does on the wrap
                hash(sx, sy) % 23 == 0 -> thread.over(Thread.ground, 0.4f)
                else -> null
            }
        }

    /** Diamonds still to be woven. Column 0 is only chalked, and column 1 is the next one. */
    fun waiting(stitchPx: Int): ImageBitmap =
        atlas("waiting-$stitchPx", stitchPx, 2, 1) { column, sx, sy ->
            val x = sx % STITCHES
            val y = sy % STITCHES
            when {
                column == 1 && isOutline(x, y) -> Thread.pink
                column == 0 && isChalk(x, y) -> CHALK
                else -> null
            }
        }

    private val CHALK = Color(0xFF85786C)

    private fun Color.over(ground: Color, amount: Float) = Color(
        red = ground.red + (red - ground.red) * amount,
        green = ground.green + (green - ground.green) * amount,
        blue = ground.blue + (blue - ground.blue) * amount,
    )

    private fun hash(x: Int, y: Int): Int {
        var h = x * 374761393 + y * 668265263
        h = (h xor (h ushr 13)) * 1274126177
        return (h xor (h ushr 16)) and 0x7fffffff
    }

    /** Draws every stitch once, as a small lit bump. After that the cloth is only ever copied. */
    @Synchronized
    private fun atlas(
        key: String,
        stitchPx: Int,
        columns: Int,
        rows: Int,
        thread: (column: Int, sx: Int, sy: Int) -> Color?,
    ): ImageBitmap = atlases.getOrPut(key) {
        val width = columns * STITCHES * stitchPx
        val height = rows * STITCHES * stitchPx
        val pixels = IntArray(width * height)
        for (sy in 0 until rows * STITCHES) {
            for (sx in 0 until columns * STITCHES) {
                val colour = thread(sx / STITCHES, sx, sy)
                val uneven = if (colour == null) 0f else (hash(sx, sy) % 13 - 6) / 100f
                val lit = (colour ?: Thread.ground).shade(1.04f + uneven)
                val dark = (colour ?: Thread.ground).shade(if (colour == null) 0.78f else 0.6f)
                val dim = (colour ?: Thread.ground).shade(if (colour == null) 0.94f else 0.84f + uneven)
                for (py in 0 until stitchPx) {
                    val offset = (sy * stitchPx + py) * width + sx * stitchPx
                    for (px in 0 until stitchPx) {
                        pixels[offset + px] = when {
                            px == 0 || py == 0 -> dark
                            px == stitchPx - 1 || py == stitchPx - 1 -> dim
                            else -> lit
                        }
                    }
                }
            }
        }
        Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888).asImageBitmap()
    }

    private fun Color.shade(amount: Float) = Color(
        red = (red * amount).coerceIn(0f, 1f),
        green = (green * amount).coerceIn(0f, 1f),
        blue = (blue * amount).coerceIn(0f, 1f),
    ).toArgb()

    /** The stitch size that comes closest to filling a diamond of this many pixels. */
    fun stitchSize(diamondPx: Float): Int = max(2, (diamondPx / STITCHES + 0.5f).toInt())
}
