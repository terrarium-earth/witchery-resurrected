package net.msrandom.witchery.brewing.actions.effects

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.effect.MobEffect
import net.minecraft.core.Direction
import net.minecraft.core.BlockPos
import net.minecraft.core.GlobalPos
import net.minecraft.core.Holder
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.BlockCircleGlyph
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.actions.TriggerEntityRitualBrewAction
import net.msrandom.witchery.brewing.actions.TriggerRitualBrewAction
import net.msrandom.witchery.brewing.targetLevel
import net.msrandom.witchery.cauldron.CauldronRitualStatus
import net.msrandom.witchery.util.isCircleGlyph

fun isCauldronRitualCircleGlyph(targetLevel: ServerLevel?, pos: BlockPos, size: Int, glyph: BlockCircleGlyph): Boolean {
    // Will fail later if the target level does not exist, so do not return error as to not change the error message
    return targetLevel == null || isCircleGlyph(targetLevel, pos, size, glyph)
}

interface WitcheryBrewPotion {
    companion object {
        private val REGISTRY = hashMapOf<Holder<MobEffect>, () -> WitcheryBrewPotion>()

        fun register(effect: Holder<MobEffect>, brew: () -> WitcheryBrewPotion) {
            require(effect !in REGISTRY) {
                "$effect already has a brew effect associated with it."
            }

            REGISTRY[effect] = brew
        }

        fun brew(effect: Holder<MobEffect>) = REGISTRY[effect]?.invoke()
    }

    val effect: MobEffect

    fun directlyAffectEntity(source: Entity?, thrower: Entity?, targetEntity: LivingEntity, amplifier: Int) =
        weaklyAffectEntity(source, thrower, targetEntity, amplifier, 1.0)

    fun weaklyAffectEntity(source: Entity?, thrower: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) =
        effect.applyInstantenousEffect(source, thrower, targetEntity, amplifier, effectScale)

    // TODO Maybe pass UUID for permission entity so effects can store it as needed even if the player isn't online?
    fun affectBlock(
        source: Entity?,
        thrower: Entity?,
        playerThrown: Boolean,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        radius: Int,
        amplifier: Int,
        effectScale: Double = 1.0,
        strengthModifier: Int = 0,
    ) {
    }

    fun validRitualCircles(cauldron: AbstractTileEntityWitchCauldron, mainTarget: GlobalPos) =
        true

    fun entityRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        ritualData: TriggerEntityRitualBrewAction.Ritual.Data,
        victim: LivingEntity,
        amplifier: Int,
    ) =
        effect.applyInstantenousEffect(null, null, victim, amplifier, 1.0)

    fun blockRitual(cauldron: AbstractTileEntityWitchCauldron, ritualData: TriggerRitualBrewAction.Ritual.Data, amplifier: Int): CauldronRitualStatus? {
        val target = ritualData.mainTarget(cauldron)
        val level = cauldron.targetLevel(target) ?: return CauldronRitualStatus.failure(CauldronRitualStatus.Failure.OTHER_FAILURE)

        affectBlock(
            null,
            null,
            true,
            cauldron.ritualInitiator,
            level,
            target.pos,
            Direction.UP,
            ritualData.extent + 3,
            amplifier,
        )

        return null
    }

    fun blockRitualSideEffect(
        caster: Entity?,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        amplifier: Int,
        effectScale: Double = 1.0
    ) =
        affectBlock(null, caster, true, permissionEntity, world, position, side, 1, amplifier, effectScale)
}
