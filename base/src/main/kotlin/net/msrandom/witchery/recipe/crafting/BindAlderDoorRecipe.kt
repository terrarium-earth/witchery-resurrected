package net.msrandom.witchery.recipe.crafting

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderLookup
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.*
import net.minecraft.world.level.Level
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.data.recipes.WitcheryCraftingRecipeSerializers
import net.msrandom.witchery.util.forEach

class BindAlderDoorRecipe(
    private val bookCategory: CraftingBookCategory,
    private val doorIngredient: Ingredient,
    private val disguiseIngredient: Ingredient,
) : CustomRecipe(bookCategory) {
    override fun matches(inventory: CraftingInput, world: Level): Boolean {
        val (alder, other) = findIngredients(inventory) ?: return false

        return !alder.`is`(other.item)
    }

    override fun assemble(inventory: CraftingInput, registries: HolderLookup.Provider): ItemStack {
        val (alder, other) = findIngredients(inventory) ?: return ItemStack.EMPTY

        val result = alder.copy()

        result.set(WitcheryComponents.itemBinding, other.item)

        return result
    }

    override fun canCraftInDimensions(width: Int, height: Int) = width * height <= 2
    override fun getSerializer() = WitcheryCraftingRecipeSerializers.bindDoor

    private fun findIngredients(inventory: CraftingInput): FoundIngredients? {
        var alder = ItemStack.EMPTY
        var other = ItemStack.EMPTY

        inventory.forEach {
            when {
                doorIngredient.test(it) -> {
                    if (!alder.isEmpty) {
                        return null
                    }
                    alder = it
                }

                disguiseIngredient.test(it) -> {
                    if (!other.isEmpty) {
                        return null
                    }

                    other = it
                }

                else -> {
                    if (!it.isEmpty) return null
                }
            }
        }

        if (alder.isEmpty || other.isEmpty) {
            return null
        }

        return FoundIngredients(alder, other)
    }

    private data class FoundIngredients(
        val mainDoor: ItemStack,
        val disguise: ItemStack,
    )

    class Serializer : RecipeSerializer<BindAlderDoorRecipe> {
        private val codec = RecordCodecBuilder.mapCodec {
            it.group(
                CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(BindAlderDoorRecipe::category),
                Ingredient.CODEC_NONEMPTY.fieldOf("door").forGetter(BindAlderDoorRecipe::doorIngredient),
                Ingredient.CODEC_NONEMPTY.fieldOf("disguise").forGetter(BindAlderDoorRecipe::disguiseIngredient),
            ).apply(it, ::BindAlderDoorRecipe)
        }

        private val streamCodec = StreamCodec.composite(
            CraftingBookCategory.STREAM_CODEC, BindAlderDoorRecipe::category,
            Ingredient.CONTENTS_STREAM_CODEC, BindAlderDoorRecipe::doorIngredient,
            Ingredient.CONTENTS_STREAM_CODEC, BindAlderDoorRecipe::disguiseIngredient,
            ::BindAlderDoorRecipe,
        )

        override fun codec(): MapCodec<BindAlderDoorRecipe> = codec
        override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, BindAlderDoorRecipe> = streamCodec
    }
}
