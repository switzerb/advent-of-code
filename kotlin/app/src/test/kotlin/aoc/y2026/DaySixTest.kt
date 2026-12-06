package aoc.y2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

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
    fun test_p2() {
        assertEquals(0, DaySix(ex1).partTwo())
    }
}
