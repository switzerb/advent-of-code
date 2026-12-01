package aoc.y2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class DayOneTest {

    val input = """
    57
    57
    55
    57
    76
    78
    57
    45
    43
    78
    43
    76
    43
    78
    57
    45
    57
    76
    43
    43
    76
    """.trimIndent()

    val solver = DayOne(input)

    @Test
    fun test_p1() {
        assertEquals(186276, solver.partOne())
    }

    @Test
    fun test_p2() {
        assertEquals(193050, solver.partTwo())
    }

}
