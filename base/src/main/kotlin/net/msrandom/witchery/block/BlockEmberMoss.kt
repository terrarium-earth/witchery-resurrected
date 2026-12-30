package net.msrandom.witchery.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.BlockTags
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.BushBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.pathfinder.PathType
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.spreadPlant
import net.neoforged.neoforge.common.IShearable

// TODO loot table with shearing
class BlockEmberMoss(properties: Properties) : BushBlock(properties), IShearable {
    override fun codec(): MapCodec<BlockEmberMoss> = simpleCodec(::BlockEmberMoss)

    override fun getShape(state: BlockState, source: BlockGetter, pos: BlockPos, collisionContext: CollisionContext): VoxelShape =
        AABB

    override fun getBlockPathType(state: BlockState, level: BlockGetter, pos: BlockPos, mob: Mob?) =
        PathType.DAMAGE_FIRE

    override fun entityInside(state: BlockState, world: Level, pos: BlockPos, entity: Entity) {
        if (!world.isClientSide && entity is LivingEntity && !entity.isOnFire() && !entity.fireImmune() && (entity !is Player || !entity.abilities.instabuild)) {
            entity.igniteForSeconds(3f)
            world.playSound(null, pos.x + 0.5, pos.y + 0.05, pos.z + 0.5, SoundEvents.GHAST_SHOOT, entity.getSoundSource(), 0.5f, world.randomPitch)
            world.addNewParticles(ParticleTypes.FLAME, pos.x + 0.5, pos.y + 0.05, pos.z + 0.5, xOffset = 0.5)
        }
    }

    override fun randomTick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
        var position = pos

        if (level.random.nextInt(6) != 0) {
            return
        }

        spreadPlant(level, this, pos, random) {
            val state = level.getBlockState(it.below())

            state.canSurvive(level, it.below()) && (state.`is`(BlockTags.DIRT) || state.`is`(BlockTags.SAND) || state.`is`(Blocks.FARMLAND))
        }
    }

    override fun animateTick(state: BlockState, world: Level, pos: BlockPos, random: RandomSource) {
        if (random.nextInt(100) == 0) {
            val particleX = (pos.x + 0.2f + random.nextFloat() * 0.8f).toDouble()
            val particleY = (pos.y + 0.15f + random.nextFloat() * 0.3f).toDouble()
            val particleZ = (pos.z + 0.2f + random.nextFloat() * 0.8f).toDouble()
            world.addParticle(ParticleTypes.FLAME, particleX, particleY, particleZ, 0.0, 0.0, 0.0)
        }
    }

    override fun canSurvive(state: BlockState, levelReader: LevelReader, pos: BlockPos): Boolean {
        return super.canSurvive(state, levelReader, pos) && levelReader.getBlockState(pos.below()).isSolid
    }

    override fun mayPlaceOn(state: BlockState, blockGetter: BlockGetter, pos: BlockPos): Boolean {
        return state.isSolidRender(blockGetter, pos)
    }

    companion object {
        private val AABB = Shapes.box(0.1, 0.0, 0.1, 0.9, 0.4, 0.9)
    }
}
