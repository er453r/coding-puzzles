package com.er453r.codingpuzzles.aoc.aoc2026

import com.er453r.codingpuzzles.aoc.AoCTestBase
import com.er453r.codingpuzzles.utils.Grid
import com.er453r.codingpuzzles.utils.Vector2d
import com.er453r.codingpuzzles.utils.print
import com.er453r.codingpuzzles.utils.toString
import org.junit.jupiter.api.DisplayName
import kotlin.collections.forEach

@DisplayName("AoC 2026 - Day 09")
class Day09 : AoCTestBase<Long>(
    year = 2026,
    day = 9,
    testTarget1 = 1853455,
    puzzleTarget1 = 7917554176,
    testTarget2 = 2663193,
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

            if(found == 0) // nothing else can be found
                break
        }

        return grid.data.flatten().filter { it.value !in setOf('.', '#') }.sumOf {
            val factor  = 1L + it.position.y + 1000L * it.position.x

            map[it.value]!!.time * factor
        }
    }

    override fun part2(input: List<String>): Long {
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

            if(found == 0) // nothing else can be found
                break
        }

        fun loop(position: Vector2d, cameFrom: Vector2d, end: Vector2d, state:String, start: Boolean = false): String? {
            if(position == end && !start)
                return state

            val temp = Grid(state.lines().map { it.toCharArray().toList() })

            var cell = temp[position]
            var cameFrom_ = cameFrom

            while(cell.value !in setOf('.', '#') ){
                val next = map[cell.value]!!.connectors - cameFrom_

                cell = temp[cell.position + next.first()]
                cameFrom_ = next.first().negative()
            }

            return cell.neighbours().filter { it.position != cell.position + cameFrom_ }.firstNotNullOfOrNull {
                val connectorToNeighbour = it.position - cell.position
                val neighbourConnector = cell.position - it.position

                if(it.value == '.' || (it.value != '#' && map[it.value]!!.connectors.contains(neighbourConnector))) {
                    val type = map.values.first { it.connectors == setOf(connectorToNeighbour, cameFrom_) }
                    val next = cell.position + connectorToNeighbour
                    cell.value = type.char

                    loop(next, neighbourConnector, end, temp.toString { grid[it].value },)
                }
                else
                    null
            }
        }

        val start = grid.data.flatten().first { it.value !in setOf('.', '#') }

        val result = loop(
            start.position,
            map[start.value]!!.connectors.first(),
            start.position,
            grid.toString { grid[it].value },
            true,
        )

        val finalGrid = Grid(result!!.lines().map { it.toCharArray().toList() })

        return finalGrid.data.flatten().filter { it.value !in setOf('.', '#') }.sumOf {
            val factor  = 1L + it.position.y + 1000L * it.position.x

            map[it.value]!!.time * factor
        }
    }
}
