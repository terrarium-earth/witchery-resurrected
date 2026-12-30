package net.msrandom.witchery.util

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.util.Mth
import net.minecraft.world.item.crafting.Ingredient

object WitcheryBookUtils {
    fun getCurrentName(ingredient: Ingredient, time: Float) = getCurrentName(
        ingredient.items.map { { it.hoverName.copy() } },
        time,
    )

    fun getCurrentName(names: List<() -> MutableComponent>, time: Float): MutableComponent =
        when (val state = pickTimed(names, time)) {
            TimedState.Empty -> Component.empty()
            is TimedState.Solid<() -> MutableComponent> -> state.value()
            is TimedState.Transitioning<() -> MutableComponent> -> state.to.invoke().withStyle(ChatFormatting.OBFUSCATED)
        }

    fun <T : Any> pickTimed(items: List<T>, time: Float, solidTime: Int = 30, transitionTime: Int = 10): TimedState<out T> {
        if (items.isEmpty()) {
            return TimedState.Empty
        }

        if (items.size == 1) {
            return TimedState.Solid(items.first())
        }

        val totalTime = solidTime + transitionTime
        val index = Mth.floor(time / totalTime) % items.size
        val elapsed = time % totalTime

        val current = items[index]

        return if (elapsed >= solidTime) {
            TimedState.Transitioning(current, items[(index + 1) % items.size])
        } else {
            TimedState.Solid(current)
        }
    }

    sealed interface TimedState<T> {
        object Empty : TimedState<Nothing>

        @JvmInline
        value class Solid<T>(val value: T) : TimedState<T>

        data class Transitioning<T>(val from: T, val to: T) : TimedState<T>
    }
}
