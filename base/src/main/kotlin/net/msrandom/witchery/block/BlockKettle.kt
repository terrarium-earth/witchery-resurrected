package net.msrandom.witchery.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import net.minecraft.util.StringRepresentable
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.Rotation
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.EnumProperty
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.block.entity.TileEntityKettle
import net.msrandom.witchery.cauldron.BrewItemDataManager
import net.msrandom.witchery.entity.familiar.hasFamiliarPower
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.init.items.WitcheryEquipmentItems
import net.msrandom.witchery.tags.FamiliarTags
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch
import javax.annotation.Nonnull

class BlockKettle(properties: Properties) : BaseEntityBlock(properties) {
    init {
        registerDefaultState(this.getStateDefinition().any().setValue(PLACEMENT, Placement.HANGING))
    }

    override fun codec(): MapCodec<BlockKettle> = simpleCodec(::BlockKettle)

    override fun getShape(state: BlockState, blockGetter: BlockGetter, pos: BlockPos, collisionContext: CollisionContext): VoxelShape =
        AABB

    override fun getStateForPlacement(blockPlaceContext: BlockPlaceContext): BlockState =
        if (blockPlaceContext.level.getBlockState(blockPlaceContext.clickedPos.above()).isFaceSturdy(blockPlaceContext.level, blockPlaceContext.clickedPos.above(), Direction.DOWN)) {
            defaultBlockState().setValue(PLACEMENT, Placement.HANGING)
        } else defaultBlockState().setValue(
            PLACEMENT,
            if (blockPlaceContext.horizontalDirection.axis === Direction.Axis.X) Placement.X_AXIS else Placement.Z_AXIS
        )

    override fun rotate(state: BlockState, rot: Rotation): BlockState {
        return if (state.getValue(PLACEMENT) != Placement.HANGING && rot.ordinal % 2 == 1) {
            state.setValue(
                PLACEMENT,
                if (state.getValue(PLACEMENT) == Placement.X_AXIS) Placement.Z_AXIS else Placement.X_AXIS
            )
        } else state
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(PLACEMENT)
    }

    override fun animateTick(state: BlockState, world: Level, pos: BlockPos, random: RandomSource) {
        val kettle = WitcheryTileEntities.KETTLE.getBlockEntity(world, pos) ?: return

        val particleX = pos.x + 0.5
        val particleY = pos.y + 0.4
        val particleZ = pos.z + 0.5

        if (kettle.isRuined) {
            world.addParticle(ParticleTypes.LARGE_SMOKE, particleX, particleY, particleZ, 0.0, 0.0, 0.0)
        } else if (kettle.isReady) {
            world.addParticle(ParticleTypes.ITEM_SLIME, particleX, particleY, particleZ, 0.0, 0.0, 0.0)
            if (kettle.isPowered) {
                world.addParticle(ParticleTypes.EFFECT, particleX, particleY, particleZ, 0.0, 0.0, 0.0)
            } else {
                world.addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0), particleX, particleY, particleZ, 0.0, 0.0, 0.0)
            }
        } else if (kettle.isBrewing) {
            world.addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0), particleX, particleY, particleZ, 0.0, 0.0, 0.0)
        }
    }

    override fun getRenderShape(state: BlockState): RenderShape {
        return RenderShape.MODEL
    }

    override fun useItemOn(
        stack: ItemStack,
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        hitResult: BlockHitResult
    ): ItemInteractionResult {
        val current = player.getItemInHand(hand)

        if (current.isEmpty) {
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult)
        }

        val kettle = level.getBlockEntity(pos) as? TileEntityKettle ?: return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        if (current.item != Items.GLASS_BOTTLE || !kettle.isReady) {
            if (MilliBottleFluidHandler.handleInteraction(stack, player, hand, level, pos, hitResult.direction)) {
                return ItemInteractionResult.sidedSuccess(level.isClientSide)
            }

            return super.useItemOn(stack, state, level, pos, player, hand, hitResult)
        }

        val recipe = kettle.recipe

        // TODO set brew condition system
        if (recipe == null || !(recipe.requirements.familiarPower.isEmpty || player.hasFamiliarPower(recipe.requirements.familiarPower.get()))) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide)
        }

        val stack: ItemStack = kettle.bottle()

        var bonusChance = 0.0
        val bonusChance2 = 0.0
        if (player.getItemBySlot(EquipmentSlot.HEAD).item === WitcheryEquipmentItems.WITCH_HAT) {
            bonusChance += 0.35
        } /* else if (player.getItemBySlot(EquipmentSlot.HEAD).getItem() == WitcheryEquipmentItems.BABAS_HAT) {
            bonusChance += 0.25;
            bonusChance2 += 0.25;
        }*/
        for ((key, value) in recipe.bonuses.equipment.entries) {
            if (value.test(player.getItemBySlot(key))) {
                bonusChance += 0.35
            }
        }

        if (player.hasFamiliarPower(FamiliarTags.FAMILIAR_GRANTS_KETTLE_BREW_MASTERY)) {
            bonusChance += 0.05
            /*
            TODO
                if (player.getItemBySlot(EquipmentSlot.HEAD).getItem() == WitcheryEquipmentItems.BABAS_HAT) {
                    bonusChance2 += 0.05
                }
            */
        }

        if (bonusChance > 0.0 && level.random.nextDouble() <= bonusChance) {
            stack.grow(recipe.bonuses.hat)
        }

        if (bonusChance2 > 0.0 && level.random.nextDouble() <= bonusChance2) {
            stack.grow(recipe.bonuses.hat)
        }

        if (!level.isClientSide) {
            if (!player.abilities.instabuild) {
                current.shrink(1)
            }

            if (current.isEmpty) {
                player.setItemInHand(hand, stack)
            } else if (!player.inventory.add(stack)) {
                player.spawnAtLocation(stack)
            }
        }

        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_SWIM, SoundSource.BLOCKS, 0.5f, level.randomPitch)
        return ItemInteractionResult.sidedSuccess(level.isClientSide)
    }

    override fun entityInside(state: BlockState, world: Level, pos: BlockPos, entity: Entity) {
        if (world.isClientSide || entity !is ItemEntity) {
            return
        }

        val tileEntity = world.getBlockEntity(pos) as? TileEntityKettle ?: return

        if (!AABB.bounds().expandTowards(0.0, 1.0, 0.0).move(pos).contains(entity.position())) {
            return
        }

        if (entity.item.item === Items.GLASS_BOTTLE) {
            val stack: ItemStack = tileEntity.getItem(TileEntityKettle.BOTTLE_SLOT)
            if (stack.isEmpty) {
                tileEntity.setItem(TileEntityKettle.BOTTLE_SLOT, entity.item)
                entity.discard()
            } else if (stack.count + entity.item.count <= tileEntity.maxStackSize) {
                stack.grow(entity.item.count)
                tileEntity.setItem(TileEntityKettle.BOTTLE_SLOT, stack)
                entity.discard()
            }
        } else if (tileEntity.isFilled) {
            var spaceFound = false
            for (i in 0 until tileEntity.containerSize - 2) {
                if (tileEntity.getItem(i).isEmpty) {
                    tileEntity.setItem(i, entity.item)
                    spaceFound = true
                    break
                }
            }
            if (!spaceFound && !tileEntity.isRuined) {
                tileEntity.setRuined()
            }
            entity.discard()

            val (particle, sound) = BrewItemDataManager.getSplashEffects(entity.item.item)

            world.playSound(null, pos, sound.value(), SoundSource.BLOCKS, 0.5f, world.randomPitch)
            world.addNewParticles(particle, pos.x + 0.5, pos.y + 0.2, pos.z + 0.5, xOffset = 0.5, yOffset = 0.5)
        }
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = WitcheryTileEntities.KETTLE.create(pos, state)

    override fun <T : BlockEntity?> getTicker(
        level: Level,
        state: BlockState,
        blockEntityType: BlockEntityType<T?>
    ): BlockEntityTicker<T?>? {
        if (level.isClientSide) {
            return null
        }

        return createTickerHelper(blockEntityType, WitcheryTileEntities.KETTLE) { level, pos, state, blockEntity ->
            blockEntity.serverTick()
        }
    }

    enum class Placement(private val placementName: String) : StringRepresentable {
        X_AXIS("x"),
        Z_AXIS("z"),
        HANGING("hanging");

        override fun getSerializedName() = placementName

        companion object {
            val VALUES = values()
        }
    }

    companion object {
        @JvmField
        val PLACEMENT: EnumProperty<Placement> = EnumProperty.create("placement", Placement::class.java)

        private val AABB = Shapes.box(0.0625, 0.0625, 0.0625, 0.9375, 0.9375, 0.9375)

        @Nonnull
        private fun consumeItem(stack: ItemStack) =
            stack.craftingRemainingItem.takeUnless(ItemStack::isEmpty) ?: stack
    }
}
