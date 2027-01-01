package net.msrandom.witchery.brewing.actions.effects

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.BrewingCauldronData
import net.msrandom.witchery.brewing.actions.BrewBuilder
import net.msrandom.witchery.brewing.actions.BrewDataBuilder
import net.msrandom.witchery.brewing.actions.TriggerRitualBrewAction
import net.msrandom.witchery.brewing.block.entity.CapacityCounter
import net.msrandom.witchery.brewing.targetLevel
import net.msrandom.witchery.cauldron.CauldronRitualStatus
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId

abstract class BrewEffect(val color: Int) {
    open val type
        get() = BrewEffectType.BREW_EFFECT

    val name: Component
        get() = descriptionId.asTranslated

    val description: Component
        get() = "$descriptionId.description".asTranslated

    val descriptionId: String
        get() = makeDescriptionId("brew", REGISTRY.getKey(this))

    open val isInstant
        get() = true

    open fun setupRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        brewingData: BrewingCauldronData,
        stack: ItemStack,
        itemEntity: ItemEntity?,
    ) {}

    open fun affectBlock(
        thrower: Entity?,
        playerThrown: Boolean,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        radius: Int,
        amplifier: Int,
        duration: Int,
        stack: ItemStack,
    ) {
    }

    open fun blockRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        ritualData: TriggerRitualBrewAction.Ritual.Data,
        duration: Int,
        covenSize: Int,
        stack: ItemStack,
        amplifier: Int,
    ): CauldronRitualStatus? {
        val target = ritualData.mainTarget(cauldron)
        val level = cauldron.targetLevel(target) ?: return CauldronRitualStatus.failure(CauldronRitualStatus.Failure.OTHER_FAILURE)

        affectBlock(
            null,
            true,
            cauldron.ritualInitiator,
            level,
            target.pos,
            Direction.UP,
            ritualData.extent + 3,
            amplifier,
            duration,
            stack,
        )

        return null
    }

    open fun blockRitualSideEffect(
        caster: Entity?,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        amplifier: Int,
        duration: Int,
        covenSize: Int,
        stack: ItemStack,
    ) =
        affectBlock(caster, true, permissionEntity, world, position, side, 1, amplifier, duration, stack)

    open fun bottle(
        data: BrewDataBuilder,
        effect: ItemBrewEffectInstance,
        capacityUsed: Int,
        forcedColor: DyeColor?
    ): ItemStack =
        ItemStack.EMPTY

    open fun checkRuined(brewBuilder: BrewBuilder, capacityCounter: CapacityCounter) = false

    companion object {
        @JvmField
        val REGISTRY = WitcheryBrewing.REGISTRIES.builtIn<BrewEffect>(WitcheryBrewing.identifier("brew_effect"))
    }

    enum class BrewEffectType {
        BREW_EFFECT,
        EXCLUSIVE_EFFECT,
        RITUAL,
    }
}
