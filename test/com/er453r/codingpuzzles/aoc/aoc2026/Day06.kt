package com.er453r.codingpuzzles.aoc.aoc2026

import com.er453r.codingpuzzles.aoc.AoCTestBase
import com.er453r.codingpuzzles.utils.Grid
import com.er453r.codingpuzzles.utils.Impossible
import com.er453r.codingpuzzles.utils.Vector2d
import com.er453r.codingpuzzles.utils.ints
import com.er453r.codingpuzzles.utils.print
import org.junit.jupiter.api.DisplayName
import kotlin.math.sqrt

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

    fun clear(map:Map<Int, Set<Int>>):Map<Int, Set<Int>>{
        return map.map { it.key to it.value.intersect(map.keys) }.toMap()
    }

    override fun part1(input: List<String>): Int {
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
            .map{ it.position }.toMutableSet()

        val borderMap = clear(map.filter { it.value.size < 4 } )

        var cell = grid.get(1, 0)

        while(true){
            val cellBorderNeighbours = cell.neighbours().map { it.position }.toSet().intersect(borderPositions)
            val notFoundCellNeighbours = cellBorderNeighbours - foundPositions

            if(notFoundCellNeighbours.isEmpty())
                break
            else if(notFoundCellNeighbours.size == 1){
                val value = (borderMap[cell.value]!! - foundValues).first()

                cell = grid[notFoundCellNeighbours.first()]
                cell.value = value

                foundPositions.add(cell.position)
                foundValues.add(value)
            }
            else
                throw Impossible()
        }

        while(foundValues.size != map.size){
            val newFoundPositions = mutableSetOf<Vector2d>()

            foundPositions.forEach {
                val cell = grid[it]

                val edges = map[cell.value]!!
                val unfoundEdges = edges - foundValues

                if(unfoundEdges.size == 1){
                    val neighbours = cell.neighbours().map { it.position }.toSet()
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

        return grid.get(side / 2, side / 2).value
    }

    override fun part2(input: List<String>): Int {
        return 0
    }
}
