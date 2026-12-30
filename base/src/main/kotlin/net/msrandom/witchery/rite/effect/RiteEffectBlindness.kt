package net.msrandom.witchery.rite.effect

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Mob
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.entity.familiar.hasFamiliarPower
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.init.items.WitcheryPoppetItems
import net.msrandom.witchery.tags.FamiliarTags
import kotlin.math.max

class RiteEffectBlindness(radius: Int, height: Int) : RiteEffectExpandingEffect(radius, height, true) {
    override val type
        get() = WitcheryRiteEffectTypes.blindnessCurse

    override fun shouldApply(level: Level, pos: BlockPos, radius: Int, rite: ActiveRite): Boolean {
        val radiusSq = (radius * radius).toDouble()
        val minSq = max(0.0, ((radius - 1) * (radius - 1)).toDouble())

        val player = rite.getActivePlayer(level)
        val curseMastery = rite.hasCurseMastery(level)

        val baseDuration = if (curseMastery) {
            3600
        } else {
            0
        }

        for (victim in level.players()) {
            val distanceSq: Double = pos.distSqr(victim.blockPosition())
            if (distanceSq > minSq && distanceSq <= radiusSq) {
                if (WitcheryPoppetItems.voodooProtectionActivated(player, null, victim, 6)) {
                    return false
                }
                if (victim.hasEffect(MobEffects.BLINDNESS)) {
                    continue
                }
                victim.addEffect(MobEffectInstance(MobEffects.BLINDNESS, baseDuration + 2400, 0))
            }
        }
        for (entity in (level as ServerLevel).allEntities) {
            if (entity is Mob) {
                val victim = entity as Mob
                val distanceSq: Double = pos.distSqr(victim.blockPosition())
                if (distanceSq <= minSq || distanceSq > radiusSq || victim.hasEffect(MobEffects.BLINDNESS)) {
                    continue
                }
                victim.addEffect(MobEffectInstance(MobEffects.BLINDNESS, baseDuration + 2400, 0))
            }
        }
        return true
    }

    companion object {
        val CODEC: MapCodec<RiteEffectBlindness> = RecordCodecBuilder.mapCodec {
            commonFields(it).apply(it, ::RiteEffectBlindness)
        }
    }
}
