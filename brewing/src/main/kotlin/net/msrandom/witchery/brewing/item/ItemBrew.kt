package net.msrandom.witchery.brewing.item

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.util.FastColor
import net.minecraft.util.Mth
import net.minecraft.util.StringUtil
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.*
import net.minecraft.world.level.Level
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.brewing.actions.effects.ItemBrewEffectInstance
import net.msrandom.witchery.util.addEffectsTooltip
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId
import net.msrandom.witchery.util.translationComponent
import java.util.Optional

open class ItemBrew(properties: Properties) : Item(properties) {
    override fun isFoil(stack: ItemStack) = effects(stack).isNotEmpty()

    override fun getUseDuration(stack: ItemStack, entity: LivingEntity) =
        stack.get(BrewingComponents.drinkableBrewData)?.drinkingSpeed?.let { (32 - it).coerceAtLeast(2) } ?: 32

    override fun getUseAnimation(stack: ItemStack) = UseAnim.DRINK

    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        player.startUsingItem(hand)
        return InteractionResultHolder(InteractionResult.SUCCESS, player.getItemInHand(hand))
    }

    override fun finishUsingItem(stack: ItemStack, world: Level, entity: LivingEntity): ItemStack {
        if (entity is Player) {
            if (!world.isClientSide) {
                effects(stack).forEach {
                    it.directlyAffectEntity(entity, victim = entity)
                }
            }

            if (!entity.hasInfiniteMaterials()) {
                stack.consume(1, entity)

                if (stack.isEmpty) {
                    return ItemStack(Items.GLASS_BOTTLE)
                }

                entity.inventory.add(ItemStack(Items.GLASS_BOTTLE))
            }
        }
        return stack
    }

    fun brewName(effects: List<ItemBrewEffectInstance>): Component {
        val brewName = effects.let {
            if (it.isEmpty()) {
                COLORED_WATER
            } else {
                // x, y, z, & w
                val text = it.first().name.copy()

                for ((index, brewEffect) in it.withIndex()) {
                    if (index == 0) continue

                    if (it.size == 2) {
                        // If there's only two, it's x & y
                        text.append(" & ")
                    } else {
                        text.append(", ")

                        if (index == it.lastIndex) {
                            text.append("& ")
                        }
                    }

                    text.append(brewEffect.name)
                }

                text
            }
        }

        return translationComponent(descriptionId, brewName)
    }

    override fun getName(stack: ItemStack) = brewName(effects(stack))

    protected fun addBrewTooltip(effects: List<ItemBrewEffectInstance>, ticksPerSecond: Float, tooltip: MutableList<Component>) {
        addEffectsTooltip(
            effects,
            ticksPerSecond,
            tooltip,
            ItemBrewEffectInstance::name,
            ItemBrewEffectInstance::amplifier,
            ItemBrewEffectInstance::duration,
            ItemBrewEffectInstance::category,
        )
    }

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        stack.get(BrewingComponents.drinkableBrewData)?.let {
            addBrewTooltip(it.effects, context.tickRate(), tooltipComponents)

            if (it.drinkingSpeed != 0) {
                val speed = it.drinkingSpeed / 16f
                val type: Int
                val formatting: ChatFormatting
                if (speed > 0) {
                    type = Mth.ceil(speed)
                    formatting = ChatFormatting.BLUE
                } else {
                    type = Mth.floor(speed)
                    formatting = ChatFormatting.RED
                }

                val formattedType = "brew_data.${WitcheryBrewing.MOD_ID}.quaffing.$type".asTranslated.withStyle(formatting)
                tooltipComponents.add("brew_data.${WitcheryBrewing.MOD_ID}.quaffing".asTranslated.append(": ").append(formattedType))
            }

            if (it.forcedColor.isPresent) {
                tooltipComponents.add(
                    "brew_data.${WitcheryBrewing.MOD_ID}.color.${it.forcedColor.get().serializedName}"
                        .asTranslated
                        .withColor(it.forcedColor.get().textColor)
                )
            }
        }
    }

    protected open fun effects(stack: ItemStack) = stack.get(BrewingComponents.drinkableBrewData)?.effects ?: emptyList()

    companion object {
        private val COLORED_WATER = (makeDescriptionId("brew", WitcheryBrewing.identifier("colored_water")).asTranslated)

        fun color(effects: List<ItemBrewEffectInstance>, forcedColor: Optional<DyeColor>): Int {
            if (forcedColor.isPresent) {
                return forcedColor.get().textureDiffuseColor
            }

            var red = 0
            var green = 0
            var blue = 0
            var totalStrength = 0

            for (effect in effects) {
                if (effect.hasParticles) {
                    val color = effect.color
                    val strength = effect.amplifier + 1

                    red += strength * FastColor.ARGB32.red(color)
                    green += strength * FastColor.ARGB32.green(color)
                    blue += strength * FastColor.ARGB32.blue(color)
                    totalStrength += strength
                }
            }

            return if (totalStrength == 0) {
                -1
            } else {
                FastColor.ARGB32.color(red / totalStrength, green / totalStrength, blue / totalStrength)
            }
        }
    }
}
