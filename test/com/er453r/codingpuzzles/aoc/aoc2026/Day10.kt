package com.er453r.codingpuzzles.aoc.aoc2026

import com.er453r.codingpuzzles.aoc.AoCTestBase
import com.er453r.codingpuzzles.utils.*
import org.junit.jupiter.api.DisplayName

@DisplayName("AoC 2026 - Day 10")
class Day10 : AoCTestBase<Long>(
    year = 2026,
    day = 10,
    testTarget1 = 48384,
    puzzleTarget1 = 42378592256,
    testTarget2 = 11424,
    puzzleTarget2 = 901710108,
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
        val regions = input.split()

        return regions.map { region ->
            val grid = Grid(region.map { it.toCharArray().toList() })

            val shelters = grid.data.flatten().filter { it.value == 'S' }.map { it.position }.toList()
            val robots = grid.data.flatten().filter { it.value == '@' }.map { it.position }.toList()

            val paths =
                grid.data.flatten().filter { it.value != '#' }.map { it.position }.toList().associateWith { position ->
                    val path = aStar(
                        start = position,
                        isEndNode = { it in shelters },
                        neighbours = {
                            grid[it].neighbours().filter { it.value != '#' }.map { it.position }
                        })

                    path.second
                }

            val path = aStar(
                start = robots,
                isEndNode = {
                    it == shelters
                },
                neighbours = { robots ->
                    Vector2d.DIRECTIONS.map { direction ->
                        robots.map {
                            if (grid[it + direction].value != '#') it + direction else it
                        }
                    }
                },
                heuristic = { robots ->
                    robots.maxOf { paths[it]!! }
                })

            path.second.toLong()
        }.product()
    }
}
