package net.msrandom.witchery.client.renderer.block

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.core.Direction
import net.minecraft.util.Mth
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.block.entity.TileEntityDistillery
import net.msrandom.witchery.tags.WitcheryTags
import net.msrandom.witchery.init.items.WitcheryFumeItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import org.joml.Quaternionf

class RenderDistillery(context: BlockEntityRendererProvider.Context) : BlockEntityRenderer<TileEntityDistillery> {
    override fun render(entity: TileEntityDistillery, partialTicks: Float, poseStack: PoseStack, buffer: MultiBufferSource, combinedLight: Int, combinedOverlay: Int) {
        poseStack.pushPose()
        poseStack.translate(0.5, 0.125, 0.5)

        if (entity.hasLevel()) {
            val direction = entity.blockState.getValue(HorizontalDirectionalBlock.FACING).opposite

            val angle = if (direction.axis == Direction.Axis.Z) {
                direction.opposite.toYRot()
            } else {
                direction.toYRot()
            }

            poseStack.mulPose(Axis.YP.rotationDegrees(angle))

            val jars = entity.getItem(TileEntityDistillery.JARS_SLOT)

            val stacks = ArrayList<ItemStack>(3)

            for (i in TileEntityDistillery.OUTPUT_SLOTS) {
                if (stacks.size >= 3) {
                   break
                }

                val stack = entity.getItem(i)

                if (stack.`is`(WitcheryTags.FUMES)) {
                    val existingIndex = stacks.indexOfFirst { ItemStack.isSameItem(it, stack) }
                    if (existingIndex >= 0) {
                        stacks[existingIndex].grow(stack.count)
                    } else {
                        stacks.add(stack.copy())
                    }
                }
            }

            val originalStackCount = stacks.size

            while (stacks.size < 3) {
                var fullyTested = 0

                for (stack in stacks.take(originalStackCount)) {
                    if (stack.count > 1) {
                        stack.shrink(1)
                        stacks.add(stack)

                        if (stacks.size >= 3) break
                    } else {
                        ++fullyTested
                    }
                }

                if (fullyTested == originalStackCount) {
                    break
                }
            }

            var rendered = 0

            for (stack in stacks) {
                renderItem(entity.level, poseStack, stack, combinedLight, combinedOverlay, buffer, rendered++)
            }

            if (stacks.size < 3) {
                val emptyCount = jars.count.coerceAtMost(3 - stacks.size)
                val emptyStack = if (jars.isEmpty) ItemStack(WitcheryGeneralItems.CLAY_JAR) else jars

                repeat(emptyCount) {
                    renderItem(entity.level, poseStack, emptyStack, combinedLight, combinedOverlay, buffer, rendered++)
                }
            }
        }

        poseStack.popPose()
    }

    private fun renderItem(level: Level?, poseStack: PoseStack, stack: ItemStack, combinedLight: Int, combinedOverlay: Int, buffer: MultiBufferSource, rendered: Int) {
        val position = JAR_POSITIONS[rendered]
        poseStack.pushPose()
        poseStack.translate(position.x, position.y, position.z)
        poseStack.scale(0.75f, 0.75f, 0.75f)

        Minecraft.getInstance().itemRenderer.renderStatic(stack, ItemDisplayContext.GROUND, combinedLight, combinedOverlay, poseStack, buffer, level, 0)

        poseStack.popPose()
    }

    companion object {
        private val JAR_POSITIONS = arrayOf(
            Vec3(0.0, 0.0, 0.40625),
            Vec3(-0.40625, 0.0, 0.34375),
            Vec3(0.40625, 0.0, 0.34375)
        )
    }
}
