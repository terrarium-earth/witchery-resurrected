package net.msrandom.witchery.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.util.TeleportationUtil
import net.msrandom.witchery.util.isAir
import kotlin.math.min

class BlockVoidBramble(properties: Properties) : BaseEntityBlock(properties) {
    override fun codec(): MapCodec<BlockVoidBramble> = simpleCodec(::BlockVoidBramble)

    override fun getShape(state: BlockState, source: BlockGetter, pos: BlockPos, collisionContext: CollisionContext): VoxelShape = AABB

    override fun entityInside(state: BlockState, world: Level, pos: BlockPos, entity: Entity) {
        if (!world.isClientSide && entity is LivingEntity) {
            teleportRandomly(world, pos, entity, 500)
        }
    }

    override fun animateTick(state: BlockState, world: Level, pos: BlockPos, random: RandomSource) {
        if (random.nextBoolean()) {
            val particleX = pos.x + random.nextDouble()
            val particleY = pos.y + random.nextDouble() * 0.3 + 0.65
            val particleZ = pos.z + random.nextDouble()
            world.addParticle(ParticleTypes.PORTAL, particleX, particleY, particleZ, 0.0, -1.2, 0.0)
        }
    }

    override fun attack(state: BlockState, level: Level, pos: BlockPos, player: Player) {
        if (level.isClientSide) {
            return
        }

        val entity = WitcheryTileEntities.VOID_BRAMBLE.getBlockEntity(level, pos)
        if (entity == null || !(player.abilities.instabuild || player.uuid == entity.ownerUUID)) {
            return
        }

        var dy = pos
        while (level.getBlockState(dy).block === this) {
            level.removeBlock(dy, false)
            level.addFreshEntity(ItemEntity(level, 0.5 + dy.x, 0.5 + dy.y, 0.5 + dy.z, ItemStack(this)))
            dy = dy.above()
        }
    }

    override fun setPlacedBy(world: Level, pos: BlockPos, state: BlockState, entity: LivingEntity?, stack: ItemStack) {
        if (!world.isClientSide && entity is Player) {
            WitcheryTileEntities.VOID_BRAMBLE.getBlockEntity(world, pos)?.setOwner(entity)
        }
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = WitcheryTileEntities.VOID_BRAMBLE.create(pos, state)

    override fun getRenderShape(state: BlockState) = RenderShape.MODEL

    companion object {
        private val AABB = Shapes.box(0.050000012, 0.0, 0.050000012, 0.95, 1.0, 0.95)

        @JvmStatic
        fun teleportRandomly(world: Level, pos: BlockPos, entity: Entity, distance: Int) {
            var position = pos
            val doubleDistance = distance * 2
            position = position.offset(world.random.nextInt(doubleDistance) - distance, 0, world.random.nextInt(doubleDistance) - distance)
            val maxY = min((position.y + 64).toDouble(), 250.0).toInt()
            while (!world.getBlockState(position).isSolid && position.y >= 0) {
                position = position.below()
            }
            while ((!world.getBlockState(position).isSolid ||
                        world.getBlockState(position).block === Blocks.BEDROCK ||
                        !world.isAir(position.above()) ||
                        !world.isAir(position.above(2)) ||
                        !world.isAir(position.above(3))) &&
                position.y < maxY
            ) {
                position = position.above()
            }
            if (position.y in 1 until maxY) {
                TeleportationUtil.teleport(position.above(), world.dimension(), entity)
            }
        }
    }
}
