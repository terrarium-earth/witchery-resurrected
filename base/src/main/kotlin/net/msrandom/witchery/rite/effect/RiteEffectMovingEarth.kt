package net.msrandom.witchery.rite.effect

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.Unit
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.util.CircleUtils
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.checkPlayerPermissions
import net.msrandom.witchery.util.randomPitch
import net.neoforged.neoforge.common.Tags

class RiteEffectMovingEarth(private val radius: Int, private val height: Int) : SimpleRiteEffect() {
    override val type get() = WitcheryRiteEffectTypes.movingEarth

    override val runInterval: Int
        get() = 5

    override fun update(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.Result {
        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5f, level.randomPitch)
        level.addNewParticles(ParticleTypes.PORTAL, pos.x + 0.5, pos.y.toDouble(), pos.z + 0.5, xOffset = 0.5)

        return RiteStep.Result.Upkeep
    }

    override fun upkeep(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.UpkeepResult {
        val radius = radius + ritual.covenSize * 2
        val yOffset = radius * 2
        var depth = pos.above(yOffset)

        while (depth.y >= pos.y - height) {
            val topLayer = depth.y == pos.y - 1

            CircleUtils.filled(radius + 1, { x, z ->
                updateBlock(
                    level,
                    depth.offset(x, 0, z),
                    false,
                    z == radius || z == -radius,
                    topLayer,
                    ritual.findInitiatingPlayer(level),
                )
            }, { x, z ->
                updateBlock(
                    level,
                    depth.offset(x, 0, z),
                    true,
                    z == radius || z == -radius,
                    topLayer,
                    ritual.findInitiatingPlayer(level),
                )
            })
            depth = depth.below()
        }

        val bounds = AABB.encapsulatingFullBlocks(pos.offset(-radius, 0, -radius), pos.offset(radius, yOffset, radius))
        for (entity in level.getEntitiesOfClass(Entity::class.java, bounds)) {
            if (pos.distSqr(entity.blockPosition()) <= radius * radius) {
                if (entity is LivingEntity) {
                    entity.teleportTo(entity.x, entity.y + 1.0, entity.z)
                } else {
                    entity.noPhysics = true
                    entity.setPos(entity.x, entity.y + 1.0, entity.z)
                    entity.noPhysics = false
                }
            }
        }

        val stage = (ticks / runInterval)

        return if (stage < height - 2) {
            RiteStep.UpkeepResult.Ongoing
        } else {
            RiteStep.UpkeepResult.Complete
        }
    }

    private fun relocationNotSupported(block: BlockState): Boolean {
        return block.`is`(Tags.Blocks.RELOCATION_NOT_SUPPORTED) || block.`is`(Blocks.BEDROCK)
    }

    private fun updateBlock(level: Level, pos: BlockPos, edgeX: Boolean, edgeZ: Boolean, topLayer: Boolean, actor: Player?) {
        val state = level.getBlockState(pos)
        val highBlock = level.getBlockState(pos.above())

        if (!level.checkPlayerPermissions(actor, pos) || !level.checkPlayerPermissions(actor, pos.above())) {
            return
        }

        val lowBlock = level.getBlockState(pos.below())

        if (state.isAir || relocationNotSupported(state) || relocationNotSupported(highBlock) || relocationNotSupported(lowBlock)) {
            return
        }

        if (!topLayer && (edgeZ || edgeX) && level.random.nextInt(7) == 0) {
            return
        }

        if (!state.hasBlockEntity()) {
            level.setBlock(pos.above(), state, Block.UPDATE_CLIENTS)
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS)
            return
        }

        val blockEntity = level.getBlockEntity(pos)

        // TODO (necromancy)
        if (blockEntity == null /*|| ((block instanceof BlockFetish) && ((BlockFetish) block).isSpectral())*/) {
            return
        }

        val newBlockEntity = blockEntity.type.create(pos.above(), state)
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS)
        level.setBlock(pos.above(), state, Block.UPDATE_CLIENTS)

        if (newBlockEntity != null) {
            val registries = level.registryAccess()

            newBlockEntity.loadWithComponents(blockEntity.saveWithoutMetadata(registries), registries)
            level.setBlockEntity(newBlockEntity)
        }

        blockEntity.clearRemoved()
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<RiteEffectMovingEarth> = RecordCodecBuilder.mapCodec {
            it.group(
                ExtraCodecs.POSITIVE_INT.fieldOf("radius").forGetter(RiteEffectMovingEarth::radius),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("height", 8).forGetter(RiteEffectMovingEarth::height),
            ).apply(it, ::RiteEffectMovingEarth)
        }
    }
}
