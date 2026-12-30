package net.msrandom.witchery.rite.effect

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Unit
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.items.WitcheryPoppetItems.poppetProtectionPoppet
import net.msrandom.witchery.init.items.WitcheryPoppetItems.usePoppet
import net.msrandom.witchery.init.items.WitcheryPoppetItems.voodooProtection
import net.msrandom.witchery.item.ItemTaglockKit.Companion.getBoundEntity
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.sacrifice.ItemReferenceIdentifier
import net.msrandom.witchery.rite.sacrifice.ItemRiteSacrifice
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.sendOverlayMessage

class RiteEffectCursePoppets(private val target: ItemReferenceIdentifier) : SimpleRiteEffect() {
    override val type
        get() = TYPE

    override fun update(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        context: Unit,
    ): RiteStep.Result {
        if (!level.isClientSide) {
            var complete = false
            val curseMasterPlayer = ritual.getActivePlayer(level)

            if (curseMasterPlayer != null) {
                val sacrificedItem = ritual.getContext(ItemRiteSacrifice.Type)!!.sacrificedItems[target]
                if (sacrificedItem != null) {
                    val entity = getBoundEntity(level, sacrificedItem.stack)

                    if (entity != null && !poppetProtectionActivated(curseMasterPlayer, entity)) {
                        destroyAntiVoodooPoppets(entity)
                    }

                    complete = true
                }
            }

            ritual.findInitiatingPlayer(level)?.sendOverlayMessage("rite.${WitcheryResurrected.MOD_ID}.no_curse_mastery".asTranslated)

            if (!complete) {
                return RiteStep.Result.Abort
            }

            level.playSound(
                null,
                pos.x + 0.5,
                pos.y + 0.1,
                pos.z + 0.5,
                SoundEvents.ENDER_DRAGON_GROWL,
                SoundSource.PLAYERS,
                0.5f,
                level.randomPitch,
            )

            level.addNewParticles(
                ParticleTypes.FLAME,
                pos.x + 0.5,
                pos.y + 0.1,
                pos.z + 0.5,
                0.0,
                20,
                1.0,
                2.0,
            )
        }

        return RiteStep.Result.Complete
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<RiteEffectCursePoppets> = ItemReferenceIdentifier.CODEC
            .fieldOf("target")
            .xmap(::RiteEffectCursePoppets, RiteEffectCursePoppets::target)

        @JvmField
        val TYPE = SimpleRiteEffectType(::CODEC)

        private fun poppetProtectionActivated(
            attackingEntity: Player,
            targetEntity: LivingEntity?,
        ): Boolean {
            if (targetEntity !is Player) {
                return false
            }

            val defenseStack = usePoppet(poppetProtectionPoppet, targetEntity, 350)

            if (defenseStack == null || attackingEntity.level().isClientSide) {
                return false
            }

            val lightning = EntityType.LIGHTNING_BOLT.create(attackingEntity.level())
            lightning!!.moveTo(attackingEntity.position())
            attackingEntity.level().addFreshEntity(lightning)

            return true
        }

        private fun destroyAntiVoodooPoppets(targetEntity: LivingEntity) {
            if (targetEntity !is Player) {
                return
            }

            repeat(10) {
                if (usePoppet(voodooProtection, targetEntity) == null) {
                    return
                }
            }
        }
    }
}
