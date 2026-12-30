package net.msrandom.witchery.ritual

import net.minecraft.core.BlockPos
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.block.entity.PowerSources
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.item.ItemTaglockKit
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.util.TeleportationUtil
import net.msrandom.witchery.util.randomPitch

class BindWaystoneRitual : SmallRitual(RitualCircle.unit(WitcheryBlocks.GLYPH_OTHERWHERE), WitcheryIngredientItems::WAYSTONE) {
    override fun activate(level: Level, item: ItemEntity, stack: ItemStack, position: BlockPos): Result {
        val originalStackSize: Int = stack.count
        val remainingStackSize: Int
        val bounds = AABB.encapsulatingFullBlocks(position.offset(-2, -2, -2), position.offset(2, 2, 2))
        val boundStone: ItemStack
        var target: LivingEntity? = null
        var targetDistSq = -1.0
        for (player in level.getEntitiesOfClass(Player::class.java, bounds)) {
            val distSq: Double = position.distSqr(player.blockPosition())
            if (distSq <= 4 && (target == null || distSq < targetDistSq)) {
                target = player
                targetDistSq = distSq
            }
        }
        if (target == null) {
            for (creature in level.getEntitiesOfClass(Mob::class.java, bounds)) {
                val distSq2: Double = position.distSqr(creature.blockPosition())
                if (distSq2 <= 4 && (target == null || distSq2 < targetDistSq)) {
                    target = creature
                    targetDistSq = distSq2
                }
            }
        }
        if (target != null) {
            val power = PowerSources.findClosestPowerSource(level, position)
            if (power != null) {
                if (power.tryUse(4000)) {
                    val convertableStackSize = originalStackSize.coerceAtMost(1)
                    remainingStackSize = originalStackSize - convertableStackSize
                    boundStone = ItemStack(WitcheryIngredientItems.bloodedWaystone, convertableStackSize)
                    ItemTaglockKit.setEntityTaglock(boundStone, null, target)
                } else {
                    level.playSound(null, position, WitcherySounds.GENERIC_FAILURE.value(), SoundSource.BLOCKS, 0.5f, level.randomPitch)
                    return Result.NO_POWER
                }
            } else {
                level.playSound(null, position, WitcherySounds.GENERIC_FAILURE.value(), SoundSource.BLOCKS, 0.5f, level.randomPitch)
                return Result.NO_POWER
            }
        } else {
            val convertableStackSize2 = originalStackSize.coerceAtMost(8)
            remainingStackSize = originalStackSize - convertableStackSize2
            boundStone = ItemStack(WitcheryIngredientItems.boundWaystone, convertableStackSize2)
            TeleportationUtil.bindToLocation(position, item.level().dimension(), boundStone)
        }
        if (!boundStone.isEmpty) {
            level.addFreshEntity(ItemEntity(level, item.x, item.y, item.z, boundStone))
            if (remainingStackSize > 0) {
                level.addFreshEntity(ItemEntity(level, item.x, item.y, item.z, ItemStack(WitcheryIngredientItems.WAYSTONE, remainingStackSize)))
            }
            level.playSound(null, item.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5f, level.randomPitch)
            return Result.EXPLODE
        }
        return Result.DONE
    }
}
