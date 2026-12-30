package net.msrandom.witchery.vampires.client

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.core.Registry
import net.minecraft.core.registries.Registries
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected

object TransformationSounds : ContentRegistrar<SoundEvent>(Registries.SOUND_EVENT, WitcheryVampires.MOD_ID) {
    @JvmStatic
    val ENTITY_VAMPIRE_HYPNOSIS by create("entity.vampire.hypnosis")

    @JvmStatic
    val ENTITY_VAMPIRE_BLOOD_DRINK by create("entity.vampire.drink")

    @JvmStatic
    val ENTITY_VAMPIRE_STAKED by create("entity.vampire.staked")

    @JvmStatic
    val ENTITY_VAMPIRE_POOF by create("entity.vampire.poof")

    @JvmStatic
    val ENTITY_LILITH_AMBIENT by create("entity.lilith.ambient")

    @JvmStatic
    val ITEM_CANESWORD_DRAW by create("item.cane_sword.draw")

    @JvmStatic
    val ITEM_CANESWORD_SHEATHE by create("item.cane_sword.sheathe")

    @JvmStatic
    val ENTITY_LILITH_HURT by create("entity.lilith.hurt")

    @JvmStatic
    val ENTITY_LILITH_DEATH by create("entity.lilith.death")

    private fun create(name: String) = register(name) {
        SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(WitcheryVampires.MOD_ID, name))
    }
}
