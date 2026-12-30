package net.msrandom.witchery.dreams.entity

import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.world.item.component.ResolvableProfile
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.dreams.WitcheryDreams
import net.msrandom.witchery.util.getValue
import net.neoforged.neoforge.registries.NeoForgeRegistries

object DreamsEntityDataSerializers : ContentRegistrar<EntityDataSerializer<*>>(NeoForgeRegistries.ENTITY_DATA_SERIALIZERS, WitcheryDreams.MOD_ID) {
    @JvmStatic
    val gameProfile: EntityDataSerializer<ResolvableProfile> by register("profile") {
        EntityDataSerializer.forValueType(ResolvableProfile.STREAM_CODEC)
    }
}
