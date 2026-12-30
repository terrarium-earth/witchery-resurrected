package net.msrandom.witchery.dreams.data

import net.minecraft.data.worldgen.biome.OverworldBiomes
import net.minecraft.util.FastColor
import net.msrandom.witchery.dreams.client.SpiritWorldSpecialEffects
import net.msrandom.witchery.util.OklabColor
import org.joml.Matrix3d
import org.joml.Vector3d
import kotlin.math.abs

private val RED_GREEN_FACTOR = 1.0 / SpiritWorldSpecialEffects.RED_GREEN_ADDED_MULTIPLIER

private val NIGHTMARE_BRIGHTNESS_MULTIPLIER = Vector3d(
    RED_GREEN_FACTOR,
    RED_GREEN_FACTOR,
    1.0 / SpiritWorldSpecialEffects.BLUE_ADDED_MULTIPLIER,
)

private val SKY_COLOR = color(OverworldBiomes.OVERWORLD_FOG_COLOR)
private val NETHER_WASTES = color(0x330808) // From NetherBiomes
private val CRIMSON_FOREST = color(0x330303) // From NetherBiomes

private val DREAM_COLOR = Vector3d(0.8, 0.2, 0.6)
private val SCULK_COLOR = Vector3d(0.38039216, 0.7607843, 0.79607844)
private val SPIRITUAL_COLOR = Vector3d(0.03137255, 1.0, 0.015686275)
private val DEMONIC_COLOR = Vector3d(1.0, 0.015686275, 0.03137255)

private val OKLAB_DREAM_COLOR = oklab(DREAM_COLOR)
private val OKLAB_SPIRITUAL_COLOR = oklab(SPIRITUAL_COLOR)

private val NETHER_WASTES_DREAM = oklab(NETHER_WASTES).average(OKLAB_DREAM_COLOR).toRgb()
private val CRIMSON_FOREST_DREAM = oklab(CRIMSON_FOREST).average(OKLAB_DREAM_COLOR).toRgb()

private val SCULK_BRIGHTNESS_ADJUSTED = Vector3d(SCULK_COLOR).mul(RED_GREEN_FACTOR)
private val SPIRITUAL_BRIGHTNESS_ADJUSTED = Vector3d(SPIRITUAL_COLOR).mul(NIGHTMARE_BRIGHTNESS_MULTIPLIER).mul(0.25)
private val DEMONIC_NIGHTMARE_BRIGHTNESS_ADJUSTED = Vector3d(DEMONIC_COLOR).mul(0.5).mul(NIGHTMARE_BRIGHTNESS_MULTIPLIER)

private val NETHER_WASTES_SPIRITUAL_NIGHTMARE = oklab(NETHER_WASTES).average(OKLAB_SPIRITUAL_COLOR).toRgb().mul(NIGHTMARE_BRIGHTNESS_MULTIPLIER)
private val CRIMSON_FOREST_SPIRITUAL_NIGHTMARE = oklab(CRIMSON_FOREST).average(OKLAB_SPIRITUAL_COLOR).toRgb().mul(NIGHTMARE_BRIGHTNESS_MULTIPLIER)
private val NETHER_WASTES_SCULK_NIGHTMARE = oklab(NETHER_WASTES).average(oklab(SCULK_COLOR)).toRgb().mul(NIGHTMARE_BRIGHTNESS_MULTIPLIER)
private val SCULK_DEMONIC_NIGHTMARE = oklab(SCULK_COLOR).average(oklab(DEMONIC_COLOR)).toRgb().mul(NIGHTMARE_BRIGHTNESS_MULTIPLIER)

@JvmField
val DREAM_MATRIX = deriveColorMatrix(
    SKY_COLOR to DREAM_COLOR,
    NETHER_WASTES to NETHER_WASTES_DREAM,
    CRIMSON_FOREST to CRIMSON_FOREST_DREAM,
)

@JvmField
val SPIRITUAL_MATRIX = deriveColorMatrix(
    DREAM_COLOR to SPIRITUAL_BRIGHTNESS_ADJUSTED,
    NETHER_WASTES_DREAM to NETHER_WASTES_SPIRITUAL_NIGHTMARE,
    CRIMSON_FOREST_DREAM to CRIMSON_FOREST_SPIRITUAL_NIGHTMARE,
)

@JvmField
val SCULK_MATRIX = deriveColorMatrix(
    DREAM_COLOR to SCULK_BRIGHTNESS_ADJUSTED,
    SPIRITUAL_BRIGHTNESS_ADJUSTED to SCULK_BRIGHTNESS_ADJUSTED,
    NETHER_WASTES_DREAM to NETHER_WASTES_SCULK_NIGHTMARE,
)

@JvmField
val DEMONIC_MATRIX = deriveColorMatrix(
    DREAM_COLOR to DEMONIC_NIGHTMARE_BRIGHTNESS_ADJUSTED,
    SPIRITUAL_BRIGHTNESS_ADJUSTED to DEMONIC_NIGHTMARE_BRIGHTNESS_ADJUSTED,
    SCULK_BRIGHTNESS_ADJUSTED to SCULK_DEMONIC_NIGHTMARE,
)

private fun color(rgb: Int): Vector3d {
    val red = FastColor.ARGB32.red(rgb)
    val green = FastColor.ARGB32.green(rgb)
    val blue = FastColor.ARGB32.blue(rgb)

    return Vector3d(
        red / 255.0,
        green / 255.0,
        blue / 255.0,
    )
}

private fun oklab(color: Vector3d) = OklabColor.fromRgb(color)

// Cramer's rule
private fun determinant3x3(
    m00: Double, m01: Double, m02: Double,
    m10: Double, m11: Double, m12: Double,
    m20: Double, m21: Double, m22: Double,
): Double =
    m00 * (m11 * m22 - m12 * m21) -
    m01 * (m10 * m22 - m12 * m20) +
    m02 * (m10 * m21 - m11 * m20)

/**
 * Algebraically select a color matrix row based on 3 input color/output color component pairs using Cramer's rule
 * Repeat for red, green, and blue to get a full color matrix
 */
private fun deriveMatrixRow(
    a: Pair<Vector3d, Double>,
    b: Pair<Vector3d, Double>,
    c: Pair<Vector3d, Double>,
): Vector3d {
    val srcA = a.first
    val srcB = b.first
    val srcC = c.first

    val dstA = a.second
    val dstB = b.second
    val dstC = c.second

    val det = determinant3x3(
        srcA.x(), srcA.y(), srcA.z(),
        srcB.x(), srcB.y(), srcB.z(),
        srcC.x(), srcC.y(), srcC.z(),
    )

    if (abs(det) < 0.0001) {
        throw UnsupportedOperationException("Determinant too close to zero ($det) when deriving color matrix for $a, $b, $c")
    }

    val red = determinant3x3(
        dstA, srcA.y(), srcA.z(),
        dstB, srcB.y(), srcB.z(),
        dstC, srcC.y(), srcC.z(),
    ) / det

    val green = determinant3x3(
        srcA.x(), dstA, srcA.z(),
        srcB.x(), dstB, srcB.z(),
        srcC.x(), dstC, srcC.z(),
    ) / det

    val blue = determinant3x3(
        srcA.x(), srcA.y(), dstA,
        srcB.x(), srcB.y(), dstB,
        srcC.x(), srcC.y(), dstC,
    ) / det

    return Vector3d(red, green, blue)
}

// Derive a color matrix which perfectly maps 3 source colors to 3 destination colors
fun deriveColorMatrix(
    a: Pair<Vector3d, Vector3d>,
    b: Pair<Vector3d, Vector3d>,
    c: Pair<Vector3d, Vector3d>,
): Matrix3d {
    val redRow = deriveMatrixRow(
        a.first to a.second.x(),
        b.first to b.second.x(),
        c.first to c.second.x(),
    )

    val greenRow = deriveMatrixRow(
        a.first to a.second.y(),
        b.first to b.second.y(),
        c.first to c.second.y(),
    )

    val blueRow = deriveMatrixRow(
        a.first to a.second.z(),
        b.first to b.second.z(),
        c.first to c.second.z(),
    )

    return Matrix3d()
        .setRow(0, redRow)
        .setRow(1, greenRow)
        .setRow(2, blueRow)
}
