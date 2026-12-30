package net.msrandom.witchery.infusions.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.item.brews.ItemWebsBrew
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.checkPlayerPermissions

class ShotSpiderWeb : ThrowableItemProjectile {
    constructor(type: EntityType<out ShotSpiderWeb>, world: Level) : super(type, world)
    constructor(world: Level, entity: LivingEntity) : super(InfusionEntities.shotSpiderWeb, entity, world)

    override fun getDefaultItem(): Item = Items.COBWEB

    override fun onHit(hitResult: HitResult) {
        if (!this.level().isClientSide) {
            impactWebSmall(hitResult)
            this.discard()
        }
    }

    private fun impactWebSmall(hitResult: HitResult) {
        when (hitResult) {
            is EntityHitResult -> {
                val target = hitResult.entity.blockPosition()
                if (this.level().checkPlayerPermissions(owner as? Player, target)) {
                    this.level().setBlockAndUpdate(target, Blocks.COBWEB.defaultBlockState())
                }
            }

            is BlockHitResult -> {
                var pos: BlockPos = hitResult.blockPos

                val direction = if (this.level().getBlockState(pos).`is`(Blocks.SNOW)) {
                    pos = pos.below()
                    Direction.UP
                } else {
                    hitResult.direction
                }

                ItemWebsBrew.setWeb(level(), pos.relative(direction), owner, true)
            }
        }
    }
}
