package net.msrandom.witchery.vampires.item

import net.minecraft.core.Direction
import net.minecraft.core.Position
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ProjectileItem
import net.minecraft.world.item.UseAnim
import net.minecraft.world.level.Level
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.shootOffsetFromRotation
import net.msrandom.witchery.vampires.entity.EntitySunGrenade

class ItemSunGrenade(properties: Properties) : Item(properties), ProjectileItem {
    override fun isFoil(stack: ItemStack) = true
    override fun getUseAnimation(stack: ItemStack) = UseAnim.BOW

    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        val stack = player.getItemInHand(hand)

        if (!player.abilities.instabuild) {
            stack.shrink(1)
        }

        world.playSound(null, player.blockPosition(), SoundEvents.ARROW_SHOOT, player.soundSource, 0.5f, player.randomPitch)

        if (!world.isClientSide) {
            val grenade = EntitySunGrenade(world, player)
            grenade.shootOffsetFromRotation(player, player.xRot, player.yRot, -20.0f, 0.75f, 1f)
            world.addFreshEntity(grenade)
        }

        return InteractionResultHolder(InteractionResult.SUCCESS, stack)
    }

    override fun asProjectile(
        level: Level,
        pos: Position,
        stack: ItemStack,
        direction: Direction,
    ) = EntitySunGrenade(level, pos.x(), pos.y(), pos.z(), stack)

    override fun createDispenseConfig(): ProjectileItem.DispenseConfig = ProjectileItem.DispenseConfig.builder().uncertainty(3.0f).power(1.375f).build()
}
