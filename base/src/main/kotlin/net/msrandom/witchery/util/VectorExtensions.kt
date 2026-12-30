package net.msrandom.witchery.util

import net.minecraft.core.Vec3i
import net.minecraft.world.phys.Vec3
import kotlin.math.sqrt

operator fun Vec3.plus(vector: Vec3): Vec3 = add(vector)
operator fun Vec3.plus(scalar: Double) = Vec3(x + scalar, y + scalar, z + scalar)
operator fun Vec3.minus(scalar: Double) = Vec3(x - scalar, y - scalar, z - scalar)
operator fun Vec3.minus(vector: Vec3): Vec3 = subtract(vector)
operator fun Vec3.times(scalar: Double): Vec3 = scale(scalar)
operator fun Vec3.times(vector: Vec3): Vec3 = multiply(vector)
operator fun Vec3.div(scalar: Double) = Vec3(x / scalar, y / scalar, z / scalar)
operator fun Vec3.div(vector: Vec3) = Vec3(x / vector.x, y / vector.y, z / vector.z)
operator fun Vec3.rem(scalar: Double) = Vec3(x % scalar, y % scalar, z % scalar)
operator fun Vec3.rem(vector: Vec3) = Vec3(x % vector.x, y % vector.y, z % vector.z)
operator fun Vec3.unaryPlus() = this
operator fun Vec3.unaryMinus() = Vec3(-x, -y, -z)

operator fun Vec3.component1() = x
operator fun Vec3.component2() = y
operator fun Vec3.component3() = z

operator fun Vec3i.component1() = x
operator fun Vec3i.component2() = y
operator fun Vec3i.component3() = z

fun Vec3i.getDistance(x: Int, y: Int, z: Int) = sqrt(distSqr(Vec3i(x, y, z)))
