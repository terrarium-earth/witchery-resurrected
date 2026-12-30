package net.msrandom.witchery.infusions.rite

import net.msrandom.witchery.infusions.WitcheryInfusions
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.TagKey
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.Unit
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.infusions.infusion.Infusion
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.effect.SimpleRiteEffect
import net.msrandom.witchery.rite.effect.SimpleRiteEffectType
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch

class RiteEffectInfusePlayers(private val infusion: Infusion, private val radius: Int) : SimpleRiteEffect() {
    override val type get() = TYPE

    override fun update(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.Result {
        val damageSource = level.damageSources().source(INFUSION_DAMAGE_TYPE)

        val r = radius
        val bounds = AABB.encapsulatingFullBlocks(pos.offset(-r, 0, -r), pos.offset(r, 1, r))
        for (player in level.getEntitiesOfClass(Player::class.java, bounds)) {
            if (pos.distToCenterSqr(player.position()) <= r * r) {
                player.hurt(damageSource, 100.0f)

                if (player.health <= 0.1f) {
                    continue
                }

                infusion.infuse(player)
            }
        }

        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5f, level.randomPitch)
        level.addNewParticles(
            ParticleTypes.EXPLOSION_EMITTER,
            pos.x + 0.5,
            pos.y.toDouble(),
            pos.z + 0.5,
            count = 60,
            xOffset = 3.0,
            yOffset = 3.0,
        )

        return RiteStep.Result.Complete
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<RiteEffectInfusePlayers> = RecordCodecBuilder.mapCodec {
            it.group(
                Infusion.REGISTRY.byNameCodec().fieldOf("infusion").forGetter(RiteEffectInfusePlayers::infusion),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("radius", 4).forGetter(RiteEffectInfusePlayers::radius),
            ).apply(it, ::RiteEffectInfusePlayers)
        }

        @JvmField
        val TYPE = SimpleRiteEffectType(::CODEC)

        @JvmField
        val INFUSION_DAMAGE_TYPE: ResourceKey<DamageType> = ResourceKey.create(Registries.DAMAGE_TYPE, WitcheryInfusions.identifier("infusion"))

        @JvmField
        val BYPASS_TOTEM_OF_UNDYING: TagKey<DamageType> = TagKey.create(Registries.DAMAGE_TYPE, WitcheryInfusions.identifier("bypass_totem_of_undying"))
    }
}
