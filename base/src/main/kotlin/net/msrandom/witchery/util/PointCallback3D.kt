package net.msrandom.witchery.util

fun interface PointCallback3D {
    operator fun invoke(x: Int, y: Int, z: Int)
}
