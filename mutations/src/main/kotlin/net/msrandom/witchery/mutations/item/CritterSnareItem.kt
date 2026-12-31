package net.msrandom.witchery.mutations.item

import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.item.ItemEarmuffs
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId

class CritterSnareItem(block: Block, properties: Properties) : BlockItem(block, properties) {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)

        val trappedCreature = stack.get(MutationComponents.trappedCreature) ?: return
        val id = ResourceLocation.tryParse(trappedCreature.getString("id")) ?: return

        tooltipComponents.add(makeDescriptionId("entity", id).asTranslated)
    }

    override fun inventoryTick(stack: ItemStack, level: Level, entity: Entity, slotId: Int, isSelected: Boolean) {
        super.inventoryTick(stack, level, entity, slotId, isSelected)

        if (entity !is Player) {
            return
        }

        val trappedCreature = stack.get(MutationComponents.trappedCreature) ?: return

        if (entity.random.nextInt(80) != 0) {
            return
        }

        val mandrakeKey = WitcheryEntities.mandrake.builtInRegistryHolder().key().location()
        if (trappedCreature.getString("id") != mandrakeKey.toString()) {
            return
        }

        if (!entity.hasEffect(MobEffects.CONFUSION) && !ItemEarmuffs.isHelmWorn(entity)) {
            val pitch = (entity.random.nextFloat() - entity.random.nextFloat()) * 0.2F + 1.0F
            level.playSound(entity, entity.x, entity.y + 1f, entity.z, SoundEvents.GHAST_SCREAM, SoundSource.HOSTILE, pitch, 1f)

            entity.addEffect(MobEffectInstance(MobEffects.CONFUSION, 300, 1))
        }
    }
}
