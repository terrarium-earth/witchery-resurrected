package net.msrandom.witchery.villages.world

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.levelgen.structure.Structure
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType
import net.minecraft.world.level.storage.loot.parameters.LootContextParams
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition

class SetVillageBannerPatternsFunctions(
    predicates: MutableList<LootItemCondition>,
    val structureSearchDistance: Int,
    val structures: HolderSet<Structure>,
) : LootItemConditionalFunction(predicates) {
    override fun getType() = TYPE

    override fun run(
        stack: ItemStack,
        context: LootContext
    ): ItemStack {
        val pos = BlockPos.containing(context.getParam(LootContextParams.ORIGIN))
        val patterns = VillageBrandingProcessor.patternLayers(context.level, pos, structureSearchDistance, structures)

        return stack.copy().apply {
            set(DataComponents.BANNER_PATTERNS, patterns)
        }
    }

    companion object {
        private val CODEC = RecordCodecBuilder.mapCodec {
            commonFields(it).and(it.group(
                Codec.intRange(0, 1024).optionalFieldOf("structure_search_distance", 256).forGetter(SetVillageBannerPatternsFunctions::structureSearchDistance),
                RegistryCodecs.homogeneousList(Registries.STRUCTURE).fieldOf("structure").forGetter(SetVillageBannerPatternsFunctions::structures)
            )).apply(it, ::SetVillageBannerPatternsFunctions)
        }

        @JvmField
        val TYPE = LootItemFunctionType(CODEC)
    }
}
