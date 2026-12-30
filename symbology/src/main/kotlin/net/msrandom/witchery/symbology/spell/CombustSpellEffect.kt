package net.msrandom.witchery.symbology.spell

import net.minecraft.core.Direction
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.EntitySpellEffect
import net.msrandom.witchery.spell.ProjectileSpellEffect
import net.msrandom.witchery.util.isAir
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.findSourceOwner

class CombustSpellEffect : ProjectileSpellEffect() {
    init {
        color = 0xFF3037
        size = 2f
    }

    override fun onCollision(world: Level, hit: HitResult, spell: EntitySpellEffect) {
        val radius = (spell.effectLevel - 1) * 3.0
        val level = spell.effectLevel
        val permissionOwner = spell.findSourceOwner()

        if (radius <= 0.0) {
            if (hit.type == HitResult.Type.ENTITY) {
                hit as EntityHitResult

                hit.entity.igniteForSeconds(1f)
                hit.entity.hurt(world.damageSources().source(DamageTypes.ON_FIRE, spell.owner, spell), 0.1f)
            } else if (hit.type == HitResult.Type.BLOCK) {
                hit as BlockHitResult

                var pos = hit.blockPos.relative(hit.direction)

                if (!world.getBlockState(hit.blockPos).isFaceSturdy(world, hit.blockPos, Direction.UP) && hit.direction == Direction.UP) {
                    pos = pos.below()
                }

                if (world.checkPermissions(permissionOwner, pos, spell.playerCast)) {
                    world.setBlockAndUpdate(pos, Blocks.FIRE.defaultBlockState())
                }
            }
        } else {
            applyEntityEffect(world, hit, spell, radius) { target ->
                if (target !== spell.owner) {
                    target.igniteForSeconds(level.toFloat())
                }
            }

            if (hit.type == HitResult.Type.BLOCK) {
                hit as BlockHitResult
                val side = hit.direction
                applyBlockEffect(world, permissionOwner, spell.playerCast, hit, level) { pos, _ ->
                    if (side == Direction.UP) {
                        if (world.isAir(pos.above()) && world.checkPermissions(permissionOwner, pos.above(), spell.playerCast)) {
                            world.setBlock(pos.above(), Blocks.FIRE.defaultBlockState(), Block.UPDATE_ALL)
                        }
                    }
                }
            }
        }
    }
}
