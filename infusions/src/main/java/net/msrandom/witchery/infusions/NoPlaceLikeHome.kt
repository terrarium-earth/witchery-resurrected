package net.msrandom.witchery.infusions

import net.minecraft.ChatFormatting
import net.minecraft.core.GlobalPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BedBlock
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.block.BlockVoidBramble.Companion.teleportRandomly
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.infusions.entity.InfusionsDataExtensions
import net.msrandom.witchery.infusions.infusion.Infusion
import net.msrandom.witchery.infusions.item.InfusionItems
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.util.Cooldown.Companion.reset
import net.msrandom.witchery.util.TeleportationUtil.teleport
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.sendOverlayMessage
import net.msrandom.witchery.util.spawnPos
import net.msrandom.witchery.util.translationComponent
import kotlin.jvm.optionals.getOrNull
import kotlin.math.max

object NoPlaceLikeHome {
    fun canChant(player: Player): Boolean {
        val stack = player.getItemBySlot(EquipmentSlot.FEET)

        return stack.`is`(InfusionItems.rubySlippers) &&
            !player.level().dimensionTypeRegistration().`is`(InfusionsTags.RUBY_SLIPPERS_DISALLOWED)
    }

    private fun consumeCharges(world: Level, player: Player, cost: Int): Boolean {
        val infusionType = InfusionsDataExtensions.INFUSION_TYPE[player].getOrNull()

        if (infusionType == null) {
            val failMessage = "infusion.${WitcheryInfusions.MOD_ID}.no_infusion".asTranslated
            player.sendOverlayMessage(failMessage.withStyle(ChatFormatting.RED))

            world.playSound(
                null,
                player.blockPosition(),
                WitcherySounds.GENERIC_FAILURE.value(),
                player.soundSource,
                0.5f,
                world.randomPitch,
            )

            return false
        }

        if (!Infusion.consumeCharges(world, player, cost)) {
            val failMessage = "infusion.${WitcheryInfusions.MOD_ID}.insufficient_infusion_power".asTranslated

            player.sendOverlayMessage(failMessage.withStyle(ChatFormatting.RED))

            return false
        }

        return true
    }

    fun execute(player: Player) {
        val radius = 3

        val bounds = AABB(
            player.x - radius,
            player.y - radius,
            player.z - radius,
            player.x + radius,
            player.y + radius,
            player.z + radius,
        )

        val items = player.level().getEntitiesOfClass(ItemEntity::class.java, bounds)

        for (waystoneEntity in items) {
            val waystoneStack = waystoneEntity.item

            if (!waystoneStack.`is`(WitcheryIngredientItems.boundWaystone)) {
                continue
            }

            val cooldown = InfusionsDataExtensions.WAYSTONE_TELEPORT_COOLDOWN[player]

            if (!cooldown.isReady(player.level()) && !player.abilities.instabuild) {
                val cooldownRemaining = max(1, cooldown.getMinutesRemaining(player.level()).toInt())
                val timeRemaining = translationComponent("rite.${WitcheryInfusions.MOD_ID}.slipper_cooldown", cooldownRemaining)
                player.sendOverlayMessage(timeRemaining.withStyle(ChatFormatting.RED))
                return
            }

            val waystoneDimension = waystoneStack.get(WitcheryComponents.locationBinding)?.dimension()

            val cost = if (player.level().dimension() == waystoneDimension) {
                40
            } else {
                80
            }

            if (consumeCharges(player.level(), player, cost)) {
                waystoneEntity.discard()
                InfusionsDataExtensions.WAYSTONE_TELEPORT_COOLDOWN.reset(player)

                if (player.getRandom().nextFloat() < 0.01f) {
                    teleportRandomly(player.level(), player.blockPosition(), player, 500)
                } else {
                    teleport(player.level(), waystoneStack, player, 2)
                }
            }

            return
        }

        val cooldown = InfusionsDataExtensions.HOME_TELEPORT_COOLDOWN.get(player)

        if (!cooldown.isReady(player.level()) && !player.abilities.instabuild) {
            val cooldownRemaining = max(1, cooldown.getMinutesRemaining(player.level()).toInt())
            player.sendOverlayMessage(
                translationComponent(
                    "rite." +
                            WitcheryInfusions.MOD_ID +
                            ".slipper_cooldown", cooldownRemaining
                ).withStyle(ChatFormatting.RED)
            )
            return
        }

        val home: GlobalPos = (player as ServerPlayer).spawnPos
        val server = player.serverLevel().server

        var pos = home.pos()
        var level = server.getLevel(home.dimension())

        if (level == null) {
            level = server.overworld()
            pos = level.sharedSpawnPos
        }

        InfusionsDataExtensions.HOME_TELEPORT_COOLDOWN.reset(player)

        val position = BedBlock.findStandUpPosition(
            player.type,
            level,
            pos,
            player.direction,
            player.yRot,
        ).orElse(null)

        val cost = if (home.dimension() == player.level().dimension()) {
            80
        } else {
            120
        }

        if (position != null &&
            consumeCharges(
                player.level(),
                player,
                cost,
            )
        ) {
            teleport(pos.above(), level.dimension(), player)
        }
    }
}
