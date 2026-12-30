package net.msrandom.witchery.rite.effect

import com.mojang.datafixers.util.Pair
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.ChatFormatting
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.Unit
import net.minecraft.world.level.Level
import net.msrandom.events.EventArgs
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.AreaMarkerRegistry
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.init.WitcheryPointsOfInterest
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.init.items.WitcheryPoppetItems
import net.msrandom.witchery.item.ItemTaglockKit
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.curse.Curse
import net.msrandom.witchery.rite.curse.Curse.Companion.isCurseImmune
import net.msrandom.witchery.rite.sacrifice.ItemReferenceIdentifier
import net.msrandom.witchery.rite.sacrifice.ItemRiteSacrifice
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.component1
import net.msrandom.witchery.util.component2
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.sendOverlayMessage
import kotlin.collections.plus
import kotlin.math.max

class RiteEffectCurseCreature(
    private val target: ItemReferenceIdentifier,
    private val curseType: Holder<Curse>,
    private val level: Int,
    private val hunterArmorProtection: Boolean,
    private val casterBuffs: List<Pair<EntityPredicate, Int>>,
    private val covenBuffs: Map<Int, Int>,
) : SimpleRiteEffect() {
    override val type = WitcheryRiteEffectTypes.curse

    override fun update(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        context: Unit,
    ): RiteStep.Result {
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
                val finalLevel = max(curseLevel, currentLevel)
                WitcheryResurrected.BLACK_MAGIC_PERFORMED_EVENT.accept(curseMasterPlayer, EventArgs.EMPTY)
                var isImmune = hunterArmorProtection && curseMasterPlayer?.isCurseImmune == true

                if (!isImmune) {
                    isImmune = AreaMarkerRegistry.isProtectionActive(entity, WitcheryPointsOfInterest.brokenCurses)
                }

                if (!isImmune) {
                    val curseProtectionStrengthRequired = if (curseLevel > this.level) {
                        3
                    } else {
                        1
                    }

                    if (!WitcheryPoppetItems.voodooProtectionActivated(
                            curseMasterPlayer,
                            null,
                            entity,
                            curseProtectionStrengthRequired,
                        )
                    ) {
                        WitcheryDataExtensions.curses[entity] += (curseType to finalLevel)
                        cursed = true
                    }
                }

                if (isImmune) {
                    ritual.findInitiatingPlayer(level)?.sendOverlayMessage(
                        "rite.${WitcheryResurrected.MOD_ID}.magic_dissipating"
                            .asTranslated
                            .withStyle(ChatFormatting.RED)
                    )
                } else {
                    complete = true
                }
            }
        }

        if (!complete) {
            return RiteStep.Result.Abort
        }

        if (cursed) {
            level.playSound(
                null,
                pos.x + 0.5,
                pos.y + 0.1,
                pos.z + 0.5,
                SoundEvents.ENDER_DRAGON_GROWL,
                SoundSource.PLAYERS,
                0.5f,
                level.randomPitch
            )
            level.addNewParticles(ParticleTypes.FLAME, pos.x + 0.5, pos.y + 0.1, pos.z + 0.5, yOffset = 2.0)
        } else {
            level.playSound(
                null,
                pos.x + 0.5,
                pos.y + 0.1,
                pos.z + 0.5,
                SoundEvents.PLAYER_LEVELUP,
                SoundSource.PLAYERS,
                0.5f,
                level.randomPitch
            )
            level.addNewParticles(ParticleTypes.INSTANT_EFFECT, pos.x + 0.5, pos.y + 0.1, pos.z + 0.5, yOffset = 2.0)
        }

        return RiteStep.Result.Complete
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<RiteEffectCurseCreature> = RecordCodecBuilder.mapCodec {
            it.group(
                ItemReferenceIdentifier.CODEC.fieldOf("target").forGetter(RiteEffectCurseCreature::target),
                Curse.REGISTRY.holderByNameCodec().fieldOf("curse").forGetter(RiteEffectCurseCreature::curseType),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("level", 1).forGetter(RiteEffectCurseCreature::level),
                Codec.BOOL.optionalFieldOf("hunter_armor_protection", false)
                    .forGetter(RiteEffectCurseCreature::hunterArmorProtection),
                Codec
                    .mapPair(EntityPredicate.CODEC.fieldOf("predicate"), ExtraCodecs.POSITIVE_INT.fieldOf("buff"))
                    .codec()
                    .listOf()
                    .fieldOf("caster_buffs")
                    .forGetter(RiteEffectCurseCreature::casterBuffs),
                Codec.unboundedMap(RiteEffectTransposeOres.STRING_NON_NEGATIVE_INT, ExtraCodecs.POSITIVE_INT)
                    .fieldOf("coven_buffs")
                    .forGetter(RiteEffectCurseCreature::covenBuffs),
            ).apply(it, ::RiteEffectCurseCreature)
        }
    }
}
