package net.msrandom.witchery.item

import net.minecraft.advancements.CriteriaTriggers
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionResult
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.block.MILLI_BOTTLES_PER_WATER_BOTTLE
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.randomPitch
import net.neoforged.neoforge.fluids.CauldronFluidContent
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.fluids.capability.IFluidHandler

class ItemAnointingPaste(properties: Properties) : Item(properties) {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
        tooltipComponents.add("${descriptionId}.tip".asTranslated)
    }

    override fun useOn(context: UseOnContext): InteractionResult {
        val world = context.level

        if (world.isClientSide) {
            return InteractionResult.PASS
        }

        val pos = context.clickedPos
        val state = world.getBlockState(pos)
        val block = state.block
        val player = context.player
        val stack = context.itemInHand

        val fluidContent = CauldronFluidContent.getForBlock(block) ?: return InteractionResult.PASS

        val level = fluidContent.currentLevel(state)

        if (!world.setBlock(pos, WitcheryBlocks.fluidCauldron.defaultBlockState(), Block.UPDATE_ALL)) {
            return InteractionResult.PASS
        }

        WitcheryTileEntities.fluidCauldron.getBlockEntity(world, pos)?.tank
            ?.fill(
                FluidStack(fluidContent.fluid, level * MILLI_BOTTLES_PER_WATER_BOTTLE),
                IFluidHandler.FluidAction.EXECUTE,
            )

        CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(player as ServerPlayer, pos, stack)

        stack.consume(1, player)
        val x = pos.x.toDouble() + 0.5
        val y = pos.y.toDouble()
        val z = pos.z.toDouble() + 0.5
        world.playSound(null, x, y, z, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5f, world.randomPitch)
        world.addNewParticles(ParticleTypes.INSTANT_EFFECT, x, y, z)
        world.playSound(null, x, y, z, SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5f, world.randomPitch)
        world.addNewParticles(ParticleTypes.EXPLOSION, x, y, z)

        return InteractionResult.PASS
    }
}
