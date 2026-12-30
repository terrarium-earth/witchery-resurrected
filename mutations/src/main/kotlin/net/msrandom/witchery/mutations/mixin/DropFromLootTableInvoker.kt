package net.msrandom.witchery.mutations.mixin

import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Mob
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.gen.Invoker

@Mixin(Mob::class)
interface DropFromLootTableInvoker {
    @Invoker
    fun invokeDropFromLootTable(damageSource: DamageSource, attackedRecently: Boolean)
}