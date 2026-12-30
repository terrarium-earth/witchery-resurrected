package net.msrandom.witchery.dreams.mixin

import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.levelgen.NoiseChunk
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.gen.Invoker

@Mixin(NoiseChunk::class)
interface NoiseChunkInterpolatedStateAccessor {
    @Invoker
    fun callGetInterpolatedState(): BlockState?
}
