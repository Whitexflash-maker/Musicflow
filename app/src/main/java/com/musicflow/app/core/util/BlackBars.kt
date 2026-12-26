package com.musicflow.app.core.util

/**
 * How many rows (or columns) of black bar can be cut from EACH side of a picture.
 *
 * Only matching bars are cut: the smaller of the two sides is used, so a picture that is
 * simply dark on one side is left alone. No more than a quarter is ever cut from a side.
 */
fun blackBarSize(length: Int, isBlackLine: (Int) -> Boolean): Int {
    val limit = length / 4
    var start = 0
    while (start < limit && isBlackLine(start)) start++
    var end = 0
    while (end < limit && isBlackLine(length - 1 - end)) end++
    return minOf(start, end)
}
