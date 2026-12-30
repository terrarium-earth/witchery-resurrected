package net.msrandom.witchery.recipe

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderLookup
import net.minecraft.core.NonNullList
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeInput
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import java.util.ArrayList
import java.util.Optional
import kotlin.jvm.optionals.getOrElse

data class CauldronRecipeInput(
    val state: BlockState,
    val items: List<ItemStack>,
) : RecipeInput {
    override fun getItem(index: Int): ItemStack = items.getOrElse(index) { ItemStack.EMPTY }
    override fun size() = items.size
}

abstract class CauldronRecipe(
    val recipeGroup: Optional<String>,
    val block: Block,
    val baseInputs: List<Ingredient>,
    val triggerIngredient: Ingredient,
    serializer: WitcheryRecipeSerializer<out CauldronRecipe>,
) : WitcheryRecipe<CauldronRecipeInput>(serializer) {
    open val stacks: Int
        get() = 1

    // This tests if the "ritual" should be started. The actual testing for the recipe is done in the assemble method
    override fun matches(inventory: CauldronRecipeInput, world: Level) =
        inventory.state.block == block && triggerIngredient.test(inventory.getItem(inventory.size() - 1))

    fun mayPlace(block: Block, stack: ItemStack) =
        this.block == block && (ingredients.any { it.test(stack) })

    override fun canCraftInDimensions(width: Int, height: Int) = true
    override fun getGroup(): String = recipeGroup.getOrElse { super.group }
    override fun isSpecial() = true
}

// TODO Allow filtering block entity NBT to allow filtering fluids
class SimpleCauldronRecipe(
    recipeGroup: Optional<String>,
    block: Block,
    baseInputs: List<Ingredient>,
    triggerIngredient: Ingredient,
    val result: ItemStack,
    override val stacks: Int,
) : CauldronRecipe(recipeGroup, block, baseInputs, triggerIngredient, WitcheryCustomRecipeTypes.cauldronSerializer) {
    override fun assemble(input: CauldronRecipeInput, registries: HolderLookup.Provider): ItemStack {
        val inputsToFind = ArrayList(baseInputs)
        val iterator = inputsToFind.iterator()
        while (iterator.hasNext()) {
            val ingredient = iterator.next()
            for (i in 0 until input.size()) {
                if (ingredient.test(input.getItem(i))) {
                    iterator.remove()
                    break
                }
            }
        }

        return if (inputsToFind.isEmpty()) {
            result.copy()
        } else {
            ItemStack.EMPTY
        }
    }

    override fun getResultItem(registries: HolderLookup.Provider) = result
    override fun getIngredients(): NonNullList<Ingredient> = NonNullList.of(Ingredient.EMPTY, *baseInputs.toTypedArray(), triggerIngredient)

    class Serializer : WitcheryRecipeSerializer<SimpleCauldronRecipe> {
        override val type
            get() = WitcheryCustomRecipeTypes.cauldron

        override fun codec(): MapCodec<SimpleCauldronRecipe> = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.STRING.optionalFieldOf("group").forGetter(CauldronRecipe::recipeGroup),
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("cauldron_block").forGetter(CauldronRecipe::block),
                Ingredient.CODEC_NONEMPTY.listOf().optionalFieldOf("ingredients", emptyList()).forGetter(CauldronRecipe::baseInputs),
                Ingredient.CODEC_NONEMPTY.fieldOf("trigger_ingredient").forGetter(CauldronRecipe::triggerIngredient),
                ItemStack.CODEC.fieldOf("result").forGetter(SimpleCauldronRecipe::result),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("stacks", 1).forGetter(SimpleCauldronRecipe::stacks)
            ).apply(it, ::SimpleCauldronRecipe)
        }

        override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, SimpleCauldronRecipe> = StreamCodec.composite(
            ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), CauldronRecipe::recipeGroup,
            ByteBufCodecs.registry(Registries.BLOCK), CauldronRecipe::block,
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), CauldronRecipe::baseInputs,
            Ingredient.CONTENTS_STREAM_CODEC, CauldronRecipe::triggerIngredient,
            ItemStack.STREAM_CODEC, SimpleCauldronRecipe::result,
            ByteBufCodecs.VAR_INT, SimpleCauldronRecipe::stacks,
            ::SimpleCauldronRecipe,
        )
    }
}
