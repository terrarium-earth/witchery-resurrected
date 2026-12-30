package net.msrandom.witchery.mutations.mixin

import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.LivingEntity
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.gen.Invoker

@Mixin(LivingEntity::class)
interface DeathSoundAccessor {
    @Invoker
    fun callGetDeathSound(): SoundEvent?
}
