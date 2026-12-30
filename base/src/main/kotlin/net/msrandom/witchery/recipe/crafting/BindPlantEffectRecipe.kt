package net.msrandom.witchery.recipe.crafting

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderLookup
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.*
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.TrappedPlants
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.data.recipes.WitcheryCraftingRecipeSerializers
import java.util.*

class BindPlantEffectRecipe(
    category: CraftingBookCategory,
    val pattern: ShapedRecipePattern,
    val plantKey: Optional<Char>,
    val effectKey: Optional<Char>,
    val plantIndex: Int,
    val effectIndex: Int,
    val resultCount: Int,
) : CustomRecipe(category) {
    constructor(
        category: CraftingBookCategory,
        pattern: ShapedRecipePattern,
        plantKey: Char,
        effectKey: Char,
        resultCount: Int,
    ) : this(
        category,
        pattern,
        Optional.of(plantKey),
        Optional.of(effectKey),
        pattern.ingredients().indexOf(pattern.data.get().key[plantKey]),
        pattern.ingredients().indexOf(pattern.data.get().key[effectKey]),
        resultCount,
    )

    constructor(
        category: CraftingBookCategory,
        pattern: ShapedRecipePattern,
        plantIndex: Int,
        effectIndex: Int,
        resultCount: Int,
    ) : this(
        category,
        pattern,
        Optional.empty(),
        Optional.empty(),
        plantIndex,
        effectIndex,
        resultCount,
    )

    override fun matches(
        input: CraftingInput,
        level: Level
    ) = pattern.matches(input)

    override fun assemble(
        input: CraftingInput,
        registries: HolderLookup.Provider
    ): ItemStack {
        val plant = input.getItem(plantIndex)
        val effect = input.getItem(effectIndex)

        return plant.copyWithCount(1).apply {
            set(WitcheryComponents.effectBinding, TrappedPlants.EffectBinding(effect.copyWithCount(1)))
        }
    }

    override fun canCraftInDimensions(width: Int, height: Int) = width * height >= 2
    override fun getSerializer() = WitcheryCraftingRecipeSerializers.bindPlantEffect

    class Serializer : RecipeSerializer<BindPlantEffectRecipe> {
        private val codec = RecordCodecBuilder.mapCodec {
            it.group(
                CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(BindPlantEffectRecipe::category),
                ShapedRecipePattern.MAP_CODEC.forGetter(BindPlantEffectRecipe::pattern),
                ShapedRecipePattern.Data.SYMBOL_CODEC.fieldOf("plant_key").forGetter { it.plantKey.orElseThrow { IllegalArgumentException("Can not encode plant_key") } },
                ShapedRecipePattern.Data.SYMBOL_CODEC.fieldOf("effect_key").forGetter { it.effectKey.orElseThrow { IllegalArgumentException("Can not encode effect_key") } },
                ExtraCodecs.POSITIVE_INT.fieldOf("result_count").forGetter(BindPlantEffectRecipe::resultCount),
            ).apply(it, ::BindPlantEffectRecipe)
        }

        private val streamCodec = StreamCodec.composite(
            CraftingBookCategory.STREAM_CODEC, BindPlantEffectRecipe::category,
            ShapedRecipePattern.STREAM_CODEC, BindPlantEffectRecipe::pattern,
            ByteBufCodecs.VAR_INT, BindPlantEffectRecipe::plantIndex,
            ByteBufCodecs.VAR_INT, BindPlantEffectRecipe::effectIndex,
            ByteBufCodecs.VAR_INT, BindPlantEffectRecipe::resultCount,
            ::BindPlantEffectRecipe,
        )

        override fun codec(): MapCodec<BindPlantEffectRecipe> = codec
        override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, BindPlantEffectRecipe> = streamCodec
    }
}
