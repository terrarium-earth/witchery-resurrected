package net.msrandom.witchery.dreams

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderLookup
import net.minecraft.core.NonNullList
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.inventory.RecipeBookType
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeInput
import net.minecraft.world.level.Level
import net.msrandom.witchery.dreams.block.entity.TileEntitySpinningWheel
import net.msrandom.witchery.recipe.WitcheryRecipe
import net.msrandom.witchery.recipe.WitcheryRecipeSerializer
import net.msrandom.witchery.util.enums.EnumExtension
import net.msrandom.witchery.util.enums.enumExtension
import net.neoforged.neoforge.common.crafting.ICustomIngredient

class SpinningWheelRecipe(val result: ItemStack, val fiber: Ingredient, val fiberCount: Int, val modifiers: List<Ingredient>) : WitcheryRecipe<RecipeInput>(WitcheryDreams.spinningWheelSerializer) {
    override fun matches(inventory: RecipeInput, world: Level?): Boolean {
        val inventoryFiber = inventory.getItem(TileEntitySpinningWheel.INPUT_SLOT)

        if (!fiber.test(inventoryFiber) || inventoryFiber.count < fiberCount) {
            return false
        }

        for (modifier in modifiers) {
            var found = false

            for (i in TileEntitySpinningWheel.MODIFIER_SLOT_1..TileEntitySpinningWheel.MODIFIER_SLOT_3) {
                if (modifier.test(inventory.getItem(i))) {
                    found = true
                    break
                }
            }

            if (!found) {
                return false
            }
        }

        return true
    }

    override fun assemble(input: RecipeInput, registries: HolderLookup.Provider): ItemStack = result.copy()
    override fun canCraftInDimensions(width: Int, height: Int) = true
    override fun getResultItem(registries: HolderLookup.Provider) = result

    override fun getIngredients(): NonNullList<Ingredient> = NonNullList.copyOf(listOf(fiber) + modifiers)

    companion object {
        @EnumExtension([], modId = WitcheryDreams.MOD_ID, name = "SPINNING_WHEEL")
        @JvmField
        val RECIPE_BOOK_TYPE = enumExtension<RecipeBookType>()
    }

    class Serializer : WitcheryRecipeSerializer<SpinningWheelRecipe> {
        override val type get() = WitcheryDreams.spinningWheelType

        override fun codec(): MapCodec<SpinningWheelRecipe> = RecordCodecBuilder.mapCodec {
            it.group(
                ItemStack.CODEC.fieldOf("result").forGetter(SpinningWheelRecipe::result),
                RecordCodecBuilder.mapCodec {
                    it.group(
                        Ingredient.CODEC.fieldOf("ingredient").forGetter(Pair<Ingredient, Int>::first),
                        ExtraCodecs.POSITIVE_INT.optionalFieldOf("count", 1).forGetter(Pair<Ingredient, Int>::second),
                    ).apply(it, ::Pair)
                }.fieldOf("fiber").forGetter {
                    it.fiber to it.fiberCount
                },
                Ingredient.CODEC.listOf().optionalFieldOf("modifiers", emptyList()).forGetter(SpinningWheelRecipe::modifiers),
            ).apply(it) { result, (fiber, fiberCount), modifiers ->
                SpinningWheelRecipe(result, fiber, fiberCount, modifiers)
            }
        }

        override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, SpinningWheelRecipe> = StreamCodec.composite(
            ItemStack.STREAM_CODEC, SpinningWheelRecipe::result,
            Ingredient.CONTENTS_STREAM_CODEC, SpinningWheelRecipe::fiber,
            ByteBufCodecs.VAR_INT, SpinningWheelRecipe::fiberCount,
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), SpinningWheelRecipe::modifiers,
            ::SpinningWheelRecipe,
        )
    }
}
