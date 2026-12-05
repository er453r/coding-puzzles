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
    puzzleTarget2 = null,
) {
    fun clicks(sequence: List<String>): Int {
        var value = 0

        for (button in sequence) {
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
                if(value.toString().length == 1)
                    value = 0
                else
                    value = value.toString().dropLast(1).toInt()
            }
            else if(button[1].isDigit()){
                if (value == 0)
                    value = button[1].digitToInt()
                else
                    value = value * 10 + button[1].digitToInt()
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
        return 0
    }
}
