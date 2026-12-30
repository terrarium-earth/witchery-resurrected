package net.msrandom.kotlinutils.config

import com.google.common.base.CaseFormat
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.mojang.datafixers.util.Pair
import com.mojang.serialization.Codec
import com.mojang.serialization.JsonOps
import java.lang.reflect.Type
import java.nio.file.Files
import java.util.*
import java.util.function.Supplier
import kotlin.Byte
import kotlin.Double
import kotlin.Int
import kotlin.Long
import kotlin.io.path.createDirectories
import kotlin.io.path.outputStream
import kotlin.properties.PropertyDelegateProvider
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

@Suppress("UNCHECKED_CAST")
class ConfigModule(private val path: String, format: ConfigFormatHandler<*>) {
    private val format = format as ConfigFormatHandler<Any>
    private val file = CONFIG_PATH.resolve("$path.${format.extension}")
    private var root = this.format.ops.createMap(mapOf())

    private val _entries = WeakHashMap<String, CodecEntry<*>>()

    val entries: Map<String, CodecEntry<*>>
        get() = _entries

    private var pending = this.format.ops.mapBuilder()

    init {
        root = if (Files.exists(file)) {
            Files.newInputStream(file).use(this.format.deserialize)
        } else {
            this.format.ops.createMap(mapOf())
        }
    }

    private fun <T> makeEntry(name: String, codec: Codec<T>, defaultValue: T, changeLevel: ChangeLevel, side: ConfigSide) =
        CodecEntry(this, defaultValue, codec, changeLevel, side, name)

    @JvmOverloads
    operator fun <T> get(name: String, defaultValue: T, changeLevel: ChangeLevel = ChangeLevel.IMMEDIATE, side: ConfigSide = ConfigSide.SERVER) =
        makeEntry(name, getCodec(getType(defaultValue)), defaultValue, changeLevel, side)

    @JvmOverloads
    operator fun <T> get(name: String, codec: Codec<T>, defaultValue: T, changeLevel: ChangeLevel = ChangeLevel.IMMEDIATE, side: ConfigSide = ConfigSide.SERVER) =
        makeEntry(name, codec, defaultValue, changeLevel, side)

    @JvmOverloads
    operator fun <T> get(name: String, type: Type, defaultValue: T, changeLevel: ChangeLevel = ChangeLevel.IMMEDIATE, side: ConfigSide = ConfigSide.SERVER) =
        makeEntry(name, getCodec(type), defaultValue, changeLevel, side)

    @JvmSynthetic
    operator fun <T> invoke(codec: Codec<T>, defaultValue: T, changeLevel: ChangeLevel = ChangeLevel.IMMEDIATE, side: ConfigSide = ConfigSide.SERVER) =
        PropertyDelegateProvider<Any?, CodecEntry<T>> { _, property -> get(property.name, codec, defaultValue, changeLevel, side) }

    @JvmSynthetic
    inline operator fun <reified T> invoke(defaultValue: T, changeLevel: ChangeLevel = ChangeLevel.IMMEDIATE, side: ConfigSide = ConfigSide.SERVER) =
        PropertyDelegateProvider<Any?, CodecEntry<T>> { _, property -> get(property.name, defaultValue, changeLevel, side) }

    private fun getType(value: Any?): Type = when (value) {
        is Boolean -> Boolean::class.java
        is Byte -> Byte::class.java
        is Short -> Short::class.java
        is Int -> Int::class.java
        is Char -> Char::class.java
        is Long -> Long::class.java
        is Float -> Float::class.java
        is Double -> Double::class.java
        null -> Nothing::class.java
        else -> value.javaClass
    }

    fun update() {
        for (entry in entries.values) {
            entry.initialize()
        }

        root = pending.build(root).result().orElse(root)
        pending = format.ops.mapBuilder()

        file.parent.createDirectories()

        file.outputStream().use {
            format.serialize(it, root)
        }
    }

    companion object {
        @JvmField
        val CODEC_REGISTRY = hashMapOf<Type, Codec<*>>(
            Boolean::class.java to Codec.BOOL,
            Byte::class.java to Codec.BYTE,
            Short::class.java to Codec.SHORT,
            Int::class.java to Codec.INT,
            Long::class.java to Codec.LONG,
            Float::class.java to Codec.FLOAT,
            Double::class.java to Codec.DOUBLE,
        )

        @JvmField
        val JSON = run {
            val gson = GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create()

            ConfigFormatHandler<JsonElement>(
                "json",
                JsonOps.INSTANCE,
                { CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, it) },
                { write(gson.toJson(it).toByteArray()) },
                { reader().use(JsonParser::parseReader) },
            )
        }

        private fun <T> getCodec(type: Type) =
            CODEC_REGISTRY[type] as? Codec<T>
                ?: throw IllegalStateException("Couldn't serialize type $type to a config entry as no codec was registered.")
    }

    class CodecEntry<T>(
        private val config: ConfigModule,
        val defaultValue: T,
        val codec: Codec<T>,
        val changeLevel: ChangeLevel,
        val side: ConfigSide,
        val name: String,
    ) : ReadOnlyProperty<Any?, T>, Supplier<T>, () -> T {
        val path = config.path

        private val _name = config.format.nameConvertor(name)
        private var value: T? = null
        private var initialized = false

        init {
            config._entries[this._name] = this
        }

        @Suppress("UNCHECKED_CAST")
        override fun getValue(thisRef: Any?, property: KProperty<*>) = get()

        fun initialize() {
            if (!initialized) {
                val configValue = config.format.ops.get(config.root, _name).result()
                if (configValue.isPresent) {
                    value = codec.decode(config.format.ops, configValue.get()).result().map(Pair<T, *>::getFirst).orElse(defaultValue)
                } else {
                    set(defaultValue)
                }

                initialized = true
            }
        }

        override fun get(): T {
            initialize()

            return value as T
        }

        override operator fun invoke() = get()

        fun set(value: T) {
            config.pending.add(_name, value, codec)
            initialized = true
            this.value = value
        }
    }

    internal enum class ChangeHandling {
        NONE,
        DATA,
        WORLD,
        GAME
    }

    enum class ChangeLevel(internal val changeHandling: ChangeHandling) {
        IMMEDIATE(ChangeHandling.NONE),
        RELOADABLE_DATA(ChangeHandling.DATA),
        RECIPE_DATA(ChangeHandling.DATA),
        WORLD_DATA(ChangeHandling.WORLD),
        RESTART_GAME(ChangeHandling.GAME)
    }
}
