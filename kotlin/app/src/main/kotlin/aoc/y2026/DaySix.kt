    package aoc.y2026

import aoc.lib.Resources.fileAsString

// https://adventofcode.com/2026/day/6

class DaySix(private val input: String) {

    val lightGrid: Map<Int, Set<Int>> = run {
        val neighbors = mutableMapOf<Int, MutableSet<Int>>()

        input.lineSequence()
            .filter { it.isNotBlank() }
            .forEach { line ->
                val (idText, connectionsText) = line.trim().split("-", limit = 2)
                val id = idText.trim().toInt()
                val connected = neighbors.getOrPut(id) { mutableSetOf() }

                connectionsText.split(",").forEach { connection ->
                    val neighbor = connection.trim().toInt()
                    connected.add(neighbor)
                    neighbors.getOrPut(neighbor) { mutableSetOf() }.add(id)
                }
            }

        neighbors.mapValues { (_, connected) -> connected.toSet() }
    }

    fun findCorners(): Set<Int> = lightGrid
        .filterValues { it.size == 2 }
        .keys

    fun findDistances(corner: Int): Map<Int, Int> {
        val distances = mutableMapOf(corner to 0)
        val queue = ArrayDeque<Int>()
        queue.addLast(corner)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            val distance = distances.getValue(current)

            lightGrid.getValue(current).forEach { neighbor ->
                if (neighbor !in distances) {
                    distances[neighbor] = distance + 1
                    queue.addLast(neighbor)
                }
            }
        }
        return distances
    }
    
    fun partOne(): Int {
        val corners = findCorners()
        val firstCorner = corners.first()
        val distances = findDistances(firstCorner)
        val otherCorners = (corners - firstCorner)
            .sortedBy { distances.getValue(it) }

        val width = distances.getValue(otherCorners[0]) + 1
        val height = distances.getValue(otherCorners[1]) + 1

        val targetDistance = (width - 1) / 2 + (height - 1) / 2

        val adjacentDistances = findDistances(otherCorners[0])

        return lightGrid.keys.single { id ->
            distances.getValue(id) == targetDistance &&
                adjacentDistances.getValue(id) == targetDistance
        }
    }

    fun partTwo(): Int = TODO()
}

fun main() {
    val input = fileAsString("2026/day06_2026.txt")
    val solver = DaySix(input)
    println("part one: ${solver.partOne()}")
//    println("part two: ${solver.partTwo()}")
}
