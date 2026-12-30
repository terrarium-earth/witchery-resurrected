package net.msrandom.witchery.brewing.item

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.core.Direction
import net.minecraft.core.Position
import net.minecraft.network.chat.Component
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.entity.player.Player
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.item.ItemStack
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionHand
import net.minecraft.sounds.SoundSource
import net.minecraft.world.item.ProjectileItem
import net.minecraft.world.level.Level
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.brewing.dispersal.Dispersal
import net.msrandom.witchery.brewing.entity.EntityBrew
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.shootOffsetFromRotation

class ItemSplashBrew(properties: Properties, private val linger: Boolean) : ItemBrew(properties), ProjectileItem {
    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        val stack = player.getItemInHand(hand)
        val brewItem = if (player.abilities.instabuild) stack.copy() else stack.split(1)

        world.playSound(
            null,
            player.x,
            player.y,
            player.z,
            if (linger) SoundEvents.LINGERING_POTION_THROW else SoundEvents.SPLASH_POTION_THROW,
            SoundSource.NEUTRAL,
            0.5f,
            world.randomPitch
        )

        if (!world.isClientSide) {
            val throwingSkill = WitcheryBrewing.THROWING_SKILL[player] / 100f
            val brew = EntityBrew(world, player, brewItem)
            brew.shootOffsetFromRotation(player, player.xRot, player.yRot, -20f, 0.75f, 1f - throwingSkill)
            world.addFreshEntity(brew)
        }

        player.awardStat(Stats.ITEM_USED.get(this))
        return InteractionResultHolder(InteractionResult.SUCCESS, stack)
    }

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        val data = stack.get(BrewingComponents.splashBrewData) ?: return

        val key = Dispersal.REGISTRY.getKey(data.dispersal)

        val dispersal = "".asComponent.apply {
            append(makeDescriptionId("dispersal", key).asTranslated)

            if (data.extent > 0) {
                append(" ")
                append("potion.potency.${data.extent}".asTranslated)
            }

            if (data.linger > 0) {
                append(" [")
                append("brew_data.${WitcheryBrewing.MOD_ID}.linger".asTranslated)
                append(" ")
                append("potion.potency.${data.linger}".asTranslated)
                append("]")
            }
        }

        tooltipComponents.add(dispersal)

        addBrewTooltip(data.effects, context.tickRate(), tooltipComponents)

        if (data.forcedColor.isPresent) {
            tooltipComponents.add(
                "brew_data.${WitcheryBrewing.MOD_ID}.color.${data.forcedColor.get().serializedName}"
                    .asTranslated
                    .withColor(data.forcedColor.get().textColor)
            )
        }
    }

    override fun asProjectile(
        level: Level,
        pos: Position,
        stack: ItemStack,
        direction: Direction,
    ) = EntityBrew(level, pos.x(), pos.y(), pos.z(), stack)

    override fun createDispenseConfig(): ProjectileItem.DispenseConfig =
        ProjectileItem.DispenseConfig.builder().power(1.375f).uncertainty(3f).build()

    override fun effects(stack: ItemStack) = stack.get(BrewingComponents.splashBrewData)?.effects ?: emptyList()
}
