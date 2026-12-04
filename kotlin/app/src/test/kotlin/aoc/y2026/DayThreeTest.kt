package aoc.y2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class DayThreeTest {

    val ex1 = """
        #...#
        .....
        .....
        .....
        #...#
    """.trimIndent()

    val ex2 = """
        .#..#
        .....
        .....
        .#..#
        .....
    """.trimIndent()

    val ex3 = """
        #.###
        .##.#
        ##.##
        .#.#.
        .##.#
    """.trimIndent()

    val ex4 = """
        #..#
        .##.
        .##.
        #..#
    """.trimIndent()

    val ex5 = """
        #.#.#
        .....
        #.#.#
        .....
        #.#.#
    """.trimIndent()

    val ex6 = """
        .#...
        ....#
        .....
        #....
        ...#.
    """.trimIndent()

    val ex7 = """
        ..#..
        .....
        #...#
        .....
        ..#..
    """.trimIndent()

    val ex8 = """
        ..#....
        ....#..
        .#....#
        ...#...
        #....#.
        ..#....
        ....#..
    """.trimIndent()

    val ex9 = """
        #.###
        .##.#
        ##.##
        .#.#.
        .##.#
    """.trimIndent()

    val ex10 = """
        #######
        #######
        #######
        #######
        #######
        #######
        #######
    """.trimIndent()

    @Test
    fun test_p1() {
        assertEquals(1, DayThree(ex1).partOne())
        assertEquals(1, DayThree(ex2).partOne())
        assertEquals(1, DayThree(ex3).partOne())
        assertEquals(2, DayThree(ex4).partOne())
        assertEquals(5, DayThree(ex5).partOne())
    }

    @Test
    fun square_with_half_integer_midpoint() {
        val solver = DayThree("##\n##")
        assertEquals(1, solver.partOne())
        assertEquals(1, solver.partTwo())
    }

    @Test
    fun fractional_corners_are_not_rounded_to_trees() {
        val solver = DayThree("##\n#.")
        assertEquals(0, solver.partOne())
        assertEquals(0, solver.partTwo())
    }

    @Test
    fun test_p2() {
        assertEquals(1, DayThree(ex6).partTwo())
        assertEquals(1, DayThree(ex7).partTwo())
        assertEquals(6, DayThree(ex8).partTwo())
        assertEquals(5, DayThree(ex9).partTwo())
        assertEquals(196, DayThree(ex10).partTwo())
    }
}
