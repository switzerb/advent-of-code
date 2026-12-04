package aoc.y2026

import aoc.lib.Resources.fileAsString

// https://adventofcode.com/2026/day/3

data class Position(val x: Int, val y: Int)

class DayThree(private val input: String) {

    private val trees = treeSet()

    private fun treeSet(): Set<Position> {
        val trees = hashSetOf<Position>()
        input.lineSequence().forEachIndexed { y, row ->
            row.forEachIndexed { x, cell ->
                if (cell == '#') {
                    trees.add(Position(x, y))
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
            if (oppositeTree.y < startingTree.y ||
                (oppositeTree.y == startingTree.y &&
                    oppositeTree.x <= startingTree.x)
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
        val dx = oppositeTree.x - startingTree.x
        val dy = oppositeTree.y - startingTree.y
        return kotlin.math.abs(dx) == kotlin.math.abs(dy) &&
            isSquare(startingTree, oppositeTree)
    }

    fun isSquare(
        startingTree: Position,
        oppositeTree: Position
    ): Boolean {
        if (startingTree == oppositeTree) return false

        val midX = (startingTree.x + oppositeTree.x) / 2.0
        val midY = (startingTree.y + oppositeTree.y) / 2.0
        val halfDx = (oppositeTree.x - startingTree.x) / 2.0
        val halfDy = (oppositeTree.y - startingTree.y) / 2.0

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

        return Position(cornerX.toInt(), cornerY.toInt()) in trees &&
            Position(otherX.toInt(), otherY.toInt()) in trees
    }

    private fun countSquares(squareCheck: (Position, Position) -> Boolean): Int {
        // Each square is found once for each of its two diagonals.
        return trees.sumOf { scan(it, squareCheck) } / 2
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
