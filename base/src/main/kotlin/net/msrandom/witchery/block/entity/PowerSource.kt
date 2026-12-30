package net.msrandom.witchery.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.WitcheryResurrected
import net.neoforged.neoforge.capabilities.BlockCapability

interface PowerSource {
    val power: Float
    val range: Float
    val pos: BlockPos
    val bounds: AABB

    fun tryUse(power: Int) = tryUse(power.toFloat())
    fun tryUse(power: Float): Boolean

    class CreativeSource(override val pos: BlockPos) : PowerSource {
        override val power: Float
            get() = Float.MAX_VALUE

        override val range: Float
            get() = MAX_POWER_RANGE.toFloat()

        override val bounds: AABB = AABB.encapsulatingFullBlocks(pos, pos)

        override fun tryUse(power: Float) = true
    }

    companion object {
        @JvmField
        val CAPABILITY: BlockCapability<PowerSource, Void?> = BlockCapability.createVoid(
            WitcheryResurrected.identifier("power_source"),
            PowerSource::class.java,
        )
    }
}
