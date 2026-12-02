package aoc.y2026

import aoc.lib.Resources.fileAsString

// https://adventofcode.com/2026/day/2

class DayTwo(private val input: String) {

    val colors = "roygbv".toCharArray()
    val start = 'r'

    fun stepsTo(from: Char, to: Char): Int {
        val start = colors.indexOf(from)
        val end = colors.indexOf(to)
        val steps = (end - start + colors.size) % colors.size
        return if (steps == 0) colors.size else steps
    }

    fun partOne(): Int {
        val waypoints = (start + input).zipWithNext()
        return waypoints.map { stepsTo(it.first, it.second) }.sum()
    }

    fun partTwo(): Int {
        val sorted = input
            .toCharArray()
            .sortedWith(compareBy { "rvbgyo".indexOf(it) })
            .joinToString("")
        val waypoints = start + sorted
        return waypoints.zipWithNext().map { stepsTo(it.first, it.second) }.sum()
    }

}

fun main() {
    val input = fileAsString("2026/day02_2026.txt")
    val solver = DayTwo(input)
    println(solver.partOne()); // 3865
    println(solver.partTwo()); // 6271
}
