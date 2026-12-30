package net.msrandom.witchery.dreams.integration

import net.msrandom.witchery.mutations.WitcheryMutations
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.alchemy.PotionContents
import net.msrandom.witchery.dreams.item.DreamItems
import net.msrandom.witchery.integration.WitcheryIntegration
import net.msrandom.witchery.mutations.item.LouseContents
import net.msrandom.witchery.mutations.item.MutationComponents
import net.msrandom.witchery.mutations.item.ParasyticLouseDamageEvent
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.common.NeoForge

class DreamsMutationsWitcheryIntegration : WitcheryIntegration(WitcheryMutations.MOD_ID) {
    override fun init() {
        super.init()
        NeoForge.EVENT_BUS.register(EventListener)
    }

    object EventListener {
        private fun use(contents: PotionContents, source: LivingEntity?, target: LivingEntity): Boolean {
            if (contents == PotionContents.EMPTY) {
                return false
            }

            var used = false

            for (effectInstance in contents.allEffects) {
                if (target.hasEffect(effectInstance.effect)) {
                    continue
                }

                target.addEffect(effectInstance, source)

                if (!used) {
                    target.hurt(target.level().damageSources().magic(), 1.0f)
                    used = true
                }
            }

            return used
        }

        @SubscribeEvent
        fun parasyticLouseDamagePre(event: ParasyticLouseDamageEvent.Pre) {
            val player = event.entity
            val legs = player.getItemBySlot(EquipmentSlot.LEGS)

            if (event.wasLouseUsed || legs.item != DreamItems.bitingBelt) {
                return
            }

            var louseContents = legs.getOrDefault(MutationComponents.louseContents, LouseContents.EMPTY)

            val attacker = event.attacker as? LivingEntity ?: player

            if (use(louseContents.beforeDamageHolderContents, null, player)) {
                louseContents = louseContents.copy(beforeDamageHolderContents = PotionContents.EMPTY)

                legs.set(MutationComponents.louseContents, louseContents)
            }

            if (use(louseContents.beforeDamageAttackerContents, player, attacker)) {
                louseContents = louseContents.copy(beforeDamageAttackerContents = PotionContents.EMPTY)

                legs.set(MutationComponents.louseContents, louseContents)
            }

            if (event.attacker.isRemoved) {
                event.isCanceled = true
            }
        }

        @SubscribeEvent
        fun parasyticLouseDamagePost(event: ParasyticLouseDamageEvent.Post) {
            val player = event.entity
            val legs = player.getItemBySlot(EquipmentSlot.LEGS)

            if (event.wasLouseUsed || legs.item != DreamItems.bitingBelt) {
                return
            }

            var louseContents = legs.getOrDefault(MutationComponents.louseContents, LouseContents.EMPTY)

            val attacker = event.attacker as? LivingEntity ?: player

            if (use(louseContents.afterDamageHolderContents, null, player)) {
                louseContents = louseContents.copy(afterDamageHolderContents = PotionContents.EMPTY)

                legs.set(MutationComponents.louseContents, louseContents)
            }

            if (use(louseContents.afterDamageAttackerContents, player, attacker)) {
                louseContents = louseContents.copy(afterDamageAttackerContents = PotionContents.EMPTY)

                legs.set(MutationComponents.louseContents, louseContents)
            }
        }
    }
}
