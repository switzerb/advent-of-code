package aoc.y2026

import aoc.lib.Resources.fileAsString

// https://adventofcode.com/2026/day/5

const val INITIAL = 0;

const val BUTTONS = "[5] [*7] [*6] [1->9] [oct] [bksp] [9] [/2] [0->8]"

sealed class Button {
    abstract fun apply(current: Int): Int

    data class Append(val value: Int) : Button() {
        override fun apply(current: Int): Int = (current.toString() + value.toString()).toInt()
    }

    data class Multiply(val value: Int) : Button() {
        override fun apply(current: Int): Int = current * value
    }

    data class Divide(val value: Int) : Button() {
        override fun apply(current: Int): Int = current / value
    }

    data class Replace(val from: Int, val to: Int) : Button() {
        override fun apply(current: Int): Int =
            current.toString().replace(from.toString(), to.toString()).toInt()
    }

    object Octal : Button() {
        override fun apply(current: Int): Int = current.toString(8).toInt()
    }

    object Remove : Button() {
        override fun apply(current: Int): Int = if (current < 10) 0 else current / 10
    }
}

class DayFive(private val input: String) {

    fun parseButton(token: String): Button {
        val text = token.removeSurrounding("[", "]")

        return when {
            text == "oct" -> Button.Octal
            text == "bksp" -> Button.Remove
            "->" in text -> {
                val (from, to) = text.split("->")
                Button.Replace(from.toInt(), to.toInt())
            }
            text.startsWith("*") -> Button.Multiply(text.drop(1).toInt())
            text.startsWith("/") -> Button.Divide(text.drop(1).toInt())
            else -> Button.Append(text.toInt())
        }
    }

    fun buttonSequences(buttons: List<Button>, maxPresses: Int): List<List<Button>> {
        val result = mutableListOf<List<Button>>(emptyList())
        var sequences = listOf<List<Button>>(emptyList())

        repeat(maxPresses) {
            sequences = sequences.flatMap { sequence ->
                buttons.map { button -> sequence + button }
            }
            result.addAll(sequences)
        }

        return result
    }

    fun pressButtons(buttons: List<Button>): Int {
        return buttons.fold(INITIAL) { acc, button ->
            button.apply(acc)
        }
    }

    val buttons = input
        .trim()
        .split(" ")
        .map { parseButton(it) }

    fun partOne(): Int {
        var distinct = mutableSetOf<Int>()
        val sequences = buttonSequences(buttons, 3)
        sequences.map { sequence ->
            distinct.add(pressButtons(sequence))
        }
        return distinct.sum()
    }

    fun partTwo(): Int {
        val discovered = mutableSetOf(INITIAL)
        val queue = ArrayDeque<Int>()
        queue.addLast(INITIAL)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (button in buttons) {
                val result = button.apply(current)
                if (result <= 9999 && discovered.add(result)) {
                    queue.addLast(result)
                }
            }
        }

        return discovered.sum()
    }
}

fun main() {
    val solver = DayFive(BUTTONS)
    println("part one: ${solver.partOne()}")
    println("part two: ${solver.partTwo()}")
}
