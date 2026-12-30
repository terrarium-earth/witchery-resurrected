package net.msrandom.witchery.mutations.item

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.ChatFormatting
import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.item.Item
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.alchemy.PotionContents
import net.msrandom.witchery.util.addMobEffectsTooltip
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.translationComponent

data class LouseContents(
    val beforeDamageHolderContents: PotionContents,
    val beforeDamageAttackerContents: PotionContents,
    val afterDamageHolderContents: PotionContents,
    val afterDamageAttackerContents: PotionContents,
) {
    private fun add(
        contents: PotionContents,
        context: Item.TooltipContext,
        tooltipComponents: MutableList<Component>,
        indent: Int,
        number: Int = 0,
    ) {
        var started = false

        val entries = mutableListOf<Component>()
        addMobEffectsTooltip(contents.allEffects, context.tickRate(), entries)

        val text = if (entries.isEmpty()) {
            "effect.none".asTranslated.withStyle(ChatFormatting.GRAY)
        } else {
            val text = Component.empty()

            for (component in entries) {
                if (started) {
                    text.append(", ")
                }

                text.append(component.copy().withStyle(ChatFormatting.GOLD))
                started = true
            }

            text
        }

        val indentComponent = "  ".repeat(indent).asComponent

        if (number == 0) {
            tooltipComponents.add(indentComponent.append(text))
        } else {
            tooltipComponents.add(indentComponent.append("$number. ").append(text))
        }
    }

    fun addPotionTooltip(
        holderTitle: Component,
        context: Item.TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        val effectsKey = "${MutationItems.parasyticLouse.descriptionId}.effects"
        val attackerTitle = "${MutationItems.parasyticLouse.descriptionId}.attacker".asTranslated

        if (tooltipFlag.hasShiftDown()) {
            val beforeDamage = "${MutationItems.parasyticLouse.descriptionId}.before_damage".asTranslated
            val afterDamage = "${MutationItems.parasyticLouse.descriptionId}.after_damage".asTranslated

            tooltipComponents.add(translationComponent(effectsKey, attackerTitle))

            tooltipComponents.add("  ".asComponent.append(beforeDamage))
            add(beforeDamageAttackerContents, context, tooltipComponents, 2)

            tooltipComponents.add("  ".asComponent.append(afterDamage))
            add(afterDamageAttackerContents, context, tooltipComponents, 2)

            tooltipComponents.add(translationComponent(effectsKey, holderTitle))

            tooltipComponents.add("  ".asComponent.append(beforeDamage))
            add(beforeDamageHolderContents, context, tooltipComponents, 2)

            tooltipComponents.add("  ".asComponent.append(afterDamage))
            add(afterDamageHolderContents, context, tooltipComponents, 2)
        } else {
            tooltipComponents.add(translationComponent(effectsKey, attackerTitle))

            if (!beforeDamageAttackerContents.hasEffects()) {
                add(afterDamageAttackerContents, context, tooltipComponents, 1)
            } else if (!afterDamageAttackerContents.hasEffects()) {
                add(beforeDamageAttackerContents, context, tooltipComponents, 1)
            } else {
                add(beforeDamageAttackerContents, context, tooltipComponents, 1, 1)
                add(afterDamageAttackerContents, context, tooltipComponents, 1, 2)
            }

            tooltipComponents.add(translationComponent(effectsKey, holderTitle))

            if (!beforeDamageHolderContents.hasEffects()) {
                add(afterDamageHolderContents, context, tooltipComponents, 1)
            } else if (!afterDamageHolderContents.hasEffects()) {
                add(beforeDamageHolderContents, context, tooltipComponents, 1)
            } else {
                add(beforeDamageHolderContents, context, tooltipComponents, 1, 1)
                add(afterDamageHolderContents, context, tooltipComponents, 1, 2)
            }
        }
    }

    companion object {
        @JvmField
        val EMPTY = LouseContents(PotionContents.EMPTY, PotionContents.EMPTY, PotionContents.EMPTY, PotionContents.EMPTY)

        @JvmField
        val CODEC: Codec<LouseContents> = RecordCodecBuilder.create {
            it.group(
                PotionContents.CODEC.optionalFieldOf("BeforeDamageHolder", PotionContents.EMPTY).forGetter(LouseContents::beforeDamageHolderContents),
                PotionContents.CODEC.optionalFieldOf("BeforeDamageAttacker", PotionContents.EMPTY).forGetter(LouseContents::beforeDamageAttackerContents),
                PotionContents.CODEC.optionalFieldOf("AfterDamageHolder", PotionContents.EMPTY).forGetter(LouseContents::afterDamageHolderContents),
                PotionContents.CODEC.optionalFieldOf("AfterDamageAttacker", PotionContents.EMPTY).forGetter(LouseContents::afterDamageAttackerContents),
            ).apply(it, ::LouseContents)
        }
    }
}
