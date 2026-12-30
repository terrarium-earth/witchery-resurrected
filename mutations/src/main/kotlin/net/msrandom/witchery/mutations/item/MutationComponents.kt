package net.msrandom.witchery.mutations.item

import net.msrandom.witchery.mutations.WitcheryMutations
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.util.EntityBinding

object MutationComponents : ContentRegistrar<DataComponentType<*>>(Registries.DATA_COMPONENT_TYPE, WitcheryMutations.MOD_ID) {
    @JvmStatic
    val louseContents: DataComponentType<LouseContents> by register("louse_contents") {
        DataComponentType.builder<LouseContents>().persistent(LouseContents.CODEC).build()
    }

    @JvmStatic
    val bloodTrapData: DataComponentType<List<EntityBinding.Player>> by register("blood_trap_targets") {
        DataComponentType.builder<List<EntityBinding.Player>>().persistent(EntityBinding.Player.CODEC.listOf()).build()
    }

    @JvmStatic
    val trappedCreature: DataComponentType<CompoundTag> by register("trapped_creature") {
        DataComponentType.builder<CompoundTag>().persistent(CompoundTag.CODEC).build()
    }
}
