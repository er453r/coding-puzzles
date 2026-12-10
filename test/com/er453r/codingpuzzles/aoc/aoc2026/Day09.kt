package com.er453r.codingpuzzles.aoc.aoc2026

import com.er453r.codingpuzzles.aoc.AoCTestBase
import com.er453r.codingpuzzles.utils.*
import org.junit.jupiter.api.DisplayName

@DisplayName("AoC 2026 - Day 09")
class Day09 : AoCTestBase<Long>(
    year = 2026,
    day = 9,
    testTarget1 = 1853455,
    puzzleTarget1 = 7917554176,
    testTarget2 = 2663193,
    puzzleTarget2 = 8650695882,
) {
    data class Shape(val char: Char, val time: Int, val connectors: Set<Vector2d>)

    val map = mapOf(
        '|' to Shape('|', 2, setOf(Vector2d.UP, Vector2d.DOWN)),
        '-' to Shape('-', 3, setOf(Vector2d.LEFT, Vector2d.RIGHT)),
        'F' to Shape('F', 5, setOf(Vector2d.DOWN, Vector2d.RIGHT)),
        '7' to Shape('7', 7, setOf(Vector2d.DOWN, Vector2d.LEFT)),
        'L' to Shape('L', 11, setOf(Vector2d.UP, Vector2d.RIGHT)),
        'J' to Shape('J', 13, setOf(Vector2d.UP, Vector2d.LEFT)),
    )

    fun shape(cell: GridCell<Char>, extended: Boolean = false): Shape? {
        val existingConnectors = cell.neighbours().filter { it.value !in setOf('.', '#') }.mapNotNull { neighbour ->
            val neighbourDirection = neighbour.position - cell.position
            val neighbourConnector = cell.position - neighbour.position

            if (neighbourConnector in map[neighbour.value]!!.connectors)
                neighbourDirection
            else
                null
        }.toSet()

        if (existingConnectors.size == 2) // we NEED to use them
            return map.values.first { it.connectors == existingConnectors }

        val possibleConnectors = cell.neighbours().filter { it.value in setOf('.') }.map { neighbour ->
            neighbour.position - cell.position
        }.toSet()

        val deadDirections = Vector2d.DIRECTIONS - existingConnectors - possibleConnectors

        // if there are 2 dead directions, we NEED to use the other two
        if (deadDirections.size == 2) // we NEED to use them
            return map.values.first { it.connectors == Vector2d.DIRECTIONS - deadDirections }

        if(!extended)
            return null

        val freeCells = possibleConnectors.map { cell.position + it }

        if(existingConnectors.size == 1 && deadDirections.size == 1 && possibleConnectors.size == 2) {
            var trace = cell.grid[cell.position + existingConnectors.first()]
            var cameFrom = cell.position

            while(trace.value != '.'){
                val cameFromConnector = cameFrom - trace.position
                val otherConnector = map[trace.value]!!.connectors - cameFromConnector

                cameFrom = trace.position
                trace = cell.grid[trace.position + otherConnector.first()]
            }

            if(trace.position in freeCells){
                val possible = map.values.firstOrNull { it.connectors == Vector2d.DIRECTIONS - deadDirections - (trace.position - cell.position) }

                if(possible != null){
                    return possible
                }
            }
        }

        return null
    }

    fun fillUnknown(grid:Grid<Char>, extended: Boolean = false){
        while (true) {
            val unknowns = grid.data.flatten().filter { it.value == '.' }
            var found = 0

            unknowns.forEach { unknown ->
                val possibleValue = shape(unknown, extended)

                if (possibleValue != null) {
                    unknown.value = possibleValue.char
                    found++
                }
            }

            if (found == 0) // nothing else can be found
                break
        }
    }
    fun time(grid:Grid<Char>): Long{
        return grid.data.flatten().filter { it.value !in setOf('.', '#') }.sumOf {
            val factor = 1L + it.position.y + 1000L * it.position.x

            map[it.value]!!.time * factor
        }
    }

    override fun part1(input: List<String>): Long {
        val grid = Grid(input.map { it.toCharArray().toList() })

        fillUnknown(grid)

        return time(grid)
    }

    override fun part2(input: List<String>): Long {
        val grid = Grid(input.map { it.toCharArray().toList() })

        fillUnknown(grid, true)

        return time(grid)
    }
}
