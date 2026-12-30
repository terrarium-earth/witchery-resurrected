package net.msrandom.witchery.symbology.spell

import net.msrandom.witchery.symbology.WitcherySymbology
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.EntitySpellEffect
import net.msrandom.witchery.spell.ProjectileSpellEffect
import net.msrandom.witchery.util.isAir
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.findSourceOwner

// TODO (release) rename to something starting with L
class LightSpellEffect : ProjectileSpellEffect() {
    init {
        color = 0xFFFF3A
        size = 0.5f
    }

    override fun onCollision(world: Level, hit: HitResult, spell: EntitySpellEffect) {
        if (hit.type == HitResult.Type.BLOCK) {
            hit as BlockHitResult

            val pos = hit.blockPos.relative(hit.direction)
            val state = world.getBlockState(pos)
            if (world.checkPermissions(spell.findSourceOwner(), pos, spell.playerCast) && (world.isAir(pos, state) || state.`is`(Blocks.SNOW))) {
                world.setBlock(pos, WitcherySymbology.lumos.defaultBlockState(), Block.UPDATE_ALL)
            }
        }
    }
}
