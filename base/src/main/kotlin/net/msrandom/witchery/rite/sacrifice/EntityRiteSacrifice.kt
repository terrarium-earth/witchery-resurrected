package net.msrandom.witchery.rite.sacrifice

import com.mojang.serialization.Codec
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Unit
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.rite.effect.RiteEffect
import net.msrandom.witchery.util.WitcheryBookUtils
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.randomPitch

class EntityRiteSacrifice(
    val entities: HolderSet<EntityType<*>>,
    val fleeBehavior: FleeBehavior = FleeBehavior.Fail,
) : RiteSacrifice<EntityRiteSacrifice.MatchContext, Unit, Unit>() {
    override val type get() = Type

    override fun prepareIfMatches(
        world: Level,
        pos: BlockPos,
        maxDistance: Int,
        matchActions: MutableList<Runnable>,
        context: MatchContext,
    ): SacrificeMatchResult<Unit> {
        if (fleeBehavior == FleeBehavior.SubstituteWithCaster) {
            return EMPTY_MATCH_RESULT
        }

        val foundMobs = mutableListOf<Mob>()

        var found = false

        for (mob in context.mobs) {
            if (!mob.isRemoved && entities.contains(mob.type.builtInRegistryHolder()) && pos.distSqr(mob.blockPosition()) <= (maxDistance + 1) * (maxDistance + 1)) {
                found = true
                foundMobs.add(mob)
                break
            }
        }

        if (!found) {
            return SacrificeMatchResult.Failure(RiteEffect.translatedError("missing_creature_sacrifice"))
        }

        matchActions.add {
            context.mobs.removeAll(foundMobs)
        }

        return EMPTY_MATCH_RESULT
    }

    override fun consume(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        matchResult: Unit,
        processingContext: Unit,
    ): SacrificeConsumptionResult {
        val maxDistance = ritual.rite.maxDistance + 1

        var found = false
        val playerCandidates = mutableListOf<Player>()

        for (entity in level.getEntitiesOfClass(LivingEntity::class.java, ritual.bounds)) {
            if (pos.distSqr(entity.blockPosition()) > maxDistance * maxDistance) {
                continue
            }

            if (entity !is Mob) {
                if (fleeBehavior == FleeBehavior.SubstituteWithCaster) {
                    if (entity is Player) {
                        playerCandidates.add(entity)
                    }
                }

                continue
            }

            entity.remove(Entity.RemovalReason.KILLED)

            level.playSound(
                null,
                entity.blockPosition(),
                SoundEvents.ITEM_PICKUP,
                SoundSource.PLAYERS,
                0.5f,
                entity.randomPitch,
            )

            level.addNewParticles(ParticleTypes.PORTAL, entity.x, entity.y, entity.z, yOffset = 2.0)
            found = true
            break
        }

        if (!found) {
            when (fleeBehavior) {
                FleeBehavior.Fail -> {
                    RiteEffect.sendError("missing_creature_sacrifice", ritual.findInitiatingPlayer(level))

                    return SacrificeConsumptionResult.Failed
                }

                FleeBehavior.SubstituteWithCaster -> {
                    if (playerCandidates.isNotEmpty()) {
                        TODO("Behavior for player sacrifice substitution")
                    }

                    return SacrificeConsumptionResult.Ongoing
                }
            }
        }

        return SacrificeConsumptionResult.Successful
    }

    override fun getDescription(time: Float) = listOf(
        // TODO a translation key for this would be nice
        ">".asComponent
            .withStyle(ChatFormatting.DARK_GRAY)
            .append(" ")
            .append(
                WitcheryBookUtils.getCurrentName(
                    entities.map {
                        {
                            it.value().description.copy().withStyle(ChatFormatting.BLACK)
                        }
                    },
                    time
                )
            )
    )

    override fun processingContext() = Unit.INSTANCE

    data class MatchContext(val mobs: MutableList<Mob>)

    enum class FleeBehavior {
        Fail,
        SubstituteWithCaster,
    }

    object Type : NoContextSacrificeType<MatchContext> {
        override val key get() = "entities"

        // TODO Include flee behavior
        override val codec: Codec<EntityRiteSacrifice> = RegistryCodecs
            .homogeneousList(Registries.ENTITY_TYPE)
            .xmap(::EntityRiteSacrifice, EntityRiteSacrifice::entities)

        override val streamCodec: StreamCodec<RegistryFriendlyByteBuf, EntityRiteSacrifice> =
            ByteBufCodecs.holderSet(Registries.ENTITY_TYPE).map(::EntityRiteSacrifice, EntityRiteSacrifice::entities)

        override fun prepareMatchContext(
            level: Level,
            pos: BlockPos,
            maxDistance: Int,
            bounds: AABB,
            circlesFound: List<RitualCircle>,
        ) = MatchContext(level.getEntitiesOfClass(Mob::class.java, bounds))
    }
}
