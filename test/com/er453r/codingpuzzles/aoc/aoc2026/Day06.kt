package com.er453r.codingpuzzles.aoc.aoc2026

import com.er453r.codingpuzzles.aoc.AoCTestBase
import com.er453r.codingpuzzles.utils.ints
import org.junit.jupiter.api.DisplayName

@DisplayName("AoC 2026 - Day 06")
class Day06 : AoCTestBase<Int>(
    year = 2026,
    day = 6,
    testTarget1 = 6,
    puzzleTarget1 = 215,
    testTarget2 = null,
    puzzleTarget2 = null,
) {
    fun peel(map:Map<Int, Set<Int>>):Map<Int, Set<Int>>{
        val removed = map.filter { it.value.size < 4 }.keys

        val peeled = map.filter { it.key !in removed }.map { it.key to it.value - removed }.toMap()

        return peeled
    }


    override fun part1(input: List<String>): Int {
        val map = input.map { it.replace("-", " ").ints() }.associate { it.first() to it.drop(1).toSet() }
        var copy = map.toMutableMap()

        map.forEach { (i, ints) ->
            ints.forEach { int -> copy[int] = copy.getOrDefault(int, setOf()) + i }
        }

        var peeled:Map<Int, Set<Int>> = copy

        while (peeled.size != 1)
            peeled = peel(peeled)

        return peeled.keys.first()
    }

    override fun part2(input: List<String>): Int {
        return 0
    }
}
