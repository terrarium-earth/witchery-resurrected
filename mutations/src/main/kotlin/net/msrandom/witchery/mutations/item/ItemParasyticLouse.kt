package net.msrandom.witchery.mutations.item

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.tags.BlockTags
import net.minecraft.tags.FluidTags
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.mutations.entity.EntityParasyticLouse
import net.msrandom.witchery.mutations.entity.MutationEntities.parasyticLouse
import net.msrandom.witchery.mutations.item.MutationComponents.louseContents
import net.msrandom.witchery.util.asTranslated

class ItemParasyticLouse(properties: Properties) : Item(properties) {
    override fun useOn(context: UseOnContext): InteractionResult {
        val level = context.level

        if (level.isClientSide) {
            return InteractionResult.SUCCESS
        }

        val pos = context.clickedPos
        val player = context.player
        val stack = context.itemInHand
        val direction = context.clickedFace
        val state = level.getBlockState(pos)

        val offset = pos.relative(direction)

        var height = 0.0

        if (direction == Direction.UP && state.`is`(BlockTags.FENCES)) {
            height = 0.5
        }

        val entity = this.spawnCreature(stack, level, offset, height)
        if (entity is LivingEntity && stack.has(DataComponents.CUSTOM_NAME)) {
            entity.customName = stack[DataComponents.CUSTOM_NAME]
        }

        stack.consume(1, player)

        return InteractionResult.CONSUME
    }

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        val louseContents = stack.get(louseContents) ?: return

        louseContents.addPotionTooltip(
            "$descriptionId.holder".asTranslated,
            context,
            tooltipComponents,
            tooltipFlag
        )
    }

    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        val stack = player.getItemInHand(hand)

        if (level.isClientSide) {
            return InteractionResultHolder.success(stack)
        }

        val hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY)

        if (hit.type != HitResult.Type.BLOCK) {
            return InteractionResultHolder.consume(stack)
        }

        val pos = hit.blockPos

        if (!player.mayInteract(level, pos)) {
            return InteractionResultHolder<ItemStack>(InteractionResult.FAIL, stack)
        }

        if (level.getFluidState(pos).`is`(FluidTags.WATER)) {
            val entity = this.spawnCreature(stack, level, pos, 0.0)

            if (entity is LivingEntity && stack.has(DataComponents.CUSTOM_NAME)) {
                entity.customName = stack.get(DataComponents.CUSTOM_NAME)
            }

            stack.consume(1, player)
        }

        return InteractionResultHolder.consume(stack)
    }

    private fun spawnCreature(stack: ItemStack, level: Level, pos: BlockPos, height: Double): Entity {
        val entity: EntityParasyticLouse = parasyticLouse.create(level)!!
        val contents = stack.getOrDefault(louseContents, LouseContents.EMPTY)

        entity.addBiteEffects(contents.beforeDamageHolderContents.allEffects)
        entity.addBiteEffects(contents.beforeDamageAttackerContents.allEffects)
        entity.addBiteEffects(contents.afterDamageHolderContents.allEffects)
        entity.addBiteEffects(contents.afterDamageAttackerContents.allEffects)

        entity.moveTo(
            pos.x + 0.5,
            pos.y + height,
            pos.z + 0.5,
            Mth.wrapDegrees(level.random.nextFloat() * 360.0f),
            0.0f,
        )
        entity.setPersistenceRequired()
        entity.yHeadRot = entity.yRot
        entity.yBodyRot = entity.yRot

        entity.finalizeSpawn(
            level as ServerLevelAccessor,
            entity.level().getCurrentDifficultyAt(pos),
            MobSpawnType.BUCKET,
            null
        )

        level.addFreshEntity(entity)
        entity.playAmbientSound()
        return entity
    }
}
