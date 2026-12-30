package net.msrandom.witchery.villages.world

import net.minecraft.core.BlockPos
import net.minecraft.core.HolderSet
import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.levelgen.structure.Structure
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType
import net.minecraft.world.level.storage.loot.parameters.LootContextParams
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition

class SetVillageBannerPatterns(
    predicates: MutableList<LootItemCondition>,
    val structureSearchDistance: Int,
    val structures: HolderSet<Structure>,
) : LootItemConditionalFunction(predicates) {
    override fun getType(): LootItemFunctionType<out LootItemConditionalFunction?> {
        TODO("Not yet implemented")
    }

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
}
