package net.msrandom.witchery.werewolves

import net.minecraft.ChatFormatting
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.ChunkPos
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.client.sendToServer
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.init.*
import net.msrandom.witchery.network.WitcheryInlineNetworkPacket
import net.msrandom.witchery.tags.contains
import net.msrandom.witchery.util.*
import net.msrandom.witchery.util.Cooldown.Companion.isReady
import net.msrandom.witchery.util.Cooldown.Companion.reset
import net.msrandom.witchery.werewolves.client.TransformationSounds
import net.msrandom.witchery.werewolves.extensions.WerewolvesDataExtensions
import net.msrandom.witchery.werewolves.item.WerewolvesItems
import net.msrandom.witchery.werewolves.traits.HowlQuestState
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerForms
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerTraits
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent

object PacketHowl : WitcheryInlineNetworkPacket {
    @JvmField
    val TYPE = CustomPacketPayload.Type<PacketHowl>(WitcheryWerewolves.identifier("howl"))

    override fun apply(player: Player) {
        val werewolfLevel = player.getTraitLevel(WerewolvesPlayerTraits.lycanthropy)
        val howlQuestState = WerewolvesDataExtensions.HOWL_QUEST_STATE[player]
        if (werewolfLevel == 6 && player.currentForm?.`is`(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG) == true && howlQuestState is HowlQuestState.Started && !player.level().isDay) {
            player.playSoundAt(TransformationSounds.ENTITY_WEREWOLF_HOWL, volume = 1f)

            if (!howlQuestState.chunks.add(ChunkPos(player.blockPosition()))) {
                player.sendOverlayMessage("${WitcheryWerewolves.MOD_ID}.werewolf.already_visited_chunk".asTranslated.withStyle(ChatFormatting.RED))
            }
        } else if (werewolfLevel >= 8 && player.currentForm?.`is`(WerewolvesPlayerForms.WOLF) == true) {
            if (player.abilities.instabuild || WerewolvesDataExtensions.HOWL_COOLDOWN.isReady(player)) {
                player.playSoundAt(TransformationSounds.ENTITY_WEREWOLF_HOWL, volume = 1f)
                WerewolvesDataExtensions.HOWL_COOLDOWN.reset(player)
                repeat(2 + player.level().random.nextInt(werewolfLevel - 7)) {
                    val creature = player.level().summonEntity(EntityType.WOLF, MobSpawnType.TRIGGERED, player.blockPosition(), 1, 6) {
                        level().addNewParticles(ParticleTypes.SMOKE, x, y, z, 0.0, 20, 1.0, bbHeight.toDouble())
                        target = player.lastHurtMob
                    }

                    if (creature != null) {
                        // TODO (release, brewing?) should probably have custom handling rather than just reusing mortal coil
                        // creature.addEffect(MobEffectInstance(WitcheryMobEffects.MORTAL_COIL, 200))
                        creature.setTame(true, false)
                        creature.ownerUUID = player.uuid
                        creature.skipDropExperience()
                        creature.withoutLoot()
                    }
                }
            } else {
                player.playSoundAt(TransformationSounds.ENTITY_WEREWOLF_HOWL, volume = 1f)
            }
        } else if (werewolfLevel >= 7 && player.currentForm?.`is`(WerewolvesPlayerForms.WOLFMAN) == true) {
            if (player.abilities.instabuild || WerewolvesDataExtensions.HOWL_COOLDOWN.isReady(player)) {
                player.playSoundAt(TransformationSounds.ENTITY_WEREWOLF_HOWL, volume = 1f)
                WerewolvesDataExtensions.HOWL_COOLDOWN.reset(player)
                val radius = 16.0
                val entities = player.level().getEntitiesOfClass(LivingEntity::class.java, player.boundingBox.inflate(radius, radius, radius))
                for (entity in entities) {
                    if (entity !in WitcheryWerewolves.LYCANTHROPE/* && !entity.isVampire()*/) {
                        entity.addEffect(MobEffectInstance(WitcheryMobEffects.PARALYZED, (player.random.nextInt(werewolfLevel - 6) + 4) * 20, 3))
                    }
                }
            } else {
                player.playSoundAt(WitcherySounds.GENERIC_FAILURE, volume = 1f)
            }
        }
    }

    override fun type() = TYPE
}

fun howl(event: PlayerInteractEvent): InteractionResult? {
    val player = event.entity

    val currentForm = player.currentForm ?: return null

    if (!currentForm.`is`(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG)) {
        return null
    }

    if (event.hand == InteractionHand.MAIN_HAND && player.xRot == -90.0f && player.isShiftKeyDown) {
        if (event.level.isClientSide) {
            sendToServer(PacketHowl)
            return InteractionResult.SUCCESS
        } else {
            return InteractionResult.CONSUME
        }
    }

    if (currentForm.`is`(WerewolvesPlayerForms.WOLFMAN) && !event.itemStack.isEmpty && !event.itemStack.`is`(WerewolvesItems.moonCharm)) {
        return InteractionResult.FAIL
    }

    return null
}
