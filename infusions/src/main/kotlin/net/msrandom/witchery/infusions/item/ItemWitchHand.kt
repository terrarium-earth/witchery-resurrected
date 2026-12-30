package net.msrandom.witchery.infusions.item

import net.msrandom.witchery.infusions.WitcheryInfusions
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionHand
import net.minecraft.world.level.Level
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.infusions.entity.InfusionsDataExtensions
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import kotlin.jvm.optionals.getOrNull

class ItemWitchHand(properties: Properties) : Item(properties) {
    private val Player.infusionType
        get() = InfusionsDataExtensions.INFUSION_TYPE[this].getOrNull()

    override fun onLeftClickEntity(stack: ItemStack, player: Player, entity: Entity): Boolean {
        player.infusionType?.onLeftClickEntity(player.level(), player, entity)
        return true
    }

    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        player.startUsingItem(hand)
        return InteractionResultHolder(InteractionResult.SUCCESS, player.getItemInHand(hand))
    }

    override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = 400

    override fun onUseTick(level: Level, entity: LivingEntity, stack: ItemStack, remainingUseDuration: Int) {
        if (entity is Player) {
            entity.infusionType?.onUsingItemTick(stack, level, entity, remainingUseDuration)
        }
    }

    override fun releaseUsing(stack: ItemStack, world: Level, player: LivingEntity, countdown: Int) {
        if (player is Player) {
            player.infusionType?.releaseUsing(stack, world, player, countdown)
        }
    }
}
