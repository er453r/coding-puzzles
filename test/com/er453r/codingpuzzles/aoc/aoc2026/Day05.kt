package com.er453r.codingpuzzles.aoc.aoc2026

import com.er453r.codingpuzzles.aoc.AoCTestBase
import com.er453r.codingpuzzles.utils.Impossible
import org.junit.jupiter.api.DisplayName

@DisplayName("AoC 2026 - Day 05")
class Day05 : AoCTestBase<Int>(
    year = 2026,
    day = 5,
    testTarget1 = 4268,
    puzzleTarget1 = 27797,
    testTarget2 = 35332647,
    puzzleTarget2 = 37974037,
) {
    fun clicks(sequence: List<String>, startingValue: Int = 0): Int {
        var value = startingValue

        for (button in sequence) {
            @Suppress("ControlFlowWithEmptyBody")
            if (button[1] == '*') {
                val digit = button[2].digitToInt()

                value *= digit
            }
            else if (button[1] == '/') {
                val digit = button[2].digitToInt()

                value /= digit
            }
            else if (button[2] == '-') {
                val digit1 = button[1]
                val digit2 = button[4]

                value = value.toString().replace(digit1, digit2).toInt()
            }
            else if (button == "[oct]") {
                value = value.toString(8).toInt()
            }
            else if (button == "[bksp]") {
                value = if(value.toString().length == 1)
                    0
                else
                    value.toString().dropLast(1).toInt()
            }
            else if(button[1].isDigit()){
                value = if (value == 0)
                    button[1].digitToInt()
                else
                    value * 10 + button[1].digitToInt()
            }
            else if(button == "NOOP")
                // noop
            else
                throw Impossible()
        }

        return value
    }

    override fun part1(input: List<String>): Int {
        val buttons = input.first().split(" ") + "NOOP"

        val queue = mutableListOf<List<String>>()

        queue.addAll( buttons.map { listOf(it) })

        val numbers = mutableSetOf<Int>()

        while(queue.isNotEmpty()) {
            val sequence = queue.removeLast()

            if (sequence.size == 3)
                numbers.add(clicks(sequence))
            else
                queue.addAll(buttons.map { sequence + it })
        }

        return numbers.sum()
    }

    override fun part2(input: List<String>): Int {
        val buttons = input.first().split(" ") + "NOOP"

        val queue = mutableListOf(0)

        val numbers = mutableSetOf<Int>()

        while(queue.isNotEmpty()) {
            val number = queue.removeLast()

            buttons.forEach { button ->
                val value = clicks(listOf(button), number)

                if(value !in numbers && value < 10000){
                    numbers.add(value)
                    queue.add(value)
                }
            }
        }

        return numbers.sum()
    }
}
