package net.msrandom.witchery.rite.effect

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Unit
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.util.*

class RiteEffectEarthWrath(private val radius: Int, private val height: Int) : SimpleRiteEffect() {
    override val runInterval: Int
        get() = 15

    override val type
        get() = WitcheryRiteEffectTypes.earthWrath

    override fun update(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.Result {
        var lavaFound = false
        var y = pos
        while (y.y > level.minBuildHeight && !lavaFound) {
            val state = level.getBlockState(y)
            if (state.`is`(Blocks.LAVA) && surroundedByBlocks(level, y)) {
                lavaFound = true
            } else if (state.`is`(Blocks.BEDROCK)) {
                break
            }

            y = y.below()
        }
        if (!lavaFound) {
            level.playSound(
                null,
                pos,
                WitcherySounds.GENERIC_FAILURE.value(),
                SoundSource.PLAYERS,
                0.5f,
                level.randomPitch
            )
            sendError("no_lava", ritual.findInitiatingPlayer(level))
            return RiteStep.Result.Abort
        }
        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5f, level.randomPitch)
        level.addNewParticles(ParticleTypes.PORTAL, pos.x + 0.5, pos.y.toDouble(), pos.z + 0.5, xOffset = 0.5)
        return RiteStep.Result.Upkeep

    }

    override fun upkeep(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.UpkeepResult {
        val actor = ritual.findInitiatingPlayer(level)
        val height = height + 4 * ritual.covenSize
        val radius = radius + 2 * ritual.covenSize

        val stage = (ticks / runInterval) + 1

        if (stage <= height) {
            for (layerY in 1..stage) {
                val boundRadius = radius - (height - (ticks / 15) + layerY) * radius / height

                val bounds = AABB.encapsulatingFullBlocks(
                    pos.offset(-boundRadius, layerY, -boundRadius),
                    pos.offset(boundRadius, layerY, boundRadius)
                )

                val circleRadius = boundRadius.coerceAtLeast(1)

                val lower = layerY < 3

                drawCircle(level, pos.above(layerY - 1), circleRadius, lower, true, actor)

                if (stage == height) {
                    var reduce = 0
                    var minusY = pos.below()
                    while (minusY.y > pos.y - 5) {
                        val circleRadius = (radius - reduce).coerceAtLeast(2)

                        drawCircle(level, minusY, circleRadius, lower, false, actor)

                        minusY = minusY.below()
                        ++reduce
                    }
                }
                for (entity in level.getEntitiesOfClass(Entity::class.java, bounds)) {
                    if (pos.above(layerY).getDistance(entity.x.toInt(), entity.y.toInt(), entity.z.toInt()) <= boundRadius) {
                        val state = level.getBlockState(entity.blockPosition())
                        if (!state.isSolid) {
                            continue
                        }
                        if (entity is LivingEntity) {
                            entity.teleportTo(entity.x, entity.y + 1.0, entity.z)
                        } else {
                            entity.setPos(entity.x, entity.y + 1.0, entity.z)
                        }
                    }
                }
            }

            return RiteStep.UpkeepResult.Ongoing
        }

        if (stage >= height * 2) {
            var p = pos
            while (p.y > level.minBuildHeight) {
                var blockBelow = level.getBlockState(p).block
                if (blockBelow === Blocks.LAVA || blockBelow === Blocks.BEDROCK) {
                    while (blockBelow === Blocks.LAVA) {
                        setToAirIfLava(level, p, actor)
                        setToAirIfLava(level, p.east(), actor)
                        setToAirIfLava(level, p.west(), actor)
                        setToAirIfLava(level, p.south(), actor)
                        setToAirIfLava(level, p.north(), actor)
                        p = p.below()
                        blockBelow = level.getBlockState(p).block
                    }
                    break
                }
                if (level.checkPlayerPermissions(actor, p)) {
                    level.removeBlock(p, false)
                }
                p = p.below()
            }
            return RiteStep.UpkeepResult.Complete
        }

        if (stage != height * 2 - 1) {
            if (level.checkPlayerPermissions(actor, pos.above())) {
                level.setBlockAndUpdate(pos.above(), Blocks.STONE.defaultBlockState())
            }

            if (level.checkPlayerPermissions(actor, pos.above(stage - height))) {
                level.setBlockAndUpdate(pos.above(stage - height), Blocks.LAVA.defaultBlockState())
            }

            return RiteStep.UpkeepResult.Ongoing
        }

        if (level.checkPlayerPermissions(actor, pos.above(stage - height))) {
            level.setBlockAndUpdate(
                pos.above(stage - height),
                Blocks.LAVA.defaultBlockState(),
            )
        }

        if (level.checkPlayerPermissions(actor, pos.above())) {
            level.setBlockAndUpdate(pos.above(), Blocks.LAVA.defaultBlockState())
        }

        val randomDirection = level.random.nextInt(8)
        if (randomDirection < 4) {
            val direction = Direction.from2DDataValue(randomDirection)
            // TODO Is this working?
            val target = pos.relative(direction).above(height - 1)
            if (level.checkPlayerPermissions(actor, target)) {
                level.removeBlock(target, false)
            }
        }

        return RiteStep.UpkeepResult.Ongoing
    }

    private fun surroundedByBlocks(world: Level, pos: BlockPos): Boolean {
        var count = 0
        count += if (world.getBlockState(pos.below()).block === Blocks.LAVA) 1 else 0
        count += if (world.getBlockState(pos.west()).block === Blocks.LAVA) 1 else 0
        count += if (world.getBlockState(pos.offset(1, -1, 0)).block === Blocks.LAVA) 1 else 0
        count += if (world.getBlockState(pos.north()).block === Blocks.LAVA) 1 else 0
        count += if (world.getBlockState(pos.south()).block === Blocks.LAVA) 1 else 0
        count += if (world.getBlockState(pos.offset(0, 1, 1)).block === Blocks.LAVA) 1 else 0
        return count >= 2
    }

    private fun setToAirIfLava(world: Level, pos: BlockPos, actor: Player?) {
        if (world.getBlockState(pos).`is`(Blocks.LAVA) && world.checkPlayerPermissions(actor, pos)) {
            world.removeBlock(pos, false)
        }
    }

    private fun drawCircle(level: Level, pos: BlockPos, radius: Int, lower: Boolean, replaceBlocks: Boolean, actor: Player?) {
        CircleUtils.filled(radius + 1, { x, z ->
            if (x == 0 && z == 0) {
                return@filled
            }

            val p = pos.offset(x, 0, z)

            updateBlock(level, p, lower = lower && (z == radius || z == -radius), replaceBlocks = replaceBlocks, actor = actor)
        }, { x, z ->
            if (x == 0 && z == 0) {
                return@filled
            }

            val p = pos.offset(x, 0, z)

            if (x > 0) {
                if (radius > 1 && level.random.nextInt(5) == 0) {
                    updateBlock(level, p, lower = false, replaceBlocks = replaceBlocks, actor = actor)
                    updateBlock(level, p.east(), lower = lower, replaceBlocks = replaceBlocks, actor = actor)
                } else {
                    updateBlock(level, p, lower = lower, replaceBlocks = replaceBlocks, actor = actor)
                }
            } else {
                if (radius > 1 && level.random.nextInt(5) == 0) {
                    updateBlock(level, p, lower = false, replaceBlocks = replaceBlocks, actor = actor)
                    updateBlock(level, p.west(), lower = lower, replaceBlocks = replaceBlocks, actor = actor)
                } else {
                    updateBlock(level, p, lower = lower, replaceBlocks = replaceBlocks, actor = actor)
                }
            }
        })
    }

    private fun updateBlock(world: Level, pos: BlockPos, lower: Boolean, replaceBlocks: Boolean, actor: Player?) {
        if (((!replaceBlocks || !world.allowedToSet(actor, pos)) && !world.isAir(pos, world.getBlockState(pos)))) {
            return
        }

        val state = if (!lower || world.random.nextInt(5) == 0) {
            Blocks.STONE.defaultBlockState()
        } else {
            Blocks.GRASS_BLOCK.defaultBlockState()
        }

        world.setBlockAndUpdate(pos, state)
    }

    companion object {
        val CODEC: MapCodec<RiteEffectEarthWrath> = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.INT.optionalFieldOf("radius", 8).forGetter(RiteEffectEarthWrath::radius),
                Codec.INT.optionalFieldOf("height", 8).forGetter(RiteEffectEarthWrath::height)
            ).apply(it, ::RiteEffectEarthWrath)
        }
    }
}
