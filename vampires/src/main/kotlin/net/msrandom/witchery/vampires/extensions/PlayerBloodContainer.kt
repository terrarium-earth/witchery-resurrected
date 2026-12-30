package net.msrandom.witchery.vampires.extensions

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.vampires.entity.BloodContainer

class PlayerBloodContainer(val entity: Player) : BloodContainer {
    private val impl = BloodContainer.AttachmentImpl(entity, this)

    override val initialQuantity get() = 0
    override val isKnockedOut get() = entity.isSleeping
    override val notifyWitnesses get() = false

    override val currentQuantity get() = impl.currentBlood

    override fun take(quantity: Int, attacker: LivingEntity) = impl.take(quantity, attacker)
    override fun give(quantity: Int) = impl.give(quantity)
    override fun clear() = impl.clear()
    override fun set(quantity: Int) = impl.set(quantity)
}
