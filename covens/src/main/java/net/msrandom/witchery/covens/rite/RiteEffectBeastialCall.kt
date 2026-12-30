package net.msrandom.witchery.covens.rite

import net.msrandom.witchery.covens.WitcheryCovens
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.core.registries.Registries
import net.minecraft.sounds.SoundSource
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.Unit
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.effect.SimpleRiteEffect
import net.msrandom.witchery.rite.effect.SimpleRiteEffectType
import net.msrandom.witchery.util.TeleportationUtil.teleport
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.sendOverlayMessage
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.entity.EntityTeleportEvent

class RiteEffectBeastialCall(
    private val radius: Float,
    private val height: Float,
    private val entities: HolderSet<EntityType<*>?>
) : SimpleRiteEffect() {
    override val type
        get() = TYPE

    override val runInterval get() = 60

    private fun axisRange(
        axisDirection: Boolean,
        edge: Float,
        positiveStart: Float = 0f,
    ) = if (axisDirection) {
        positiveStart..edge
    } else {
        edge..0f
    }

    private fun callBeasts(world: Level, pos: BlockPos, directionIndex: Int) {
        val axisDirections = DIRECTIONS[directionIndex]

        val xRange = axisRange(axisDirections.first, radius)
        val yRange = axisRange(axisDirections.second, height, 1f)
        val zRange = axisRange(axisDirections.third, radius)

        val bounds = AABB(
            pos.x + 0.5 + xRange.start,
            (pos.y + yRange.start).toDouble(),
            pos.z + 0.5 + zRange.start,
            pos.x + 0.5 + xRange.endInclusive,
            (pos.y + yRange.endInclusive).toDouble(),
            pos.z + 0.5 + zRange.endInclusive,
        )

        var count = 0
        val minDistanceSq = 32
        val entities = world.getEntitiesOfClass(PathfinderMob::class.java, bounds) { entity ->
            !entities.contains(entity.type.builtInRegistryHolder()) || !(pos.distToCenterSqr(entity.position()) > minDistanceSq)
        }

        for (target in entities) {
            val newX = pos.x - 1.5 + world.random.nextInt(5)
            val newZ = pos.z - 1.5 + world.random.nextInt(5)

            val event = EntityTeleportEvent(target, newX, pos.y.toDouble(), newZ)

            NeoForge.EVENT_BUS.post(event)

            if (event.isCanceled()) {
                continue
            }

            teleport(newX, pos.y.toDouble(), newZ, world.dimension(), target)

            if (++count >= 2) {
                break
            }
        }
    }

    override fun update(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        context: Unit,
    ): RiteStep.Result {
        if (ritual.covenSize < 3) {
            val player = ritual.findInitiatingPlayer(level)

            level.playSound(
                null,
                pos,
                WitcherySounds.GENERIC_FAILURE.value(),
                player?.soundSource ?: SoundSource.PLAYERS,
                0.5f,
                level.randomPitch,
            )

            player?.sendOverlayMessage("rite.${WitcheryCovens.MOD_ID}.weak_coven".asTranslated.withStyle(ChatFormatting.RED))

            return RiteStep.Result.Abort
        }

        val stage = ticks / runInterval
        this.callBeasts(level, pos, stage % DIRECTIONS.size)

        return if (stage >= 249) {
            RiteStep.Result.Complete
        } else {
            RiteStep.Result.Ongoing
        }
    }

    companion object {
        private val DIRECTIONS = listOf(
            Triple(true, false, false),
            Triple(false, false, false),
            Triple(true, false, true),
            Triple(false, false, true),
            Triple(false, true, false),
            Triple(true, true, true),
            Triple(false, true, true),
            Triple(true, true, false),
        )

        @JvmField
        val CODEC: MapCodec<RiteEffectBeastialCall> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("radius", 128f).forGetter(RiteEffectBeastialCall::radius),
                ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("height", 8f).forGetter(RiteEffectBeastialCall::height),
                RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE).fieldOf("entities")
                    .forGetter(RiteEffectBeastialCall::entities),
            ).apply(instance, ::RiteEffectBeastialCall)
        }

        @JvmField
        val TYPE = SimpleRiteEffectType(::CODEC)
    }
}
