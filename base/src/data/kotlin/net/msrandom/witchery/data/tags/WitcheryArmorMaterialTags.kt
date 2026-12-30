package net.msrandom.witchery.data.tags

import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.TagsProvider
import net.minecraft.world.item.ArmorMaterial
import net.minecraft.world.item.ArmorMaterials
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.util.MetalHandler
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

internal val ORE_BASED_VANILLA_MATERIALS = listOf(
    ArmorMaterials.CHAIN,
    ArmorMaterials.IRON,
    ArmorMaterials.GOLD,
    ArmorMaterials.DIAMOND,
    ArmorMaterials.NETHERITE,
)

class WitcheryArmorMaterialTags(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : TagsProvider<ArmorMaterial>(
    packOutput,
    Registries.ARMOR_MATERIAL,
    lookupProvider,
    WitcheryResurrected.MOD_ID,
    existingFileHelper,
) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(MetalHandler.ORE_BASED_ARMOR_MATERIAL)
            .addAll(ORE_BASED_VANILLA_MATERIALS.map(Holder<ArmorMaterial>::getKey))
    }
}
