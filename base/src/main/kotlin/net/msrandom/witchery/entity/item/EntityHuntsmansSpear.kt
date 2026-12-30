package net.msrandom.witchery.entity.item

import net.minecraft.world.InteractionHand
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.EntityEvent
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.projectile.AbstractArrow
import net.minecraft.world.entity.projectile.ItemSupplier
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.monster.EntityHornedHuntsman
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import kotlin.math.max

class EntityHuntsmansSpear : AbstractArrow, ItemSupplier {
    private val stack = ItemStack(WitcheryGeneralItems.spearOfTheHuntsman)

    @Suppress("unused")
    constructor(type: EntityType<out EntityHuntsmansSpear>, world: Level) : super(type, world)
    constructor(world: Level, shooter: LivingEntity, pickupItemStack: ItemStack, firedFromWeapon: ItemStack?) : super(WitcheryEntities.huntsmansSpear, shooter, world, pickupItemStack, firedFromWeapon)

    override fun doKnockback(entity: LivingEntity, damageSource: DamageSource) {
        val resistance = max(0.0, 1.0 - entity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE))
        val push = deltaMovement.multiply(1.0, 0.0, 1.0).normalize().scale(1.2 * resistance)

        if (push.lengthSqr() > 0.0) {
            entity.push(push.x, 0.1, push.z)
        }
    }

    override fun onHit(hit: HitResult) {
        super.onHit(hit)
        if (!level().isClientSide) {
            val shooter = owner
            if (shooter is EntityHornedHuntsman && !ItemStack.isSameItem(shooter.mainHandItem, stack)) {
                shooter.setItemInHand(InteractionHand.MAIN_HAND, stack)
                level().broadcastEntityEvent(shooter, EntityEvent.TAMING_FAILED)
                discard()
            }
        }
    }

    override fun getPickupItem() = stack
    override fun getDefaultPickupItem() = stack
    override fun getItem() = stack
}
