package net.msrandom.witchery.item

import net.minecraft.core.particles.ParticleTypes
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.ServerLevelAccessor
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.util.addNewParticles

class ItemSubduedSpirit(properties: Properties) : Item(properties) {
    override fun useOn(context: UseOnContext): InteractionResult {
        val level = context.level
        val player = context.player
        val stack = context.itemInHand

        if (level.isClientSide) {
            return InteractionResult.SUCCESS
        }

        val spirit = WitcheryEntities.wanderingSpirit.create(level)!!

        spirit.moveTo(context.clickedPos, 0f, 0f)
        spirit.finalizeSpawn(level as ServerLevelAccessor, level.getCurrentDifficultyAt(spirit.blockPosition()), MobSpawnType.BUCKET, null)

        level.addNewParticles(
            ParticleTypes.INSTANT_EFFECT,
            spirit.x,
            spirit.y,
            spirit.z,
            0.0,
            20,
            1.0,
            spirit.bbHeight.toDouble(),
        )

        spirit.setPersistenceRequired()
        stack.consume(1, player)

        return InteractionResult.CONSUME
    }

    override fun isFoil(stack: ItemStack) = true
}
