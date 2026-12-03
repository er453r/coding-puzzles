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
    testTarget2 = 6,
    puzzleTarget2 = 2730,
) {
    fun findRectangles(vertices: Set<Vector2d>, secondVertexCondition: (Vector2d, Vector2d) -> Boolean): Int {
        var possibleRectangles = vertices.map { listOf(it) }.toList()

        // add a second vertex
        possibleRectangles = possibleRectangles.flatMap { rectangle ->
            vertices.filter { secondVertexCondition(rectangle[0], it) }.map { rectangle + it }
        }

        // check if other vertices exist
        return possibleRectangles.map {
            val dx = it[1].x - it[0].x
            val dy = it[1].y - it[0].y
            val vert3 = Vector2d(it[1].x - dy, it[1].y + dx)
            val vert4 = Vector2d(it[0].x - dy, it[0].y + dx)

            it + vert3 + vert4
        }.filter { it[2] in vertices && it[3] in vertices }
            .map { it.toSet() }.toSet().size
    }

    override fun part1(input: List<String>): Int {
        val grid = Grid(input.map { it.toCharArray().toList() })
        val vertices = grid.data.flatten().filter { it.value == '#' }.map { it.position }.toSet()

        return findRectangles(vertices) { i, j -> i.y == j.y && j.x > i.x }
    }

    override fun part2(input: List<String>): Int {
        val grid = Grid(input.map { it.toCharArray().toList() })
        val vertices = grid.data.flatten().filter { it.value == '#' }.map { it.position }.toSet()

        return findRectangles(vertices) { i, j -> i != j }
    }
}
