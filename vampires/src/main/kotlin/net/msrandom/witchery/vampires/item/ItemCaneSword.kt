package net.msrandom.witchery.vampires.item

import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.EquipmentSlotGroup
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.*
import net.minecraft.world.item.component.ItemAttributeModifiers
import net.minecraft.world.item.component.Tool
import net.minecraft.world.level.Level
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.hasTrait
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.playSoundAt
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.translationComponent
import net.msrandom.witchery.vampires.client.TransformationSounds
import net.msrandom.witchery.vampires.extensions.bloodPower
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits
import net.msrandom.witchery.vampires.traits.drinkHumanBlood
import net.msrandom.witchery.vampires.traits.maxBloodPower
import kotlin.math.cos
import kotlin.math.sin

object CaneSwordTier : Tier by Tiers.DIAMOND {
    override fun getEnchantmentValue() = Tiers.IRON.enchantmentValue
    override fun toString() = Tiers.DIAMOND.toString()
}

class ItemCaneSword(private val sheathed: Boolean, properties: Properties, tool: Tool) :
    SwordItem(CaneSwordTier, properties, tool) {
    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        var stack: ItemStack = player.getItemInHand(hand)
        if (!world.isClientSide) {
            if (player.isShiftKeyDown) {
                val oppositeStateItem = if (sheathed) {
                    VampireItems.drawnCaneSword
                } else {
                    VampireItems.sheathedCaneSword
                }

                stack = stack.transmuteCopy(oppositeStateItem)

                if (sheathed) {
                    // We add (-0.25 cos(n), -0.25 sin(n)) to the position to offset the sound to the left
                    world.playSound(
                        null,
                        player.x + cos(Math.toRadians(player.yRot.toDouble())) * -0.25,
                        player.y,
                        player.z + sin(Math.toRadians(player.yRot.toDouble())) * -0.25,
                        TransformationSounds.ITEM_CANESWORD_DRAW,
                        player.soundSource,
                        1.0f,
                        1.0f
                    )
                } else {
                    world.playSound(
                        null,
                        player.blockPosition(),
                        TransformationSounds.ITEM_CANESWORD_SHEATHE,
                        player.soundSource,
                        1.0f,
                        1.0f
                    )
                }
            } else if (sheathed) {
                val bloodPower = player.bloodPower
                val bloodReserve = stack.getOrDefault(VampireComponents.bloodReserve, 0)
                val maxBloodPower = player.maxBloodPower

                if (player.hasTrait(VampiresPlayerTraits.vampirism) && bloodReserve > 0 && bloodPower < maxBloodPower) {
                    world.playSound(
                        null,
                        player.x,
                        player.y + player.bbHeight * 0.85,
                        player.z,
                        TransformationSounds.ENTITY_VAMPIRE_BLOOD_DRINK,
                        player.soundSource,
                        0.5f,
                        world.randomPitch
                    )

                    world.addNewParticles(
                        DustParticleOptions.REDSTONE,
                        player.x,
                        player.y + player.bbHeight * 0.85,
                        player.z,
                        xOffset = 0.5,
                        yOffset = 0.5
                    )

                    stack.remove(VampireComponents.bloodReserve)
                    player.drinkHumanBlood(bloodReserve)
                } else {
                    player.playSoundAt(WitcherySounds.GENERIC_FAILURE, SoundSource.PLAYERS)
                }
            } else {
                return super.use(world, player, hand)
            }
        }
        return InteractionResultHolder(InteractionResult.SUCCESS, stack)
    }

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        tooltipComponents.add(
            translationComponent(
                VampireItems.sheathedCaneSword.descriptionId.toString() + ".tip",
                stack.getOrDefault(VampireComponents.bloodReserve, 0),
            )
        )
    }

    companion object {
        @JvmStatic
        internal fun createSheathedAttributes() =
            ItemAttributeModifiers.builder()
                .add(
                    Attributes.ATTACK_DAMAGE,
                    AttributeModifier(BASE_ATTACK_DAMAGE_ID, 1.0, AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND,
                )
                .build()
    }
}
