package net.msrandom.witchery.rite.sacrifice

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.block.BlockCircleGlyph
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.data.rites.WitcherySummonedItemActions
import net.msrandom.witchery.item.ItemCircleTalisman
import net.msrandom.witchery.item.ItemTaglockKit
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.util.EntityBinding
import net.msrandom.witchery.util.TeleportationUtil
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.checkPlayerPermissions
import net.msrandom.witchery.util.findCircleBlocks

class LocationBindingItemAction : SummonedItemAction() {
    override val type get() = WitcherySummonedItemActions.locationBinding

    override fun invoke(stack: ItemStack, world: Level, position: BlockPos, ritual: ActiveRite): Boolean {
        TeleportationUtil.bindToLocation(position, world.dimension(), stack)
        return true
    }
}

class EntityBindingItemAction(private val radius: Int) : SummonedItemAction() {
    override val type get() = WitcherySummonedItemActions.entityBinding

    override fun invoke(stack: ItemStack, world: Level, position: BlockPos, ritual: ActiveRite): Boolean {
        val bounds = AABB.encapsulatingFullBlocks(position.offset(-radius, 0, -radius), position.offset(radius, 1, radius))
        var target: LivingEntity? = null
        for (player in world.getEntitiesOfClass(Player::class.java, bounds)) {
            if (target == null || position.distSqr(player.blockPosition()) < position.distSqr(target.blockPosition())) {
                target = player
            }
        }
        if (target == null) {
            for (entity in world.getEntitiesOfClass(Mob::class.java, bounds)) {
                if (target == null || position.distSqr(entity.blockPosition()) < position.distSqr(target.blockPosition())) {
                    target = entity
                }
            }
        }
        if (target == null) {
            return false
        }
        ItemTaglockKit.setEntityTaglock(stack, null, target)
        return true
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<EntityBindingItemAction> = ExtraCodecs.POSITIVE_INT.optionalFieldOf("radius", 4).xmap(::EntityBindingItemAction, EntityBindingItemAction::radius)
    }
}

class PlayerBindingItemAction(private val radius: Int) : SummonedItemAction() {
    override val type get() = WitcherySummonedItemActions.playerBinding

    override fun invoke(stack: ItemStack, world: Level, position: BlockPos, ritual: ActiveRite): Boolean {
        var target: Player? = null
        for (player in world.getEntitiesOfClass(Player::class.java, AABB.encapsulatingFullBlocks(position.offset(-radius, 0, -radius), position.offset(radius, 1, radius)))) {
            if (target == null || position.distSqr(player.blockPosition()) < position.distSqr(target.blockPosition())) {
                target = player
            }
        }
        if (target == null) {
            return false
        }
        stack.set(WitcheryComponents.entityBinding, EntityBinding.from(target))
        return true
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<PlayerBindingItemAction> = ExtraCodecs.POSITIVE_INT.optionalFieldOf("radius", 4).xmap(::PlayerBindingItemAction, PlayerBindingItemAction::radius)
    }
}

class CopyBindingItemAction(private val otherItem: ItemReferenceIdentifier) : SummonedItemAction() {
    override val type get() = WitcherySummonedItemActions.copyBinding

    override fun invoke(stack: ItemStack, world: Level, position: BlockPos, ritual: ActiveRite): Boolean {
        val sacrificedItem = ritual.getContext(ItemRiteSacrifice.Type)?.sacrificedItems[otherItem]

        if (sacrificedItem != null) {
            if (TeleportationUtil.hasLocationBinding(sacrificedItem.stack)) {
                TeleportationUtil.copyLocationBinding(sacrificedItem.stack, stack)
            }
        }
        return true
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<CopyBindingItemAction> = ItemReferenceIdentifier.CODEC.fieldOf("target").xmap(::CopyBindingItemAction, CopyBindingItemAction::otherItem)
    }
}

class BindCirclesItemAction : SummonedItemAction() {
    override val type get() = WitcherySummonedItemActions.circleBinding

    override fun invoke(stack: ItemStack, world: Level, position: BlockPos, ritual: ActiveRite): Boolean {
        val circles = ritual.circles.filter { it.glyph is BlockCircleGlyph }.sortedBy(RitualCircle::size)
        val actor = ritual.findInitiatingPlayer(world)

        for (circle in circles) {
            ItemCircleTalisman.addCircle(stack, circle)
        }

        for ((_, size) in circles) {
            findCircleBlocks(position, size) { glyphPos ->
                world.checkPlayerPermissions(actor, glyphPos) && world.removeBlock(glyphPos, false)
            }

            if (world.checkPlayerPermissions(actor, position)) {
                world.removeBlock(position, false)
            }
        }

        return true
    }
}
