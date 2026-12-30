package net.msrandom.witchery.mixin

import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.Mob
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.gen.Invoker

@Mixin(Mob::class)
interface AmbientSoundAccessor {
    @Invoker
    fun callGetAmbientSound(): SoundEvent?
}
