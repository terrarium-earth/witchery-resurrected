package net.msrandom.witchery.dreams.data

import net.msrandom.witchery.dreams.WitcheryDreams
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.EntityTypeTagsProvider
import net.minecraft.tags.EntityTypeTags
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.EntityType
import net.msrandom.witchery.mutations.entity.MutationEntities
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

internal val SATISFIES_DEMONIC_NIGHTMARE_HOSTILE_COUNT = TagKey.create(Registries.ENTITY_TYPE, WitcheryDreams.identifier("satisfies_demonic_nightmare_hostile_count"))
internal val FAMILIAR_REDUCES_NIGHTMARES: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, WitcheryDreams.identifier("familiar_powers/reduces_nightmares"))

class DreamsEntityTagsProvider(
    output: PackOutput,
    registries: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : EntityTypeTagsProvider(output, registries, WitcheryDreams.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        // TODO (release) Add more monsters
        tag(SATISFIES_DEMONIC_NIGHTMARE_HOSTILE_COUNT)
            .addTags(
                EntityTypeTags.ZOMBIES,
                EntityTypeTags.SKELETONS,
            )

        tag(FAMILIAR_REDUCES_NIGHTMARES)
            .addOptional(MutationEntities.owl.builtInRegistryHolder().key().location())
    }
}
