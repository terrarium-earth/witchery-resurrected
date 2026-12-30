package net.msrandom.witchery.util

import org.joml.Matrix3d
import org.joml.Vector3d
import org.joml.Vector3f
import kotlin.math.cbrt

data class OklabColor(
    val light: Double,
    val greenRed: Double,
    val blueYellow: Double,
) {
    fun toRgb(): Vector3d {
        val lms = Vector3d(
            light,
            greenRed,
            blueYellow,
        ).mul(OKLAB_TO_LMS)

        val long = lms.x()
        val medium = lms.y()
        val short = lms.z()

        val longCubed = long * long * long
        val mediumCubed = medium * medium * medium
        val shortCubed = short * short * short

        return Vector3d(
            longCubed,
            mediumCubed,
            shortCubed,
        ).mul(LMS_CUBED_TO_RGB)
    }

    fun average(vararg colors: OklabColor): OklabColor {
        val count = colors.size + 1

        var light = light
        var greenRed = greenRed
        var blueYellow = blueYellow

        for ((otherLight, otherRed, otherGreen) in colors) {
            light += otherLight
            greenRed += otherRed
            blueYellow += otherGreen
        }

        return OklabColor(
            light / count,
            greenRed / count,
            blueYellow / count,
        )
    }

    companion object {
        @JvmField
        val RGB_TO_LMS_CUBED = Matrix3d(
            0.4122214708, 0.2119034982, 0.0883024619,
            0.5363325363, 0.6806995451, 0.0514459929,
            0.0514459929, 0.1073969566, 0.6299787005,
        )

        @JvmField
        val LMS_TO_OKLAB = Matrix3d(
            0.2104542553, 1.9779984951, 0.0259040371,
            0.793617785, -2.428592205, 0.7827717662,
            -0.0040720468, 0.4505937099, -0.808675766,
        )

        @JvmField
        val OKLAB_TO_LMS = Matrix3d(
            1.0, 1.0, 1.0,
            0.3963377774, -0.1055613458, -0.0894841775,
            0.2158037573, -0.0638541728, -1.291485548,
        )

        @JvmField
        val LMS_CUBED_TO_RGB = Matrix3d(
            4.0767416621, -1.2684380046, -0.0041960863,
            -3.3077115913, 2.6097574011, -0.7034186147,
            0.2309699292, -0.3413193965, 1.707614701,
        )

        @JvmStatic
        fun fromRgb(color: Vector3d): OklabColor {
            val lmsCubed = Vector3d(color).mul(RGB_TO_LMS_CUBED)

            val long = cbrt(lmsCubed.x())
            val medium = cbrt(lmsCubed.y())
            val short = cbrt(lmsCubed.z())

            val oklab = Vector3d(long, medium, short).mul(LMS_TO_OKLAB)

            return OklabColor(
                oklab.x(),
                oklab.y(),
                oklab.z(),
            )
        }
    }
}
