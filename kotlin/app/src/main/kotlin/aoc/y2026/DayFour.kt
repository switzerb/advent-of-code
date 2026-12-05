package aoc.y2026

import aoc.lib.Resources.fileAsString

// https://adventofcode.com/2026/day/4

class DayFour(private val input: String) {

    fun shortest(barcode: String): Int {
        if (barcode.all { it == '?' }) { return 1 }
        return (1..barcode.length).first { period ->
            (0 until period).all { offset ->
                // Each group contains positions that must share a color.
                val colors = (offset until barcode.length step period)
                    .map { barcode[it] }
                    .filter { it != '?' }
                    .distinct()
                colors.size <= 1
            }

        }
    }

    val barcodes = input.lineSequence().toList().map { it.trim() }

    fun partOne(): Int = barcodes.sumOf { barcode -> shortest(barcode) }

    fun partTwo(): Int = TODO("Part two")
}

fun main() {
    val input = fileAsString("2026/day04_2026.txt")
    val solver = DayFour(input)
    println("part one: ${solver.partOne()}")
//    println("part two: ${solver.partTwo()}")
}
