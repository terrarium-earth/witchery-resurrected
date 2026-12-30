@file:JvmName("WitcheryUtils")

package net.msrandom.witchery.util

import com.mojang.datafixers.util.Either
import com.mojang.datafixers.util.Pair
import com.mojang.logging.LogUtils
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.DynamicOps
import net.minecraft.Util
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.StringUtil
import net.minecraft.world.Container
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeInput
import net.minecraft.world.level.Level
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.network.WitcheryNetworkPacket
import net.msrandom.witchery.network.sendTo
import net.msrandom.witchery.network.sendToAll
import java.util.*
import kotlin.math.ln
import kotlin.math.log10

const val OR_LITERAL = "or"
const val HOLD_SHIFT_TRANSLATION_KEY = "tip.${WitcheryResurrected.MOD_ID}.hold_shift"
const val OR_TRANSLATION_KEY = "${WitcheryResurrected.MOD_ID}.${OR_LITERAL}"

// A precalculated constant for efficiency
private const val TO_RADIANS = 1 / 180f * Math.PI.toFloat()

private val DAMAGE_CAP_OFFSET = 1.0 / ln(10.0)

private val DAMAGE_CAP_FACTOR = log10(DAMAGE_CAP_OFFSET)

private val logger = LogUtils.getLogger()

val String.asTranslated: MutableComponent get() = Component.translatable(this)
val String.asComponent: MutableComponent get() = if (isEmpty()) Component.empty() else Component.literal(this)

val String.asTipKey get() = "$this.info"

val Item.toolTipKey get() = descriptionId.asTipKey

// TODO NeoForgeExtraCodecs.dispatchMapOrElse?
fun <T> Codec<T>.listOrScalarOf(listCodec: Codec<List<T>> = ExtraCodecs.nonEmptyList(listOf())): Codec<List<T>> = Codec.either(this, listCodec).xmap(
    {
        Either.unwrap(it.mapLeft(::listOf))
    },
    {
        if (it.size == 1) {
            Either.left(it.first())
        } else {
            Either.right(it)
        }
    })

fun <T> Codec<T>.listOrScalarOfAllowEmpty(listCodec: Codec<List<T>> = listOf()) = listOrScalarOf(listCodec)

operator fun ResourceLocation.component1(): String = namespace

operator fun ResourceLocation.component2(): String = path

operator fun <T> Pair<T, *>.component1(): T = first
operator fun <T> Pair<*, T>.component2(): T = second

operator fun Container.iterator() =
    (0 until containerSize).asSequence().map(::getItem)

operator fun RecipeInput.iterator() =
    (0 until size()).asSequence().map(::getItem)

inline fun RecipeInput.forEach(action: (stack: ItemStack) -> Unit) {
    repeat(size()) {
        action(getItem(it))
    }
}

inline fun Container.forEach(action: (stack: ItemStack) -> Unit) {
    repeat(containerSize) {
        action(getItem(it))
    }
}

inline fun ListTag.forEachCompound(action: (tag: CompoundTag) -> Unit) {
    repeat(size) {
        action(getCompound(it))
    }
}

fun <T : Any> CompoundTag.put(key: String, codec: Codec<T>, ops: DynamicOps<Tag>, value: T?) {
    if (value == null) return

    this.put(key, codec.encodeStart(ops, value).getOrThrow())
}

fun <T : Any> CompoundTag.put(key: String, codec: Codec<T>, value: T?) = this.put(key, codec, NbtOps.INSTANCE, value)

fun <T : Any> CompoundTag.get(key: String, codec: Codec<T>, ops: DynamicOps<Tag> = NbtOps.INSTANCE): T? {
    val tag = this.get(key) ?: return null

    return codec.decode(ops, tag)
        .resultOrPartial { logger.error("Failed to decode $key from NBT: $it") }
        .orElse(null)
        ?.first
}

fun lerp(start: Int, end: Int, t: Float) = (start + (end - start) * t)
fun lerp(start: Long, end: Long, t: Float) = (start + (end - start) * t.toDouble())

fun lerp(start: Double, end: Double, t: Float) = start + (end - start) * t

fun lerp(start: Float, end: Float, t: Float) = start + (end - start) * t

fun Float.asRadians() = this * TO_RADIANS
fun Double.asRadians() = Math.toRadians(this)

fun Float.capAround(cap: Double) = if (this <= cap) {
    this
} else {
    // Logic:
    //  x = damage, c = cap
    //  We want a smooth transition from x to log(x) at c
    //  Thus we want the slope at x=c to be 1 for both f(x) = x and g(x) = log(x + n) + m
    //  At the first derivative, g'(x) = 1/((x+n)ln(10))
    //  Substituting x=c, (c+n) * ln(10)=1, we get n = 1/ln(10) - c
    //  We'll define a(or DAMAGE_CAP_OFFSET) = 1/ln(10) as it is used later, n = a-c
    //  Now we need m, we can substitute n in the original equation at x=c, thus g(c)=c
    //  log(c + n) + m = c, n is a-c so the two 'c's cancel out, we get
    //  log(a) + m = c, which means m = c + log(a)
    //
    //  Now that we have both n and m, the final equation comes out to log(x + a - c) + c - log(a)
    (log10(this + DAMAGE_CAP_OFFSET - cap) + cap - DAMAGE_CAP_FACTOR).toFloat()
}

fun <T> makeColorMap(action: (color: DyeColor) -> T) =
    EnumMap<DyeColor, T>(DyeColor::class.java).also { map ->
        (0 until 16).map {
            val color = DyeColor.byId(it)
            map.put(color, action(color))
        }
    }

fun ServerPlayer?.sendDataSyncPacket(packet: WitcheryNetworkPacket) = if (this == null) {
    sendToAll(packet)
} else {
    sendTo(packet, this)
}

/**
 * Returns the translation key in the form type.namespace.id
 * 1.12 implementation copied from newer versions, 1.13+ implementation simply invokes the vanilla function
 * @param type The type id of the registered element
 * @param id The registry key of the element
 */
fun makeDescriptionId(type: String, id: ResourceLocation?): String = Util.makeDescriptionId(type, id)

fun translationComponent(key: String, arg: Any, vararg arguments: Any): MutableComponent = Component.translatable(key, arg, *arguments)

@Deprecated("Use asTranslated", replaceWith = ReplaceWith("key.asTranslated"))
fun translationComponent(key: String): MutableComponent = key.asTranslated

fun intClampingCodec(minimumValue: Int, maximumValue: Int): Codec<Int> = Codec.INT.validate {
    DataResult.success(it.coerceIn(minimumValue, maximumValue))
}

fun ResourceKey<Level>.isInDimension(player: Player) =
    player.level().dimension() == this

fun <T : Any> addEffectsTooltip(
    effects: Iterable<T>,
    ticksPerSecond: Float,
    tooltip: MutableList<Component>,
    name: T.() -> Component,
    amplifier: T.() -> Int,
    duration: T.() -> Int,
    category: T.() -> MobEffectCategory,
) {
    for (effect in effects) {
        val text = effect.name().copy()
        val amplifier = effect.amplifier()
        val duration = effect.duration()

        text.withStyle(effect.category().tooltipFormatting)

        if (amplifier > 0) {
            text.append(" ")
            text.append(("potion.potency.$amplifier").asTranslated)
        }

        if (duration == MobEffectInstance.INFINITE_DURATION || duration > 20) {
            text.append(" [")
            text.append(formatDuration(duration, ticksPerSecond))
            text.append("]")
        }

        tooltip.add(text)
    }
}

fun addMobEffectsTooltip(
    effects: Iterable<MobEffectInstance>,
    ticksPerSecond: Float,
    tooltip: MutableList<Component>,
) = addEffectsTooltip(
    effects,
    ticksPerSecond,
    tooltip,
    { descriptionId.asTranslated },
    MobEffectInstance::getAmplifier,
    MobEffectInstance::getDuration,
    { effect.value().category },
)

private fun formatDuration(duration: Int, ticksPerSecond: Float) = if (duration == MobEffectInstance.INFINITE_DURATION) {
    "effect.duration.infinite".asTranslated
} else {
    StringUtil.formatTickDuration(duration, ticksPerSecond).asComponent
}
