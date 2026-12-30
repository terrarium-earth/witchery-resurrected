package net.msrandom.witchery.util

import net.minecraft.core.Holder
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.world.entity.Entity
import net.neoforged.neoforge.registries.DeferredHolder
import java.util.*
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

operator fun <T : Any> EntityDataAccessor<T>.getValue(thisRef: Entity, property: KProperty<*>): T = thisRef.entityData[this]

operator fun <T : Any> EntityDataAccessor<T>.setValue(thisRef: Entity, property: KProperty<*>, value: T) {
    thisRef.entityData[this] = value
}

operator fun <R : Any, T : R> DeferredHolder<R, T>.getValue(thisRef: Any?, property: KProperty<*>): T = get()
operator fun <T : Any> Holder<T>.getValue(thisRef: Any?, property: KProperty<*>): T = value()

fun <T : Any> EntityDataAccessor<Optional<T>>.orNull() : ReadWriteProperty<Entity, T?> = OptionalDataDelegate(this)

private class OptionalDataDelegate<T : Any>(private val key: EntityDataAccessor<Optional<T>>) : ReadWriteProperty<Entity, T?> {
    override operator fun getValue(thisRef: Entity, property: KProperty<*>): T? = thisRef.entityData[key].orElse(null)
    override operator fun setValue(thisRef: Entity, property: KProperty<*>, value: T?) = thisRef.entityData.set(key, Optional.ofNullable(value))
}
