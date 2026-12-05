package aoc.y2026

// https://adventofcode.com/2026/day/5

const val INITIAL = 0

private const val MAX_DISPLAY = 9999
private const val MAX_PRESSES = 3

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
        override fun apply(current: Int): Int = current / 10
    }
}

class DayFive(input: String) {

    private fun parseButton(token: String): Button {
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

    private fun buttonSequences(buttons: List<Button>): List<List<Button>> {
        val result = mutableListOf<List<Button>>(emptyList())
        var sequences = listOf<List<Button>>(emptyList())

        repeat(MAX_PRESSES) {
            sequences = sequences.flatMap { sequence ->
                buttons.map { button -> sequence + button }
            }
            result.addAll(sequences)
        }

        return result
    }

    private fun pressButtons(buttons: List<Button>): Int {
        return buttons.fold(INITIAL) { acc, button ->
            button.apply(acc)
        }
    }

    private val buttons = input
        .trim()
        .split(Regex("\\s+"))
        .map { parseButton(it) }

    fun partOne(): Int = buttonSequences(buttons)
        .map { pressButtons(it) }
        .toSet()
        .sum()

    fun partTwo(): Int {
        val discovered = mutableSetOf(INITIAL)
        val queue = ArrayDeque<Int>()
        queue.addLast(INITIAL)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (button in buttons) {
                val result = button.apply(current)
                if (result <= MAX_DISPLAY && discovered.add(result)) {
                    queue.addLast(result)
                }
            }
        }

        return discovered.sum()
    }
}

fun main() {
    val solver = DayFive(BUTTONS)
    println("part one: ${solver.partOne()}") // part one: 26904
    println("part two: ${solver.partTwo()}") // part two: 43594368
}
