package net.msrandom.witchery.werewolves.brewing.action.effect

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.core.Direction
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.level.Level
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.tags.contains
import net.msrandom.witchery.util.WitcheryDamageTypes

class HarmWerewolvesBrewEffect(color: Int) : WitcheryPotion(color), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override fun applyInstantenousEffect(
        source: Entity?,
        indirectSource: Entity?,
        entity: LivingEntity,
        amplifier: Int,
        health: Double,
    ) {
        if (entity in WitcheryWerewolves.TRANSFORMED_LYCANTHROPE) {
            entity.hurt(
                entity.damageSources().source(WitcheryDamageTypes.SILVER, indirectSource, source),
                Mth.ceil((3 shl amplifier) * health).toFloat()
            )
        } else {
            entity.hurt(
                entity.damageSources().indirectMagic(indirectSource, source),
                Mth.ceil((1 shl amplifier) * health).toFloat()
            )
        }
    }

    override fun affectBlock(
        source: Entity?,
        thrower: Entity?,
        playerThrown: Boolean,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        radius: Int,
        amplifier: Int,
        effectScale: Double,
        strengthModifier: Int
    ) {
        if (!world.isClientSide) {
            if (amplifier >= 1) {
                val time = (world.random.nextInt(600) + 300) * 20
                (world as ServerLevel).setWeatherParameters(0, time, true, true)
            } else {
                val time = (world.random.nextInt(600) + 300) * 20
                (world as ServerLevel).setWeatherParameters(0, time, true, world.isThundering)
            }
        }
    }
}
