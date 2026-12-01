package aoc.y2026

import aoc.lib.Resources.fileAsString
import kotlin.text.lineSequence

//https://adventofcode.com/2026/day/1

class DayOne(private val input: String) {

    fun buildHistogram(input: String): Map<String, Int> {
        return input
            .lineSequence()
            .filter { it.isNotBlank() }
            .groupingBy { it.trim() }
            .eachCount()
    }

    private fun solver(order: Comparator<Map.Entry<String, Int>>): Int {
        return buildHistogram(input).entries
            .sortedWith(order)
            .take(3)
            .map { it.key.toInt() }
            .reduce { a, b -> a * b }
    }

    fun partOne(): Int = solver(compareByDescending { it.value })
    fun partTwo(): Int = solver(compareBy { it.value })
}

fun main() {
    val input = fileAsString("2026/day01_2026.txt")
    val solver = DayOne(input)
    println("part one: ${solver.partOne()}") // 112105312
    println("part two: ${solver.partTwo()}") // 142554384
}