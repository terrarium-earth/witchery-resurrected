package net.msrandom.witchery.dreams.sound

import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.sounds.SoundEvent
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.dreams.WitcheryDreams

object DreamSounds : ContentRegistrar<SoundEvent>(Registries.SOUND_EVENT, WitcheryDreams.MOD_ID) {
    @JvmField
    val ENTITY_NIGHTMARE_AMBIENT = create("entity.nightmare.ambient")

    @JvmField
    val ENTITY_NIGHTMARE_DEATH = create("entity.nightmare.death")

    @JvmField
    val ENTITY_NIGHTMARE_HURT = create("entity.nightmare.hurt")

    @JvmField
    val ITEM_BARKBELT_WOOD_CREAK = create("item.bark_belt.wood_creak")

    private fun create(name: String): Holder<SoundEvent> {
        val id = WitcheryDreams.identifier(name)

        return register(name) { SoundEvent.createVariableRangeEvent(id) }
    }
}
