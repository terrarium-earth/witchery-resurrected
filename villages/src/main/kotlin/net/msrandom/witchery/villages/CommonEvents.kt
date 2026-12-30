@file:EventBusSubscriber(modid = WitcheryVillages.MOD_ID)

package net.msrandom.witchery.villages

import net.minecraft.world.entity.animal.AbstractGolem
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.item.Items
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.phys.AABB
import net.minecraft.util.Mth
import net.minecraft.ChatFormatting
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.npc.VillagerTrades
import net.minecraft.world.item.Item
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract
import net.neoforged.bus.api.EventPriority
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.sendChatMessage
import net.msrandom.witchery.villages.entity.EntityVillageGuard
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent
import net.neoforged.neoforge.event.village.VillagerTradesEvent

object CommonEvents {
    @SubscribeEvent
    fun onLivingSetAttackTarget(event: LivingChangeTargetEvent) {
        val entity = event.entity
        val target = event.newAboutToBeSetTarget
        if (entity is AbstractGolem && target is EntityVillageGuard) {
            event.isCanceled = true
        }
    }


    @SubscribeEvent(priority = EventPriority.HIGH)
    fun onEntityJoinWorld(event: EntityJoinLevelEvent) {
        val entity = event.entity
        /* TODO (goblins)
            if (entity is EntityGoblin) {
                entity.goalSelector.addGoal(
                    3,
                    object : EntityAIAvoidEntity<EntityVillageGuard>(entity, EntityVillageGuard::class.java, 12.0f, 0.8, 0.8) {
                        override fun canUse() =
                            super.canUse() && entity.world.getEntitiesOfClass(EntityGoblin::class.java, entity.boundingBox.inflate(8.0)).size >= 3
                    }
                )
            }
        */
    }

    @SubscribeEvent
    fun onEntityInteract(event: EntityInteract) {
        val target = event.target
        val player = event.entity

        if (event.level.isClientSide) {
            return
        }

        if (target !is Villager) {
            return
        }

        val stack = player.getItemInHand(event.hand)

        if (target.isBaby || stack.item != Items.LEATHER_CHESTPLATE || !player.isShiftKeyDown) {
            return
        }

        val reputation = target.getPlayerReputation(player)

        if (reputation < 10) {
            player.sendChatMessage(
                (WitcheryVillages.MOD_ID + ".village.low_reputation").asTranslated.withStyle(ChatFormatting.BLUE)
            )
            player.level().playSound(
                null,
                player.blockPosition(),
                WitcherySounds.GENERIC_FAILURE.value(),
                player.soundSource,
                0.5f,
                player.randomPitch,
            )
            return
        }

        // TODO Better detection?
        val lastSlept = target.brain.getMemory(MemoryModuleType.LAST_SLEPT)
        if (lastSlept.isEmpty || target.level().gameTime - lastSlept.get() >= 24000L) {
            player.sendChatMessage(
                (WitcheryVillages.MOD_ID + ".village.small_village").asTranslated.withStyle(
                    ChatFormatting.BLUE
                )
            )

            player.level().playSound(
                null,
                player.blockPosition(),
                WitcherySounds.GENERIC_FAILURE.value(),
                player.soundSource,
                0.5f,
                player.randomPitch,
            )

            return
        }

        val checkRadius = 8.0

        val guardCount = player.level().getEntitiesOfClass(
            EntityVillageGuard::class.java,
            AABB(
                target.x - checkRadius,
                target.y - 4.0,
                target.z - checkRadius,
                target.x + checkRadius,
                target.y + 4.0,
                target.z + checkRadius,
            )
        ).size

        if (guardCount >= 3) {
            player.sendChatMessage(
                (WitcheryVillages.MOD_ID + ".village.already_guarded").asTranslated.withStyle(
                    ChatFormatting.BLUE
                )
            )
            player.level().playSound(
                null,
                player.blockPosition(),
                WitcherySounds.GENERIC_FAILURE.value(),
                player.soundSource,
                0.5f,
                player.randomPitch,
            )
            return
        }

        val villagerLevel = target.villagerData.level + 2

        if (/*WitcheryTransformations.LYCANTHROPY !in target.creatureTraits && */target.random.nextInt(villagerLevel) == 0) {
            target.playSound(SoundEvents.VILLAGER_YES, 1.0f, (target.random.nextFloat() - target.random.nextFloat()) * 0.2f + 1.0f)

            player.sendChatMessage(
                (WitcheryVillages.MOD_ID + ".village.guard_accept").asTranslated.withStyle(
                    ChatFormatting.GREEN
                )
            )

            EntityVillageGuard.promote(target)
        } else {
            player.sendChatMessage(
                (WitcheryVillages.MOD_ID + ".village.guard_refuse").asTranslated.withStyle(
                    ChatFormatting.RED
                )
            )

            target.playSound(SoundEvents.VILLAGER_NO, 1.0f, (target.random.nextFloat() - target.random.nextFloat()) * 0.2f + 1.0f)
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    fun onLivingHurt(event: LivingIncomingDamageEvent) {
        val entity = event.entity
        if (!entity.level().isClientSide) {
            if (entity is Villager) {
                if (event.source.entity is EntityVillageGuard) {
                    event.isCanceled = true
                    return
                }
            }/* else if (entity is EntityWitchHunter) {
                if (event.source.trueSource is EntityVillageGuard) {
                    event.isCanceled = true
                    return
                }
            }*/
        }
    }

    @SubscribeEvent
    fun updateVillagerTrades(event: VillagerTradesEvent) {
        if (event.type != WitcheryVillages.apothecary) {
            return
        }

        fun addTrade(item: Item, count: Int, price: Int) =
            VillagerTrades.ItemsForEmeralds(item, price, count, 10)

        event.trades[1] = listOf(
            addTrade(WitcheryIngredientItems.DOG_TONGUE, 2, 2),
            addTrade(WitcheryIngredientItems.BAT_WOOL, 2, 1),
            addTrade(WitcheryGeneralItems.spectralDust, 2, 4),
            addTrade(WitcheryIngredientItems.ARTICHOKE, 2, 6),
            addTrade(Items.POPPY, 2, 7),
            addTrade(Items.SLIME_BALL, 2, 8),
            addTrade(Items.CLAY_BALL, 2, 3),
        )
    }
}
