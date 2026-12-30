package net.msrandom.witchery.rite.effect

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.BlockTags
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.Unit
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.util.CircleUtils
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.sendOverlayMessage
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.checkPlayerPermissions
import java.util.function.IntPredicate
import java.util.function.Predicate

class RiteEffectPlaceSphere(private val maxRadius: Int, private val block: BlockState) : SimpleRiteEffect() {
    override val type get() = WitcheryRiteEffectTypes.sphericalExpansion

    override val runInterval: Int
        get() = 5

    private fun updateBlock(world: Level, pos: BlockPos, state: BlockState, actor: Player?) {
        val oldState = world.getBlockState(pos)
        val currentBlock = oldState.block
        if (world.checkPlayerPermissions(actor, pos) && (currentBlock === Blocks.WATER || currentBlock === Blocks.AIR || currentBlock === Blocks.ICE || currentBlock === Blocks.SNOW || currentBlock === Blocks.TALL_GRASS || currentBlock === Blocks.SHORT_GRASS || currentBlock === Blocks.VINE || currentBlock === Blocks.LILY_PAD || oldState.`is`(BlockTags.FLOWERS) || currentBlock === Blocks.CACTUS || currentBlock === Blocks.DEAD_BUSH) && oldState !== state) {
            world.setBlockAndUpdate(pos, state)
        }
    }

    override fun update(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.Result {
        if (ticks < 20) {
            return RiteStep.Result.Ongoing
        }

        // TODO Move relevant rituals to covens module
        if (ritual.covenSize < 2) {
            level.playSound(null, pos, WitcherySounds.GENERIC_FAILURE.value(), SoundSource.BLOCKS, 0.5f, level.randomPitch)
            ritual.findInitiatingPlayer(level)?.sendOverlayMessage(("rite.${WitcheryResurrected.MOD_ID}.weak_coven").asTranslated.withStyle(ChatFormatting.RED))
            return RiteStep.Result.Abort
        }

        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5f, level.randomPitch)

        return RiteStep.Result.Upkeep
    }

    override fun upkeep(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.UpkeepResult {
        val stage = (ticks / runInterval) + 1

        val radius = if (ritual.covenSize <= 2) {
            maxRadius
        } else if (ritual.covenSize <= 5) {
            1.5 * maxRadius
        } else {
            2.0 * maxRadius
        }

        val maxRadius = radius.toInt()
        val currentRadius = stage + 4
        val player = ritual.findInitiatingPlayer(level)
        if (currentRadius <= maxRadius) {
            if (stage % 2 == 0) {
                CircleUtils.hollowSphere(currentRadius) { x, y, z ->
                    updateBlock(level, pos.offset(x, y, z), block, player)
                }

                CircleUtils.hollowSphere(currentRadius - 2) { x, y, z ->
                    updateBlock(level, pos.offset(x, y, z), Blocks.AIR.defaultBlockState(), player)
                }
            }
            if (currentRadius == maxRadius) {
                handleInnerSphere(
                    pos,
                    maxRadius,
                    { level.getBlockState(it).`is`(block.block) },
                    {
                        if (level.getBlockState(it).`is`(Blocks.WATER) && level.checkPlayerPermissions(player, it)) {
                            level.setBlockAndUpdate(it, Blocks.AIR.defaultBlockState())
                        }
                    }
                )
            }
        }

        return if (stage > 250 || currentRadius >= maxRadius) {
            RiteStep.UpkeepResult.Complete
        } else {
            RiteStep.UpkeepResult.Ongoing
        }
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<RiteEffectPlaceSphere> = RecordCodecBuilder.mapCodec {
            it.group(
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("radius", 8).forGetter(RiteEffectPlaceSphere::maxRadius),
                BlockState.CODEC.fieldOf("block").forGetter(RiteEffectPlaceSphere::block),
            ).apply(it, ::RiteEffectPlaceSphere)
        }

        fun handleInnerSphere(pos: BlockPos, radius: Int, breakCondition: Predicate<BlockPos>, action: (BlockPos) -> kotlin.Unit) {
            val mutable = pos.mutable()

            fun handle(deltaHandler: IntPredicate) {
                for (d in 0..radius) {
                    if (deltaHandler.test(d)) {
                        break
                    }
                }

                for (d in -1 downTo -radius - 1) {
                    if (deltaHandler.test(d)) {
                        break
                    }
                }
            }

            handle { dy ->
                mutable.y = pos.y + dy

                if (breakCondition.test(mutable)) {
                    return@handle true
                }

                handle { dx ->
                    handle { dz ->
                        mutable.x = pos.x + dx
                        mutable.z = pos.z + dz

                        if (breakCondition.test(mutable)) {
                            return@handle true
                        }

                        action(mutable)

                        false
                    }

                    false
                }

                false
            }
        }
    }
}
