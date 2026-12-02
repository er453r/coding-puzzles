package com.er453r.codingpuzzles.aoc.aoc2026

import com.er453r.codingpuzzles.aoc.AoCTestBase
import org.junit.jupiter.api.DisplayName

@DisplayName("AoC 2026 - Day 02")
class Day02 : AoCTestBase<Int>(
    year = 2026,
    day = 2,
    testTarget1 = 21,
    puzzleTarget1 = 3585,
    testTarget2 = 33,
    puzzleTarget2 = 5977,
) {
    val pattern = "roygbv"

    fun distance(instructions:List<Int>):Int{
        var steps = 0
        var position = 0

        instructions.forEach {
            if (it == position)
                steps += pattern.length
            else if (it > position)
                steps += it - position
            else
                steps += it + pattern.length - position

            position = it
        }

        return steps
    }

    override fun part1(input: List<String>): Int {
        val instructions = input.first().map { pattern.indexOf(it) }

        return distance(instructions)
    }

    override fun part2(input: List<String>): Int {
        val instructions = input.first().map { pattern.indexOf(it) }.toMutableList()

        var position = 0

        val sorted = mutableListOf<Int>()

        while(instructions.isNotEmpty()){
            val desired = (0.. pattern.length).map { (position - it + pattern.length) % pattern.length }

            val next = desired.first { it in instructions }

            sorted.add(next)

            position = next
            val indexToRemove = instructions.indexOfFirst { it == next }
            instructions.removeAt(indexToRemove)
        }

        return distance(sorted)
    }
}
