package net.msrandom.witchery.mutations.sound

import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.sounds.SoundEvent
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.mutations.WitcheryMutations

object MutationSounds : ContentRegistrar<SoundEvent>(Registries.SOUND_EVENT, WitcheryMutations.MOD_ID) {
    @JvmField
    val ENTITY_OWL_HOOT = create("entity.owl.hoot")

    @JvmField
    val ENTITY_OWL_HURT = create("entity.owl.hurt")

    @JvmField
    val ENTITY_MONKEY_AMBIENT = create("entity.monkey.ambient")

    @JvmField
    val ENTITY_MONKEY_HURT = create("entity.monkey.hurt")

    @JvmField
    val ENTITY_MONKEY_DEATH = create("entity.monkey.death")

    private fun create(name: String): Holder<SoundEvent> {
        val id = WitcheryMutations.identifier(name)

        return register(name) { SoundEvent.createVariableRangeEvent(id) }
    }
}
