package net.msrandom.witchery.dreams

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
import net.minecraft.util.Unit
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import net.msrandom.witchery.recipe.CauldronRecipe
import net.msrandom.witchery.recipe.CauldronRecipeInput
import net.msrandom.witchery.recipe.WitcheryRecipeSerializer
import java.util.Optional

class PitTrapCauldronRecipe(
    recipeGroup: Optional<String>,
    block: Block,
    baseInputs: List<Ingredient>,
    triggerIngredient: Ingredient,
    val target: Ingredient,
) : CauldronRecipe(recipeGroup, block, baseInputs, triggerIngredient, WitcheryDreams.cauldronPitTrapSerializer) {
    override fun assemble(input: CauldronRecipeInput, registries: HolderLookup.Provider): ItemStack {
        val inputsToFind = ArrayList(baseInputs)

        var target = ItemStack.EMPTY

        for (i in 0 until input.size()) {
            val stack = input.getItem(i)

            if (this.target.test(stack)) {
                target = stack
            }
        }

        if (target.isEmpty) {
            return ItemStack.EMPTY
        }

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
            target.copy().apply {
                set(WitcheryDreams.pitTrap, Unit.INSTANCE)
            }
        } else {
            ItemStack.EMPTY
        }
    }

    override fun getResultItem(registries: HolderLookup.Provider): ItemStack = ItemStack.EMPTY
    override fun getIngredients(): NonNullList<Ingredient> =
        NonNullList.of(Ingredient.EMPTY, *baseInputs.toTypedArray(), target, triggerIngredient)

    class Serializer : WitcheryRecipeSerializer<PitTrapCauldronRecipe> {
        override val type
            get() = WitcheryCustomRecipeTypes.cauldron

        override fun codec(): MapCodec<PitTrapCauldronRecipe> = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.STRING.optionalFieldOf("group").forGetter(CauldronRecipe::recipeGroup),
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("cauldron_block").forGetter(CauldronRecipe::block),
                Ingredient.CODEC_NONEMPTY.listOf().optionalFieldOf("ingredients", emptyList()).forGetter(CauldronRecipe::baseInputs),
                Ingredient.CODEC_NONEMPTY.fieldOf("trigger_ingredient").forGetter(CauldronRecipe::triggerIngredient),
                Ingredient.CODEC_NONEMPTY.fieldOf("target").forGetter(PitTrapCauldronRecipe::target),
            ).apply(it, ::PitTrapCauldronRecipe)
        }

        override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, PitTrapCauldronRecipe> = StreamCodec.composite(
            ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), CauldronRecipe::recipeGroup,
            ByteBufCodecs.registry(Registries.BLOCK), CauldronRecipe::block,
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), CauldronRecipe::baseInputs,
            Ingredient.CONTENTS_STREAM_CODEC, CauldronRecipe::triggerIngredient,
            Ingredient.CONTENTS_STREAM_CODEC, PitTrapCauldronRecipe::target,
            ::PitTrapCauldronRecipe,
        )
    }
}
