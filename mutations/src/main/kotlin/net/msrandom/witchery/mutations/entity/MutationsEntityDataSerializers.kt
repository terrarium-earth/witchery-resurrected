package net.msrandom.witchery.mutations.entity

import net.msrandom.witchery.mutations.WitcheryMutations
import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.world.item.DyeColor
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.neoforged.neoforge.registries.NeoForgeRegistries

object MutationsEntityDataSerializers : ContentRegistrar<EntityDataSerializer<*>>(NeoForgeRegistries.ENTITY_DATA_SERIALIZERS, WitcheryMutations.MOD_ID) {
    @JvmStatic
    val color: EntityDataSerializer<DyeColor> by register("color") {
        EntityDataSerializer.forValueType(DyeColor.STREAM_CODEC)
    }

    @JvmStatic
    val owlVariant by register("owl_variant") {
        EntityDataSerializer.forValueType(Owl.Variant.STREAM_CODEC)
    }

    @JvmStatic
    val wingedMonkeyVariant by register("winged_monkey_variant") {
        EntityDataSerializer.forValueType(WingedMonkey.Variant.STREAM_CODEC)
    }
}
