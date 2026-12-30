package net.msrandom.witchery.symbology.spell

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.DoorBlock
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.EntitySpellEffect
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.spell.ProjectileSpellEffect
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.findSourceOwner

// TODO (release) rename to something starting with C
class SealSpellEffect : ProjectileSpellEffect() {
    init {
        color = 0x513726
    }

    override fun onCollision(world: Level, hit: HitResult, spell: EntitySpellEffect) {
        if (hit.type == HitResult.Type.BLOCK) {
            hit as BlockHitResult

            val state = world.getBlockState(hit.blockPos)
            if (state.block is DoorBlock) {
                val pos = if (state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER) {
                    hit.blockPos
                } else {
                    hit.blockPos.below()
                }

                val permissionEntity = spell.findSourceOwner()
                if (!world.checkPermissions(permissionEntity, pos, spell.playerCast) || !world.checkPermissions(permissionEntity, pos.above(), spell.playerCast)) {
                    return
                }

                world.removeBlock(pos, false)
                world.removeBlock(pos.above(), false)

                val newState = WitcheryBlocks.ROWAN_DOOR.defaultBlockState()
                    .setValue(DoorBlock.FACING, state.getValue(DoorBlock.FACING))
                    .setValue(DoorBlock.OPEN, state.getValue(DoorBlock.OPEN))
                    .setValue(DoorBlock.HINGE, state.getValue(DoorBlock.HINGE))
                    .setValue(DoorBlock.POWERED, state.getValue(DoorBlock.POWERED))

                world.setBlock(pos, newState, Block.UPDATE_ALL)
                newState.block.setPlacedBy(world, pos, newState, spell.owner as? LivingEntity, ItemStack.EMPTY)
            }
        }
    }
}
