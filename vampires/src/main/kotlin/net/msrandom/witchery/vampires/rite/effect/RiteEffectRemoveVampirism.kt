package net.msrandom.witchery.vampires.rite.effect

import net.msrandom.witchery.vampires.WitcheryVampires
import com.mojang.serialization.MapCodec
import net.minecraft.world.entity.player.Player
import net.minecraft.sounds.SoundEvents
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundSource
import net.minecraft.core.BlockPos
import net.minecraft.ChatFormatting
import net.minecraft.util.Unit
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.entity.familiar.hasFamiliarPower
import net.msrandom.witchery.init.hasTrait
import net.msrandom.witchery.item.ItemTaglockKit
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.effect.SimpleRiteEffect
import net.msrandom.witchery.rite.effect.SimpleRiteEffectType
import net.msrandom.witchery.rite.sacrifice.ItemReferenceIdentifier
import net.msrandom.witchery.rite.sacrifice.ItemRiteSacrifice
import net.msrandom.witchery.tags.FamiliarTags
import net.msrandom.witchery.transformation.PlayerTrait.Companion.resetTrait
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.sendOverlayMessage
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits

class RiteEffectRemoveVampirism(private val target: ItemReferenceIdentifier) : SimpleRiteEffect() {
    override val type get() = TYPE

    override fun update(level: Level, position: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.Result {
        var complete = false
        var cursed = false
        val curseMasterPlayer = ritual.findInitiatingPlayer(level)

        // TODO Use unique translation keys
        if (!ritual.hasCurseMastery(level)) {
            curseMasterPlayer?.sendOverlayMessage(translatedError("wolf_curse.no_curse_mastery").withStyle(ChatFormatting.RED))
            return RiteStep.Result.Abort
        }

        if (ritual.covenSize < 6) {
            curseMasterPlayer?.sendOverlayMessage(translatedError("wolf_curse.coven_not_full").withStyle(ChatFormatting.RED))
            return RiteStep.Result.Abort
        }

        val sacrificedItem = ritual.getContext(ItemRiteSacrifice.Type)?.sacrificedItems?.get(target) ?: return RiteStep.Result.Abort

        val entity = ItemTaglockKit.getBoundEntity(level, sacrificedItem.stack) ?: return RiteStep.Result.Abort

        if (entity !is Player) {
            curseMasterPlayer?.sendOverlayMessage("rite.${WitcheryVampires.MOD_ID}.wolf_curse.not_cursed".asTranslated.withStyle(ChatFormatting.RED))
            return RiteStep.Result.Abort
        }

        if (!entity.hasTrait(VampiresPlayerTraits.vampirism)) {
            curseMasterPlayer?.sendOverlayMessage("rite.${WitcheryVampires.MOD_ID}.wolf_curse.not_cursed".asTranslated.withStyle(ChatFormatting.RED))

            return RiteStep.Result.Abort
        }

        if (position.distToCenterSqr(entity.position()) <= 64.0) {
            if (level.random.nextInt(4) != 0) {
                entity.resetTrait(VampiresPlayerTraits.vampirism)
            } else {
                cursed = true
            }

            complete = true
        } else {
            curseMasterPlayer?.sendOverlayMessage("rite.${WitcheryVampires.MOD_ID}.remove_vampirism.too_far".asTranslated.withStyle(ChatFormatting.RED))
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
        val CODEC: MapCodec<RiteEffectRemoveVampirism> = ItemReferenceIdentifier.CODEC.fieldOf("target").xmap(::RiteEffectRemoveVampirism, RiteEffectRemoveVampirism::target)

        @JvmField
        val TYPE = SimpleRiteEffectType(::CODEC)
    }
}
