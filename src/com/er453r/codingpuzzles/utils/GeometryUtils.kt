package com.er453r.codingpuzzles.utils

import kotlin.math.hypot

data class Vec2(val x: Double, val y: Double)

class Transform2D(
    p1: Vec2, p2: Vec2, p3: Vec2,
    q1: Vec2, q2: Vec2, q3: Vec2
) {
    private val frameA = LocalFrame.fromPoints(p1, p2, p3)
    private val frameB = LocalFrame.fromPoints(q1, q2, q3)

    /** System A -> System B */
    fun toB(p: Vec2): Vec2 = frameB.fromLocal(frameA.toLocal(p))

    /** System B -> System A */
    fun toA(q: Vec2): Vec2 = frameA.fromLocal(frameB.toLocal(q))

    private class LocalFrame(
        val origin: Vec2,
        val axisX: Vec2,
        val axisY: Vec2
    ) {
        fun toLocal(p: Vec2): Vec2 {
            val dx = p.x - origin.x
            val dy = p.y - origin.y
            return Vec2(
                x = dx * axisX.x + dy * axisX.y,
                y = dx * axisY.x + dy * axisY.y
            )
        }

        fun fromLocal(local: Vec2): Vec2 = Vec2(
            x = origin.x + local.x * axisX.x + local.y * axisY.x,
            y = origin.y + local.x * axisX.y + local.y * axisY.y
        )

        companion object {
            fun fromPoints(p1: Vec2, p2: Vec2, p3: Vec2): LocalFrame {
                // First unit axis: direction from p1 to p2
                val dx1 = p2.x - p1.x
                val dy1 = p2.y - p1.y
                val len1 = hypot(dx1, dy1)
                require(len1 > 1e-12) { "p1 and p2 must not be identical." }
                val axisX = Vec2(dx1 / len1, dy1 / len1)

                // Second unit axis: part of (p3 - p1) perpendicular to axisX
                val dx2 = p3.x - p1.x
                val dy2 = p3.y - p1.y
                val proj = dx2 * axisX.x + dy2 * axisX.y
                val perpX = dx2 - proj * axisX.x
                val perpY = dy2 - proj * axisX.y
                val len2 = hypot(perpX, perpY)
                require(len2 > 1e-12) { "The 3 points must not be collinear." }
                val axisY = Vec2(perpX / len2, perpY / len2)

                return LocalFrame(origin = p1, axisX = axisX, axisY = axisY)
            }
        }
    }
}
