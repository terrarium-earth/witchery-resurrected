package net.msrandom.witchery.mutations.item

import net.msrandom.witchery.mutations.WitcheryMutations
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderSet
import net.minecraft.core.NonNullList
import net.minecraft.core.RegistryCodecs
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.crafting.*
import net.minecraft.world.level.Level
import net.msrandom.witchery.util.forEach
import java.util.*

class AugmentLouseContents(
    bookCategory: CraftingBookCategory,
    val ingredient: Ingredient,
    val potion: Ingredient,
    val max: Int,
    val applyAfterDamage: HolderSet<MobEffect>,
) : CustomRecipe(bookCategory) {
    override fun matches(inventory: CraftingInput, world: Level): Boolean {
        var hasHolderPotion = false
        var hasAttackerPotion = false
        var hasItem = false

        inventory.forEach {
            when {
                potion.test(it) -> {
                    if (it.get(DataComponents.POTION_CONTENTS)?.potion?.isPresent != true) {
                        return false
                    }

                    if (hasItem) {
                        if (hasAttackerPotion) {
                            return false
                        }

                        hasAttackerPotion = true
                    } else {
                        if (hasHolderPotion) {
                            return false
                        }

                        hasHolderPotion = true
                    }
                }

                ingredient.test(it) -> {
                    if (hasItem) {
                        return false
                    }
                    hasItem = true
                }

                else -> {
                    if (!it.isEmpty) {
                        return false
                    }
                }
            }
        }

        if (hasHolderPotion && hasAttackerPotion && max < 2) {
            return false
        }

        return hasItem && (hasHolderPotion || hasAttackerPotion)
    }

    override fun assemble(input: CraftingInput, registries: HolderLookup.Provider): ItemStack {
        var holderPotion = ItemStack.EMPTY
        var targetStack = ItemStack.EMPTY

        input.forEach {
            if (ingredient.test(it)) {
                targetStack = it
            } else if (potion.test(it)) {
                if (targetStack.isEmpty) {
                    holderPotion = it
                } else {
                    return addPotions(targetStack, holderPotion, it)
                }
            }
        }

        if (!holderPotion.isEmpty && !targetStack.isEmpty) {
            return addPotions(targetStack, holderPotion, ItemStack.EMPTY)
        }

        return ItemStack.EMPTY
    }

    private fun build(
        stack: ItemStack,
        holderBeforeDamage: List<MobEffectInstance>,
        holderAfterDamage: List<MobEffectInstance>,
        attackerBeforeDamage: List<MobEffectInstance>,
        attackerAfterDamage: List<MobEffectInstance>,
    ): ItemStack {
        val result = stack.copy()

        val louseContents = LouseContents(
            PotionContents(Optional.empty(), Optional.empty(), holderBeforeDamage),
            PotionContents(Optional.empty(), Optional.empty(), attackerBeforeDamage),
            PotionContents(Optional.empty(), Optional.empty(), holderAfterDamage),
            PotionContents(Optional.empty(), Optional.empty(), attackerAfterDamage),
        )

        result.set(MutationComponents.louseContents, louseContents)

        return result
    }

    private fun addPotions(stack: ItemStack, holderPotionStack: ItemStack, attackerPotionStack: ItemStack): ItemStack {
        val holderPotionContents = holderPotionStack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
        val attackerPotionContents = attackerPotionStack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)

        val existingContents = stack.get(MutationComponents.louseContents)

        val holderBeforeDamage = mutableListOf<MobEffectInstance>()
        val holderAfterDamage = mutableListOf<MobEffectInstance>()
        val attackerBeforeDamage = mutableListOf<MobEffectInstance>()
        val attackerAfterDamage = mutableListOf<MobEffectInstance>()

        var effectsUsed = 0

        for (instance in attackerPotionContents.allEffects.reversed()) {
            if (instance.effect in applyAfterDamage) {
                attackerAfterDamage.add(instance)
            } else {
                attackerBeforeDamage.add(instance)
            }

            if (++effectsUsed >= max) {
                break
            }
        }

        if (effectsUsed < max) {
            for (instance in holderPotionContents.allEffects.reversed()) {
                if (instance.effect in applyAfterDamage) {
                    holderAfterDamage.add(instance)
                } else {
                    holderBeforeDamage.add(instance)
                }

                if (++effectsUsed >= max) {
                    break
                }
            }
        }

        if (existingContents == null) {
            return build(stack, holderBeforeDamage, holderAfterDamage, attackerBeforeDamage, attackerAfterDamage)
        }

        if (effectsUsed < max) {
            for (instance in existingContents.beforeDamageAttackerContents.allEffects.reversed()) {
                attackerBeforeDamage.add(instance)

                if (++effectsUsed >= max) {
                    break
                }
            }
        }

        if (effectsUsed < max) {
            for (instance in existingContents.afterDamageAttackerContents.allEffects.reversed()) {
                attackerAfterDamage.add(instance)

                if (++effectsUsed >= max) {
                    break
                }
            }
        }

        if (effectsUsed < max) {
            for (instance in existingContents.beforeDamageHolderContents.allEffects.reversed()) {
                holderBeforeDamage.add(instance)

                if (++effectsUsed >= max) {
                    break
                }
            }
        }

        if (effectsUsed < max) {
            for (instance in existingContents.afterDamageHolderContents.allEffects.reversed()) {
                holderAfterDamage.add(instance)

                if (++effectsUsed >= max) {
                    break
                }
            }
        }

        return build(stack, holderBeforeDamage, holderAfterDamage, attackerBeforeDamage, attackerAfterDamage)
    }

    override fun canCraftInDimensions(width: Int, height: Int) = width * height >= 2
    override fun getIngredients(): NonNullList<Ingredient> = NonNullList.of(Ingredient.EMPTY, ingredient, potion)
    override fun getSerializer() = WitcheryMutations.addPotions

    class Serializer : RecipeSerializer<AugmentLouseContents> {
        private val codec = RecordCodecBuilder.mapCodec {
            it.group(
                CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC)
                    .forGetter(AugmentLouseContents::category),
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(AugmentLouseContents::ingredient),
                Ingredient.CODEC_NONEMPTY.fieldOf("potion").forGetter(AugmentLouseContents::potion),
                Codec.INT.optionalFieldOf("max", 1).forGetter(AugmentLouseContents::max),
                RegistryCodecs.homogeneousList(Registries.MOB_EFFECT).optionalFieldOf("apply_after_damage", HolderSet.empty()).forGetter(AugmentLouseContents::applyAfterDamage),
            ).apply(it, ::AugmentLouseContents)
        }

        private val streamCodec = StreamCodec.composite(
            CraftingBookCategory.STREAM_CODEC, AugmentLouseContents::category,
            Ingredient.CONTENTS_STREAM_CODEC, AugmentLouseContents::ingredient,
            Ingredient.CONTENTS_STREAM_CODEC, AugmentLouseContents::potion,
            ByteBufCodecs.VAR_INT, AugmentLouseContents::max,
            ByteBufCodecs.holderSet(Registries.MOB_EFFECT), AugmentLouseContents::applyAfterDamage,
            ::AugmentLouseContents,
        )

        override fun codec(): MapCodec<AugmentLouseContents> = codec
        override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, AugmentLouseContents> = streamCodec
    }
}
