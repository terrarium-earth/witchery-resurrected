package net.msrandom.witchery.rite.effect

import com.mojang.datafixers.util.Pair
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.Unit
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.item.ItemTaglockKit
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.curse.Curse
import net.msrandom.witchery.rite.sacrifice.ItemReferenceIdentifier
import net.msrandom.witchery.rite.sacrifice.ItemRiteSacrifice
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.component1
import net.msrandom.witchery.util.component2
import net.msrandom.witchery.util.randomPitch
import kotlin.collections.plus

class RiteEffectRemoveCurse(
    private val target: ItemReferenceIdentifier,
    private val curseType: Holder<Curse>,
    private val level: Int,
    private val casterBuffs: List<Pair<EntityPredicate, Int>>,
    private val covenBuffs: Map<Int, Int>,
) : SimpleRiteEffect() {
    override val type = WitcheryRiteEffectTypes.curseRemoval

    override fun update(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.Result {
        var complete = false
        var cursed = false
        val curseMasterPlayer = ritual.getActivePlayer(level)

        var curseLevel = this.level

        if (curseMasterPlayer != null) {
            for ((predicate, buff) in casterBuffs) {
                if (predicate.matches(curseMasterPlayer as ServerPlayer, curseMasterPlayer)) {
                    curseLevel += buff
                }
            }
        }

        for (size in ritual.covenSize downTo 0) {
            val buff = covenBuffs[size]

            if (buff != null) {
                curseLevel += buff
                break
            }
        }

        val sacrificedItem = ritual.getContext(ItemRiteSacrifice.Type)?.sacrificedItems[target]
        if (sacrificedItem != null) {
            val entity = ItemTaglockKit.getBoundEntity(level, sacrificedItem.stack)
            if (entity != null) {
                val currentLevel = WitcheryDataExtensions.curses[entity].getOrDefault(curseType, 0)

                var remove = true
                if (currentLevel > 0) {
                    remove = if (curseLevel > currentLevel) {
                        level.random.nextInt(20) != 0
                    } else if (curseLevel < currentLevel) {
                        level.random.nextInt(4) == 0
                    } else {
                        level.random.nextInt(4) != 0
                    }
                }

                if (remove) {
                    WitcheryDataExtensions.curses[entity] -= curseType

                    // TODO Move to data
                    if (entity.hasEffect(MobEffects.POISON)) {
                        entity.removeEffect(MobEffects.POISON)
                    }

                    if (entity.hasEffect(MobEffects.WEAKNESS)) {
                        entity.removeEffect(MobEffects.WEAKNESS)
                    }

                    if (entity.hasEffect(MobEffects.BLINDNESS)) {
                        entity.removeEffect(MobEffects.BLINDNESS)
                    }

                    if (entity.hasEffect(MobEffects.DIG_SLOWDOWN)) {
                        entity.removeEffect(MobEffects.DIG_SLOWDOWN)
                    }

                    if (entity.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
                        entity.removeEffect(MobEffects.MOVEMENT_SLOWDOWN)
                    }
                } else {
                    WitcheryDataExtensions.curses[entity] += (curseType to currentLevel + 1)
                    cursed = true
                }

                complete = true
            }
        }

        if (!complete) {
            return RiteStep.Result.Abort
        }

        if (cursed) {
            level.playSound(null, pos.x + 0.5, pos.y + 0.1, pos.z + 0.5, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.5f, level.randomPitch)
            level.addNewParticles(ParticleTypes.FLAME, pos.x + 0.5, pos.y + 0.1, pos.z + 0.5, yOffset = 2.0)
        } else {
            level.playSound(null, pos.x + 0.5, pos.y + 0.1, pos.z + 0.5, SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5f, level.randomPitch)
            level.addNewParticles(ParticleTypes.INSTANT_EFFECT, pos.x + 0.5, pos.y + 0.1, pos.z + 0.5, yOffset = 2.0)
        }

        return RiteStep.Result.Complete
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<RiteEffectRemoveCurse> = RecordCodecBuilder.mapCodec {
            it.group(
                ItemReferenceIdentifier.CODEC.fieldOf("target").forGetter(RiteEffectRemoveCurse::target),
                Curse.REGISTRY.holderByNameCodec().fieldOf("curse").forGetter(RiteEffectRemoveCurse::curseType),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("level", 1).forGetter(RiteEffectRemoveCurse::level),
                Codec
                    .mapPair(EntityPredicate.CODEC.fieldOf("predicate"), ExtraCodecs.POSITIVE_INT.fieldOf("buff"))
                    .codec()
                    .listOf()
                    .fieldOf("caster_buffs")
                    .forGetter(RiteEffectRemoveCurse::casterBuffs),
                Codec.unboundedMap(RiteEffectTransposeOres.STRING_NON_NEGATIVE_INT, ExtraCodecs.POSITIVE_INT)
                    .fieldOf("coven_buffs")
                    .forGetter(RiteEffectRemoveCurse::covenBuffs),
            ).apply(it, ::RiteEffectRemoveCurse)
        }
    }
}
