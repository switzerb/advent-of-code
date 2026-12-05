package aoc.y2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class DayFourTest {

    val ex1 = """
        rgbrgbrgbr
        ?rv
        o??v???y
        ??bg?v??
        ??b?????
        ???
    """.trimIndent()

    val ex2 = """
        rro??
        ?g
        ?g???
        ??r?????
        ??g?
        ??
        yy?v?o
        ???v
        b?g??
        ?y??v?or
        ????r?o
        ??
        ?????
        ?r??v?r
    """.trimIndent()

    val solver = DayFour(ex1)

    @Test
    fun test_p1() {
        assertEquals(3, solver.shortest("rgbrgbrgbr"))
        assertEquals(2, solver.shortest("?rv"))
        assertEquals(5, solver.shortest("o??v???y"))
        assertEquals(4, solver.shortest("??bg?v??"))
        assertEquals(1, solver.shortest("??b?????"))
        assertEquals(1, solver.shortest("???"))
    }

    @Test
    fun test_p2() {
        assertEquals(16, DayFour(ex1).partOne())
    }

    @Test
    fun test_p3() {
        assertEquals(16, DayFour(ex2).partTwo())
    }
}
