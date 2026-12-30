package net.msrandom.witchery.entity

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.util.EntityBinding
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.entityName

class FriendlyCreaturesList {
    private val playerBindings: MutableSet<EntityBinding.Player>
    private val groupedEntityTypes: MutableSet<EntityType<*>>
    private val creatureBindings: MutableSet<EntityBinding.Creature>

    constructor(
        playerBindings: Iterable<EntityBinding.Player>,
        groupedEntityTypes: Iterable<EntityType<*>>,
        creatureBindings: Iterable<EntityBinding.Creature>,
    ) {
        this.playerBindings = playerBindings.toMutableSet()
        this.groupedEntityTypes = groupedEntityTypes.toMutableSet()
        this.creatureBindings = creatureBindings.toMutableSet()
    }

    constructor() {
        this.playerBindings = mutableSetOf()
        this.groupedEntityTypes = mutableSetOf()
        this.creatureBindings = mutableSetOf()
    }

    fun copy() = FriendlyCreaturesList(playerBindings, groupedEntityTypes, creatureBindings)

    fun clear() {
        playerBindings.clear()
        groupedEntityTypes.clear()
        creatureBindings.clear()
    }

    fun add(player: Player, stack: ItemStack): Boolean {
        if (stack.item != WitcheryGeneralItems.BOUND_TAGLOCK_KIT) {
            return false
        }

        val binding = stack.get(WitcheryComponents.entityBinding) ?: return false

        add(player, binding)

        return true
    }

    fun add(player: Player, binding: EntityBinding?) {
        if (binding is EntityBinding.Creature) {
            if (player.isShiftKeyDown) {
                if (binding.type in groupedEntityTypes) {
                    groupedEntityTypes.remove(binding.type)
                } else {
                    creatureBindings.removeIf { it.type == binding.type }
                    groupedEntityTypes.add(binding.type)
                }
            } else if (binding in creatureBindings) {
                creatureBindings.remove(binding)
            } else {
                groupedEntityTypes.remove(binding.type)
                creatureBindings.add(binding)
            }

            return
        }

        binding as EntityBinding.Player

        if (player.isShiftKeyDown) {
            if (EntityType.PLAYER in groupedEntityTypes) {
                groupedEntityTypes.remove(EntityType.PLAYER)
            } else {
                playerBindings.clear()
                groupedEntityTypes.add(EntityType.PLAYER)
            }
        } else if (binding in playerBindings) {
            playerBindings.remove(binding)
        } else {
            groupedEntityTypes.remove(EntityType.PLAYER)
            playerBindings.add(binding)
        }
    }

    operator fun contains(entity: LivingEntity): Boolean {
        if (entity.type in groupedEntityTypes) {
            return true
        }

        if (entity is Player) {
            return playerBindings.any { it.id == entity.uuid }
        }

        if (entity is Mob) {
            return creatureBindings.any { it.id == entity.uuid }
        }

        return false
    }

    fun description(level: Level, ownerName: Component?): MutableComponent {
        val names = sequenceOf(
            sequenceOf(ownerName).filterNotNull(),
            playerBindings.asSequence().map { it.entityName(level) },
            groupedEntityTypes.asSequence().map { "#".asComponent.append(it.description) },
            creatureBindings.asSequence().map { it.entityName(level) },
        ).flatten()

        val text = "".asComponent

        var hasNames = false
        for (element in names) {
            if (hasNames) {
                text.append(", ")
            }

            text.append(element)
            hasNames = true
        }

        return text
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<FriendlyCreaturesList> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                EntityBinding.Player.CODEC.listOf().fieldOf("Players").forGetter { it.playerBindings.toList() },
                BuiltInRegistries.ENTITY_TYPE.byNameCodec().listOf().fieldOf("Groups").forGetter { it.groupedEntityTypes.toList() },
                EntityBinding.Creature.CODEC.listOf().fieldOf("Creatures").forGetter { it.creatureBindings.toList() },
            ).apply(instance, ::FriendlyCreaturesList)
        }
    }
}
