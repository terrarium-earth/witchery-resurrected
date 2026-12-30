package net.msrandom.witchery.werewolves.item

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Items
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionHand
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.network.chat.Component
import net.minecraft.world.item.UseAnim
import net.minecraft.world.level.Level
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.currentForm
import net.msrandom.witchery.init.getTraitLevel
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerForms
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerTraits
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.playSoundAt
import kotlin.jvm.optionals.getOrNull
import kotlin.math.max

class ItemMoonCharm(properties: Properties) : Item(properties) {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
        tooltipComponents.add("$descriptionId.tip".asTranslated)
    }

    override fun isValidRepairItem(item: ItemStack, otherMaterial: ItemStack) = otherMaterial.item === Items.GOLD_INGOT
    override fun getUseAnimation(stack: ItemStack) = UseAnim.BOW
    override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = 60

    override fun onUseTick(level: Level, entity: LivingEntity, stack: ItemStack, remainingUseDuration: Int) {
        if (!level.isClientSide && entity is Player) {
            val werewolfLevel = entity.getTraitLevel(WerewolvesPlayerTraits.lycanthropy)
            if (remainingUseDuration == max((werewolfLevel - 1) * 4, 1)) {
                if (canTransform(entity) && werewolfLevel >= 2) {
                    val form = if (entity.isShiftKeyDown && werewolfLevel >= 5) {
                        WerewolvesPlayerForms.WOLFMAN
                    } else {
                        WerewolvesPlayerForms.WOLF
                    }

                    val currentForm = entity.currentForm
                    if (currentForm == null || entity.currentForm?.`is`(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG) == true) {
                        entity.currentForm = if (currentForm?.`is`(form) == true) {
                            null
                        } else {
                            entity.registryAccess()
                                .registry(PlayerForm.REGISTRY)
                                .flatMap { it.getHolder(form) }
                                .getOrNull()
                        }

                        entity.playSoundAt(SoundEvents.FIRE_EXTINGUISH)
                        level.addNewParticles(ParticleTypes.POOF, entity.x, entity.y, entity.z, 0.0, 30, 1.5, 1.5)
                    } else {
                        entity.playSoundAt(WitcherySounds.GENERIC_FAILURE)
                        level.addNewParticles(ParticleTypes.SMOKE, entity.x, entity.y, entity.z, 0.0, 20, 0.5, 0.5)
                    }
                } else {
                    entity.playSoundAt(SoundEvents.NOTE_BLOCK_PLING)
                    level.addNewParticles(ParticleTypes.SMOKE, entity.x, entity.y, entity.z, 0.0, 20, 0.5, 0.5)
                }
                stack.hurtAndBreak(1, entity, LivingEntity.getSlotForHand(entity.usedItemHand))
            }
        }
    }

    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        player.startUsingItem(hand)
        return InteractionResultHolder(InteractionResult.SUCCESS, player.getItemInHand(hand))
    }

    companion object {
        fun canTransform(player: Player): Boolean {
            val effect = player.getEffect(WitcheryWerewolves.WOLFSBANE) ?: return true
            val level = (effect.amplifier * 3 - 1).coerceAtLeast(0) + 1
            return level < player.getTraitLevel(WerewolvesPlayerTraits.lycanthropy)
        }
    }
}
