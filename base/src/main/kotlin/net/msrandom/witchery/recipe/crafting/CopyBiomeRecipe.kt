package net.msrandom.witchery.recipe.crafting

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderLookup
import net.minecraft.core.NonNullList
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.CustomRecipe
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.Level
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.data.recipes.WitcheryCraftingRecipeSerializers
import net.msrandom.witchery.init.items.WitcheryBookItems
import net.msrandom.witchery.recipe.WitcheryRecipeSerializer
import net.msrandom.witchery.util.forEach

class CopyBiomeRecipe(category: CraftingBookCategory, private val ingredient: Ingredient, private val result: ItemStack) : CustomRecipe(category) {
    override fun matches(inventory: CraftingInput, world: Level): Boolean {
        var hasBook = false
        var hasItem = false
        inventory.forEach {
            when {
                it.item == WitcheryBookItems.biomesBook -> {
                    if (hasBook) return false
                    hasBook = true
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
        return hasItem && hasBook
    }

    override fun assemble(input: CraftingInput, registries: HolderLookup.Provider): ItemStack {
        input.forEach {
            if (it.item == WitcheryBookItems.biomesBook) {
                val copiedResult = result.copy()

                it.get(WitcheryComponents.biome)?.let {
                    copiedResult.set(WitcheryComponents.biome, it)
                }

                return copiedResult
            }
        }

        return ItemStack.EMPTY
    }

    override fun canCraftInDimensions(width: Int, height: Int) = width * height >= 2
    override fun getResultItem(registries: HolderLookup.Provider) = result
    override fun getIngredients(): NonNullList<Ingredient> = NonNullList.of(Ingredient.EMPTY, ingredient, Ingredient.of(WitcheryBookItems.biomesBook))

    override fun getSerializer() = WitcheryCraftingRecipeSerializers.copyBiomeRecipe

    class Serializer : WitcheryRecipeSerializer<CopyBiomeRecipe> {
        private val codec = RecordCodecBuilder.mapCodec {
            it.group(
                CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(CopyBiomeRecipe::category),
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(CopyBiomeRecipe::ingredient),
                ItemStack.CODEC.fieldOf("result").forGetter(CopyBiomeRecipe::result),
            ).apply(it, ::CopyBiomeRecipe)
        }

        private val streamCodec = StreamCodec.composite(
            CraftingBookCategory.STREAM_CODEC, CopyBiomeRecipe::category,
            Ingredient.CONTENTS_STREAM_CODEC, CopyBiomeRecipe::ingredient,
            ItemStack.STREAM_CODEC, CopyBiomeRecipe::result,
            ::CopyBiomeRecipe,
        )

        override fun codec(): MapCodec<CopyBiomeRecipe> = codec
        override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, CopyBiomeRecipe> = streamCodec
    }
}
