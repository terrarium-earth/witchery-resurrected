package net.msrandom.witchery.mutations

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.util.sendBlockUpdated
import java.util.*

interface BlockReplacement {
    fun process(world: Level, position: BlockPos)
}

interface SerializedBlockReplacement {
    val type: Type

    // TODO Allow specifying what to do with the entities specifically
    fun process(world: Level, position: BlockPos, entities: List<Entity>)

    companion object {
        @JvmField
        val CODEC: Codec<SerializedBlockReplacement> =
            Type.REGISTRY.byNameCodec().dispatch(SerializedBlockReplacement::type, Type::codec)
    }

    fun interface Type {
        companion object {
            @JvmField
            val REGISTRY = WitcheryMutations.REGISTRIES.builtIn<Type>(WitcheryMutations.identifier("block_replacements"))
        }

        fun codec(): MapCodec<out SerializedBlockReplacement>
    }
}

object PreserveBlockReplacement : SerializedBlockReplacement {
    override val type: SerializedBlockReplacement.Type
        get() = MutationBlockReplacements.preserve

    override fun process(world: Level, position: BlockPos, entities: List<Entity>) = Unit

    object Serializer : SerializedBlockReplacement.Type {
        override fun codec(): MapCodec<PreserveBlockReplacement> = MapCodec.unit(PreserveBlockReplacement)
    }
}

class RemoveBlockReplacement(val entities: List<Entity>) : BlockReplacement {
    override fun process(world: Level, position: BlockPos) {
        world.removeBlock(position, false)

        for (entity in entities) {
            entity.remove(Entity.RemovalReason.KILLED)
        }
    }
}

class ProvidedBlockReplacement(val replacement: SerializedBlockReplacement, val entities: List<Entity>) : BlockReplacement {
    override fun process(world: Level, position: BlockPos) {
        replacement.process(world, position, entities)
    }
}

class EntityBlockReplacement(private val entityType: EntityType<*>?) : SerializedBlockReplacement {
    override val type: SerializedBlockReplacement.Type
        get() = MutationBlockReplacements.entity

    override fun process(world: Level, position: BlockPos, entities: List<Entity>) {
        val entity = entityType?.create(world)

        if (entity is Mob) {
            entity.setPersistenceRequired()
            entity.moveTo(position.x + 0.5, position.y + 0.001, position.z + 0.5, 1.0f, 0.0f)
            entity.finalizeSpawn(world as ServerLevelAccessor, world.getCurrentDifficultyAt(entity.blockPosition()), MobSpawnType.MOB_SUMMONED, null)
            world.removeBlock(position, false)
            world.addFreshEntity(entity)
        }

        for (entity in entities) {
            entity.remove(Entity.RemovalReason.KILLED)
        }
    }

    class Serializer : SerializedBlockReplacement.Type {
        override fun codec(): MapCodec<EntityBlockReplacement> = BuiltInRegistries.ENTITY_TYPE
            .byNameCodec()
            .fieldOf("entity")
            .xmap(::EntityBlockReplacement, EntityBlockReplacement::entityType)
    }
}

class StateBlockReplacement(private val state: BlockState, private val tag: Optional<CompoundTag>) : SerializedBlockReplacement {
    override val type: SerializedBlockReplacement.Type
        get() = MutationBlockReplacements.block

    override fun process(level: Level, position: BlockPos, entities: List<Entity>) {
        level.setBlock(position, state, Block.UPDATE_ALL)

        tag.ifPresent { tag ->
            level.getBlockEntity(position)?.let {
                val newTag = it.saveCustomOnly(level.registryAccess()).apply { merge(tag) }

                it.loadCustomOnly(newTag, level.registryAccess())
            }
        }

        sendBlockUpdated(level, position)

        for (entity in entities) {
            entity.remove(Entity.RemovalReason.KILLED)
        }
    }

    class Serializer : SerializedBlockReplacement.Type {
        private val stateCodec = Codec.withAlternative(
            BlockState.CODEC,
            BuiltInRegistries.BLOCK.byNameCodec().xmap(Block::defaultBlockState, BlockState::getBlock),
        )

        override fun codec(): MapCodec<StateBlockReplacement> = RecordCodecBuilder.mapCodec {
            it.group(
                stateCodec.fieldOf("block").forGetter(StateBlockReplacement::state),
                CompoundTag.CODEC.optionalFieldOf("nbt").forGetter(StateBlockReplacement::tag)
            ).apply(it, ::StateBlockReplacement)
        }
    }
}
