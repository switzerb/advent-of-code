package aoc.y2026

import aoc.lib.Resources.fileAsString

// https://adventofcode.com/2026/day/3

typealias Position = Pair<Int, Int>

class DayThree(private val input: String) {

    private val trees = treeSet()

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
        startingTree: Position,
        squareCheck: (Position, Position) -> Boolean
    ): Int {
        var squares = 0

        for (oppositeTree in trees) {
            // Consider each pair once, ordered by row and then column.
            if (oppositeTree.second < startingTree.second ||
                (oppositeTree.second == startingTree.second &&
                    oppositeTree.first <= startingTree.first)
            ) {
                continue
            }

            if (squareCheck(startingTree, oppositeTree)) {
                squares++
            }
        }

        return squares
    }

    fun isGridAlignedSquare(
        startingTree: Position,
        oppositeTree: Position
    ): Boolean {
        val dx = oppositeTree.first - startingTree.first
        val dy = oppositeTree.second - startingTree.second
        return kotlin.math.abs(dx) == kotlin.math.abs(dy) &&
            isSquare(startingTree, oppositeTree)
    }

    fun isSquare(
        startingTree: Position,
        oppositeTree: Position
    ): Boolean {
        if (startingTree == oppositeTree) return false

        val midX = (startingTree.first + oppositeTree.first) / 2.0
        val midY = (startingTree.second + oppositeTree.second) / 2.0
        val halfDx = (oppositeTree.first - startingTree.first) / 2.0
        val halfDy = (oppositeTree.second - startingTree.second) / 2.0

        // Rotate the half-diagonal 90 degrees about the midpoint.
        val cornerX = midX - halfDy
        val cornerY = midY + halfDx
        val otherX = midX + halfDy
        val otherY = midY - halfDx

        // Reject corners between grid positions before converting to Int.
        if (cornerX % 1.0 != 0.0 || cornerY % 1.0 != 0.0 ||
            otherX % 1.0 != 0.0 || otherY % 1.0 != 0.0
        ) {
            return false
        }

        return (cornerX.toInt() to cornerY.toInt()) in trees &&
            (otherX.toInt() to otherY.toInt()) in trees
    }

    private fun countSquares(squareCheck: (Position, Position) -> Boolean): Int {
        var squares = 0
        for (tree in trees) {
            squares += scan(tree, squareCheck)
        }
        // Each square is found once for each of its two diagonals.
        return squares / 2
    }

    fun partOne(): Int = countSquares(::isGridAlignedSquare)

    fun partTwo(): Int = countSquares(::isSquare)
}

fun main() {
    val input = fileAsString("2026/day03_2026.txt")
    val solver = DayThree(input)
    println("part one: ${solver.partOne()}") // 408
    println("part two: ${solver.partTwo()}") // 2529
}
