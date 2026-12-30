package net.msrandom.witchery.mutations.mixin

import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.monster.MagmaCube
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.gen.Invoker

@Mixin(MagmaCube::class)
interface SquishSoundAccessor {
    @Invoker
    fun callGetSquishSound(): SoundEvent
}
