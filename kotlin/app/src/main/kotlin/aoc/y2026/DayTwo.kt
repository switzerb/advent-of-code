package aoc.y2026

import aoc.lib.Resources.fileAsString

// https://adventofcode.com/2026/day/2

class DayTwo(private val input: String) {

    val colors = "roygbv".toCharArray()
    val ordered = "rvbgyo"
    val start = 'r'

    fun stepsTo(from: Char, to: Char): Int {
        val start = colors.indexOf(from)
        val end = colors.indexOf(to)
        val steps = (end - start + colors.size) % colors.size
        return if (steps == 0) colors.size else steps
    }

    fun totalSteps(path: String): Int {
        return (start + path)
            .zipWithNext()
            .map { stepsTo(it.first, it.second) }
            .sum()
    }

    fun partOne(): Int = totalSteps(input)

    fun partTwo(): Int {
        val sorted = input
            .toCharArray()
            .sortedWith(compareBy { ordered.indexOf(it) })
            .joinToString("")
        return totalSteps(sorted)
    }

}

fun main() {
    val input = fileAsString("2026/day02_2026.txt")
    val solver = DayTwo(input)
    println(solver.partOne()); // 3865
    println(solver.partTwo()); // 6271
}
