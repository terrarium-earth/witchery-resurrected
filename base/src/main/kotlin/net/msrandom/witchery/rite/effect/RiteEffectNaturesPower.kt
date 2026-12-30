package net.msrandom.witchery.rite.effect

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.advancements.critereon.BlockPredicate
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.BlockTags
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.Unit
import net.minecraft.util.random.SimpleWeightedRandomList
import net.minecraft.world.item.BoneMealItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.util.CircleUtils
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.checkPlayerPermissions
import net.msrandom.witchery.util.isAir
import kotlin.jvm.optionals.getOrNull

class RiteEffectNaturesPower(
    private val radius: Int,
    private val height: Int,
    private val duration: Int,
    private val expanse: Int,
    val replaceableBlocks: BlockPredicate,
    private val placeableBlocks: SimpleWeightedRandomList<BlockState>,
) : SimpleRiteEffect() {
    override val type get() = WitcheryRiteEffectTypes.naturesPower

    override fun update(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.Result {
        return RiteStep.Result.Upkeep
    }

    override fun upkeep(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.UpkeepResult {
        var pos = pos

        val stage = (ticks / runInterval) + 1
        if (stage >= duration + ritual.covenSize * 5) {
            return RiteStep.UpkeepResult.Complete
        }

        val modradius = radius + ritual.covenSize * 2
        pos = pos.offset(level.random.nextInt(modradius * 2) - modradius, -1, level.random.nextInt(modradius * 2) - modradius)
        var height = -1
        level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, pos.above(2), 0)
        var state = level.getBlockState(pos)
        if (!state.isSolid || !level.isAir(pos.above())) {
            for (h in 1 until this.height) {
                state = level.getBlockState(pos.above(h))
                if (state.isSolid && level.isAir(pos.above(h + 1))) {
                    height = h
                    break
                }

                state = level.getBlockState(pos.below(h))
                val p = pos.below(h - 1)
                if (state.isSolid && (level.isAir(p) || level.getBlockState(p).block === Blocks.SNOW)) {
                    height = -h
                    break
                }
            }
        } else {
            height = 0
        }

        if (height != -1) {
            level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, pos.above(height + 1), 0)
            val circleRadius = expanse + 1
            val actor = ritual.findInitiatingPlayer(level)

            CircleUtils.filled(circleRadius + 1, { x, z ->
                val p = pos.offset(x, height, z)

                updateBlock(level, p, actor)
            }, { x, z ->
                val p = pos.offset(x, height, z)

                if (x > 0 && circleRadius > 1 && level.random.nextInt(5) == 0) {
                    updateBlock(level, p.east(), actor)
                }

                if (x < 0 && circleRadius > 1 && level.random.nextInt(5) == 0) {
                    updateBlock(level, p.west(), actor)
                }
            })
        }

        return RiteStep.UpkeepResult.Ongoing
    }

    private fun neighborWater(world: Level, pos: BlockPos): Boolean {
        return world.getBlockState(pos.east()).`is`(Blocks.WATER) ||
                world.getBlockState(pos.west()).`is`(Blocks.WATER) ||
                world.getBlockState(pos.south()).`is`(Blocks.WATER) ||
                world.getBlockState(pos.north()).`is`(Blocks.WATER)
    }

    private fun updateBlock(world: Level, pos: BlockPos, actor: Player?) {
        if (!world.checkPlayerPermissions(actor, pos)) {
            return
        }

        val above = pos.above()
        var state = world.getBlockState(pos)
        val aboveState = world.getBlockState(above)
        if (!aboveState.isSolid) {
            if (replaceableBlocks.matches(world as ServerLevel, pos) && world.random.nextInt(8) != 0) {
                if (!aboveState.`is`(BlockTags.REPLACEABLE_BY_TREES) && world.random.nextDouble() <= (if (neighborWater(world, pos)) 0.7 else 0.02)) {
                    world.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState())
                } else {
                    world.setBlockAndUpdate(pos, Blocks.GRASS_BLOCK.defaultBlockState())
                }
                state = Blocks.GRASS_BLOCK.defaultBlockState()
            }
            if (!aboveState.`is`(BlockTags.REPLACEABLE_BY_TREES) && !state.isAir && !state.`is`(BlockTags.LEAVES) && world.random.nextInt(4) == 0) {
                placeableBlocks.getRandomValue(world.random).getOrNull()?.let {
                    if (it.canSurvive(world, above) && world.checkPlayerPermissions(actor, above)) {
                        world.setBlockAndUpdate(above, it)
                    }
                }
            }
            if (world.random.nextInt(3) == 0 && world.checkPlayerPermissions(actor, above)) {
                var count = 0
                BoneMealItem.growCrop(ItemStack(Items.BONE_MEAL), world, above)
                while ((aboveState.`is`(BlockTags.SAPLINGS)) && count++ < 8) {
                    // TODO Is this right?
                    BoneMealItem.growCrop(ItemStack(Items.BONE_MEAL), world, above)
                }
            }
        }
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<RiteEffectNaturesPower> = RecordCodecBuilder.mapCodec {
            it.group(
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("radius", 14).forGetter(RiteEffectNaturesPower::radius),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("height", 8).forGetter(RiteEffectNaturesPower::height),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("duration", 150).forGetter(RiteEffectNaturesPower::duration),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("expanse", 2).forGetter(RiteEffectNaturesPower::expanse),
                BlockPredicate.CODEC.fieldOf("predicate").forGetter(RiteEffectNaturesPower::replaceableBlocks),
                SimpleWeightedRandomList.wrappedCodec(BlockState.CODEC).fieldOf("placeable_blocks").forGetter(RiteEffectNaturesPower::placeableBlocks),
            ).apply(it, ::RiteEffectNaturesPower)
        }
    }
}
