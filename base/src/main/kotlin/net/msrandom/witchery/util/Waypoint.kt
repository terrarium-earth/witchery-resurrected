package net.msrandom.witchery.util

import com.mojang.authlib.GameProfile
import com.mojang.datafixers.util.Either
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.GlobalPos
import net.minecraft.core.UUIDUtil
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.ComponentSerialization
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.msrandom.witchery.WitcheryResurrected.Companion.clientLevelEntityListAccessor
import java.util.*
import java.util.function.Function
import kotlin.jvm.optionals.getOrNull

fun Level.findEntity(id: UUID?): Entity? {
    val id = id ?: return null

    if (!isClientSide) {
        val server = server!!

        for (worldServer in server.allLevels) {
            val entity = worldServer.getEntity(id)

            if (entity != null) {
                return entity
            }
        }

        return server.playerList.players.firstOrNull {
            it.uuid == id
        }
    } else {
        val player = getPlayerByUUID(id)

        if (player != null) {
            return player
        }

        for (entity in clientLevelEntityListAccessor(this)) {
            if (entity is LivingEntity && entity.getUUID() == id) {
                return entity
            }
        }
    }

    return null
}

// TODO (release) Handle spirit world bound players
fun EntityBinding.boundEntity(level: Level) = level.findEntity(id) as? LivingEntity

fun EntityBinding.entityName(level: Level?): Component {
    if (level == null) {
        return name
    }

    val cachedName = if (this is EntityBinding.Player) {
        level.server?.profileCache?.get(id)?.getOrNull()?.name?.asComponent
    } else {
        null
    }

    if (cachedName != null) {
        return cachedName
    }

    boundEntity(level)?.name?.let {
        return it
    }

    return name
}

fun entityName(level: Level, id: UUID, isPlayer: Boolean): Component? {
    val cachedName = if (isPlayer) {
        level.server?.profileCache?.get(id)?.getOrNull()?.name?.asComponent
    } else {
        null
    }

    if (cachedName != null) {
        return cachedName
    }

    return level.findEntity(id)?.name
}

sealed interface PositionBinding {

    fun getPosition(level: ServerLevel): BlockPos?

    companion object {
        @JvmField
        val CODEC: Codec<PositionBinding> = Codec.either(UUIDUtil.CODEC, BlockPos.CODEC).xmap(
            {
                it.map(::Entity, ::Position)
            }, {
                when (it) {
                    is Entity -> Either.left(it.entity)
                    is Position -> Either.right(it.position)
                }
            }
        )
    }

    data class Entity(val entity: UUID) : PositionBinding {

        constructor(entity: net.minecraft.world.entity.Entity) : this(entity.uuid)

        override fun getPosition(level: ServerLevel) = level.getEntity(this.entity)?.blockPosition()
    }

    data class Position(val position: BlockPos) : PositionBinding {

        constructor(pos: GlobalPos) : this(pos.pos)

        override fun getPosition(level: ServerLevel) = this.position
    }
}

sealed interface EntityBinding {
    val id: UUID
    val name: Component

    companion object {
        @JvmField
        val CODEC: Codec<EntityBinding> = Codec.either(Creature.CODEC, Player.CODEC).xmap(
            {
                it.map(Function.identity(), Function.identity())
            }, {
                when (it) {
                    is Creature -> Either.left(it)
                    is Player -> Either.right(it)
                }
            }
        )

        fun from(entity: LivingEntity) = if (entity is net.minecraft.world.entity.player.Player) {
            Player(entity.gameProfile)
        } else {
            Creature(entity.type, entity.uuid, entity.name)
        }
    }

    data class Creature(
        val type: EntityType<*>,
        override val id: UUID,
        override val name: Component,
    ) : EntityBinding {
        override fun equals(other: Any?): Boolean {
            if (this === other) {
                return true
            }

            return other is Creature && type == other.type && id == other.id
        }

        override fun hashCode() = Objects.hash(type, id)

        companion object {
            @JvmField
            val CODEC: Codec<Creature> = RecordCodecBuilder.create {
                it.group(
                    BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("type").forGetter(Creature::type),
                    UUIDUtil.CODEC.fieldOf("id").forGetter(Creature::id),
                    ComponentSerialization.CODEC.fieldOf("name").forGetter(Creature::name),
                ).apply(it, ::Creature)
            }
        }
    }

    data class Player(val profile: GameProfile) : EntityBinding {
        override val id: UUID get() = profile.id
        override val name get() = profile.name.asComponent

        override fun equals(other: Any?): Boolean {
            if (this === other) {
                return true
            }

            return other is Player && id == other.id
        }

        override fun hashCode() = id.hashCode()

        companion object {
            @JvmField
            val CODEC: Codec<Player> = ExtraCodecs.GAME_PROFILE.xmap(::Player, Player::profile)
        }
    }
}
