package aoc.y2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class DayTwoTest {


    @Test
    fun test_p1() {
        assertEquals(16, DayTwo("obbvb").partOne())
        assertEquals(11, DayTwo("roygbv").partOne())
        assertEquals(30, DayTwo("vbgyor").partOne())
        assertEquals(35, DayTwo("vvvvvv").partOne())
    }

}