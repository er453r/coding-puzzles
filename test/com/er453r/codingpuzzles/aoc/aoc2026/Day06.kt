package com.er453r.codingpuzzles.aoc.aoc2026

import com.er453r.codingpuzzles.aoc.AoCTestBase
import com.er453r.codingpuzzles.utils.*
import org.junit.jupiter.api.DisplayName
import kotlin.math.sqrt

@DisplayName("AoC 2026 - Day 06")
class Day06 : AoCTestBase<Int>(
    year = 2026,
    day = 6,
    testTarget1 = 6,
    puzzleTarget1 = 215,
    testTarget2 = 1222,
    puzzleTarget2 = 3752,
) {
    fun clear(map: Map<Int, Set<Int>>): Map<Int, Set<Int>> {
        return map.map { it.key to it.value.intersect(map.keys) }.toMap()
    }

    fun findGrid(input: List<String>): Grid<Int> {
        val temp = input.map { it.replace("-", " ").ints() }.associate { it.first() to it.drop(1).toSet() }
        val map = temp.toMutableMap()

        temp.forEach { (i, ints) ->
            ints.forEach { int -> map[int] = map.getOrDefault(int, setOf()) + i }
        }

        val side = sqrt(map.size.toDouble()).toInt()
        println("Map size ${map.size} - $side x $side")

        val grid = Grid(List(side) { List(side) { 0 } })

        val corner = map.keys.first { map[it]!!.size == 2 }

        grid.get(0, 0).value = corner
        grid.get(1, 0).value = map[corner]!!.first()
        grid.get(0, 1).value = map[corner]!!.last()

        val foundPositions = mutableSetOf(
            grid.get(0, 0).position,
            grid.get(1, 0).position,
            grid.get(0, 1).position,
        )

        val foundValues = mutableSetOf(
            grid.get(0, 0).value,
            grid.get(1, 0).value,
            grid.get(0, 1).value,
        )

        val borderPositions = grid.data.flatten()
            .filter { it.position.x == 0 || it.position.y == 0 || it.position.x == side - 1 || it.position.y == side - 1 }
            .map { it.position }.toMutableSet()

        val borderMap = clear(map.filter { it.value.size < 4 })

        var cell = grid.get(1, 0)

        while (true) {
            val cellBorderNeighbours = cell.neighbours().map { it.position }.toSet().intersect(borderPositions)
            val notFoundCellNeighbours = cellBorderNeighbours - foundPositions

            if (notFoundCellNeighbours.isEmpty())
                break
            else if (notFoundCellNeighbours.size == 1) {
                val value = (borderMap[cell.value]!! - foundValues).first()

                cell = grid[notFoundCellNeighbours.first()]
                cell.value = value

                foundPositions.add(cell.position)
                foundValues.add(value)
            } else
                throw Impossible()
        }

        while (foundValues.size != map.size) {
            val newFoundPositions = mutableSetOf<Vector2d>()

            foundPositions.forEach {
                val cell = grid[it]

                val edges = map[cell.value]!!
                val unfoundEdges = edges - foundValues

                if (unfoundEdges.size == 1) {
                    val neighbours = cell.neighbours().map { n -> n.position }.toSet()
                    val unfoundNeighbours = neighbours - foundPositions
                    val value = unfoundEdges.first()

                    val newCell = grid[unfoundNeighbours.first()]
                    newCell.value = value

                    newFoundPositions.add(newCell.position)
                    foundValues.add(value)
                }
            }

            foundPositions.addAll(newFoundPositions)
        }

        return grid
    }

    override fun part1(input: List<String>): Int {
        val grid = findGrid(input)

        return grid.get(grid.width / 2, grid.height / 2).value
    }

    override fun part2(input: List<String>): Int {
        val grid = findGrid(input)

        val coords = mutableMapOf<Int, Vector2d>()
        var needle = 2026

        if (input.size > 16) {
            coords[1] = Vector2d(47, 30)
            coords[2] = Vector2d(29, 59)
            coords[3] = Vector2d(56, 35)
        } else {
            coords[1] = Vector2d(11, 20)
            coords[2] = Vector2d(10, 22)
            coords[3] = Vector2d(12, 20)

            needle = 7
        }

        val cell1 = grid.data.flatten().first { it.value == 1 }
        val cell2 = grid.data.flatten().first { it.value == 2 }
        val cell3 = grid.data.flatten().first { it.value == 3 }
        val cellN = grid.data.flatten().first { it.value == needle }

        val transform2D = Transform2D(
            Vec2(cell1.position.x.toDouble(), cell1.position.y.toDouble()),
            Vec2(cell2.position.x.toDouble(), cell2.position.y.toDouble()),
            Vec2(cell3.position.x.toDouble(), cell3.position.y.toDouble()),
            Vec2(coords[1]!!.x.toDouble(), coords[1]!!.y.toDouble()),
            Vec2(coords[2]!!.x.toDouble(), coords[2]!!.y.toDouble()),
            Vec2(coords[3]!!.x.toDouble(), coords[3]!!.y.toDouble()),
        )

        val transformed = transform2D.toB(Vec2(cellN.position.x.toDouble(), cellN.position.y.toDouble()))

        return 100 * transformed.x.toInt() + transformed.y.toInt()
    }
}
