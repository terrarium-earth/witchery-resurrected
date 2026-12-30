package net.msrandom.witchery.recipe

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderSet
import net.minecraft.core.NonNullList
import net.minecraft.core.RegistryCodecs
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceKey
import net.minecraft.util.StringRepresentable
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.player.StackedContents
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeInput
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.block.entity.TileEntityKettle
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import net.neoforged.neoforge.common.util.RecipeMatcher
import java.util.*

data class KettleRecipeRequirements(
    val altarPower: Int, // TODO Should this be a float?
    val familiarPower: Optional<HolderSet<EntityType<*>>>,
    val dimension: Optional<ResourceKey<Level>>,
) {
    companion object {
        @JvmField
        val CODEC: MapCodec<KettleRecipeRequirements> = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.INT.optionalFieldOf("power_required", 0).forGetter(KettleRecipeRequirements::altarPower),
                RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE).optionalFieldOf("familiar_power")
                    .forGetter(KettleRecipeRequirements::familiarPower),
                ResourceKey.codec(Registries.DIMENSION).optionalFieldOf("dimension")
                    .forGetter(KettleRecipeRequirements::dimension),
            ).apply(it, ::KettleRecipeRequirements)
        }

        @JvmField
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, KettleRecipeRequirements> = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, KettleRecipeRequirements::altarPower,
            ByteBufCodecs.optional(ByteBufCodecs.holderSet(Registries.ENTITY_TYPE)), KettleRecipeRequirements::familiarPower,
            ByteBufCodecs.optional(ResourceKey.streamCodec(Registries.DIMENSION)), KettleRecipeRequirements::dimension,
            ::KettleRecipeRequirements,
        )
    }
}

data class KettleRecipeBonuses(
    val hat: Int,
    val equipment: Map<EquipmentSlot, Ingredient>,
) {
    companion object {
        @JvmField
        val CODEC: MapCodec<KettleRecipeBonuses> = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.INT.optionalFieldOf("hat_bonus", 0).forGetter(KettleRecipeBonuses::hat),
                Codec.simpleMap(
                    EquipmentSlot.CODEC,
                    Ingredient.CODEC,
                    StringRepresentable.keys(EquipmentSlot.entries.toTypedArray()),
                ).fieldOf("equipment_bonuses").orElse(emptyMap()).forGetter(KettleRecipeBonuses::equipment)
            ).apply(it, ::KettleRecipeBonuses)
        }

        @JvmField
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, KettleRecipeBonuses> = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, KettleRecipeBonuses::hat,
            ByteBufCodecs.map(
                ::HashMap,
                ByteBufCodecs.VAR_INT.map(EquipmentSlot.entries::get, EquipmentSlot::ordinal),
                Ingredient.CONTENTS_STREAM_CODEC
            ),
            KettleRecipeBonuses::equipment,
            ::KettleRecipeBonuses,
        )
    }
}

class KettleRecipe(
    val result: ItemStack,
    val inputs: List<Ingredient>,
    val requirements: KettleRecipeRequirements,
    val bonuses: KettleRecipeBonuses,
    val special: Boolean,
    val heatSources: HolderSet<Block>,
) :
    WitcheryRecipe<RecipeInput>(WitcheryCustomRecipeTypes.kettle.serializer) {
    private val isSimple = ingredients.all(Ingredient::isSimple)

    fun sufficientHeating(state: BlockState) = heatSources.size() == 0 || state.`is`(heatSources)

    fun partiallyMatches(inventory: TileEntityKettle) = (0 until 6).map(inventory::getItem).all { stack ->
        stack.isEmpty || inputs.any { it.test(stack) }
    }

    override fun matches(inventory: RecipeInput, level: Level): Boolean {
        if (requirements.dimension.isEmpty && level.dimension() != requirements.dimension.get()) {
            return false
        }

        if (!isSimple) {
            return RecipeMatcher.findMatches((0 until 6).map(inventory::getItem), ingredients) != null
        }

        val stackedContents = StackedContents()
        val found = mutableListOf<ItemStack>()

        for (i in 0 until 6) {
            val stack = inventory.getItem(i)
            if (stack.isEmpty) {
                return false
            }

            found.add(stack)
            stackedContents.accountStack(stack)
        }

        return stackedContents.canCraft(this, null)
    }

    override fun assemble(input: RecipeInput, registries: HolderLookup.Provider): ItemStack {
        return result.copy()
    }

    override fun getIngredients(): NonNullList<Ingredient> = NonNullList.copyOf(inputs)
    override fun canCraftInDimensions(width: Int, height: Int) = inputs.size <= (width * height).coerceAtMost(6)
    override fun getResultItem(registries: HolderLookup.Provider) = result
    override fun isSpecial() = true

    class Serializer : WitcheryRecipeSerializer<KettleRecipe> {
        override val type get() = WitcheryCustomRecipeTypes.kettle

        private val codec = RecordCodecBuilder.mapCodec {
            it.group(
                ItemStack.CODEC.fieldOf("result").forGetter(KettleRecipe::result),
                Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").forGetter(KettleRecipe::inputs),
                KettleRecipeRequirements.CODEC.forGetter(KettleRecipe::requirements),
                KettleRecipeBonuses.CODEC.forGetter(KettleRecipe::bonuses),
                Codec.BOOL.optionalFieldOf("special", false).forGetter(KettleRecipe::special),
                RegistryCodecs.homogeneousList(Registries.BLOCK).optionalFieldOf("heat_sources", HolderSet.empty()).forGetter(KettleRecipe::heatSources),
            ).apply(it, ::KettleRecipe)
        }

        private val streamCodec = StreamCodec.composite(
            ItemStack.STREAM_CODEC, KettleRecipe::result,
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), KettleRecipe::inputs,
            KettleRecipeRequirements.STREAM_CODEC, KettleRecipe::requirements,
            KettleRecipeBonuses.STREAM_CODEC, KettleRecipe::bonuses,
            ByteBufCodecs.BOOL, KettleRecipe::special,
            ByteBufCodecs.holderSet(Registries.BLOCK), KettleRecipe::heatSources,
            ::KettleRecipe,
        )

        override fun codec(): MapCodec<KettleRecipe> = codec
        override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, KettleRecipe> = streamCodec
    }
}
