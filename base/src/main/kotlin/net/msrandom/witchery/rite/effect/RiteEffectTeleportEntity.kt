package net.msrandom.witchery.rite.effect

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.level.Level
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.AreaMarkerRegistry
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.WitcheryPointsOfInterest
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.init.items.WitcheryPoppetItems
import net.msrandom.witchery.item.ItemTaglockKit
import net.msrandom.witchery.rite.curse.Curse.Companion.isCurseImmune
import net.msrandom.witchery.rite.sacrifice.ItemReferenceIdentifier
import net.msrandom.witchery.rite.sacrifice.ItemRiteSacrifice
import net.msrandom.witchery.util.TeleportationUtil
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.sendOverlayMessage

class RiteEffectTeleportEntity(private val target: ItemReferenceIdentifier, radius: Int) : RiteEffectTeleportation(radius) {
    override val type get() = WitcheryRiteEffectTypes.entityTransposition

    override fun teleport(world: Level, pos: BlockPos, ritual: ActiveRite): Boolean {
        val sacrificedItem = ritual.getContext(ItemRiteSacrifice.Type)?.sacrificedItems[target] ?: return false
        val entity = ItemTaglockKit.getBoundEntity(world, sacrificedItem.stack) ?: return false

        val player = ritual.getActivePlayer(world)
        var isImmune: Boolean = player?.isCurseImmune == true

        if (!isImmune) {
            isImmune = AreaMarkerRegistry.isProtectionActive(entity, WitcheryPointsOfInterest.occludedSummons)
        }

        // TODO (brewing)
        if (!isImmune && !WitcheryPoppetItems.voodooProtectionActivated(
                player,
                null,
                entity,
                misfortune = true,
                onlyDirect = true,
            ) /* && PotionEnderInhibition.canTeleport(entity, 3)*/) {
            TeleportationUtil.teleport(pos, world.dimension(), entity)
            return true
        }

        val initiatingPlayer = ritual.findInitiatingPlayer(world)
        if (initiatingPlayer != null) {
            if (isImmune) {
                initiatingPlayer.sendOverlayMessage("rite.${WitcheryResurrected.MOD_ID}.magic_dissipating".asTranslated.withStyle(ChatFormatting.RED))
            } else {
                initiatingPlayer.sendOverlayMessage("rite.${WitcheryResurrected.MOD_ID}.voodoo_protection_present".asTranslated.withStyle(ChatFormatting.RED))
            }
        }

        return false
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<RiteEffectTeleportEntity> = RecordCodecBuilder.mapCodec {
            it.group(
                ItemReferenceIdentifier.CODEC.fieldOf("target").forGetter(RiteEffectTeleportEntity::target),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("radius", 3).forGetter(RiteEffectTeleportEntity::radius),
            ).apply(it, ::RiteEffectTeleportEntity)
        }
    }
}
