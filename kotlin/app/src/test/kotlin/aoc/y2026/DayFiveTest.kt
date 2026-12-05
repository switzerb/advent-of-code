package aoc.y2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class DayFiveTest {

    val ex1 = """
        [9] [*9] [/2] [1->9] [oct] [bksp]
    """.trimIndent()

    @Test
    fun test_p1() {
        assertEquals(4268, DayFive(ex1).partOne())
    }

    @Test
    fun test_p2() {
        assertEquals(35332647, DayFive(ex1).partTwo())
    }
}
