package aoc.y2026

import aoc.lib.Resources.fileAsString

// https://adventofcode.com/2026/day/3

class DayThree(private val input: String) {

    private val trees = treeSet()
    private val maxX = trees.maxOfOrNull { it.first } ?: -1
    private val maxY = trees.maxOfOrNull { it.second } ?: -1

    fun treeSet(): Set<Pair<Int, Int>> {
        val trees = hashSetOf<Pair<Int, Int>>()
        input.lineSequence().forEachIndexed { y, row ->
            row.forEachIndexed { x, cell ->
                if (cell == '#') {
                    trees.add(x to y)
                }
            }
        }
        return trees
    }

    fun scanDiagonal(
        upperLeft: Pair<Int, Int>
    ): Int {
        var x = upperLeft.first + 1
        var y = upperLeft.second + 1
        var squares = 0

        while (x <= maxX && y <= maxY) {
            val lowerRight = x to y
            if (lowerRight in trees && isSquare(upperLeft, lowerRight)) {
                squares++
            }
            x++
            y++
        }

        return squares
    }

    fun isSquare(
        upperLeft: Pair<Int, Int>,
        lowerRight: Pair<Int, Int>
    ): Boolean = (upperLeft.first to lowerRight.second) in trees &&
        (lowerRight.first to upperLeft.second) in trees

    fun partOne(): Int {
        var squares = 0
        for (tree in trees) {
            squares += scanDiagonal(tree)
        }
        return squares
    }

    fun partTwo(): Int = 0
}

fun main() {
    val input = fileAsString("2026/day03_2026.txt")
    val solver = DayThree(input)
    println("part one: ${solver.partOne()}")
    println("part two: ${solver.partTwo()}")
}
