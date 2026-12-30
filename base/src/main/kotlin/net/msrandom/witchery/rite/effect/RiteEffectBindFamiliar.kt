package net.msrandom.witchery.rite.effect

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.Unit
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.entity.familiar.FAMILIAR_BUFFS_MODIFIER_ID
import net.msrandom.witchery.entity.familiar.FamiliarInstance
import net.msrandom.witchery.entity.familiar.FamiliarNames
import net.msrandom.witchery.entity.familiar.boundFamiliarEntity
import net.msrandom.witchery.entity.familiar.familiarInfo
import net.msrandom.witchery.entity.familiar.familiarOwner
import net.msrandom.witchery.entity.familiar.saveFamiliarData
import net.msrandom.witchery.entity.visibility.EntityAlwaysVisibleManager
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.randomPitch
import java.util.*
import kotlin.collections.iterator
import kotlin.jvm.optionals.getOrNull

class RiteEffectBindFamiliar(private val radius: Int) : SimpleRiteEffect() {
    companion object {
        @JvmField
        val CODEC: MapCodec<RiteEffectBindFamiliar> = ExtraCodecs.NON_NEGATIVE_INT
            .optionalFieldOf("radius", 5)
            .xmap(::RiteEffectBindFamiliar, RiteEffectBindFamiliar::radius)

        @JvmField
        val TYPE = SimpleRiteEffectType(::CODEC)
    }

    override val type get() = WitcheryRiteEffectTypes.familiarBinding

    override fun update(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        context: Unit,
    ): RiteStep.Result {
        val bounds = AABB.encapsulatingFullBlocks(pos.offset(-radius, 0, -radius), pos.offset(radius, 1, radius))
        var bound = false
        val boundPlayers = hashSetOf<Player>()
        for (entity in level.getEntitiesOfClass(LivingEntity::class.java, bounds)) {
            if (entity !is OwnableEntity) {
                continue
            }

            val familiarInfo = entity.familiarInfo ?: continue
            val owner = entity.familiarOwner

            if (owner !is Player || pos.distToCenterSqr(entity.position()) > radius * radius) {
                continue
            }

            if (pos.distToCenterSqr(owner.position()) > radius * radius || owner in boundPlayers) {
                continue
            }

            owner.boundFamiliarEntity?.let { oldFamiliar ->
                val info = oldFamiliar.familiarInfo

                WitcheryDataExtensions.IS_FAMILIAR[oldFamiliar] = false
                EntityAlwaysVisibleManager.updateVisibility(oldFamiliar)

                if (info != null) {
                    for (attribute in info.boundAttributeBuffs.keys) {
                        entity.getAttribute(attribute)?.removeModifier(FAMILIAR_BUFFS_MODIFIER_ID)
                    }

                    val effectsToRemove = entity.activeEffects.filter {
                        it in info.boundEffects
                    }

                    for (effect in effectsToRemove) {
                        entity.removeEffect(effect.effect)
                    }

                    entity.absorptionAmount += info.unbindAbsorption
                }
            }

            val existingName = WitcheryDataExtensions.FAMILIAR_NAME[owner].getOrNull()

            if (existingName == null) {
                val customName = entity.customName

                val familiarName = if (customName == null) {
                    val name = FamiliarNames.NAMES[level.random.nextInt(FamiliarNames.NAMES.size)].asComponent

                    entity.customName = name

                    name
                } else {
                    customName
                }

                WitcheryDataExtensions.FAMILIAR_NAME[owner] = Optional.of(familiarName)
            } else {
                entity.customName = existingName
            }

            WitcheryDataExtensions.BOUND_FAMILIAR[owner] = Optional.of(
                FamiliarInstance(
                    entity.type,
                    entity.uuid,
                    entity.saveFamiliarData(),
                    true,
                )
            )

            WitcheryDataExtensions.IS_FAMILIAR[entity] = true
            EntityAlwaysVisibleManager.updateVisibility(entity)

            for ((attribute, bonus) in familiarInfo.boundAttributeBuffs) {
                entity.getAttribute(attribute)?.addOrReplacePermanentModifier(
                    AttributeModifier(
                        FAMILIAR_BUFFS_MODIFIER_ID,
                        bonus,
                        AttributeModifier.Operation.ADD_VALUE,
                    ),
                )
            }

            entity.health = entity.maxHealth

            for (effect in familiarInfo.boundEffects) {
                entity.addEffect(effect, owner)
            }

            familiarInfo.extraData.ifPresent {
                it.loadInto(entity)
            }

            boundPlayers += owner
            bound = true
        }

        if (!bound) {
            return RiteStep.Result.Abort
        }

        level.playSound(
            null,
            pos,
            SoundEvents.FIRE_EXTINGUISH,
            SoundSource.PLAYERS,
            0.5f,
            level.randomPitch,
        )

        level.addNewParticles(
            ParticleTypes.HEART,
            pos.x + 0.5,
            pos.y.toDouble(),
            pos.z + 0.5,
            0.0,
            60,
            3.0,
            3.0,
        )

        return RiteStep.Result.Complete
    }
}
