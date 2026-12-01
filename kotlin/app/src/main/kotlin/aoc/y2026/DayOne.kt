package aoc.y2026

import aoc.lib.Resources.fileAsString

class DayOne(private val input: String) {
    fun partOne(): Int {
        println(input)
        return 0
    }

    fun partTwo(): Int = 0
}

fun main() {
    val input = fileAsString("2026/day01_2026.txt")
    val solver = DayOne(input)
    println(solver.partOne())
    println(solver.partTwo())
}