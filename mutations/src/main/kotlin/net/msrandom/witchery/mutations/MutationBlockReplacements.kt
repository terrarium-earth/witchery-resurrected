package net.msrandom.witchery.mutations

import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue

object MutationBlockReplacements : ContentRegistrar<SerializedBlockReplacement.Type>(SerializedBlockReplacement.Type.REGISTRY, WitcheryMutations.MOD_ID) {
    val preserve by register("preserve") { PreserveBlockReplacement.Serializer }
    val entity by register("entity", EntityBlockReplacement::Serializer)
    val block by register("block", StateBlockReplacement::Serializer)
}
