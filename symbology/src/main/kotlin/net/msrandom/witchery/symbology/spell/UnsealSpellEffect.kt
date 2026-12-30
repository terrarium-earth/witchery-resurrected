package net.msrandom.witchery.symbology.spell

import net.minecraft.world.level.block.DoorBlock
import net.minecraft.world.phys.HitResult
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.spell.ProjectileSpellEffect
import net.msrandom.witchery.entity.EntitySpellEffect
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.findSourceOwner

class UnsealSpellEffect : ProjectileSpellEffect() {
    init {
        color = 0x513726
        size = 0.5f
    }

    override fun onCollision(world: Level, hit: HitResult, spell: EntitySpellEffect) {
        if (hit.type == HitResult.Type.BLOCK) {
            hit as BlockHitResult

            var pos = hit.blockPos
            val state = world.getBlockState(pos)

            if (state.block !is DoorBlock) {
                return
            }

            val upper = if (state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER) {
                val above = pos
                pos = pos.below()
                above
            } else {
                pos.above()
            }

            val wasClosed = !state.getValue(DoorBlock.OPEN)

            val permissionEntity = spell.findSourceOwner()
            if (!world.checkPermissions(permissionEntity, pos, spell.playerCast) || !world.checkPermissions(permissionEntity, upper, spell.playerCast)) {
                return
            }

            world.setBlock(
                upper,
                state.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER).setValue(DoorBlock.POWERED, wasClosed),
                Block.UPDATE_ALL
            )

            world.setBlock(
                pos,
                state.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER).setValue(DoorBlock.OPEN, wasClosed),
                Block.UPDATE_ALL
            )

            val event = if (wasClosed) {
                GameEvent.BLOCK_OPEN
            } else {
                GameEvent.BLOCK_CLOSE
            }

            world.gameEvent(spell.owner, event, Vec3.atBottomCenterOf(pos))
        }
    }
}
