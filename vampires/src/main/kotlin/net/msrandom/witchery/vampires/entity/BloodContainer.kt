package net.msrandom.witchery.vampires.entity

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.util.Mth
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.vampires.extensions.VampireDataExtensions
import net.neoforged.neoforge.capabilities.EntityCapability

interface BloodContainer {
    /**
     * The maximum amount of blood this entity can store.
     */
    val maxQuantity
        get() = 500

    /**
     * The amount of blood this entity starts with.
     */
    val initialQuantity
        get() = 500

    /**
     * Only needed for the default implementation of [take]
     * Should be true if the entity is not conscious, thus is less sensitive to having blood sucked out.
     */
    val isKnockedOut
        get() = false

    /**
     * Only needed for the default implementation of [take]
     * The damage the entity takes when [isKnockedOut] is true and [take] is called with an [Player] attacker.
     */
    val loweredSensitivity
        get() = 0.1f

    /**
     * Only needed for the default implementation of [take]
     * The damage the entity takes when [isKnockedOut] is false and [take] is called with an [Player] attacker.
     */
    val sensitivity
        get() = 1f

    /**
     * If this entity should notify witnesses when its blood is sucked
     */
    val notifyWitnesses
        get() = true

    val currentQuantity: Int

    /**
     * Take blood from this container
     * @param quantity The max amount of blood that can be taken.
     * @param attacker The entity which is sucking the blood
     * @return The amount of blood which has been taken
     */
    fun take(quantity: Int, attacker: LivingEntity): Int

    /**
     * Add blood to this container
     * @param quantity The max amount of blood that can be given.
     * @return The amount of blood which has been given
     */
    fun give(quantity: Int): Int

    fun clear()
    fun set(quantity: Int)

    companion object {
        @JvmField
        val CAPABILITY: EntityCapability<BloodContainer, Void?> = EntityCapability.create(
            WitcheryVampires.identifier("blood_container"),
            BloodContainer::class.java,
            Void::class.java,
        )
    }

    class AttachmentImpl(
        private val entity: LivingEntity,
        private val container: BloodContainer,
    ) {
        val currentBlood: Int get() {
            var currentBlood = VampireDataExtensions.MORTAL_BLOOD[entity]

            if (currentBlood == -1) {
                currentBlood = container.initialQuantity
            }

            return currentBlood
        }

        fun take(quantity: Int, attacker: LivingEntity): Int {
            val isKnockedOut = container.isKnockedOut

            val amount = if (isKnockedOut) {
                quantity
            } else {
                Mth.ceil(quantity * 0.66f)
            }

            val currentBlood = currentBlood

            val remainder = (currentBlood - amount).coerceAtLeast(0)
            val taken = currentBlood - remainder

            if (currentBlood != remainder) {
                VampireDataExtensions.MORTAL_BLOOD[entity] = remainder
            }

            val damageSource = entity.damageSources().source(DamageTypes.MAGIC, attacker)

            if (remainder < 250) {
                entity.hurt(damageSource, container.sensitivity)
            } else if (!isKnockedOut) {
                entity.hurt(damageSource, container.loweredSensitivity)
            }

            return taken
        }

        fun give(quantity: Int): Int {
            val currentBlood = currentBlood

            val newAmount = (currentBlood + quantity).coerceAtMost(container.maxQuantity)

            VampireDataExtensions.MORTAL_BLOOD[entity] = newAmount

            return newAmount - currentBlood
        }

        fun clear() {
            VampireDataExtensions.MORTAL_BLOOD[entity] = -1
        }

        fun set(quantity: Int) {
            VampireDataExtensions.MORTAL_BLOOD[entity] = quantity
        }
    }
}
