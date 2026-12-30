package net.msrandom.witchery.rite.effect

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.tags.BlockTags
import net.minecraft.util.Unit
import net.minecraft.world.item.BoneMealItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.util.checkPlayerPermissions
import net.msrandom.witchery.util.isAir

open class RiteEffectForestation(private val radius: Int, private val height: Int, private val duration: Int, private val state: BlockState) : SimpleRiteEffect() {
    override val type
        get() = WitcheryRiteEffectTypes.forestation

    fun isAirOrReplaceableBlock(world: Level, pos: BlockPos): Boolean {
        val state = world.getBlockState(pos)

        return state.isAir || (state.fluidState.isEmpty && state.canBeReplaced())
    }

    override fun update(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit) = RiteStep.Result.Upkeep

    override fun upkeep(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        context: Unit
    ): RiteStep.UpkeepResult {
        val stage = (ticks / runInterval) + 1

        if (stage >= duration + ritual.covenSize * 5) {
            return RiteStep.UpkeepResult.Complete
        }

        val effectiveRadius: Int = radius + ritual.covenSize * 2
        val radiusSq = (effectiveRadius + 1) * (effectiveRadius + 1)

        val pos = pos.below()

        var forestationPos = pos.offset(level.random.nextInt(effectiveRadius * 2) - effectiveRadius, 0, level.random.nextInt(effectiveRadius * 2) - effectiveRadius)

        if (forestationPos.distSqr(pos) > radiusSq) {
            forestationPos = pos.offset(level.random.nextInt(effectiveRadius * 2) - effectiveRadius, 0, level.random.nextInt(effectiveRadius * 2) - effectiveRadius)
            if (forestationPos.distSqr(pos) > radiusSq) {
                return RiteStep.UpkeepResult.Ongoing
            }
        }

        level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, forestationPos.above(2), 0)

        var dy = 0
        var state: BlockState? = null
        val currentState = level.getBlockState(forestationPos)

        if (currentState.isSolid && level.isAir(forestationPos.above())) {
            state = currentState
        } else {
            for (h in 1 until this.height) {
                val above = level.getBlockState(forestationPos.above(h))
                if (above.isSolid && isAirOrReplaceableBlock(level, forestationPos.above(h + 1))) {
                    dy = h
                    state = above

                    break
                }

                val below = level.getBlockState(forestationPos.below(h))
                if (below.isSolid && isAirOrReplaceableBlock(level, pos.below(h + 1))) {
                    dy = -h
                    state = below

                    break
                }
            }
        }

        if (state != null) {
            level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, forestationPos.above(dy + 1), 0)
            updateBlock(level, forestationPos.above(dy + 1), this@RiteEffectForestation.state, ritual.findInitiatingPlayer(level))
        }

        return RiteStep.UpkeepResult.Ongoing
    }

    protected fun updateBlock(world: Level, pos: BlockPos, state: BlockState, actor: Player?) {
        if (!world.checkPlayerPermissions(actor, pos)) {
            return
        }

        val stateAbove = world.getBlockState(pos)
        if (stateAbove.isSolid) {
            return
        }

        if (state.canSurvive(world, pos)) {
            world.setBlockAndUpdate(pos, state)
        }

        var count = 0
        BoneMealItem.growCrop(ItemStack(Items.BONE_MEAL), world, pos)

        while (world.getBlockState(pos).`is`(BlockTags.SAPLINGS) && count++ < 10) {
            BoneMealItem.growCrop(ItemStack(Items.BONE_MEAL), world, pos)
        }
    }

    companion object {
        val CODEC: MapCodec<RiteEffectForestation> = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.INT.optionalFieldOf("radius", 20).forGetter(RiteEffectForestation::radius),
                Codec.INT.optionalFieldOf("height", 8).forGetter(RiteEffectForestation::height),
                Codec.INT.optionalFieldOf("duration", 60).forGetter(RiteEffectForestation::duration),
                BlockState.CODEC.fieldOf("state").forGetter(RiteEffectForestation::state),
            ).apply(it, ::RiteEffectForestation)
        }
    }
}
