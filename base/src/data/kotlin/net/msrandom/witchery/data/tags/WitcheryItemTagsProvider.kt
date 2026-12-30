package net.msrandom.witchery.data.tags

import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.ItemTagsProvider
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.world.item.ArmorItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.wood.WitcheryWoodType
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.msrandom.witchery.init.items.*
import net.msrandom.witchery.tags.WitcheryTags
import net.msrandom.witchery.util.MetalHandler
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

@JvmField
val KETTLE_BREW_TRAPPED_PLANT_EFFECT: TagKey<Item> = TagKey.create(Registries.ITEM, WitcheryResurrected.identifier("kettle_brew_trapped_plant_effect"))

class WitcheryItemTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    blockTags: CompletableFuture<TagLookup<Block>>,
    existingFileHelper: ExistingFileHelper?
) : ItemTagsProvider(output, lookupProvider, blockTags, WitcheryResurrected.MOD_ID, existingFileHelper) {
    private fun WitcheryWoodType.addItemTags() {
        tag(ItemTags.PLANKS).add(planks.asItem())
        tag(ItemTags.WOODEN_BUTTONS).add(button.asItem())
        tag(ItemTags.WOODEN_STAIRS).add(stairs.asItem())
        tag(ItemTags.WOODEN_SLABS).add(slab.asItem())
        tag(ItemTags.WOODEN_FENCES).add(fence.asItem())
        tag(ItemTags.WOODEN_PRESSURE_PLATES).add(pressurePlate.asItem())
        tag(ItemTags.WOODEN_TRAPDOORS).add(trapdoor.asItem())
        tag(ItemTags.SAPLINGS).add(sapling.asItem())
        tag(ItemTags.LOGS_THAT_BURN).add(log.asItem())
        tag(ItemTags.LEAVES).add(leaves.asItem())
        tag(ItemTags.BOATS).add(boat)

        copy(logsBlockTag, logsItemTag)
    }

    private fun handleMetals() {
        fun Sequence<Item>.partitionOptionalTagEntries() = map { it.builtInRegistryHolder().key!! }
            .partition {
                it.location().namespace == ResourceLocation.DEFAULT_NAMESPACE ||
                        it.location().namespace == WitcheryResurrected.MOD_ID ||
                        it.location().namespace.startsWith("${WitcheryResurrected.MOD_ID}_")
            }

        val (requiredOverworldMetallicTools, optionalOverworldMetallicTools) = BuiltInRegistries.ITEM.asSequence()
            .filter(MetalHandler::isOreBasedTool)
            .partitionOptionalTagEntries()

        val (requiredOverworldMetallicArmors, optionalOverworldMetallicArmors) = BuiltInRegistries.ITEM.asSequence()
            .filter { it is ArmorItem && it.material in ORE_BASED_VANILLA_MATERIALS }
            .partitionOptionalTagEntries()

        val oreBasedToolTag = tag(MetalHandler.ORE_BASED_TOOL)
        val oreBasedArmorTag = tag(MetalHandler.ORE_BASED_ARMOR)

        oreBasedToolTag.addAll(requiredOverworldMetallicTools)
        oreBasedArmorTag.addAll(requiredOverworldMetallicArmors)

        for (key in optionalOverworldMetallicTools) {
            oreBasedToolTag.addOptional(key.location())
        }

        for (key in optionalOverworldMetallicArmors) {
            oreBasedArmorTag.addOptional(key.location())
        }

        tag(MetalHandler.ORE_BASED_GEMS)
            .addTags(
                Tags.Items.GEMS_LAPIS,
                Tags.Items.GEMS_QUARTZ,
                Tags.Items.GEMS_DIAMOND,
                Tags.Items.GEMS_EMERALD,
            )

        tag(MetalHandler.ORE_BASED_ITEM)
            .addTags(
                Tags.Items.RAW_MATERIALS,
                Tags.Items.NUGGETS,
                Tags.Items.INGOTS,
                MetalHandler.ORE_BASED_GEMS,
                MetalHandler.ORE_BASED_ARMOR,
                MetalHandler.ORE_BASED_TOOL,
                Tags.Items.FOODS_GOLDEN,
            )
    }

    override fun addTags(provider: HolderLookup.Provider) {
        tag(WitcheryTags.FUMES).addAll(WitcheryFumeItems.entries.map { it.builtInRegistryHolder().key })

        tag(ItemTags.BOOKSHELF_BOOKS).addAll(WitcheryBookItems.entries.map { it.builtInRegistryHolder().key })

        // TODO Support lecterns
        //  getTag(ItemTags.LECTERN_BOOKS).addAll(WitcheryBookItems.entries.map { it.builtInRegistryHolder().key })

        WitcheryWoodTypes.ROWAN.addItemTags()
        WitcheryWoodTypes.ALDER.addItemTags()
        WitcheryWoodTypes.HAWTHORN.addItemTags()

        tag(ItemTags.MEAT)
            .add(WitcheryIngredientItems.ODD_PORKCHOP)
            .add(WitcheryIngredientItems.COOKED_ODD_PORKCHOP)

        tag(ItemTags.SWORDS)
            .add(WitcheryGeneralItems.arthana)
            .add(WitcheryGeneralItems.spearOfTheHuntsman)
            .add(WitcheryGeneralItems.boline)

        tag(ItemTags.CHEST_ARMOR).add(WitcheryEquipmentItems.WITCH_ROBES)
        tag(ItemTags.HEAD_ARMOR).add(WitcheryEquipmentItems.WITCH_HAT)

        // TODO Frost walker compat
        // tag(ItemTags.FOOT_ARMOR).add(WitcheryEquipmentItems.ICY_SLIPPERS)

        tag(Tags.Items.TOOLS_SHIELD)
            .add(WitcheryGeneralItems.spearOfTheHuntsman)

        tag(Tags.Items.TOOLS_SPEAR).add(WitcheryGeneralItems.spearOfTheHuntsman)

        tag(Tags.Items.MELEE_WEAPON_TOOLS)
            .add(WitcheryGeneralItems.spearOfTheHuntsman)
            .add(WitcheryGeneralItems.arthana)
            .add(WitcheryGeneralItems.boline)

        tag(Tags.Items.ARMORS).add(
            WitcheryEquipmentItems.WITCH_HAT,
            WitcheryEquipmentItems.WITCH_ROBES,
            WitcheryEquipmentItems.icySlippers,
        )

        tag(ItemTags.DYEABLE)
            .add(
                WitcheryEquipmentItems.WITCH_HAT,
                WitcheryEquipmentItems.WITCH_ROBES,
                WitcheryEquipmentItems.icySlippers,
            )

        copy(WitcheryTags.CAN_BE_TRAPPED_PLANT_BLOCK, WitcheryTags.CAN_BE_TRAPPED_PLANT_ITEM)
        tag(WitcheryTags.SWEET_BERRIES).add(Items.SWEET_BERRIES)

        handleMetals()

        tag(KETTLE_BREW_TRAPPED_PLANT_EFFECT).add(*WitcheryBrewItems.mineEffects.toTypedArray())
    }
}
