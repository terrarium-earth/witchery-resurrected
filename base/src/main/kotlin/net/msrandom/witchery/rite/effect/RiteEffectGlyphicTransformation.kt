package net.msrandom.witchery.rite.effect

import it.unimi.dsi.fastutil.objects.Object2IntMap
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Unit
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.block.BlockCircleGlyph
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.checkPlayerPermissions
import net.msrandom.witchery.util.findCircleBlocks
import net.msrandom.witchery.util.randomPitch

class RiteEffectGlyphicTransformation : SimpleRiteEffect() {
    override val type get() = WitcheryRiteEffectTypes.glyphicTransformation

    override fun update(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.Result {
        if (!level.isClientSide) {
            val radius = 4
            val items = level.getEntitiesOfClass(ItemEntity::class.java, AABB.encapsulatingFullBlocks(pos.offset(-radius, -2, -radius), pos.offset(radius, 2, radius)))
            val counts: Object2IntMap<Block> = Object2IntOpenHashMap()
            for (item in items) {
                val stack = item.item
                val block: Block = Block.byItem(stack.item)
                if (block !== Blocks.AIR) {
                    val chalk = counts.getInt(block)
                    counts.put(block, chalk + stack.count)
                    item.discard()
                    level.playSound(null, item.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.5f, level.randomPitch)
                    level.addNewParticles(ParticleTypes.SMOKE, item.x, item.y, item.z)
                }
            }
            val chalk = counts.object2IntEntrySet().stream().filter { entry: Object2IntMap.Entry<Block> -> entry.intValue > 0 }.findFirst()
            if (!chalk.isPresent) {
                return RiteStep.Result.Abort
            }
            val size = chalk.get().intValue * 2
            if (ritual.circles.stream().anyMatch { circle: RitualCircle -> size == circle.size }) {
                findCircleBlocks(pos, size) { glyph: BlockPos ->
                    val oldState = level.getBlockState(glyph)
                    var newState = chalk.get().key.defaultBlockState()
                    if (newState.properties.contains(BlockCircleGlyph.GLYPH)) {
                        newState = if (oldState.properties.contains(BlockCircleGlyph.GLYPH)) {
                            newState.setValue(BlockCircleGlyph.GLYPH, oldState.getValue(BlockCircleGlyph.GLYPH))
                        } else {
                            newState.setValue(BlockCircleGlyph.GLYPH, BlockCircleGlyph.Type.getForPlacement(level.random))
                        }
                    }

                    if (level.checkPlayerPermissions(ritual.findInitiatingPlayer(level), glyph)) {
                        level.setBlockAndUpdate(glyph, newState)
                    }

                    level.addNewParticles(ParticleTypes.SMOKE, glyph.x + 0.5, glyph.y + 1.0, glyph.z + 0.5, xOffset = 0.5)
                    true
                }
            }
        }
        return RiteStep.Result.Complete
    }

    override val runInterval: Int
        get() = 30
}
