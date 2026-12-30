package net.msrandom.witchery.block

import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.item.ItemTaglockKit
import net.msrandom.witchery.util.EntityBinding
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.playSoundAt
import net.msrandom.witchery.util.translationComponent
import net.neoforged.neoforge.capabilities.BlockCapability
import java.util.*

private val HANDLER_CODEC = EntityBinding.Player.CODEC.listOf().optionalFieldOf("Players").codec()

interface BloodTrap {
    val capacity: Int
    val players: List<EntityBinding.Player>

    fun storePlayer(player: Player)
    fun popPlayer(usingPlayer: Player, excludeSelf: Boolean): UUID?

    companion object {
        @JvmField
        val CAPABILITY: BlockCapability<BloodTrap, Void?> =
            BlockCapability.create(WitcheryResurrected.identifier("blood_trap"), BloodTrap::class.java, Void::class.java)
    }
}

class BloodTrapHandler(override val capacity: Int = 3) : BloodTrap {
    override val players = mutableListOf<EntityBinding.Player>()

    override fun storePlayer(player: Player) {
        if (!player.level().isClientSide && players.none { it.profile == player.gameProfile }) {
            players.add(EntityBinding.Player(player.gameProfile))

            while (players.size > capacity) {
                players.removeAt(0)
            }
        }
    }

    override fun popPlayer(usingPlayer: Player, excludeSelf: Boolean): UUID? {
        val world = usingPlayer.level()

        if (world !is ServerLevel) {
            return null
        }

        val missingPlayers = StringBuilder()
        for (i in players.indices.reversed()) {
            val profile = players[i].profile
            val foundId = profile.id

            if (excludeSelf && foundId == usingPlayer.uuid) {
                if (players.size == 1) {
                    usingPlayer.displayClientMessage((WitcheryGeneralItems.TAGLOCK_KIT.descriptionId + ".own_taglock").asTranslated.withStyle(ChatFormatting.RED), true)
                    return null
                }
            } else {
                if (world.getEntity(foundId) != null) {
                    players.removeAt(i)
                    return foundId
                }

                missingPlayers.append(profile.name).append(" ")
            }
        }

        if (missingPlayers.isNotEmpty()) {
            usingPlayer.displayClientMessage(translationComponent(WitcheryGeneralItems.TAGLOCK_KIT.descriptionId + ".player_absent", missingPlayers.toString()).withStyle(ChatFormatting.RED), true)
        }

        return null
    }

    fun loadPlayers(players: List<EntityBinding.Player>) {
        this.players.clear()
        this.players.addAll(players)
    }

    fun readPlayers(tag: CompoundTag) {
        players.clear()

        val result = HANDLER_CODEC.parse(NbtOps.INSTANCE, tag).orThrow

        result.ifPresent(players::addAll)
    }

    fun writePlayers(tag: CompoundTag) {
        val result = HANDLER_CODEC.encode(Optional.of(players), NbtOps.INSTANCE, CompoundTag()).orThrow

        tag.merge(result as CompoundTag)
    }
}

fun handleItem(level: Level, pos: BlockPos, player: Player, hand: InteractionHand, excludeSelf: Boolean = false): Boolean {
    val trap = level.getCapability(BloodTrap.CAPABILITY, pos, null) ?: return false

    val stack = player.getItemInHand(hand)

    if (stack.item is ItemTaglockKit) {
        val id = trap.popPlayer(player, excludeSelf)

        if (id == null) {
            player.playSoundAt(WitcherySounds.GENERIC_FAILURE, SoundSource.BLOCKS)
        } else {
            ItemTaglockKit.setEntityTaglock(level, player, stack, id, hand)
        }

        return true
    } else {
        trap.storePlayer(player)
        return false
    }
}
