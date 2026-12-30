package net.msrandom.witchery.transformation

import com.mojang.datafixers.util.Either
import com.mojang.serialization.Codec
import com.mojang.serialization.DynamicOps
import com.mojang.serialization.Keyable
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.Holder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.world.entity.player.Player
import net.msrandom.events.EventArgs
import net.msrandom.events.SimpleEventHandler
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.WitcheryResurrected
import net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType
import net.neoforged.neoforge.registries.datamaps.DataMapType
import java.util.*
import java.util.function.Function

data class EntitySize(val width: Float, val height: Float, val eyeHeight: Float) {
    companion object {
        val CODEC: MapCodec<EntitySize> = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.FLOAT.fieldOf("width").forGetter(EntitySize::width),
                Codec.FLOAT.fieldOf("height").forGetter(EntitySize::height),
                Codec.FLOAT.fieldOf("eye_height").forGetter(EntitySize::eyeHeight),
            ).apply(it, ::EntitySize)
        }
    }
}

class PlayerForm(val baseEntity: Optional<Holder<EntityType<*>>>) {
    companion object {
        @JvmField
        val CODEC: Codec<PlayerForm> = BuiltInRegistries.ENTITY_TYPE
            .holderByNameCodec()
            .optionalFieldOf("base_entity")
            .xmap(::PlayerForm, PlayerForm::baseEntity)
            .codec()

        @JvmField
        val REGISTRY = REGISTRIES.syncedData(WitcheryResurrected.identifier("player_form"), CODEC, CODEC)

        @JvmField
        val PLAYER_TRANSFORM_EVENT = SimpleEventHandler<Player, PlayerTransformEventArgs>()

        @JvmField
        val STATS_DATA_MAP: DataMapType<PlayerForm, Data> = AdvancedDataMapType
            .builder(
                WitcheryResurrected.identifier("stats"),
                REGISTRY,
                Data.CODEC,
            )
            .synced(Data.CODEC, true)
            .merger { _, _, valueA, _, valueB ->
                Data(
                    valueA.statModifiers + valueB.statModifiers,
                    valueA.dimensions + valueB.dimensions,
                )
            }
            .build()

        private val DEFAULT_DATA = Data(
            emptyMap(),
            emptyMap(),
        )

        private val dimensionForms = hashMapOf<Player, Holder<PlayerForm>>()

        val Holder<PlayerForm>?.data: Data
            get() = this?.getData(STATS_DATA_MAP) ?: DEFAULT_DATA

        fun Player.pushSizeForm(form: Holder<PlayerForm>?) {
            if (form == null) {
                dimensionForms.remove(this)
            } else {
                dimensionForms[this] = form
            }
        }

        fun Player.popSizeForm(): Holder<PlayerForm>? = dimensionForms.remove(this)
    }

    data class Data(
        val statModifiers: Map<Holder<Attribute>, List<TraitAttributeModifierData>>,
        val dimensions: Map<Pose, EntitySize> = emptyMap(),
    ) {
        companion object {
            private val POSE_KEYS = object : Keyable {
                override fun <T> keys(ops: DynamicOps<T>) = Pose.entries.stream().map { ops.createString(it.key()) }
            }

            private val POSE_CODEC = Codec.stringResolver({ it.key() }, { Pose.valueOf(it.uppercase()) })

            private fun Pose.key() = name.lowercase()

            @JvmField
            val CODEC: Codec<Data> = RecordCodecBuilder.create {
                it.group(
                    Codec
                        .simpleMap(
                            BuiltInRegistries.ATTRIBUTE.holderByNameCodec(),
                            TraitAttributeModifierData.LIST_CODEC,
                            BuiltInRegistries.ATTRIBUTE
                        )
                        .fieldOf("attribute_modifiers")
                        .forGetter(Data::statModifiers),
                    Codec.mapEither(
                        EntitySize.CODEC,
                        Codec.simpleMap(POSE_CODEC, EntitySize.CODEC.codec(), POSE_KEYS),
                    ).xmap({ either ->
                        either.map({ size -> mapOf(Pose.STANDING to size) }, Function.identity())
                    }, { dimensions ->
                        if (dimensions.size == 1 && Pose.STANDING in dimensions) {
                            Either.left(dimensions.getValue(Pose.STANDING))
                        } else {
                            Either.right(dimensions)
                        }
                    }).fieldOf("dimensions").forGetter(Data::dimensions),
                ).apply(it, ::Data)
            }
        }
    }

    data class PlayerTransformEventArgs(val currentForm: Holder<PlayerForm>?, val previousForm: Holder<PlayerForm>?) :
        EventArgs()
}
