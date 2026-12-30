package net.msrandom.witchery.item

import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.EntityDemon
import net.msrandom.witchery.extensions.MobMerchant
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.util.getEntityHitResult
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.toolTipKey
import net.msrandom.witchery.util.translationComponent

class ItemPolynesiaCharm(properties: Properties) : Item(properties) {
    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        if (world.isClientSide) {
            return super.use(world, player, hand)
        }

        val stack = player.getItemInHand(hand)
        var success = false

        val entityHit = player.getEntityHitResult(1.6667)
        if (entityHit != null && entityHit.type == HitResult.Type.ENTITY && entityHit.entity is Mob && entityHit.entity !is EntityDemon) {
            val mob = entityHit.entity as Mob

            val tradeData = mob.type.builtInRegistryHolder().getData(MobMerchant.MobMerchantInfo.DATA_MAP)

            if (
                tradeData != null &&
                (tradeData.tradingItem.isEmpty || stack.`is`(tradeData.tradingItem.get())) &&
                tradeData.traderRequirement.matches(player as ServerPlayer, player) &&
                mob.isAlive &&
                !mob.isBaby &&
                mob.target == null &&
                !WitcheryDataExtensions.noLoot[mob]
            ) {
                val merchant = MobMerchant(mob)
                merchant.playIntro()
                merchant.tradingPlayer = player
                merchant.openTradingScreen(player, mob.name, 1)
                success = true
            }
        }

        if (!success || entityHit!!.entity is EntityDemon) {
            world.playSound(
                null,
                player.blockPosition(),
                WitcherySounds.GENERIC_FAILURE.value(),
                player.soundSource,
                0.5f,
                world.randomPitch
            )
        } else {
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand))
        }

        return super.use(world, player, hand)
    }

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        tooltipComponents.add(translationComponent(toolTipKey, "\n"))
    }
}
