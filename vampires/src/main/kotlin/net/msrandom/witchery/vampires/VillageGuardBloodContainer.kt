package net.msrandom.witchery.vampires

import net.minecraft.world.entity.LivingEntity
import net.msrandom.witchery.vampires.entity.BloodContainer
import net.msrandom.witchery.vampires.potion.TransformationPotions.isMesmerized
import net.msrandom.witchery.villages.entity.EntityVillageGuard

class VillageGuardBloodContainer(private val entity: EntityVillageGuard) : BloodContainer {
    private val impl = BloodContainer.AttachmentImpl(entity, this)

    override val isKnockedOut
        get() = entity.isMesmerized()

    override val sensitivity get() = 2f
    override val loweredSensitivity get() = 0.5f

    override val currentQuantity get() = impl.currentBlood

    override fun take(quantity: Int, attacker: LivingEntity) = impl.take(quantity, attacker)
    override fun give(quantity: Int) = impl.give(quantity)
    override fun clear() = impl.clear()
    override fun set(quantity: Int) = impl.set(quantity)
}
