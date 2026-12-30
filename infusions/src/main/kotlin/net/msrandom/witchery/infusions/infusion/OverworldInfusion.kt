package net.msrandom.witchery.infusions.infusion

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.infusions.entity.EntityThrownEarth
import net.msrandom.witchery.infusions.entity.InfusionsDataExtensions
import net.msrandom.witchery.rite.effect.RiteEffectSanctity
import net.msrandom.witchery.util.CircleUtils
import net.msrandom.witchery.util.MetalHandler
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.allowedToSet
import net.msrandom.witchery.util.allowedToSet
import net.msrandom.witchery.util.checkPlayerPermissions
import net.msrandom.witchery.util.getHitResult
import net.msrandom.witchery.util.isAir
import net.msrandom.witchery.util.randomPitch
import net.neoforged.neoforge.event.entity.living.LivingFallEvent
import kotlin.math.abs
import kotlin.math.max

class OverworldInfusion : Infusion() {
    override val iconSpriteLocation get() = ICON

    override fun onLeftClickEntity(level: Level, player: Player, otherEntity: Entity) {
        if (level.isClientSide) {
            return
        }

        if (otherEntity is LivingEntity) {
            var isMetallic = false

            for (slot in EquipmentSlot.entries) {
                // TODO Curios support
                val heldStack = otherEntity.getItemBySlot(slot)
                if (MetalHandler.isOreBasedGear(heldStack)) {
                    isMetallic = true
                    break
                }
            }

            if (isMetallic) {
                if (player.isShiftKeyDown) {
                    if (consumeCharges(level, player, 4)) {
                        val look = player.lookAngle
                        val deltaMovement = Vec3(look.x * 0.8 * 3.0, 1.5, look.z * 0.8 * 3.0)
                        otherEntity.deltaMovement = deltaMovement
                        otherEntity.hurtMarked = true
                    }
                } else if (consumeCharges(level, player, 2)) {
                    val look = player.lookAngle
                    val deltaMovement = Vec3(look.x * 0.8 * 3.0, 0.3, look.z * 0.8 * 3.0)

                    otherEntity.deltaMovement = deltaMovement
                    otherEntity.hurtMarked = true
                }
            }
        }
    }

    override fun onUsingItemTick(stack: ItemStack, level: Level, player: Player, remainingUseDuration: Int) {
        if (level.isClientSide) {
            return
        }

        val elapsedTicks = stack.getUseDuration(player) - remainingUseDuration
        val seconds = elapsedTicks / 20

        if (player.isShiftKeyDown) {
            if (seconds >= 2 && elapsedTicks % 4 == 0 && consumeCharges(level, player, 1)) {
                val distance = 6

                val entities = level.getEntitiesOfClass(
                    ItemEntity::class.java, AABB(
                        player.x - distance,
                        player.y - distance,
                        player.z - distance,
                        player.x + distance,
                        player.y + distance,
                        player.z + distance,
                    )
                )

                for (entity in entities) {
                    if (MetalHandler.isOreBasedGear(entity.item)) {
                        val pullDuration = 8.0
                        var motionX = 0.0
                        var motionY = 0.0
                        var motionZ = 0.0
                        val velocityX = (player.x - entity.x) / pullDuration
                        val velocityY = (player.y + player.eyeHeight - entity.y) / pullDuration
                        val velocityZ = (player.z - entity.z) / pullDuration
                        motionX += velocityX / max(abs(velocityX), 0.0)
                        motionY += velocityY / max(abs(velocityX), 0.0)
                        motionZ += velocityZ / max(abs(velocityX), 0.0)
                        val oldClip = entity.noPhysics
                        entity.noPhysics = true
                        entity.move(MoverType.SELF, Vec3(motionX, motionY, motionZ))
                        entity.noPhysics = oldClip
                    } else {
                        processItem(player, entity)
                    }
                }

                val radius = 6

                for (pos in BlockPos.withinManhattan(player.blockPosition(), radius, 3, radius)) {
                    if (!player.abilities.instabuild) {
                        val charges = InfusionsDataExtensions.INFUSION_CHARGES[player]

                        if (charges < 2) {
                            break
                        }
                    }

                    val state = level.getBlockState(pos)

                    if (!state.isAir) {
                        val processed = EarthItemHandler.getBlockProcessingResult(player, state, pos)

                        if (processed.isNotEmpty() && consumeCharges(level, player, 2)) {
                            EarthItemHandler.replaceBlock(player, state, pos, processed)
                        }
                    }
                }
            }
        } else if (seconds >= 2 && elapsedTicks % 20 == 0) {
            this.playSound(player, SoundEvents.EXPERIENCE_ORB_PICKUP)
        }
    }

    private fun processItem(player: Player, entity: ItemEntity) {
        val charges = InfusionsDataExtensions.INFUSION_CHARGES[player]

        if (charges < 2) {
            return
        }

        val level = player.level()
        val processed = EarthItemHandler.getItemProcessingResult(player, entity)

        if (processed.isEmpty() || !consumeCharges(level, player, 2)) {
            return
        }

        entity.item = processed.first()

        if (processed.size <= 1) {
            return
        }

        for (item in processed.drop(1)) {
            level.addFreshEntity(
                ItemEntity(
                    level,
                    entity.x,
                    entity.y,
                    entity.z,
                    item,
                )
            )
        }
    }

    override fun releaseUsing(stack: ItemStack, level: Level, player: Player, countdown: Int) {
        if (level.isClientSide) {
            return
        }
        val elapsedTicks = stack.getUseDuration(player) - countdown
        val hit = player.getHitResult(4.0)
        if (hit is EntityHitResult) {
            val hitEntity = hit.entity

            if (!player.isShiftKeyDown && hitEntity is Mob && consumeCharges(level, player, 2)) {
                val mainItem: ItemStack = hitEntity.mainHandItem
                val offItem: ItemStack = hitEntity.offhandItem

                if (MetalHandler.isOreBasedGear(mainItem)) {
                    hitEntity.spawnAtLocation(mainItem, 2.0f)
                    hitEntity.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY)
                }

                if (MetalHandler.isOreBasedGear(offItem)) {
                    hitEntity.spawnAtLocation(offItem, 2.0f)
                    hitEntity.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY)
                }

                return
            } else if (player.isShiftKeyDown && hitEntity is ItemEntity) {
                processItem(player, hitEntity)
            }
        } else if (hit is BlockHitResult && hit.type == HitResult.Type.BLOCK) {
            val pos = hit.blockPos

            val depth = 3
            if (!player.isShiftKeyDown && hit.direction == Direction.UP &&
                level.getBlockState(pos.below(10)).isSolid &&
                consumeCharges(level, player, 2)
            ) {
                for (h in 0..5) {
                    val originY = pos.below(h)
                    val state = level.getBlockState(originY)
                    if (level.allowedToSet(player, originY) && level.checkPlayerPermissions(player, originY)) {
                        level.removeBlock(originY, false)
                        if (level.allowedToSet(player, originY.above(3)) && level.checkPlayerPermissions(player, originY.above(3))) {
                            level.setBlock(originY.above(3), state, 3)
                        }
                        val bounds = AABB(
                            pos.x.toDouble(),
                            pos.y.toDouble(),
                            pos.z.toDouble(),
                            (pos.x + 1).toDouble(),
                            (pos.y + 2).toDouble(),
                            (pos.z + 1).toDouble()
                        )
                        for (entity in level.getEntitiesOfClass(Entity::class.java, bounds)) {
                            if (entity is LivingEntity) {
                                entity.teleportTo(entity.x, entity.y + depth, entity.z)
                            } else {
                                entity.setPos(entity.x, entity.y + 3.0, entity.z)
                            }
                        }
                    }
                }
            } else {
                val state = level.getBlockState(pos)

                if (!player.isShiftKeyDown && hit.direction != Direction.DOWN && hit.direction != Direction.UP) {
                    if (this.isThrowable(level, pos, hit.direction) && level.checkPlayerPermissions(player, pos) && consumeCharges(level, player, 3)) {
                        level.removeBlock(pos, false)
                        level.playSound(
                            null,
                            pos,
                            SoundEvents.GENERIC_EXPLODE.value(),
                            SoundSource.PLAYERS,
                            0.5f,
                            level.randomPitch
                        )

                        level
                            .addNewParticles(
                                ParticleTypes.POOF,
                                pos.x + 0.5,
                                pos.y.toDouble(),
                                pos.z + 0.5,
                                0.0,
                                20,
                                0.5,
                                0.5
                            )

                        val rockEntity = EntityThrownEarth(
                            level,
                            player,
                            pos,
                            state
                        )
                        rockEntity.shootFromRotation(player, player.xRot, player.yRot, 0f, 1.5f, 1f)
                        level.addFreshEntity(rockEntity)
                    }
                } else if (player.isShiftKeyDown && !state.isAir) {
                    val processed = EarthItemHandler.getBlockProcessingResult(player, state, pos)

                    if (processed.isNotEmpty() && consumeCharges(level, player, 2)) {
                        EarthItemHandler.replaceBlock(player, state, pos, processed)
                    }
                }
            }
            return
        }

        val seconds = elapsedTicks / 20
        if (seconds >= 2 && !player.isShiftKeyDown && consumeCharges(level, player, 6 * seconds)) {
            Shockwave.SHOCKWAVES.add(Shockwave(player, 2 * seconds))
        } else {
            this.playFailSound(player)
        }
    }

    private fun isThrowable(world: Level, pos: BlockPos, direction: Direction): Boolean {
        // TODO (datagen) Tag
        val blocks = hashSetOf(
            Blocks.DIRT,
            Blocks.GRASS_BLOCK,
            Blocks.STONE,
            Blocks.COBBLESTONE,
            Blocks.SAND,
            Blocks.GRAVEL,
            Blocks.SANDSTONE,
            Blocks.STONE_SLAB,
            Blocks.BRICKS,
            Blocks.MOSSY_COBBLESTONE,
            Blocks.GRASS_BLOCK,
            Blocks.STONE_STAIRS,
            Blocks.CLAY,
            Blocks.SOUL_SAND,
            Blocks.STONE_BRICKS,
            Blocks.BRICK_STAIRS,
            Blocks.STONE_BRICK_STAIRS,
            Blocks.MYCELIUM,
            Blocks.NETHER_BRICKS,
            Blocks.NETHER_BRICK_STAIRS,
            Blocks.SANDSTONE_STAIRS,
            Blocks.TERRACOTTA,
            Blocks.COAL_BLOCK,
            Blocks.NETHERRACK
        )

        if (world.getBlockState(pos).block !in blocks) {
            return false
        }

        return !world.getBlockState(pos.relative(direction.opposite)).isSolid
    }

    // TODO Store in saved data? currently exiting the world erases shockwaves
    class Shockwave(private val creator: Player, maxRadius: Int) {
        private val world = creator.level()
        private val center = creator.blockPosition()
        private val maxRadius = maxRadius + 2
        private var stage = 0

        fun process(level: Level?): Boolean {
            if (level !== world) {
                return false
            }

            if (this.stage == 0) {
                this.drawCircle(world, this.center, 3, 1)
            } else {
                this.drawCircle(world, this.center.above(2), this.stage + 3, -1)
                this.drawCircle(world, this.center.above(), this.stage + 3 - 1, -1)
            }

            this.stage++

            if (this.stage < this.maxRadius) {
                this.drawCircle(world, this.center, this.stage + 2 + 1, 2)
            } else {
                this.drawCircle(world, this.center.above(), this.stage + 2, -1)
            }

            val r = this.stage + 2
            val bounds = AABB.encapsulatingFullBlocks(this.center.offset(-r, 1, -r), this.center.offset(r, 4, r))
            for (entity in world.getEntitiesOfClass(LivingEntity::class.java, bounds)) {
                val distSqr = center.distToCenterSqr(entity.position())
                if (distSqr <= (r + 1) * (r + 1) && distSqr >= r * r) {
                    entity.hurt(level.damageSources().playerAttack(this.creator), 8.0f)
                    RiteEffectSanctity.push(entity, this.center)
                }
            }

            return this.stage == this.maxRadius
        }

        private fun drawCircle(world: Level, pos: BlockPos, radius: Int, height: Int) {
            CircleUtils.hollow(radius) { x, z ->
                updateBlock(world, pos.offset(x, 0, z), height)
            }
        }

        private fun updateBlock(world: Level, pos: BlockPos, height: Int) {
            if (height > 0) {
                if (world.isAir(pos.below()) || world.getBlockState(pos.above()).isSolid) {
                    return
                }

                for (i in 0..1) {
                    val p = pos.below(i)
                    val state = world.getBlockState(p)
                    if (world.allowedToSet(creator, p, state) && world.allowedToSet(this.creator, p, state) &&
                        world.allowedToSet(creator, p.above(height)) && world.allowedToSet(this.creator, p.above(height))
                    ) {
                        world.removeBlock(p, false)
                        world.setBlock(p.above(height), state, 3)
                    }
                }
            } else {
                if (world.isAir(pos) || world.getBlockState(pos.above(height - 1)).isSolid) {
                    return
                }

                for (i in 1 downTo 0) {
                    val p = pos.below(i)
                    val state = world.getBlockState(p)
                    if (world.allowedToSet(creator, p, state) && world.allowedToSet(this.creator, p, state) &&
                        world.allowedToSet(creator, p.above(height)) && world.allowedToSet(this.creator, p.above(height))
                    ) {
                        world.removeBlock(p, false)
                        world.setBlock(p.above(height), state, 3)
                    }
                }
            }
        }

        companion object {
            @JvmField
            val SHOCKWAVES = mutableListOf<Shockwave>()
        }
    }

    companion object {
        private val FALL_EXPLOSION_INTERACTION = Level.ExplosionInteraction.TNT // TODO should a different one be used?
        private val ICON: ResourceLocation = ResourceLocation.withDefaultNamespace("block/dirt")

        fun handleFall(player: Player, world: Level, event: LivingFallEvent) {
            if (event.distance <= 3.0f || world.isClientSide) {
                return
            }

            val pos = player.blockPosition().below()
            val block = world.getBlockState(pos).block

            // TODO (datagen) Tag
            if (block !== Blocks.GRASS_BLOCK && block !== Blocks.MYCELIUM && block !== Blocks.GRAVEL && block !== Blocks.SAND && block !== Blocks.SNOW) {
                return
            }

            if (player.isShiftKeyDown) {
                if (consumeCharges(world, player, 10)) {
                    event.distance = 0.0f
                    if (world.checkPlayerPermissions(player, pos)) {
                        world.explode(
                        player,
                        player.x,
                        player.blockY - 0.5,
                        player.z,
                        3f,
                        FALL_EXPLOSION_INTERACTION,
                        )
                    }
                }
            } else if (consumeCharges(world, player, 5)) {
                event.distance = 0.0f
                if (!world.checkPlayerPermissions(player, pos)) {
                    return
                }
                world.removeBlock(pos, false)

                val stack = ItemStack(block, 1)
                val blockEntity = ItemEntity(
                    world,
                    player.x,
                    player.y - 1,
                    player.z,
                    stack
                )

                world.addFreshEntity(blockEntity)
            }
        }

    }
}
