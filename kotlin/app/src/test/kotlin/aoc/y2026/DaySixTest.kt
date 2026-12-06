package aoc.y2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import kotlin.math.*

class DaySixTest {

    val ex1 = """
        7-8
        6-9,8
        1-4,6
        5-7,6,2
        9-2,4
        3-1
        8-3
    """.trimIndent()

    @Test
    fun test_parser() {
        val expected = mapOf(
            1 to setOf(3, 4, 6),
            2 to setOf(5, 9),
            3 to setOf(1, 8),
            4 to setOf(1, 9),
            5 to setOf(2, 6, 7),
            6 to setOf(1, 5, 8, 9),
            7 to setOf(5, 8),
            8 to setOf(3, 6, 7),
            9 to setOf(2, 4, 6)
        )

        assertEquals(expected, DaySix(ex1).lightGrid)
    }

    @Test
    fun test_findDistances() {
        val expected = mapOf(
            1 to 3,
            2 to 2,
            3 to 2,
            4 to 4,
            5 to 1,
            6 to 2,
            7 to 0,
            8 to 1,
            9 to 3
        )

        assertEquals(expected, DaySix(ex1).findDistances(7))
    }

    @Test
    fun test_p1() {
        assertEquals(6, DaySix(ex1).partOne())
    }

    @Test
    fun test_offsets() {
        val layout = DaySix(ex1).layout
        assertEquals(0 to 0, layout.offset(6))
        assertEquals(-1 to -1, layout.offset(layout.firstCorner))
        assertEquals(1 to -1, layout.offset(layout.adjacentCorner))

        val offsets = (1..9).associateWith { layout.offset(it) }
        assertEquals(9, offsets.values.toSet().size)
        DaySix(ex1).lightGrid.forEach { (id, neighbors) ->
            val (x, y) = offsets.getValue(id)
            neighbors.forEach { neighbor ->
                val (nx, ny) = offsets.getValue(neighbor)
                assertEquals(1, abs(x - nx) + abs(y - ny))
            }
        }
    }

    @Test
    fun test_p2() {
        val givens = mapOf(
            1 to (11 to 20),
            2 to (10 to 22),
            3 to (12 to 20),
        )
        assertEquals((12 to 22), DaySix(ex1).partTwo(7, givens))
    }

    @Test
    fun test_p2_multiple_orientations_same_target() {
        assertEquals(10 to 20, DaySix(ex1).partTwo(6, mapOf(6 to (10 to 20))))
    }

    @Test
    fun test_p2_ambiguous_target() {
        assertThrows(IllegalStateException::class.java) {
            DaySix(ex1).partTwo(7, mapOf(6 to (10 to 20)))
        }
    }

    @Test
    fun test_p2_inconsistent_givens() {
        assertThrows(IllegalStateException::class.java) {
            DaySix(ex1).partTwo(7, mapOf(1 to (0 to 0), 3 to (10 to 10)))
        }
    }
}
