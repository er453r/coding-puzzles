package com.er453r.codingpuzzles.aoc.aoc2026

import com.er453r.codingpuzzles.aoc.AoCTestBase
import com.er453r.codingpuzzles.utils.product
import org.junit.jupiter.api.DisplayName
import kotlin.math.absoluteValue

@DisplayName("AoC 2026 - Day 01")
class Day01 : AoCTestBase<Int>(
    year = 2026,
    day = 1,
    testTarget1 = 186276,
    puzzleTarget1 = 39288496,
    testTarget2 = 193050,
    puzzleTarget2 = 102181716,
) {
    override fun part1(input: List<String>): Int {
        return input.map { it.toInt() }
            .groupBy { it }
            .values.sortedByDescending { it.size }
            .take(3).map { it.first() }.product()
    }

    override fun part2(input: List<String>): Int {
        return input.map { it.toInt() }
            .groupBy { it }
            .values.sortedBy { it.size }
            .take(3).map { it.first() }.product()
    }
}
