/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.cloth

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.mamaaid.pregnancy.ui.theme.Thread
import kotlin.math.roundToInt

private const val N = Weave.STITCHES

/** Draws a diamond that has not been woven, over the dark ground. */
internal fun DrawScope.drawWaiting(topLeft: IntOffset, size: IntSize, isNext: Boolean) {
    val stitch = Weave.stitchSize(size.width.toFloat())
    val cell = N * stitch
    drawImage(
        image = Weave.waiting(stitch),
        srcOffset = IntOffset(if (isNext) cell else 0, 0),
        srcSize = IntSize(cell, cell),
        dstOffset = topLeft,
        dstSize = size,
        filterQuality = FilterQuality.Low,
    )
}

/**
 * Draws a diamond woven as far as [progress], from 0 to 1.
 *
 * Rows go down the diamond, and the thread runs left to right and then back again, with a bright
 * stitch where the shuttle is. Running [progress] backwards unpicks it the same way.
 */
internal fun DrawScope.drawWoven(
    topLeft: IntOffset,
    size: IntSize,
    strip: Int,
    row: Int,
    progress: Float,
    mark: Weave.Mark = Weave.Mark.KEY,
) {
    if (progress <= 0f) return
    val stitch = Weave.stitchSize(size.width.toFloat())
    val cell = N * stitch
    val image = Weave.woven(stitch, mark)
    val src = IntOffset(strip.mod(Weave.STRIPS.size) * cell, row.mod(Weave.ROWS) * cell)
    fun x(stitches: Int) = (size.width * stitches / N.toFloat()).roundToInt()
    fun y(stitches: Int) = (size.height * stitches / N.toFloat()).roundToInt()

    val stitches = (progress.coerceAtMost(1f) * N * N).toInt()
    val fullRows = stitches / N
    val inRow = stitches % N

    if (fullRows > 0) {
        drawImage(
            image = image,
            srcOffset = src,
            srcSize = IntSize(cell, fullRows * stitch),
            dstOffset = topLeft,
            dstSize = IntSize(size.width, y(fullRows)),
            filterQuality = FilterQuality.Low,
        )
    }
    if (inRow > 0) {
        val leftToRight = fullRows % 2 == 0
        val first = if (leftToRight) 0 else N - inRow
        val top = y(fullRows)
        val height = y(fullRows + 1) - top
        drawImage(
            image = image,
            srcOffset = src + IntOffset(first * stitch, fullRows * stitch),
            srcSize = IntSize(inRow * stitch, stitch),
            dstOffset = topLeft + IntOffset(x(first), top),
            dstSize = IntSize(x(first + inRow) - x(first), height),
            filterQuality = FilterQuality.Low,
        )
        val shuttle = if (leftToRight) x(inRow - 1) else x(first)
        drawRect(
            color = Thread.white,
            topLeft = Offset(topLeft.x + shuttle.toFloat(), topLeft.y + top.toFloat()),
            size = Size(size.width / N.toFloat() * 1.6f, height.toFloat()),
        )
    }
}
