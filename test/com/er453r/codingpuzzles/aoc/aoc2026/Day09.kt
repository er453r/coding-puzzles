package com.er453r.codingpuzzles.aoc.aoc2026

import com.er453r.codingpuzzles.aoc.AoCTestBase
import com.er453r.codingpuzzles.utils.Grid
import com.er453r.codingpuzzles.utils.Vector2d
import org.junit.jupiter.api.DisplayName
import kotlin.collections.forEach

@DisplayName("AoC 2026 - Day 09")
class Day09 : AoCTestBase<Long>(
    year = 2026,
    day = 9,
    testTarget1 = 1853455,
    puzzleTarget1 = 7917554176,
    testTarget2 = null,
    puzzleTarget2 = null,
) {
    data class Shape(val char: Char, val time: Int, val connectors:Set<Vector2d>)

    val map = mapOf(
        '|' to Shape('|', 2, setOf(Vector2d.UP, Vector2d.DOWN)),
        '-' to Shape('-', 3, setOf(Vector2d.LEFT, Vector2d.RIGHT)),
        'F' to Shape('F', 5, setOf(Vector2d.DOWN, Vector2d.RIGHT)),
        '7' to Shape('7', 7, setOf(Vector2d.DOWN, Vector2d.LEFT)),
        'L' to Shape('L', 11, setOf(Vector2d.UP, Vector2d.RIGHT)),
        'J' to Shape('J', 13, setOf(Vector2d.UP, Vector2d.LEFT)),
    )

    override fun part1(input: List<String>): Long {
        val grid = Grid(input.map { it.toCharArray().toList() })

        while(true){
            val unknowns = grid.data.flatten().filter { it.value == '.' }
            var found = 0

            unknowns.forEach { unknown ->
                // find possible connectors
                val connectors = unknown.neighbours().filter { it.value !in setOf('.', '#') }.mapNotNull { neighbour ->
                    val neighbourDirection = neighbour.position - unknown.position
                    val neighbourConnector = unknown.position - neighbour.position

                    if(neighbourConnector in map[neighbour.value]!!.connectors)
                        neighbourDirection
                    else
                        null
                }.toSet()

                // find impossible connectors
                val impossible = Vector2d.DIRECTIONS.toMutableSet()
                val possible = unknown.neighbours().filter { it.value !in setOf('#') }.mapNotNull { neighbour ->
                    val neighbourDirection = neighbour.position - unknown.position
                    val neighbourConnector = unknown.position - neighbour.position

                    if(neighbour.value == '.' || neighbourConnector in map[neighbour.value]!!.connectors)
                        neighbourDirection
                    else
                        null
                }.toSet()
                impossible.removeAll(possible)

                if(connectors.size == 2){
                    unknown.value = map.values.first { it.connectors == connectors }.char

                    found++
                }
                else if(impossible.size == 2){
                    unknown.value = map.values.first { it.connectors == Vector2d.DIRECTIONS - impossible }.char

                    found++
                }
            }

            println("Found $found")

            if(found == 0) // nothing else can be found
                break
        }

        return grid.data.flatten().filter { it.value !in setOf('.', '#') }.sumOf {
            val factor  = 1L + it.position.y + 1000L * it.position.x

            map[it.value]!!.time * factor
        }
    }

    override fun part2(input: List<String>): Long {
        return 0
    }
}
