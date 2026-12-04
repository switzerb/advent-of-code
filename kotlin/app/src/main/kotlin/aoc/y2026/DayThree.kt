package aoc.y2026

import aoc.lib.Resources.fileAsString

// https://adventofcode.com/2026/day/3

typealias Position = Pair<Int, Int>

class DayThree(private val input: String) {

    private val trees = treeSet()
    private val maxX = trees.maxOfOrNull { it.first } ?: -1
    private val maxY = trees.maxOfOrNull { it.second } ?: -1

    fun treeSet(): Set<Position> {
        val trees = hashSetOf<Position>()
        input.lineSequence().forEachIndexed { y, row ->
            row.forEachIndexed { x, cell ->
                if (cell == '#') {
                    trees.add(x to y)
                }
            }
        }
        return trees
    }

    fun scan(
        startingTree: Position
    ): Int {
        var x = startingTree.first + 1
        var y = startingTree.second + 1
        var squares = 0

        while (x <= maxX && y <= maxY) {
            val lowerRight = x to y
            if (lowerRight in trees && isSquare(startingTree, lowerRight)) {
                squares++
            }
            x++
            y++
        }

        return squares
    }

    fun isSquare(
        upperLeft: Position,
        lowerRight: Position
    ): Boolean = (upperLeft.first to lowerRight.second) in trees &&
        (lowerRight.first to upperLeft.second) in trees

    fun partOne(): Int {
        var squares = 0
        for (tree in trees) {
            squares += scan(tree)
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
