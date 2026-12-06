    package aoc.y2026

import aoc.lib.Resources.fileAsString

// https://adventofcode.com/2026/day/6

    data class LightsLayout(
        val firstCorner: Int,
        val adjacentCorner: Int,
        val distances: Map<Int, Int>,
        val adjacentDistances: Map<Int, Int>,
        val width: Int,
        val height: Int
    ) {
        fun offset(id: Int): Pair<Int, Int> {
            val d1 = distances.getValue(id)
            val d2 = adjacentDistances.getValue(id)
            val x = (d1 - d2 + width - 1) / 2
            val y = d1 - x
            return (x - (width - 1) / 2) to (y - (height - 1) / 2)
        }

        companion object {
            fun from(grid: DaySix): LightsLayout {
                val corners = grid.findCorners()
                val firstCorner = corners.first()
                val distances = grid.findDistances(firstCorner)
                val otherCorners = (corners - firstCorner)
                    .sortedBy { distances.getValue(it) }

                val adjacentCorner = otherCorners[0]
                return LightsLayout(
                    firstCorner = firstCorner,
                    adjacentCorner = adjacentCorner,
                    distances = distances,
                    adjacentDistances = grid.findDistances(adjacentCorner),
                    width = distances.getValue(adjacentCorner) + 1,
                    height = distances.getValue(otherCorners[1]) + 1
                )
            }
        }
    }

    // list of lambdas to check any possible orientation for a single coordinate
    val orientations: List<(Pair<Int, Int>) -> Pair<Int, Int>> = listOf(
        { (x, y) -> x to y },
        { (x, y) -> -x to y },
        { (x, y) -> x to -y },
        { (x, y) -> -x to -y },
        { (x, y) -> y to x },
        { (x, y) -> -y to x },
        { (x, y) -> y to -x },
        { (x, y) -> -y to -x }
    )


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

    private val distanceLookup = mutableMapOf<Int, Map<Int, Int>>()

    fun findDistances(start: Int): Map<Int, Int> = distanceLookup.getOrPut(start) {
        val distances = mutableMapOf(start to 0)
        val queue = ArrayDeque<Int>()
        queue.addLast(start)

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
        distances.toMap()
    }
    
    val layout: LightsLayout by lazy {
        LightsLayout.from(this)
    }

    fun partOne(): Int {
        val targetDistance = (layout.width - 1) / 2 + (layout.height - 1) / 2
        return lightGrid.keys.single { id ->
            layout.distances.getValue(id) == targetDistance &&
                layout.adjacentDistances.getValue(id) == targetDistance
        }
    }

    fun partTwo(target: Int, givens: Map<Int, Pair<Int, Int>>): Pair<Int, Int> {
        val anchorOffsets = givens.keys.associateWith { layout.offset(it) } // the offset from the center, which we have from part one
        val targetOffset = layout.offset(target) // offset of our target (i.e. 7 or 2026

        val firstAnchor = givens.keys.first() // 1
        val (givenX, givenY) = givens.getValue(firstAnchor)

        val positions = orientations.mapNotNull { orient ->
            val (anchorX, anchorY) = orient(anchorOffsets.getValue(firstAnchor))
            val centerX = givenX - anchorX
            val centerY = givenY - anchorY

            val matches = givens.all { (id, position) ->
                val (x, y) = orient(anchorOffsets.getValue(id))
                (x + centerX to y + centerY) == position
            }
            if (matches) {
                val (x, y) = orient(targetOffset)
                (x + centerX) to (y + centerY)
            } else {
                null
            }
        }.toSet()

        println(positions)

        check(positions.isNotEmpty()) { "No orientation matches the given positions" }
        check(positions.size == 1) {
            "Ambiguous position for light $target: $positions"
        }
        return positions.single()
    }
}

fun main() {
    val input = fileAsString("2026/day06_2026.txt")
    val givens = mapOf(
        1 to (47 to 30),
        2 to (29 to 59),
        3 to (56 to 35),
    )

    val solver = DaySix(input)

    println("part one: ${solver.partOne()}")
    println("part two: ${solver.partTwo(2026, givens)}")
}
