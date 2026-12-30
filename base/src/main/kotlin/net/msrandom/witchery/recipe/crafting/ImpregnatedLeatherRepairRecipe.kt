package net.msrandom.witchery.recipe.crafting

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderLookup
import net.minecraft.core.NonNullList
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.CustomRecipe
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.level.Level
import net.msrandom.witchery.init.data.recipes.WitcheryCraftingRecipeSerializers
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.util.forEach

class ImpregnatedLeatherRepairRecipe(
    private val bookCategory: CraftingBookCategory,
    val ingredient: Ingredient,
    val count: Int,
) : CustomRecipe(bookCategory) {
    override fun matches(inventory: CraftingInput, world: Level): Boolean {
        var needed = count
        var hasItem = false
        inventory.forEach {
            when {
                it.item == WitcheryIngredientItems.IMPREGNATED_LEATHER -> {
                    if (needed <= 0) return false
                    --needed
                }

                ingredient.test(it) -> {
                    if (hasItem) return false
                    hasItem = true
                }

                else -> {
                    if (!it.isEmpty) return false
                }
            }
        }
        return needed == 0 && hasItem
    }

    override fun assemble(inventory: CraftingInput, registries: HolderLookup.Provider): ItemStack {
        inventory.forEach {
            if (ingredient.test(it)) {
                return it.copy().also { toRepair -> toRepair.damageValue = 0 }
            }
        }
        return ItemStack.EMPTY
    }

    override fun canCraftInDimensions(width: Int, height: Int) = width * height >= count + 1
    override fun getSerializer() = WitcheryCraftingRecipeSerializers.impregnatedLeatherRepair

    override fun getIngredients(): NonNullList<Ingredient> = NonNullList.create<Ingredient>().apply {
        val leather = Ingredient.of(WitcheryIngredientItems.IMPREGNATED_LEATHER)
        add(ingredient)
        repeat(count) { add(leather) }
    }

    class Serializer : RecipeSerializer<ImpregnatedLeatherRepairRecipe> {
        private val codec = RecordCodecBuilder.mapCodec {
            it.group(
                CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(ImpregnatedLeatherRepairRecipe::category),
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(ImpregnatedLeatherRepairRecipe::ingredient),
                ExtraCodecs.POSITIVE_INT.fieldOf("required").forGetter(ImpregnatedLeatherRepairRecipe::count),
            ).apply(it, ::ImpregnatedLeatherRepairRecipe)
        }

        private val streamCodec = StreamCodec.composite(
            CraftingBookCategory.STREAM_CODEC, ImpregnatedLeatherRepairRecipe::category,
            Ingredient.CONTENTS_STREAM_CODEC, ImpregnatedLeatherRepairRecipe::ingredient,
            ByteBufCodecs.VAR_INT, ImpregnatedLeatherRepairRecipe::count,
            ::ImpregnatedLeatherRepairRecipe,
        )

        override fun codec(): MapCodec<ImpregnatedLeatherRepairRecipe> = codec
        override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, ImpregnatedLeatherRepairRecipe> = streamCodec
    }
}
