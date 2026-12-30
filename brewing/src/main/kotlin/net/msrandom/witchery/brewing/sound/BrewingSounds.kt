package net.msrandom.witchery.brewing.sound

import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.sounds.SoundEvent
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.brewing.WitcheryBrewing

object BrewingSounds : ContentRegistrar<SoundEvent>(Registries.SOUND_EVENT, WitcheryBrewing.MOD_ID) {
    @JvmField
    val ENTITY_LEONARD_AMBIENT = create("entity.leonard.ambient")

    @JvmField
    val ENTITY_LEONARD_HURT = create("entity.leonard.hurt")

    @JvmField
    val ENTITY_LEONARD_DEATH = create("entity.leonard.death")

    private fun create(name: String): Holder<SoundEvent> {
        val id = WitcheryBrewing.identifier(name)

        return register(name) { SoundEvent.createVariableRangeEvent(id) }
    }
}
