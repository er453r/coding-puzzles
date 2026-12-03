package com.er453r.codingpuzzles.aoc.aoc2026

import com.er453r.codingpuzzles.aoc.AoCTestBase
import com.er453r.codingpuzzles.utils.Grid
import com.er453r.codingpuzzles.utils.Vector2d
import org.junit.jupiter.api.DisplayName

@DisplayName("AoC 2026 - Day 03")
class Day03 : AoCTestBase<Int>(
    year = 2026,
    day = 3,
    testTarget1 = 5,
    puzzleTarget1 = 411,
    testTarget2 = null,
    puzzleTarget2 = null,
) {
    override fun part1(input: List<String>): Int {
        val grid = Grid(input.map { it.toCharArray().toList() })
        val vertices = grid.data.flatten().filter { it.value == '#' }.map { it.position }.toSet()

        var possibleRectangles = vertices.map { listOf(it) }.toList()

        possibleRectangles = possibleRectangles.flatMap { rectangle ->
            vertices.filter { it.x > rectangle[0].x && it.y == rectangle[0].y }.map { rectangle + it }
        }.filter { it.size == 2 }

        possibleRectangles = possibleRectangles.flatMap { rectangle ->
            val width = rectangle[1].x - rectangle[0].x

            vertices.filter { it.y == rectangle[0].y + width && it.x == rectangle[0].x }.map { rectangle + it }
        }.filter { it.size == 3 }

        possibleRectangles = possibleRectangles.flatMap { rectangle ->
            vertices.filter { it.x == rectangle[1].x && it.y == rectangle[2].y }.map { rectangle + it }
        }.filter { it.size == 4 }

        return possibleRectangles.size
    }

    override fun part2(input: List<String>): Int {
        return 0
    }
}
