package net.msrandom.witchery.ritual

import net.minecraft.core.BlockPos
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityEvent
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.util.TeleportationUtil
import net.msrandom.witchery.util.randomPitch

class TransposeRitual : SmallRitual(
    RitualCircle.cauldronSmall(WitcheryBlocks.GLYPH_OTHERWHERE),
    WitcheryIngredientItems::boundWaystone,
    WitcheryIngredientItems::bloodedWaystone,
) {
    override fun activate(level: Level, item: ItemEntity, stack: ItemStack, position: BlockPos): Result {
        val usedStone: ItemStack = stack.split(1)

        if (!stack.isEmpty) {
            level.addFreshEntity(ItemEntity(level, item.x, item.y, item.z, stack))
        }

        for (entity in level.getEntitiesOfClass(Entity::class.java, AABB.encapsulatingFullBlocks(position.offset(-4, -4, -4), position.offset(4, 4, 4)))) {
            if (entity.isRemoved) {
                continue
            }

            if (entity.distanceToSqr(position.x + 0.5, entity.y, position.z + 0.5) > 16) {
                continue
            }

            if (entity !is LivingEntity && entity !is ItemEntity) {
                continue
            }

            // TODO (brewing)
            /*if (!PotionEnderInhibition.canTeleport(entity, 1)) {
                continue
            }*/

            if (!TeleportationUtil.teleport(level, usedStone, entity, 0)) {
                level.playSound(null, entity.x, entity.y, entity.z, WitcherySounds.GENERIC_FAILURE.value(), SoundSource.BLOCKS, 0.5f, entity.randomPitch)
                level.broadcastEntityEvent(entity, EntityEvent.START_ATTACKING)
            }
        }

        return Result.DONE
    }
}
