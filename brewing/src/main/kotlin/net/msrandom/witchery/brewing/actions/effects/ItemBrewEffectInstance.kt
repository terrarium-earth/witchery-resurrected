package net.msrandom.witchery.brewing.actions.effects

import com.mojang.serialization.Codec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.GlobalPos
import net.minecraft.network.chat.Component
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.block.entity.MAX_COVEN_SIZE
import net.msrandom.witchery.brewing.actions.TriggerEntityRitualBrewAction
import net.msrandom.witchery.brewing.actions.TriggerRitualBrewAction
import net.msrandom.witchery.cauldron.CauldronRitualStatus

sealed interface ItemBrewEffectInstance {
    val type
        get() = BrewEffect.BrewEffectType.BREW_EFFECT

    val name: Component

    val color: Int

    val isInstantenous: Boolean

    val amplifier: Int

    val duration: Int

    val hasParticles
        get() = true

    val category: MobEffectCategory
        get() = MobEffectCategory.NEUTRAL

    val isFilterable
        get() = true

    fun withDurationScale(durationScale: Double): ItemBrewEffectInstance = this

    fun validRitualCircles(cauldron: AbstractTileEntityWitchCauldron, mainTarget: GlobalPos) = true

    fun directlyAffectEntity(source: Entity?, thrower: Entity? = source, victim: LivingEntity) {}
    fun weaklyAffectEntity(source: Entity?, thrower: Entity? = source, victim: LivingEntity, effectScale: Double = 1.0, durationScale: Double = 1.0) {}

    fun affectBlock(
        source: Entity?,
        thrower: Entity?,
        playerThrown: Boolean,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        radius: Int,
    )

    fun entityRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        ritualData: TriggerEntityRitualBrewAction.Ritual.Data,
        victim: LivingEntity,
        covenSize: Int
    ) {
    }

    fun blockRitual(cauldron: AbstractTileEntityWitchCauldron, ritualData: TriggerRitualBrewAction.Ritual.Data, covenSize: Int): CauldronRitualStatus?

    fun entityRitualSideEffect(caster: Entity?, victim: LivingEntity, covenSize: Int) {
    }

    fun blockRitualSideEffect(
        caster: Entity?,
        permissionEntity: Entity?,
        world: Level,
        pos: BlockPos,
        side: Direction,
        covenSize: Int,
        effectScale: Double,
    )

    companion object {
        @JvmField
        val CODEC: Codec<ItemBrewEffectInstance> = Codec.BOOL.dispatch("BlockEffect", {
            it is BlockItemBrewEffectInstance
        }, {
            if (it) {
                BlockItemBrewEffectInstance.CODEC
            } else {
                PotionItemBrewEffectInstance.CODEC
            }
        })

        // Make it so max amplifier only works with max coven
        fun Int.coerceCovenMax(size: Int) = coerceAtMost(size.coerceAtMost(MAX_COVEN_SIZE) / 2 + 1)
    }
}
