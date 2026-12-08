package com.er453r.codingpuzzles.aoc.aoc2026

import com.er453r.codingpuzzles.aoc.AoCTestBase
import com.er453r.codingpuzzles.utils.ints
import org.junit.jupiter.api.DisplayName

@DisplayName("AoC 2026 - Day 08")
class Day08 : AoCTestBase<String>(
    year = 2026,
    day = 8,
    testTarget1 = "dceacbed",
    puzzleTarget1 = "sjgdckfjgdpsdcsj",
    testTarget2 = "edebcaac",
    puzzleTarget2 = null,
) {
    override fun part1(input: List<String>): String {
        var seed = input.first().split(" ").last()
        val position = input[1].ints().first()
        val length = input[2].ints().first()

        var step = 1

        while(true){
            val part = seed.substring(step - 1, step - 1 + step)
            seed += part.reversed()

            if(seed.length > position + length)
                return seed.substring(position - 1, position - 1 + length)

            step++
        }
    }

    override fun part2(input: List<String>): String {
        val increment = 100000000000000

        return ""
    }
}
