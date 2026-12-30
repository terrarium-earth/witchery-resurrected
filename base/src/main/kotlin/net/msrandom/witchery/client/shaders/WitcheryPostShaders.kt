package net.msrandom.witchery.client.shaders

import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.config.WitcheryConfigOptions

object WitcheryPostShaders {
    @JvmField
    val CRYSTAL_BALL = create("crystal_ball")

    @JvmField
    val TINTED_VISION = create("tinted_vision")

    @JvmField
    val WOLF_VISION = create("wolf_vision")

    @JvmField
    val WOLFMAN_VISION = create("wolfman_vision")

    @JvmField
    val MIRROR_VISION = create("mirror_vision")

    fun resolveClass() = Unit

    private fun create(name: String) = WitcheryPostShader(WitcheryResurrected.identifier(name), WitcheryConfigOptions.CONFIG_MODULE)
}
