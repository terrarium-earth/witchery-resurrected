package net.msrandom.witchery.block

import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.FluidTags
import net.minecraft.util.FastColor
import net.minecraft.util.RandomSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.msrandom.witchery.block.entity.FluidTileEntityWitchCauldron
import net.msrandom.witchery.init.WitcheryParticles
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.particle.CauldronBubbleParticleOptions
import net.msrandom.witchery.particle.NaturePowerParticleOptions
import net.msrandom.witchery.util.BoilDamage
import net.msrandom.witchery.util.checkPermissions
import net.neoforged.neoforge.fluids.capability.IFluidHandler

class BlockFluidWitchCauldron(properties: Properties) : AbstractBlockWitchCauldron(properties), EntityBlock {
    override fun getLightEmission(state: BlockState, level: BlockGetter, pos: BlockPos): Int {
        val entity = WitcheryTileEntities.fluidCauldron.getBlockEntity(level, pos) ?: return super.getLightEmission(state, level, pos)

        val stack = entity.fluid

        return stack.fluidType.getLightLevel(stack)
    }

    override fun hasDynamicLightEmission(state: BlockState) = true

    override fun useItemOn(
        stack: ItemStack,
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        hitResult: BlockHitResult,
    ): ItemInteractionResult {
        if (MilliBottleFluidHandler.handleInteraction(stack, player, hand, level, pos, hitResult.direction)) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide)
        }

        return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION
    }

    override fun triggerEvent(state: BlockState, world: Level, pos: BlockPos, id: Int, param: Int): Boolean {
        super.triggerEvent(state, world, pos, id, param)
        return world.getBlockEntity(pos)?.triggerEvent(id, param) == true
    }

    override fun entityInside(state: BlockState, level: Level, pos: BlockPos, entity: Entity) {
        super.entityInside(state, level, pos, entity)

        if (level.isClientSide || !isEntityInsideContent(pos, entity)) {
            return
        }

        val cauldron = WitcheryTileEntities.fluidCauldron.getBlockEntity(level, pos) ?: return
        val fluid = cauldron.tank.getFluidInTank(0)

        // TODO Make this extensible?
        if (fluid.`is`(FluidTags.LAVA)) {
            entity.lavaHurt()
            return
        }

        if (!fluid.`is`(FluidTags.WATER)) {
            return
        }

        if (entity.isOnFire) {
            entity.clearFire()
            if (level.checkPermissions(entity, pos, entity is Player)) {
                cauldron.tank.drain(MILLI_BOTTLES_PER_WATER_BOTTLE, IFluidHandler.FluidAction.EXECUTE)
            }
        }

        if (entity is LivingEntity && cauldron.isReady) {
            // TODO Event
            /*                val effects = cauldron.brewBuilder.data.effects

                        val fluidName = if (effects.isEmpty()) {
                            fluid.hoverName
                        } else {
                            BrewingItems.brew.brewName(effects)
                        }*/

            val fluidName = fluid.hoverName

            val source = BoilDamage.Source(level.damageSources().damageTypes.getHolderOrThrow(BoilDamage.DAMAGE_TYPE), fluidName)

            entity.hurt(source, 1f)
        }
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = WitcheryTileEntities.fluidCauldron.create(pos, state)

    override fun <T : BlockEntity> getTicker(
        level: Level,
        state: BlockState,
        blockEntityType: BlockEntityType<T?>
    ): BlockEntityTicker<T>? {
        if (blockEntityType != WitcheryTileEntities.fluidCauldron) {
            return null
        }

        return BlockEntityTicker { _, _, _, entity -> (entity as FluidTileEntityWitchCauldron).update() }
    }

    @Override
    override fun animateTick(state: BlockState, world: Level, position: BlockPos, random: RandomSource) {
        val cauldron = WitcheryTileEntities.fluidCauldron.getBlockEntity(world, position) ?: return

        val fluidHeight = getFillHeight(world, position)

        if (cauldron.smoke) {
            repeat(2) {
                world.addParticle(
                    ParticleTypes.LARGE_SMOKE,
                    position.x + random.nextDouble() * 0.6 + 0.2,
                    position.y + fluidHeight,
                    position.z + random.nextDouble() * 0.6 + 0.2,
                    0.0,
                    0.0,
                    0.0,
                )
            }

            return
        }

        if (!cauldron.isReady) {
            return
        }

        val color = cauldron.color

        if (random.nextInt(5) == 0) {
            world.playSound(
                null,
                position.x + 0.5,
                position.y + fluidHeight,
                position.z + 0.5,
                WitcherySounds.BLOCK_CAULDRON_BLOP,
                SoundSource.BLOCKS,
                random.nextFloat() * 0.2f + 0.8f,
                random.nextFloat() * 0.2f + 0.8f,
            )
        }

        val red = (color shr 16 and 0xFF) / 255.0f
        val green = (color shr 8 and 0xFF) / 255.0f
        val blue = (color and 0xFF) / 255.0f

        repeat(2) {
            world.addParticle(
                CauldronBubbleParticleOptions(color, random.nextInt(4) == 0),
                position.x + random.nextDouble() * 0.6 + 0.2,
                position.y + fluidHeight,
                position.z + random.nextDouble() * 0.6 + 0.2,
                0.0,
                0.0,
                0.0,
            )
        }

        if (!cauldron.isPowered) {
            return
        }

        repeat(cauldron.ritualStage.coerceAtMost(5) + 1) {
            val sparkleRed = red + random.nextFloat() * 0.4f - 0.2f
            val sparkleGreen = green + random.nextFloat() * 0.4f - 0.2f
            val sparkleBlue = blue + random.nextFloat() * 0.4f - 0.2f
            val sparkleColor = (sparkleRed * 0xFF).toInt() shl 16 or (sparkleGreen * 0xFF).toInt() shl 8 or (sparkleBlue * 0xFF).toInt()

            world.addParticle(
                NaturePowerParticleOptions(
                    WitcheryParticles.naturePower,
                    color = FastColor.ARGB32.color(0xFF, sparkleColor),
                    scale = 0.6f,
                    gravity = 0.25f,
                    canMove = true,
                    lifetime = random.nextInt(10) + 25,
                    isCircling = cauldron.ritualStage > 0,
                ),
                position.x + random.nextDouble() * 0.4 + 0.3,
                position.y + fluidHeight,
                position.z + random.nextDouble() * 0.4 + 0.3,
                random.nextDouble() * 0.08 - 0.04,
                random.nextDouble() * 0.05 + 0.08,
                random.nextDouble() * 0.08 - 0.04,
            )
        }
    }
}
