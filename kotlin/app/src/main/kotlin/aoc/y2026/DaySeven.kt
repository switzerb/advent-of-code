package aoc.y2026

import aoc.lib.Resources.fileAsString

// https://adventofcode.com/2026/day/7

typealias Location = String

sealed class Instruction {
    data class At(val x: Int, val y: Int) : Instruction()
    data class Between(val first: Location, val second: Location) : Instruction()
    data class From(
        val dx: Int,
        val dy: Int,
        val reference: Location
    ) : Instruction()
}

class DaySeven(private val input: String) {

    private fun parse(): Map<Location, Instruction> = input
        .lineSequence()
        .filter { it.isNotBlank() }
        .associate { line ->
            val (location, instructions) = line.trim().split(" is ", limit = 2)
            location to getInstruction(instructions)
        }

    private fun getInstruction(instruction: String): Instruction = when {
        instruction.startsWith("at ") -> {
            val (x, y) = instruction.removePrefix("at ").split(",").map { it.toInt() }
            Instruction.At(x, y)
        }
        instruction.startsWith("between ") -> {
            val (first, second) = instruction.removePrefix("between ").split(" and ")
            Instruction.Between(first, second)
        }
        else -> {
            val (offset, reference) = instruction.split(" from ")
            val (dx, dy) = offset.split(",").map { it.toInt() }
            Instruction.From(dx, dy, reference)
        }
    }

    private fun walk(
        location: Location,
        instructions: Map<Location, Instruction>
    ): Pair<Int, Int> {
        val instr = checkNotNull(instructions[location]) {
            "$location instruction not found"
        }
        return when (instr) {
            // Base case: we know the coordinates
            is Instruction.At -> instr.x to instr.y
            is Instruction.From -> {
                // Resolve the dependency before applying this location's offset
                val (x, y) = walk(instr.reference, instructions)
                (x + instr.dx) to (y + instr.dy)
            }
            is Instruction.Between -> {
                // Each call returns coordinates, even if it needs more calls first
                val (firstX, firstY) = walk(instr.first, instructions)
                val (secondX, secondY) = walk(instr.second, instructions)
                (firstX + secondX) / 2 to (firstY + secondY) / 2
            }
        }
    }

    fun partOne(): Pair<Int, Int> {
        val instructions = parse()
        return walk("SHOVEL", instructions)
    }

    fun partTwo(): Int = TODO("Part two")
}

fun main() {
    val input = fileAsString("2026/day07_2026.txt")
    val solver = DaySeven(input)
    println("part one: ${solver.partOne()}") // 10044,11358
//    println("part two: ${solver.partTwo()}")
}
