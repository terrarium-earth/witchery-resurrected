package net.msrandom.witchery.item

import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.asTipKey
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.randomPitch

class ItemTreefydSeeds(properties: Properties) : Item(properties) {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
        tooltipComponents.add(descriptionId.asTipKey.asTranslated)
    }

    override fun useOn(context: UseOnContext): InteractionResult {
        val facing = context.clickedFace

        if (facing != Direction.UP) {
            return InteractionResult.FAIL
        }

        val level = context.level
        val pos = context.clickedPos
        val top = pos.above()
        val state = level.getBlockState(top)

        if (!Blocks.SHORT_GRASS.defaultBlockState().canSurvive(level, top) || state.isSolid) {
            return InteractionResult.PASS
        }

        val player = context.player ?: return InteractionResult.PASS

        if (!player.mayInteract(level, pos)) {
            return InteractionResult.PASS
        }

        val stack = context.itemInHand

        if (level.isClientSide) {
            stack.consume(1, player)
            return InteractionResult.SUCCESS
        }

        level.setBlock(top, Blocks.SHORT_GRASS.defaultBlockState(), Block.UPDATE_ALL)

        val entity = WitcheryEntities.treefyd.create(level)!!
        entity.moveTo(0.5 + top.x, top.y.toDouble(), 0.5 + top.z, 0.0f, 0.0f)
        entity.finalizeSpawn(level as ServerLevelAccessor, level.getCurrentDifficultyAt(entity.blockPosition()), MobSpawnType.SPAWN_EGG, null)
        entity.setPersistenceRequired()
        entity.setOwnerId(player.uuid)
        level.addFreshEntity(entity)
        entity.playSound(SoundEvents.SILVERFISH_DEATH, 0.5f, player.randomPitch)
        level.addNewParticles(ParticleTypes.ITEM_SLIME, entity.x, entity.y, entity.z, yOffset = 2.0)
        level.addNewParticles(ParticleTypes.POOF, entity.x, entity.y, entity.z, yOffset = 2.0)
        stack.consume(1, player)

        return InteractionResult.SUCCESS
    }
}
