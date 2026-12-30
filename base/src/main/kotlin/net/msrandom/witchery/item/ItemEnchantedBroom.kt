package net.msrandom.witchery.item

import net.minecraft.core.component.DataComponents
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntitySelector
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.Tool
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.msrandom.witchery.entity.EntityEnchantedBroom
import net.msrandom.witchery.tags.WitcheryTags

class ItemEnchantedBroom(properties: Properties) : Item(properties) {
    override fun use(level: Level, player: Player, usedHand: InteractionHand): InteractionResultHolder<ItemStack> {
        val stack = player.getItemInHand(usedHand)
        val hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY)

        val view = player.getViewVector(1.0f)
        val collidingEntities = level.getEntities(
            player,
            player.boundingBox.expandTowards(view.scale(5.0)).inflate(1.0),
            EntitySelector.NO_SPECTATORS.and(Entity::isPickable)
        )
        if (collidingEntities.isNotEmpty()) {
            val eyePos = player.eyePosition

            for (entity in collidingEntities) {
                val box = entity.boundingBox.inflate(entity.pickRadius.toDouble())
                if (box.contains(eyePos)) {
                    return InteractionResultHolder.pass(stack)
                }
            }
        }

        val position = hit.location
        val broomEntity = EntityEnchantedBroom(level, position.x + 0.5, position.y + 1.0, position.z + 0.5)

        if (stack.has(DataComponents.CUSTOM_NAME)) {
            broomEntity.customName = stack.hoverName
        }

        setBroomEntityColor(broomEntity, stack)
        broomEntity.yRot = player.yRot

        if (!level.noCollision(broomEntity)) {
            return InteractionResultHolder.pass(stack)
        }

        if (!level.isClientSide) {
            level.addFreshEntity(broomEntity)
        }

        stack.consume(1, player)

        player.awardStat(Stats.ITEM_USED.get(this))
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide)
    }

    private fun setBroomEntityColor(broomEntity: EntityEnchantedBroom, stack: ItemStack) {
        broomEntity.brushColor = getColor(stack)
    }

    fun setColor(stack: ItemStack, color: DyeColor) {
        stack.set(DataComponents.BASE_COLOR, color)
    }

    fun getColor(stack: ItemStack): DyeColor = stack.getOrDefault(DataComponents.BASE_COLOR, DyeColor.BROWN)

    override fun isFoil(stack: ItemStack) = true

    companion object {
        fun tool() = Tool(
            listOf(
                Tool.Rule.overrideSpeed(WitcheryTags.CHALK, Float.POSITIVE_INFINITY)
            ),
            1f,
            0,
        )
    }
}
