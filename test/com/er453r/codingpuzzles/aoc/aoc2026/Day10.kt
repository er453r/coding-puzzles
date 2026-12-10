package com.er453r.codingpuzzles.aoc.aoc2026

import com.er453r.codingpuzzles.aoc.AoCTestBase
import com.er453r.codingpuzzles.utils.Grid
import com.er453r.codingpuzzles.utils.aStar
import com.er453r.codingpuzzles.utils.product
import com.er453r.codingpuzzles.utils.split
import org.junit.jupiter.api.DisplayName

@DisplayName("AoC 2026 - Day 10")
class Day10 : AoCTestBase<Long>(
    year = 2026,
    day = 10,
    testTarget1 = 48384,
    puzzleTarget1 = 42378592256,
    testTarget2 = null,
    puzzleTarget2 = null,
) {
    override fun part1(input: List<String>): Long {
        val regions = input.split()

        return regions.map { region ->
            val grid = Grid(region.map { it.toCharArray().toList() })

            val robots = grid.data.flatten().filter { it.value == '@' }

            robots.sumOf { robot ->
                val path = aStar(
                    start = robot,
                    isEndNode = { it.value == 'S' },
                    neighbours = {
                        it.neighbours().filter { it.value != '#' }
                    })

                path.second.toLong()
            }
        }.product()
    }

    override fun part2(input: List<String>): Long {
        return 0
    }
}
