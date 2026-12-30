package net.msrandom.witchery.item

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import net.minecraft.ChatFormatting
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionResult
import net.minecraft.world.item.*
import net.minecraft.world.item.context.UseOnContext
import net.msrandom.witchery.block.BlockCircleGlyph
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.util.*

class ItemCircleTalisman(properties: Properties) : Item(properties) {
    companion object {
        internal val sizeNames = Int2ObjectOpenHashMap<String>()

        @JvmStatic
        fun registerCircleSize(size: Int, name: String): String? = sizeNames.put(size, name)

        @JvmStatic
        fun getWithCircles(old: ItemStack, circles: Iterable<RitualCircle>): ItemStack {
            val stack = old.copy()
            for (circle in circles) {
                addCircle(stack, circle)
            }
            return stack
        }

        @JvmStatic
        fun getWithCircles(old: ItemStack, vararg circles: RitualCircle): ItemStack {
            val stack = old.copy()
            for (circle in circles) {
                addCircle(stack, circle)
            }
            return stack
        }

        @JvmStatic
        fun addCircle(stack: ItemStack, circle: RitualCircle) {
            val circles = stack.getOrDefault(WitcheryComponents.circles, listOf())

            stack.set(WitcheryComponents.circles, circles + circle)
        }

        init {
            registerCircleSize(2, "small")
            registerCircleSize(4, "medium")
            registerCircleSize(6, "large")
        }
    }

    override fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltip: MutableList<Component>, tooltipFlag: TooltipFlag) {
        super.appendHoverText(stack, context, tooltip, tooltipFlag)
        val circles = stack.getOrDefault(WitcheryComponents.circles, listOf())

        for ((glyph, size) in circles) {
            val formatting = (if (glyph is BlockCircleGlyph) glyph.textFormatting else null) ?: ChatFormatting.GRAY
            val sizeName = "$descriptionId.${sizeNames[size]}".asTranslated
            val type = "$descriptionId.${BuiltInRegistries.BLOCK.getKey(glyph).path}".asTranslated

            tooltip.add("".asComponent.append(sizeName).append(" - ").append(type).withStyle(formatting))
        }
    }

    override fun useOn(context: UseOnContext): InteractionResult {
        val player = context.player ?: return super.useOn(context)
        val level = context.level
        val stack = context.itemInHand
        val circles = stack.getOrDefault(WitcheryComponents.circles, listOf()).takeUnless { it.isEmpty() } ?: return InteractionResult.PASS

        val circleExists = level.getBlockState(context.clickedPos).block == WitcheryBlocks.HEART_GLYPH

        val center = if (circleExists) {
            context.clickedPos
        } else {
            context.clickedPos.above()
        }

        if (!level.checkPlayerPermissions(player, center)) {
            player.playSoundAt(WitcherySounds.GENERIC_FAILURE)
            return InteractionResult.FAIL
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS
        }

        var success = true

        // TODO Here we loop through the circles AND look through the blocks twice, any way to optimize that?
        for ((glyph, size) in circles) {
            findCircleBlocks(center, size) {
                val result = glyph.defaultBlockState().canSurvive(level, it) && level.checkPlayerPermissions(player, it)
                success = result
                result
            }
        }

        if (!success) {
            player.playSoundAt(WitcherySounds.GENERIC_FAILURE)
            return InteractionResult.FAIL
        }

        level.setBlockAndUpdate(center, WitcheryBlocks.HEART_GLYPH.defaultBlockState())
        for ((glyph, size) in circles) {
            findCircleBlocks(center, size) {
                var state = glyph.defaultBlockState()
                if (glyph is BlockCircleGlyph) {
                    state =
                        state.setValue(BlockCircleGlyph.GLYPH, BlockCircleGlyph.Type.getForPlacement(level.random))
                }
                level.setBlockAndUpdate(it, state)
                true
            }
        }

        // TODO sound subtitles
        level.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, player.soundSource, 0.5f, level.randomPitch)
        level.addNewParticles(ParticleTypes.SMOKE, center.x + 0.5, center.y + 0.1, center.z + 0.5, 0.0, 20, 0.5, 1.0)
        if (!player.abilities.instabuild) {
            if (stack.count > 1) {
                val newStack = ItemStack(WitcheryGeneralItems.CIRCLE_TALISMAN)
                stack.shrink(1)
                if (!player.inventory.add(newStack)) {
                    player.spawnAtLocation(newStack)
                }
            } else {
                stack.remove(WitcheryComponents.circles)
            }
        }

        return InteractionResult.CONSUME
    }
}
