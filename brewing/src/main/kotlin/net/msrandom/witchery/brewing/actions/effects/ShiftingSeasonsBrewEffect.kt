package net.msrandom.witchery.brewing.actions.effects

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.biome.Biome
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.actions.BrewDataBuilder
import net.msrandom.witchery.brewing.actions.TriggerRitualBrewAction
import net.msrandom.witchery.brewing.actions.effects.ItemBrewEffectInstance.Companion.coerceCovenMax
import net.msrandom.witchery.brewing.dispersal.BrewingDispersals
import net.msrandom.witchery.brewing.item.BrewingComponents
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.brewing.targetLevel
import net.msrandom.witchery.cauldron.CauldronRitualStatus
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.rite.effect.ShiftingSeasonsRiteEffect

class ShiftingSeasonsBrewEffect : BrewEffect(0) {
    override val isInstant: Boolean
        get() = true

    override fun bottle(
        data: BrewDataBuilder,
        effect: ItemBrewEffectInstance,
        capacityUsed: Int,
        forcedColor: DyeColor?,
    ): ItemStack {
        val durationScale = BrewingDispersals.instant.durationScale(data, 0, capacityUsed) * 0.5

        return BrewingItems.splashBrew.defaultInstance.apply {
            set(
                BrewingComponents.splashBrewData,
                data.buildSplash(
                    forcedColor,
                    capacityUsed,
                    durationScale,
                    0,
                    BrewingDispersals.instant,
                )
            )
        }
    }

    override fun affectBlock(
        thrower: Entity?,
        playerThrown: Boolean,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        radius: Int,
        amplifier: Int,
        duration: Int,
        stack: ItemStack
    ) =
        changeBiomes(world, position, amplifier + 1, amplifier * 16 + 16, stack.get(WitcheryComponents.biome), permissionEntity, playerThrown)

    override fun blockRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        ritualData: TriggerRitualBrewAction.Ritual.Data,
        duration: Int,
        covenSize: Int,
        stack: ItemStack,
        amplifier: Int
    ): CauldronRitualStatus? {
        val target = ritualData.mainTarget(cauldron)
        val level = cauldron.targetLevel(target) ?: return CauldronRitualStatus.failure(CauldronRitualStatus.Failure.OTHER_FAILURE)

        val strength = amplifier.coerceCovenMax(covenSize)
        changeBiomes(level, target.pos, strength * 16 + 16, strength * 32 + 32, stack.get(WitcheryComponents.biome), cauldron.ritualInitiator, true)

        return null
    }

    private fun changeBiomes(level: Level, position: BlockPos, radius: Int, height: Int, biome: Holder<Biome>?, caster: Entity?, playerThrown: Boolean) {
        if (biome == null) {
            return
        }

        ShiftingSeasonsRiteEffect.updateBiome(level as ServerLevel, position, radius, height, biome, caster, playerThrown)
    }
}
