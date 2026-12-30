package net.msrandom.witchery.vampires.data.tags

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.GameEventTagsProvider
import net.minecraft.world.level.gameevent.GameEvent
import net.msrandom.witchery.vampires.StealthVampire
import net.msrandom.witchery.vampires.WitcheryVampires
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class VampiresGameEventTagsProvider(
    output: PackOutput,
    registries: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : GameEventTagsProvider(output, registries, WitcheryVampires.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(StealthVampire.INDIRECT_VIBRATION)
            .add(
                GameEvent.EXPLODE.key(),
                GameEvent.NOTE_BLOCK_PLAY.key(),
                GameEvent.INSTRUMENT_PLAY.key(),
                GameEvent.PROJECTILE_LAND.key(),
                GameEvent.BLOCK_ACTIVATE.key(),
                GameEvent.BLOCK_DEACTIVATE.key(),
            )
    }
}
