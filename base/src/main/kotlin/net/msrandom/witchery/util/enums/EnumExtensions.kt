package net.msrandom.witchery.util.enums

import net.msrandom.witchery.WitcheryResurrected
import net.neoforged.fml.common.asm.enumextension.EnumProxy
import net.neoforged.fml.common.asm.enumextension.IExtensibleEnum
import kotlin.reflect.KClass
import kotlin.reflect.KProperty

@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.SOURCE)
annotation class EnumExtension(
    val constructorArguments: Array<KClass<*>>,
    val modId: String = WitcheryResurrected.MOD_ID,
    val name: String = "",
)

inline fun <reified E> enumExtension(vararg params: Any?) where E : Enum<E>, E : IExtensibleEnum =
    EnumProxy(E::class.java, *params)

operator fun <E> EnumProxy<E>.getValue(
    thisRef: Any?,
    property: KProperty<*>
): E where E : Enum<E>, E : IExtensibleEnum =
    value
