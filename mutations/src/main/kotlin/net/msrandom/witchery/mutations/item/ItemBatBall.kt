package net.msrandom.witchery.mutations.item

import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.InteractionHand
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.util.plus
import net.msrandom.witchery.util.times
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class ItemBatBall(properties: Properties) : Item(properties) {
    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        val stack = player.getItemInHand(hand)
        if (!world.isClientSide) {
            val newStack = stack.copy()
            newStack.count = 1
            val item = ItemEntity(
                world,
                player.x,
                player.y + 1.3,
                player.z,
                newStack
            )
            item.setPickUpDelay(5)
            item.moveTo(
                player.x,
                player.y + player.eyeHeight,
                player.z,
                player.yRot,
                player.xRot
            )
            val yaw = Math.toRadians(item.yRot.toDouble())
            val pitch = Math.toRadians(item.xRot.toDouble())
            val offset = Vec3(item.level().random.nextGaussian(), item.level().random.nextGaussian(), item.level().random.nextGaussian())
            val direction = item.deltaMovement.normalize()
            item.setPos(item.x - cos(yaw) * 0.16, item.y - 0.1, item.z - sin(yaw) * 0.16)
            item.setDeltaMovement(-sin(yaw) * cos(pitch) * 0.4, -sin(pitch) * 0.4, cos(yaw) * cos(pitch) * 0.4)
            item.deltaMovement = direction + offset * 0.0075
            val newSpeed = Vec3(item.deltaMovement.x, 0.0, item.deltaMovement.z).length()
            val newYaw = Math.toDegrees(atan2(item.deltaMovement.x, item.deltaMovement.z)).toFloat()
            val newPitch = Math.toDegrees(atan2(item.deltaMovement.y, newSpeed)).toFloat()
            item.yRot = newYaw
            item.yRotO = newYaw
            item.xRot = newPitch
            item.xRotO = newPitch
            world.addFreshEntity(item)
        }
        if (!player.abilities.instabuild) {
            stack.shrink(1)
        }
        return super.use(world, player, hand)
    }
}
