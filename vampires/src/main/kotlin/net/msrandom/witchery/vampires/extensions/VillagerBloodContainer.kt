package net.msrandom.witchery.vampires.extensions

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.npc.AbstractVillager
import net.msrandom.witchery.vampires.entity.BloodContainer
import net.msrandom.witchery.vampires.potion.TransformationPotions.isMesmerized

class VillagerBloodContainer(val entity: AbstractVillager) : BloodContainer {
    private val impl = BloodContainer.AttachmentImpl(entity, this)

    override val isKnockedOut
        get() = entity.isSleeping || entity.isMesmerized()

    override val sensitivity get() = 1.3f

    override val currentQuantity get() = impl.currentBlood

    override fun take(quantity: Int, attacker: LivingEntity) = impl.take(quantity, attacker)
    override fun give(quantity: Int) = impl.give(quantity)
    override fun clear() = impl.clear()
    override fun set(quantity: Int) = impl.set(quantity)
}
