package net.msrandom.witchery.werewolves.rite.effect

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Unit
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.msrandom.events.EventArgs
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.block.entity.AreaMarkerRegistry
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryPointsOfInterest
import net.msrandom.witchery.init.getTraitLevel
import net.msrandom.witchery.init.items.WitcheryPoppetItems
import net.msrandom.witchery.item.ItemTaglockKit
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.curse.Curse.Companion.isCurseImmune
import net.msrandom.witchery.rite.effect.SimpleRiteEffect
import net.msrandom.witchery.rite.effect.SimpleRiteEffectType
import net.msrandom.witchery.rite.sacrifice.ItemReferenceIdentifier
import net.msrandom.witchery.rite.sacrifice.ItemRiteSacrifice
import net.msrandom.witchery.transformation.PlayerTrait.Companion.infect
import net.msrandom.witchery.transformation.PlayerTrait.Companion.resetTrait
import net.msrandom.witchery.util.*
import net.msrandom.witchery.werewolves.VillagerWerewolfState
import net.msrandom.witchery.werewolves.entity.EntityWolfman
import net.msrandom.witchery.werewolves.extensions.WerewolvesDataExtensions
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerTraits

class RiteEffectCurseOfTheWolf(private val target: ItemReferenceIdentifier, private val remove: Boolean) : SimpleRiteEffect() {
    override val type get() = TYPE

    override fun update(
        level: Level,
        position: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        context: Unit,
    ): RiteStep.Result {
        var complete = false
        var cursed = false
        val caster = ritual.findInitiatingPlayer(level)

        if (!level.isFullMoon) {
            caster?.sendOverlayMessage("rite.${WitcheryWerewolves.MOD_ID}.wolf_curse.not_full_moon".asTranslated.withStyle(ChatFormatting.RED))
            return RiteStep.Result.Abort
        }

        if (!ritual.hasCurseMastery(level)) {
            caster?.sendOverlayMessage("rite.${WitcheryWerewolves.MOD_ID}.wolf_curse.no_curse_mastery".asTranslated.withStyle(ChatFormatting.RED))
            return RiteStep.Result.Abort
        }

        if (ritual.covenSize < 6) {
            caster?.sendOverlayMessage("rite.${WitcheryWerewolves.MOD_ID}.wolf_curse.coven_not_full".asTranslated.withStyle(ChatFormatting.RED))

            return RiteStep.Result.Abort
        }

        val sacrificedItem =
            ritual.getContext(ItemRiteSacrifice.Type)?.sacrificedItems?.get(target) ?: return RiteStep.Result.Abort

        val entity = ItemTaglockKit.getBoundEntity(level, sacrificedItem.stack)
        if (entity == null) {
            return RiteStep.Result.Abort
        }

        if (!remove) {
            WitcheryResurrected.BLACK_MAGIC_PERFORMED_EVENT.accept(caster, EventArgs.EMPTY)
            var isImmune = entity.isCurseImmune
            if (!isImmune) {
                isImmune = AreaMarkerRegistry.isProtectionActive(entity, WitcheryPointsOfInterest.brokenCurses)
            }
            if (!isImmune && !WitcheryPoppetItems.voodooProtectionActivated(
                    caster,
                    ItemStack.EMPTY,
                    entity,
                    3
                )
            ) {
                var differentCreature = false
                if (entity is Player) {
                    /*
                                  TODO (vampires)
                                    if (!TransformationConfig.allowVampireWolfHybrids && playerEx.hasPlayerTrait(TransformationPlayerTraits.vampirism)) {
                                        curseMasterPlayer.sendOverlayMessage(
                                            ("rite." + WitcheryWerewolves.MOD_ID + ".wolf_curse.hybridsnotallow").asTranslated.withStyle(
                                                ChatFormatting.RED
                                            )
                                        )
                                    } else */

                    if (entity.infect(WerewolvesPlayerTraits.lycanthropy)) {
                        complete = true
                        cursed = true
                    } else {
                        caster?.sendOverlayMessage(
                            "rite.${WitcheryWerewolves.MOD_ID}.wolf_curse.already_cursed".asTranslated.withStyle(
                                ChatFormatting.RED
                            )
                        )
                    }
                } else if (entity is Villager) {
                    if (WerewolvesDataExtensions.WEREWOLF_STATE[entity] != VillagerWerewolfState.None) {
                        differentCreature = true
                    } else {
                        WerewolvesDataExtensions.WEREWOLF_STATE[entity] = VillagerWerewolfState.Infectious
                        complete = true
                        cursed = true
                    }
                } else {
                    differentCreature = true
                }

                if (differentCreature) {
                    caster?.sendOverlayMessage("rite.${WitcheryWerewolves.MOD_ID}.wolf_curse.unapplicable".asTranslated.withStyle(ChatFormatting.RED))
                }
            }

            if (isImmune) {
                caster?.sendOverlayMessage(("rite." + WitcheryWerewolves.MOD_ID + ".magic_dissipating").asTranslated.withStyle(ChatFormatting.RED))
            }
        } else {
            var notCursed = false
            if (entity is Player) {
                val werewolfLevel = entity.getTraitLevel(WerewolvesPlayerTraits.lycanthropy)

                if (werewolfLevel > 0) {
                    if (werewolfLevel == 1 || position.distToCenterSqr(entity.position()) <= 64.0) {
                        if (level.random.nextInt(4) != 0) {
                            entity.resetTrait(WerewolvesPlayerTraits.lycanthropy)
                        } else {
                            cursed = true
                        }
                        complete = true
                    } else {
                        caster?.sendOverlayMessage(
                            ("rite.${WitcheryWerewolves.MOD_ID}.wolf_curse.too_far").asTranslated.withStyle(
                                ChatFormatting.RED
                            )
                        )
                    }
                } else {
                    caster?.sendOverlayMessage("rite.${WitcheryWerewolves.MOD_ID}.wolf_curse.not_cursed".asTranslated.withStyle(ChatFormatting.RED))
                }
            } else if (entity is Villager) {
                if (WerewolvesDataExtensions.WEREWOLF_STATE[entity] != VillagerWerewolfState.None) {
                    WerewolvesDataExtensions.WEREWOLF_STATE[entity] = VillagerWerewolfState.None
                    complete = true
                } else {
                    notCursed = true
                }
            } else if (entity is EntityWolfman) {
                EntityWolfman.convertToCuredVillager(entity, entity.villagerData)
                complete = true
            } else {
                notCursed = true
            }

            if (notCursed) {
                caster?.sendOverlayMessage("rite.${WitcheryWerewolves.MOD_ID}.wolf_curse.not_cursed".asTranslated.withStyle(ChatFormatting.RED))
            }
        }

        if (!complete) {
            return RiteStep.Result.Abort
        }

        if (cursed) {
            level.playSound(
                null,
                position.x + 0.5,
                position.y + 0.1,
                position.z + 0.5,
                SoundEvents.ENDER_DRAGON_GROWL,
                SoundSource.PLAYERS,
                0.5f,
                level.randomPitch
            )
            level.addNewParticles(
                ParticleTypes.FLAME,
                position.x + 0.5,
                position.y + 0.1,
                position.z + 0.5,
                yOffset = 2.0
            )
        } else {
            level.playSound(
                null,
                position.x + 0.5,
                position.y + 0.1,
                position.z + 0.5,
                SoundEvents.PLAYER_LEVELUP,
                SoundSource.PLAYERS,
                0.5f,
                level.randomPitch
            )
            level.addNewParticles(
                ParticleTypes.INSTANT_EFFECT,
                position.x + 0.5,
                position.y + 0.1,
                position.z + 0.5,
                yOffset = 2.0
            )
        }

        return RiteStep.Result.Complete
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<RiteEffectCurseOfTheWolf> = RecordCodecBuilder.mapCodec {
            it.group(
                ItemReferenceIdentifier.CODEC.fieldOf("target").forGetter(RiteEffectCurseOfTheWolf::target),
                Codec.BOOL.fieldOf("remove").forGetter(RiteEffectCurseOfTheWolf::remove),
            ).apply(it, ::RiteEffectCurseOfTheWolf)
        }

        @JvmField
        val TYPE = SimpleRiteEffectType(::CODEC)
    }
}
