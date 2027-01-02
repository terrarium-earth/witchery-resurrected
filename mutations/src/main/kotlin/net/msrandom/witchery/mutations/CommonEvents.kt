package net.msrandom.witchery.mutations

import net.minecraft.world.InteractionHand
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block.UPDATE_CLIENTS
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.mutations.block.BlockGrassper.Companion.OPEN
import net.msrandom.witchery.mutations.block.entity.MutationTileEntities
import net.msrandom.witchery.mutations.item.LouseContents
import net.msrandom.witchery.mutations.item.MutationComponents
import net.msrandom.witchery.mutations.item.MutationComponents.louseContents
import net.msrandom.witchery.mutations.item.MutationItems.concentratedBatBall
import net.msrandom.witchery.mutations.item.MutationItems.parasyticLouse
import net.msrandom.witchery.mutations.item.ParasyticLouseDamageEvent
import net.msrandom.witchery.rite.sacrifice.RitualItemMatchEvent
import net.msrandom.witchery.util.minus
import net.msrandom.witchery.util.plus
import net.msrandom.witchery.util.rangeTo
import net.msrandom.witchery.util.sendBlockUpdated
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent

@EventBusSubscriber(modid = WitcheryMutations.MOD_ID)
object CommonEvents {
    private fun getInventoryItem(player: Player, index: Int): ItemStack {
        return if (index == -1) {
            player.offhandItem
        } else {
            player.inventory.items[index]
        }
    }

    @SubscribeEvent
    fun onLivingHurt(event: LivingDamageEvent.Pre) {
        val player = event.entity

        if (player.level().isClientSide || player !is Player) {
            return
        }

        for (i in -1..<player.getInventory().items.size) {
            val stack = getInventoryItem(player, i)

            if (stack.item === concentratedBatBall) {
                player.spawnAtLocation(stack)

                if (i == -1) {
                    player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY)
                } else {
                    player.getInventory().items[i] = ItemStack.EMPTY
                }
            }
        }

        val attacker = event.source.entity ?: return

        var louseUsed = false
        for (i in -1..<Inventory.getSelectionSize()) {
            val stack: ItemStack = getInventoryItem(player, i)

            if (stack.item !== parasyticLouse) {
                continue
            }

            val louseContents = stack.getOrDefault(louseContents, LouseContents.EMPTY)

            val holderEffects = louseContents.beforeDamageHolderContents.allEffects
            val attackerEffects = louseContents.beforeDamageAttackerContents.allEffects

            var damageApplied = false

            for (effect in holderEffects) {
                if (!damageApplied) {
                    player.hurt(player.damageSources().magic(), 1.0f)
                    damageApplied = true
                }

                player.addEffect(MobEffectInstance(effect))
            }

            for (effect in attackerEffects) {
                if (!damageApplied) {
                    player.hurt(player.damageSources().magic(), 1.0f)
                    damageApplied = true
                }

                if (attacker is LivingEntity) {
                    attacker.addEffect(MobEffectInstance(effect))
                } else {
                    // There is no viable attacker to apply the effect to so it backfires on the player
                    player.addEffect(MobEffectInstance(effect))
                }
            }

            if (damageApplied) {
                louseUsed = true
                stack.set<LouseContents>(MutationComponents.louseContents, LouseContents.EMPTY)
                break
            }
        }

        if (louseUsed && attacker.isRemoved) {
            event.newDamage = 0f
            return
        }

        val louseEvent = ParasyticLouseDamageEvent.Pre(player, event.source, attacker, louseUsed)
        NeoForge.EVENT_BUS.post(louseEvent)

        if (louseEvent.isCanceled()) {
            event.newDamage = 0f
        }
    }

    @SubscribeEvent
    fun onLivingDamage(event: LivingDamageEvent.Post) {
        val player = event.entity

        if (player.level().isClientSide || player !is Player) {
            return
        }

        val attacker = event.source.entity ?: return

        // TODO (release, line 83), if louse was previously used, return here
        var louseUsed = false

        for (i in -1..<Inventory.getSelectionSize()) {
            val stack: ItemStack = getInventoryItem(player, i)
            if (stack.item !== parasyticLouse) {
                continue
            }
            val louseContents = stack.getOrDefault(louseContents, LouseContents.EMPTY)

            val holderEffects = louseContents.afterDamageHolderContents.allEffects
            val attackerEffects = louseContents.afterDamageAttackerContents.allEffects

            var damageApplied = false

            for (effect in holderEffects) {
                if (!damageApplied) {
                    player.hurt(player.damageSources().magic(), 1.0f)
                    damageApplied = true
                }

                player.addEffect(MobEffectInstance(effect))
            }

            for (effect in attackerEffects) {
                if (!damageApplied) {
                    player.hurt(player.damageSources().magic(), 1.0f)
                    damageApplied = true
                }

                if (attacker is LivingEntity) {
                    attacker.addEffect(MobEffectInstance(effect))
                } else {
                    player.addEffect(MobEffectInstance(effect))
                }
            }

            if (damageApplied) {
                louseUsed = true
                stack.set<LouseContents>(MutationComponents.louseContents, LouseContents.EMPTY)
                break
            }
        }

        NeoForge.EVENT_BUS.post(
            ParasyticLouseDamageEvent.Post(
                player,
                event.source,
                attacker,
                louseUsed,
            )
        )
    }

    @SubscribeEvent
    fun ritualItemMatch(event: RitualItemMatchEvent) {
        for (pos in (event.pos - 5)..event.pos + 5) {
            val stack = MutationTileEntities.grassper.getBlockEntity(event.level, pos)?.getItem(0) ?: ItemStack.EMPTY

            if (stack.isEmpty) {
                continue
            }

            if (event.requirement.ingredient.test(stack)) {
                event.match(stack, Vec3(pos.x + 0.5, pos.y + 0.5, pos.z + 0.5))

                if (stack.isEmpty) {
                    event.level.setBlock(pos, event.level.getBlockState(pos).setValue(OPEN, false), UPDATE_CLIENTS)
                }

                sendBlockUpdated(event.level, pos)
                return
            }
        }
    }
}
