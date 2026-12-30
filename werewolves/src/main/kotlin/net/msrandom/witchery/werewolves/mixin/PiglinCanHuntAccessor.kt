package net.msrandom.witchery.werewolves.mixin

import net.minecraft.world.entity.monster.piglin.AbstractPiglin
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.gen.Invoker

@Mixin(AbstractPiglin::class)
interface PiglinCanHuntAccessor {
    @Invoker
    fun callCanHunt(): Boolean
}
