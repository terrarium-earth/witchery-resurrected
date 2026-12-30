package net.msrandom.witchery.tags

import com.mojang.datafixers.util.Either
import com.mojang.datafixers.util.Pair
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.Dynamic
import com.mojang.serialization.DynamicOps
import net.minecraft.core.Holder
import net.msrandom.witchery.tags.LateBound.Companion.LOGGER
import net.msrandom.witchery.util.component1
import net.msrandom.witchery.util.component2
import net.neoforged.neoforge.registries.datamaps.DataMapType
import net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent
import org.apache.logging.log4j.LogManager
import java.util.function.Function

interface LateBindable<H : Any> {
    fun <E : H> bind(entry: Holder.Reference<E>, dataMap: DataMapType<E, *>)
}

// In some data maps we have to delay loading some data that depends on tags like holder sets, which at the stage of loading data maps would be unbound.
class LateBound<T : Any> private constructor(
    private var data: Either<Pair<Dynamic<*>, Codec<T>>, T>,
) : LateBindable<Any> {
    val value
        get() = data.map({ null }, Function.identity())

    constructor(data: T) : this(Either.right(data))

    override fun <E : Any> bind(entry: Holder.Reference<E>, dataMap: DataMapType<E, *>) = bind(entry, dataMap) { null }

    fun <E : Any> bind(entry: Holder.Reference<E>, dataMap: DataMapType<E, *>, error: (T) -> String?) {
        data.ifLeft { (input, codec) ->
            codec.decode(input).resultOrPartial { error ->
                LOGGER.warn("Error while loading data map entry for $entry in $dataMap: $error")
            }.ifPresent { (value) ->
                val error = error(value)

                if (error == null) {
                    data = Either.right(value)
                } else {
                    LOGGER.warn("Invalid data in entry $entry for data map $dataMap: $error")
                }
            }
        }
    }

    companion object {
        private val LOGGER = LogManager.getLogger()

        fun <A : Any> codec(base: Codec<A>) = object : Codec<LateBound<A>> {
            override fun <T : Any> encode(
                input: LateBound<A>,
                ops: DynamicOps<T>,
                prefix: T,
            ) = input.data.map(
                { Codec.PASSTHROUGH.encode(it.first, ops, prefix) },
                { base.encode(it, ops, prefix) }
            )

            override fun <T : Any> decode(
                ops: DynamicOps<T>,
                input: T,
            ): DataResult<Pair<LateBound<A>, T>> = Codec.PASSTHROUGH.decode(ops, input).map {
                Pair.of(LateBound(Either.left(Pair.of(it.first, base))), it.second)
            }
        }

        fun <H : Any, E : H> DataMapsUpdatedEvent.bind(dataMap: DataMapType<E, out LateBindable<H>>) {
            ifRegistry(dataMap.registryKey()) { registry ->
                for ((key, value) in registry.getDataMap(dataMap)) {
                    val entry = registry.getHolderOrThrow(key)

                    value.bind(entry, dataMap)
                }
            }
        }
    }
}
