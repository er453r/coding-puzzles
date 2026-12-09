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
    puzzleTarget2 = null,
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

    fun possibleShapes(cell: GridCell<Char>): List<Shape> {
        val existingConnectors = cell.neighbours().filter { it.value !in setOf('.', '#') }.mapNotNull { neighbour ->
            val neighbourDirection = neighbour.position - cell.position
            val neighbourConnector = cell.position - neighbour.position

            if (neighbourConnector in map[neighbour.value]!!.connectors)
                neighbourDirection
            else
                null
        }.toSet()

        if (existingConnectors.size > 3)
            throw Impossible()
        else if (existingConnectors.size == 2) // we NEED to use them
            return map.values.filter { it.connectors == existingConnectors }
        else {
            val possibleConnectors = cell.neighbours().filter { it.value in setOf('.') }.map { neighbour ->
                neighbour.position - cell.position
            }.toSet()

            return if (existingConnectors.size == 1 && possibleConnectors.isNotEmpty()) {
                possibleConnectors.map { existingConnectors + it }.map { connectors ->
                    map.values.first { it.connectors == connectors }
                }
            } else
                map.values.filter { possibleConnectors.containsAll(it.connectors) }
        }
    }

    fun fillUnknown(grid:Grid<Char>){
        while (true) {
            val unknowns = grid.data.flatten().filter { it.value == '.' }
            var found = 0

            unknowns.forEach { unknown ->
                val possibleValue = possibleShapes(unknown)

                if (possibleValue.size == 1) {
                    unknown.value = possibleValue.first().char
                    found++
                }
            }

            if (found == 0) // nothing else can be found
                break
        }
    }

    data class QueueItem(
        val position: Vector2d,
        val cameFrom: Vector2d,
        val state: String,
        val start: Boolean = false
    )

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

        fillUnknown(grid)

        val start = grid.data.flatten().first { it.value !in setOf('.', '#') }

        val queue = mutableListOf(
            QueueItem(
                start.position,
                map[start.value]!!.connectors.first(),
                grid.toString { grid[it].value },
                true
            )
        )

        var result = ""

        main@ while (queue.isNotEmpty()) {
            val item = queue.removeFirst()
            val temp = Grid(item.state.lines().map { it.toCharArray().toList() })
            var cell = temp[item.position]
            var cameFrom = item.cameFrom

            while (cell.value != '.') {
                if (cell.position == start.position && !item.start)
                    if (temp.data.flatten().count { it.value == '.' } == 0) {
                        result = item.state
                        break@main
                    } else // this means we found a loop
                        continue@main

                val next = map[cell.value]!!.connectors - cameFrom

                cell = temp[cell.position + next.first()]
                cameFrom = next.first().negative()
            }

            // now we are on an empty space
            possibleShapes(cell).forEach { shape ->
                cell.value = shape.char
                val nextConnector = (map[cell.value]!!.connectors - cameFrom).first()

                queue.add(
                    QueueItem(
                        cell.position + nextConnector,
                        nextConnector.negative(),
                        temp.toString { temp[it].value },
                    )
                )
            }
        }

        val finalGrid = Grid(result.lines().map { it.toCharArray().toList() })

        return time(finalGrid)
    }
}
