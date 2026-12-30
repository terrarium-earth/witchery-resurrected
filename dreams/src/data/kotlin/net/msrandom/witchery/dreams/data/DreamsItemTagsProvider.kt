package net.msrandom.witchery.dreams.data

import net.msrandom.witchery.dreams.WitcheryDreams
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.ItemTagsProvider
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.block.TrappedPlants
import net.msrandom.witchery.data.tags.KETTLE_BREW_TRAPPED_PLANT_EFFECT
import net.msrandom.witchery.dreams.block.DreamBlocks
import net.msrandom.witchery.dreams.item.BarkBelt
import net.msrandom.witchery.dreams.item.DreamItems
import net.msrandom.witchery.dreams.world.SpiritWorldHandler
import net.msrandom.witchery.infusions.item.InfusionItems
import net.msrandom.witchery.init.items.WitcheryEquipmentItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.tags.WitcheryTags
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

internal val CAN_BE_PIT_TRAP = TagKey.create(Registries.ITEM, WitcheryDreams.identifier("can_be_pit_trap"))

class DreamsItemTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    blockTags: CompletableFuture<TagLookup<Block>>,
    existingFileHelper: ExistingFileHelper,
) : ItemTagsProvider(output, lookupProvider, blockTags, WitcheryDreams.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(BarkBelt.BARK_BELT_CHARGE_INCREASE)
            .addTag(BarkBelt.BARK_BELT)
            .add(DreamItems.bitingBelt)
            .add(WitcheryEquipmentItems.WITCH_HAT)
            .add(WitcheryEquipmentItems.WITCH_ROBES)
            .add(WitcheryEquipmentItems.icySlippers)
            .add(InfusionItems.rubySlippers)
            .add(InfusionItems.seepingShoes)
        // .add(WitcheryForesight.babasHat)
        // .add(NecromancyItems.necromancerRobes)

        tag(BarkBelt.BARK_BELT).add(DreamItems.rowanBarkBelt, DreamItems.alderBarkBelt, DreamItems.hawthornBarkBelt)

        tag(WitcheryTags.FUMES)
            .add(DreamItems.focusedWill)
            .add(DreamItems.mellifluousHunger)
            .add(DreamItems.condensedFear)

        tag(CAN_BE_PIT_TRAP)
            .add(
                Items.DIRT_PATH,
                Items.FARMLAND,
                Items.DRIED_KELP_BLOCK,
                Items.CLAY,
            )
            .addTags(
                Tags.Items.CONCRETE_POWDERS,
                Tags.Items.SANDS,
                ItemTags.SOUL_FIRE_BASE_BLOCKS,
                ItemTags.DIRT,
                Tags.Items.GRAVELS,
            )

        tag(SpiritWorldHandler.PRESERVE_FROM_SPIRIT_WORLD).add(
            DreamBlocks.wispyCotton.asItem(),
            DreamItems.disturbedCotton,
            DreamItems.mellifluousHunger,
            DreamItems.flowingSpiritBrew,
            WitcheryGeneralItems.subduedSpirit,
            WitcheryIngredientItems.icyNeedle,
            Items.PHANTOM_MEMBRANE,
        )

        tag(SpiritWorldHandler.PRESERVE_TO_SPIRIT_WORLD).add(WitcheryIngredientItems.icyNeedle, WitcheryIngredientItems.mutandis)
        tag(SpiritWorldHandler.PRESERVE_FROM_GHOST_WALKING).add(WitcheryIngredientItems.icyNeedle) // TODO (necromancy) fetishes
        tag(SpiritWorldHandler.PRESERVE_TO_GHOST_WALKING).add(WitcheryIngredientItems.icyNeedle)

        tag(KETTLE_BREW_TRAPPED_PLANT_EFFECT).add(*DreamItems.entries.filter { it is TrappedPlants.TrappedPlant }.toTypedArray())
    }
}
