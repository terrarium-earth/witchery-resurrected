package net.msrandom.witchery.recipe

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderLookup
import net.minecraft.core.NonNullList
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeInput
import net.minecraft.world.level.Level
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

class DistilleryRecipe(
    private val group: String,
    val primaryIngredient: Ingredient,
    val secondaryIngredient: Ingredient,
    val jars: Optional<Jars>,
    val result: ItemStack,
    val slot: Byte,
) :
    WitcheryRecipe<RecipeInput>(WitcheryCustomRecipeTypes.distillery.serializer) {
    override fun matches(inventory: RecipeInput, world: Level) =
        primaryIngredient.test(inventory.getItem(0)) && secondaryIngredient.test(inventory.getItem(1))

    override fun assemble(input: RecipeInput, registries: HolderLookup.Provider): ItemStack =
        result.copy()

    override fun canCraftInDimensions(width: Int, height: Int): Boolean {
        var i = 3
        if (primaryIngredient == Ingredient.EMPTY) --i
        if (secondaryIngredient == Ingredient.EMPTY) --i
        if (jars.isEmpty) --i
        return width * height >= i
    }

    override fun getIngredients(): NonNullList<Ingredient> =
        NonNullList.of(
            Ingredient.EMPTY,
            primaryIngredient,
            secondaryIngredient,
            jars.getOrNull()?.ingredient ?: Ingredient.EMPTY,
        )

    override fun getResultItem(registries: HolderLookup.Provider) = result

    override fun getGroup() = group

    data class Jars(
        val ingredient: Ingredient,
        val count: Short, // Max theoretical is 4*99, 4 being the output slots & 99 being the max stack size. So the smallest data size that fits is short
    ) {
        fun asOptional() = if (ingredient == Ingredient.EMPTY || count == 0.toShort()) {
            Optional.empty()
        } else {
            Optional.of(this)
        }

        companion object {
            @JvmField
            val CODEC: Codec<Jars> = RecordCodecBuilder.create {
                it.group(
                    Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(Jars::ingredient),
                    ExtraCodecs.intRange(0, Short.MAX_VALUE.toInt()).fieldOf("count").forGetter { it.count.toInt() },
                ).apply(it) { ingredient, count -> Jars(ingredient, count.toShort()) }
            }

            @JvmField
            val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, Jars> = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, Jars::ingredient,
                ByteBufCodecs.SHORT, { it.count },
                ::Jars,
            )
        }
    }

    class Serializer : WitcheryRecipeSerializer<DistilleryRecipe> {
        override val type get() = WitcheryCustomRecipeTypes.distillery

        private val codec = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.STRING.fieldOf("group").forGetter(DistilleryRecipe::getGroup),
                Ingredient.CODEC_NONEMPTY.fieldOf("primary_ingredient").forGetter(DistilleryRecipe::primaryIngredient),
                Ingredient.CODEC.fieldOf("secondary_ingredient").forGetter(DistilleryRecipe::secondaryIngredient),
                Jars.CODEC.optionalFieldOf("jars").forGetter(DistilleryRecipe::jars),
                ItemStack.CODEC.fieldOf("result").forGetter(DistilleryRecipe::result),
                Codec.intRange(0, 3).fieldOf("result_slot").forGetter { it.slot.toInt() },
            ).apply(it) { group, primaryIngredient, secondaryIngredient, jars, result, slot ->
                DistilleryRecipe(
                    group,
                    primaryIngredient,
                    secondaryIngredient,
                    jars,
                    result,
                    slot.toByte(),
                )
            }
        }

        private val streamCodec = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, DistilleryRecipe::getGroup,
            Ingredient.CONTENTS_STREAM_CODEC, DistilleryRecipe::primaryIngredient,
            Ingredient.CONTENTS_STREAM_CODEC, DistilleryRecipe::secondaryIngredient,
            Jars.STREAM_CODEC, { it.jars.orElse(Jars(Ingredient.EMPTY, 0)) },
            ItemStack.STREAM_CODEC, DistilleryRecipe::result,
            ByteBufCodecs.BYTE, DistilleryRecipe::slot,
        ) { group, primaryIngredient, secondaryIngredient, jars, result, slot ->
            DistilleryRecipe(
                group,
                primaryIngredient,
                secondaryIngredient,
                jars.asOptional(),
                result,
                slot,
            )
        }

        override fun codec(): MapCodec<DistilleryRecipe> = codec
        override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, DistilleryRecipe> = streamCodec
    }
}
