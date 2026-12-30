package net.msrandom.witchery.util;

import com.mojang.serialization.Codec
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.extensions.ExtendedDataType
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.registries.DeferredHolder

class Cooldown(
    private val time: Int,
    val ticks: Long,
) {
    fun isReady(level: Level) = level.gameTime - ticks > time

    fun getMinutesRemaining(level: Level) = (time + level.gameTime + ticks) / 1200

    companion object {
        @JvmStatic
        fun codec(time: Int): Codec<Cooldown> =
            Codec.LONG.xmap({ Cooldown(time, it) }, Cooldown::ticks)

        fun <T : Entity> extensionType(name: String, registrar: ContentRegistrar<AttachmentType<*>>, time: Int) =
            ExtendedDataType<T, Cooldown>(name, registrar, Cooldown(time, 0), codec(time))

        @JvmStatic
        fun <E : Entity> DeferredHolder<AttachmentType<*>, AttachmentType<Cooldown>>.isReady(entity: E) =
            get(entity).isReady(entity.level())

        @JvmStatic
        fun <E : Entity> DeferredHolder<AttachmentType<*>, AttachmentType<Cooldown>>.getMinutesRemaining(entity: E) =
            get(entity).getMinutesRemaining(entity.level())

        @JvmStatic
        fun <E : Entity> DeferredHolder<AttachmentType<*>, AttachmentType<Cooldown>>.reset(entity: E) =
            set(entity, Cooldown(entity.getData(get()).time, entity.level().gameTime))
    }
}
