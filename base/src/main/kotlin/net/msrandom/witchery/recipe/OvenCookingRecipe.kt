package net.msrandom.witchery.recipe

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.AbstractCookingRecipe
import net.minecraft.world.item.crafting.CookingBookCategory
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.SimpleCookingSerializer
import net.minecraft.world.item.crafting.SmeltingRecipe
import net.msrandom.witchery.block.entity.TileEntityWitchesOven
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import net.msrandom.witchery.init.items.WitcheryFumeItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems

data class OvenCookingByproduct(
    val result: ItemStack,
    val jars: Ingredient = CLAY_JAR,
) {
    companion object {
        @JvmField
        val CODEC: Codec<OvenCookingByproduct> = RecordCodecBuilder.create {
            it.group(
                ItemStack.CODEC.fieldOf("result").forGetter(OvenCookingByproduct::result),
                Ingredient.CODEC.optionalFieldOf("collection_ingredient", CLAY_JAR).forGetter(OvenCookingByproduct::jars),
            ).apply(it, ::OvenCookingByproduct)
        }

        @JvmField
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, OvenCookingByproduct> = StreamCodec.composite(
            ItemStack.STREAM_CODEC, OvenCookingByproduct::result,
            Ingredient.CONTENTS_STREAM_CODEC, OvenCookingByproduct::jars,
            ::OvenCookingByproduct,
        )

        @JvmStatic
        val default by lazy(LazyThreadSafetyMode.NONE) {
            OvenCookingByproduct(ItemStack(WitcheryFumeItems.FOUL_FUME))
        }

        private val CLAY_JAR = Ingredient.of(WitcheryGeneralItems.CLAY_JAR)
    }
}

class OvenCookingRecipe(
    group: String,
    category: CookingBookCategory,
    ingredient: Ingredient,
    result: ItemStack,
    experience: Float,
    cookingTime: Int = TileEntityWitchesOven.BASELINE_COOK_TIME,
    val byproduct: OvenCookingByproduct = OvenCookingByproduct.default,
) : AbstractCookingRecipe(WitcheryCustomRecipeTypes.ovenCooking, group, category, ingredient, result, experience, cookingTime) {
    override fun getToastSymbol() = ItemStack(WitcheryBlocks.WITCHES_OVEN)
    override fun getSerializer() = WitcheryCustomRecipeTypes.ovenCooking.serializer

    companion object {
        fun fromFurnaceCookTime(time: Int): Float {
            return time * (1 - TileEntityWitchesOven.OVEN_COOK_TIME_BOOST)
        }
    }

    class Serializer : WitcheryRecipeSerializer<OvenCookingRecipe> {
        override val type get() = WitcheryCustomRecipeTypes.ovenCooking

        private val codec: MapCodec<OvenCookingRecipe>
        private val streamCodec: StreamCodec<RegistryFriendlyByteBuf, OvenCookingRecipe>

        init {
            val baseSerializer: RecipeSerializer<AbstractCookingRecipe> =
                SimpleCookingSerializer(::SmeltingRecipe, TileEntityWitchesOven.BASELINE_COOK_TIME)

            fun fromBaseRecipe(baseRecipe: AbstractCookingRecipe, byproduct: OvenCookingByproduct) =
                OvenCookingRecipe(
                    baseRecipe.group,
                    baseRecipe.category(),
                    baseRecipe.ingredients.first(),
                    baseRecipe.getResultItem(null),
                    baseRecipe.experience,
                    baseRecipe.cookingTime,
                    byproduct,
                )

            codec = RecordCodecBuilder.mapCodec {
                it.group(
                    baseSerializer.codec().forGetter { it },
                    OvenCookingByproduct.CODEC.fieldOf("byproduct").forGetter(OvenCookingRecipe::byproduct)
                ).apply(it, ::fromBaseRecipe)
            }

            streamCodec = StreamCodec.composite(
                baseSerializer.streamCodec(), { it },
                OvenCookingByproduct.STREAM_CODEC, OvenCookingRecipe::byproduct,
                ::fromBaseRecipe,
            )
        }

        override fun codec() = codec
        override fun streamCodec() = streamCodec
    }
}
