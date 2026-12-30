package net.msrandom.witchery.rite

import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.DynamicOps
import com.mojang.serialization.MapCodec
import com.mojang.serialization.MapLike
import com.mojang.serialization.RecordBuilder
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.level.GameRules
import net.msrandom.witchery.util.component1
import net.msrandom.witchery.util.component2
import net.msrandom.witchery.util.globalServer
import net.neoforged.neoforge.common.conditions.ICondition
import net.neoforged.neoforge.common.util.NeoForgeExtraCodecs
import java.util.function.Supplier
import kotlin.jvm.optionals.getOrNull

private typealias TypeMap<T> = MutableMap<String, Pair<GameRules.Key<T>, GameRules.Type<T>>>

data class GameRuleCondition(val values: List<GameRuleValue<*, *>>) : ICondition {
    override fun test(context: ICondition.IContext): Boolean {
        val rules = globalServer!!.gameRules

        for (rule in values) {
            if (rule is GameRuleValue.Int) {
                if (rules.getInt(rule.key) != rule.value) {
                    return false
                }
            } else {
                rule as GameRuleValue.Boolean

                if (rules.getBoolean(rule.key) != rule.value) {
                    return false
                }
            }
        }

        return true
    }

    override fun codec(): MapCodec<out ICondition> = CODEC

    companion object {
        @JvmField
        val CODEC: MapCodec<GameRuleCondition> = GameRuleValue.LIST_CODEC.xmap(::GameRuleCondition, GameRuleCondition::values)
    }

    sealed interface GameRuleValue<K : GameRules.Value<K>, V : Any> {
        val key: GameRules.Key<K>
        val type: GameRules.Type<K>
        val value: V
        val codec: Codec<V>

        companion object {
            // This could be a usecase for Codec.dispatchedMap, but it needs to be a MapCodec.
            @JvmField
            val LIST_CODEC = object : MapCodec<List<GameRuleValue<*, *>>>() {
                override fun <T : Any> keys(ops: DynamicOps<T>) = buildList {
                    GameRules.visitGameRuleTypes(object : GameRules.GameRuleTypeVisitor {
                        override fun <T : GameRules.Value<T>> visit(
                            key: GameRules.Key<T>,
                            type: GameRules.Type<T>,
                        ) {
                            add(ops.createString(key.id))
                        }
                    })
                }.stream()

                override fun <T : Any> decode(
                    ops: DynamicOps<T>,
                    input: MapLike<T>,
                ): DataResult<List<GameRuleValue<*, *>>> {
                    val booleanTypes: TypeMap<GameRules.BooleanValue> = hashMapOf()
                    val integerTypes: TypeMap<GameRules.IntegerValue> = hashMapOf()

                    GameRules.visitGameRuleTypes(object : GameRules.GameRuleTypeVisitor {
                        override fun visitBoolean(
                            key: GameRules.Key<GameRules.BooleanValue>,
                            type: GameRules.Type<GameRules.BooleanValue>,
                        ) {
                            booleanTypes[key.id] = key to type
                        }

                        override fun visitInteger(
                            key: GameRules.Key<GameRules.IntegerValue>,
                            type: GameRules.Type<GameRules.IntegerValue>,
                        ) {
                            integerTypes[key.id] = key to type
                        }
                    })

                    val values = mutableListOf<GameRuleValue<*, *>>()
                    val errors = mutableListOf<Supplier<String>>()

                    for ((key, value) in input.entries()) {
                        val idResult = ops.getStringValue(key)
                        val error = idResult.error().getOrNull()

                        if (error != null) {
                            errors.add(error.messageSupplier)
                            continue
                        }

                        val id = idResult.result().get()

                        val booleanType = booleanTypes[id]
                        val integerType = integerTypes[id]

                        if (booleanType != null) {
                            val (key, type) = booleanType
                            val result = Codec.BOOL.read(ops, value)
                            val error = result.error().getOrNull()

                            if (error != null) {
                                errors.add(error.messageSupplier)
                                continue
                            }

                            values.add(Boolean(booleanType.first, booleanType.second, result.result().get()))
                        } else if (integerType != null) {
                            val (key, type) = integerType

                            val result = Int.codec(type).parse(ops, value)
                            val error = result.error().getOrNull()

                            if (error != null) {
                                errors.add(error.messageSupplier)
                                continue
                            }

                            values.add(Int(key, type, result.result().get()))
                        } else {
                            errors.add { "Unknown game rule key: $id" }
                            continue
                        }
                    }

                    return when {
                        errors.isEmpty() -> DataResult.success(values)
                        errors.size == 1 -> DataResult.error(errors.first(), values)
                        else -> DataResult.error({
                            "Failed to parse game rule values because of the following errors: " + errors.joinToString(
                                transform = Supplier<String>::get
                            )
                        }, values)
                    }
                }

                override fun <T : Any> encode(
                    input: List<GameRuleValue<*, *>>,
                    ops: DynamicOps<T>,
                    prefix: RecordBuilder<T>,
                ): RecordBuilder<T> {
                    var builder = prefix

                    for (value in input) {
                        builder = encodeValue(prefix, ops, value)
                    }

                    return builder
                }

                private fun <V : Any, T> encodeValue(prefix: RecordBuilder<T>, ops: DynamicOps<T>, value: GameRuleValue<*, V>) =
                    prefix.add(value.key.id, value.codec.encodeStart(ops, value.value))
            }
        }

        data class Int(
            override val key: GameRules.Key<GameRules.IntegerValue>,
            override val type: GameRules.Type<GameRules.IntegerValue>,
            override val value: kotlin.Int,
        ) : GameRuleValue<GameRules.IntegerValue, kotlin.Int> {
            override val codec: Codec<kotlin.Int> = codec(type)

            companion object {
                fun codec(type: GameRules.Type<GameRules.IntegerValue>): Codec<kotlin.Int> = Codec.INT.validate {
                    val argumentType = type.createArgument("value").type as IntegerArgumentType

                    if (it < argumentType.minimum) {
                        DataResult.error {
                            "Integer must not be less than ${argumentType.minimum}, found $it"
                        }
                    } else if (it > argumentType.maximum) {
                        DataResult.error {
                            "Integer must not be more than ${argumentType.minimum}, found $it"
                        }
                    } else {
                        DataResult.success(it)
                    }
                }
            }
        }

        data class Boolean(
            override val key: GameRules.Key<GameRules.BooleanValue>,
            override val type: GameRules.Type<GameRules.BooleanValue>,
            override val value: kotlin.Boolean,
        ) : GameRuleValue<GameRules.BooleanValue, kotlin.Boolean> {
            override val codec: Codec<kotlin.Boolean> get() = Codec.BOOL
        }
    }
}
