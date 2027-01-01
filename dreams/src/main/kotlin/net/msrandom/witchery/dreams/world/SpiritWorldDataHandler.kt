package net.msrandom.witchery.dreams.world

import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.dreams.DreamsDataExtensions
import net.msrandom.witchery.dreams.WitcheryDreams
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.common.util.FakePlayerFactory
import net.neoforged.neoforge.registries.NeoForgeRegistries
import java.util.*
import kotlin.collections.iterator

object SpiritWorldDataHandler {
    val SPIRIT_WORLD_PRESERVED_ATTACHMENTS: TagKey<AttachmentType<*>> = TagKey.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, WitcheryDreams.identifier("spirit_world_preserved"))

    private fun Player.swapToOverworldData() {
        swapData(
            DreamsDataExtensions.SPIRIT_WORLD_DATA.get(),
            DreamsDataExtensions.OVERWORLD_DATA.get(),
            ::CompoundTag,
        )
    }

    private fun Player.swapToSpiritWorldData() {
        val existingPlayer = swapData(DreamsDataExtensions.OVERWORLD_DATA.get(), DreamsDataExtensions.SPIRIT_WORLD_DATA.get()) {
            FakePlayerFactory.get(level() as ServerLevel, gameProfile).saveWithoutId(CompoundTag())
        }

        if (existingPlayer && health < 10f) {
            health = 10f
        }
    }

    private fun <T : Any> Player.setArbitraryPreservedAttachment(type: AttachmentType<T>, data: Any) {
        @Suppress("UNCHECKED_CAST")
        setData(type, data as T)
    }

    private fun Player.swapData(from: AttachmentType<Optional<CompoundTag>>, to: AttachmentType<Optional<CompoundTag>>, fallback: () -> CompoundTag): Boolean {
        val invulnerable = abilities.invulnerable
        val mayfly = abilities.mayfly
        val flying = mayfly && abilities.flying
        val instabuild = abilities.instabuild
        val mayBuild = abilities.mayBuild
        val flyingSpeed = abilities.flyingSpeed
        val walkingSpeed = abilities.walkingSpeed

        val existingData = getData(to)

        setData(to, Optional.empty())

        val preservedAttachments = NeoForgeRegistries.ATTACHMENT_TYPES
            .getTagOrEmpty(SPIRIT_WORLD_PRESERVED_ATTACHMENTS)
            .associateWith {
                getExistingDataOrNull(it.value())
            }

        val oldData = saveWithoutId(CompoundTag())

        val existingPlayer = existingData.isPresent

        val dataToSwapTo = existingData.orElseGet(fallback)

        val position = position()

        run {
            // Clear neoforge data since neo doesn't override it if loading data without them
            for (key in persistentData.allKeys.toList()) {
                persistentData.remove(key)
            }

            for (attachment in NeoForgeRegistries.ATTACHMENT_TYPES) {
                removeData(attachment)
            }
        }

        load(dataToSwapTo)
        setPosRaw(position.x(), position.y(), position.z())

        // TODO Make API for copying arbitrary data to spirit world data
        for ((type, data) in preservedAttachments) {
            if (data != null) {
                setArbitraryPreservedAttachment(type.value(), data)
            }
        }

        setData(from, Optional.of(oldData))

        abilities.invulnerable = invulnerable
        abilities.mayfly = mayfly
        abilities.flying = flying
        abilities.instabuild = instabuild
        abilities.mayBuild = mayBuild
        abilities.flyingSpeed = flyingSpeed
        abilities.walkingSpeed = walkingSpeed

        stopUsingItem()

        return existingPlayer
    }

    private fun preserveHealthAndHunger(player: Player, action: () -> Unit) {
        val health = player.health
        val foodLevel = player.foodData.foodLevel
        val saturationLevel = player.foodData.saturationLevel
        val exhaustionLevel = player.foodData.exhaustionLevel

        action()

        // Restore basic spirit world info
        player.health = health
        player.foodData.foodLevel = foodLevel
        player.foodData.setSaturation(saturationLevel)
        player.foodData.setExhaustion(exhaustionLevel)
    }

    @JvmStatic
    fun goToSpiritWorld(player: Player) {
        player.swapToSpiritWorldData()
    }

    @JvmStatic
    fun returnFromSpiritWorld(player: Player) {
        player.swapToOverworldData()
    }

    @JvmStatic
    fun manifestAsGhost(player: Player) {
        preserveHealthAndHunger(player) {
            player.swapToOverworldData()

            storeIncorporealOverworldData(player)
        }

        // Clear inventory as we stored it, and manifest ghosts don't have an inventory (carried items handled separately)
        player.inventory.clearContent()
    }

    @JvmStatic
    fun returnGhostToSpiritWorld(player: Player) {
        // Drop any items collected as manifested ghost
        player.inventory.dropAll()

        preserveHealthAndHunger(player) {
            restoreIncorporealOverworldData(player)

            // Use normal spirit world data
            player.swapToSpiritWorldData()
        }
    }

    // TODO Handle curios the same way as the inventory
    @JvmStatic
    fun stopManifestingInOverworld(player: Player) {
        // Drop any items collected as manifested ghost
        player.inventory.dropAll()

        val spiritWorldData = player.getData(DreamsDataExtensions.SPIRIT_WORLD_DATA).orElseGet(::CompoundTag)

        // Store current basic info to the spirit world data
        spiritWorldData.putFloat("Health", player.health)
        player.foodData.addAdditionalSaveData(spiritWorldData)

        player.setData(DreamsDataExtensions.SPIRIT_WORLD_DATA, Optional.of(spiritWorldData))

        restoreIncorporealOverworldData(player)
    }

    private fun storeIncorporealOverworldData(player: Player) {
        // Save relevant overworld data that we want to restore after manifestation is over
        player.setData(DreamsDataExtensions.OVERWORLD_INCORPOREAL_INVENTORY, Optional.of(player.inventory.save(ListTag())))
        player.setData(DreamsDataExtensions.OVERWORLD_INCORPOREAL_HEALTH, Optional.of(player.health))
        player.setData(DreamsDataExtensions.OVERWORLD_INCORPOREAL_FOOD_DATA, Optional.of(CompoundTag().also(player.foodData::addAdditionalSaveData)))
    }

    private fun restoreIncorporealOverworldData(player: Player) {
        // Restore relevant overworld data that we saved when the player manifested
        player.getData(DreamsDataExtensions.OVERWORLD_INCORPOREAL_INVENTORY).ifPresent {
            player.inventory.load(it)
            player.setData(DreamsDataExtensions.OVERWORLD_INCORPOREAL_INVENTORY, Optional.empty())
        }

        player.getData(DreamsDataExtensions.OVERWORLD_INCORPOREAL_HEALTH).ifPresent {
            player.health = it
            player.setData(DreamsDataExtensions.OVERWORLD_INCORPOREAL_HEALTH, Optional.empty())
        }

        player.getData(DreamsDataExtensions.OVERWORLD_INCORPOREAL_FOOD_DATA).ifPresent {
            player.foodData.readAdditionalSaveData(it)
            player.setData(DreamsDataExtensions.OVERWORLD_INCORPOREAL_FOOD_DATA, Optional.empty())
        }
    }
}
