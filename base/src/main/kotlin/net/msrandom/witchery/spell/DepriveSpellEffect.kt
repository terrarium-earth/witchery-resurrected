package net.msrandom.witchery.spell

import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import net.msrandom.events.priority.CancellableEventArgs
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.entity.EntitySpellEffect
import net.msrandom.witchery.util.minus
import net.msrandom.witchery.util.times

class DepriveSpellEffect : ProjectileSpellEffect() {
    init {
        color = 0xFF8D02
        size = 3f
    }

    override fun onCollision(level: Level, hit: HitResult, spell: EntitySpellEffect) {
        var radius = 0.0
        repeat(spell.effectLevel) {
            radius = (radius + 1) / 2 + 3.5
        }

        val caster = spell.owner

        applyEntityEffect(level, hit, spell, (radius - 1).coerceAtLeast(0.0)) { target ->
            if (target == caster) {
                return@applyEntityEffect
            }

            val args = CancellableEventArgs()
            WitcheryResurrected.REMOVE_ARMOR_EVENT.accept(target, args)
            if (target !is Player && args.isCanceled) {
                return@applyEntityEffect
            }

            val stack = target.mainHandItem
            if (stack.isEmpty) {
                return@applyEntityEffect
            }

            val item = ItemEntity(level, target.x, target.y + 0.5, target.z, stack)

            if (caster != null) {
                item.deltaMovement = (caster.position() - target.position()).normalize() * 0.5
            } else {
                item.setDeltaMovement(0.0, 0.5, 0.0)
            }

            item.setDefaultPickUpDelay()
            level.addFreshEntity(item)
            target.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY)
        }
    }
}
