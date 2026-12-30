package net.msrandom.witchery.werewolves.client

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.core.Registry
import net.minecraft.core.registries.Registries
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue

object TransformationSounds : ContentRegistrar<SoundEvent>(Registries.SOUND_EVENT, WitcheryWerewolves.MOD_ID) {
    @JvmStatic
    val ENTITY_WEREWOLF_HOWL by create("entity.werewolf.howl")

    @JvmStatic
    val ENTITY_WEREWOLF_EAT by create("entity.werewolf.eat")

    @JvmStatic
    val ENTITY_WEREWOLF_LORD by create("entity.werewolf.lord")

    @JvmStatic
    val ENTITY_WEREWOLF_TRAPPED by create("entity.werewolf.trapped")

    @JvmStatic
    val ENTITY_WEREWOLF_AMBIENT by create("entity.werewolf.ambient")

    @JvmStatic
    val ENTITY_WEREWOLF_HURT by create("entity.werewolf.hurt")

    @JvmStatic
    val ENTITY_WEREWOLF_DEATH by create("entity.werewolf.death")

    @JvmStatic
    val ITEM_HORN_USE by create("item.horn.use")

    @JvmStatic
    val BLOCK_BEARTRAP_CLICK by create("block.bear_trap.click")

    @JvmStatic
    val BLOCK_BEARTRAP_MANTRAP by create("block.bear_trap.mantrap")

    private fun create(name: String) = register(name) {
        SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(WitcheryWerewolves.MOD_ID, name))
    }
}
