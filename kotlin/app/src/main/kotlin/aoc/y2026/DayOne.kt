package aoc.y2026

import aoc.lib.Resources.fileAsString

class DayOne(private val input: String) {
    fun partOne(): Int {
        val histogram = input
            .lineSequence()
            .filter { it.isNotBlank() }
            .groupingBy { it.trim() }
            .eachCount()

        val topThree = histogram.entries
            .sortedByDescending { it.value }
            .take(3)

        return topThree.map { (it.key).toInt() }.reduce { a, b -> a * b }
    }

    fun partTwo(): Int = 0
}

fun main() {
    val input = fileAsString("2026/day01_2026.txt")
    val solver = DayOne(input)
    println(solver.partOne()) // 112105312
//    println(solver.partTwo())
}