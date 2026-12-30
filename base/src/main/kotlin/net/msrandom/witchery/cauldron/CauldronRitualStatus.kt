package net.msrandom.witchery.cauldron

import com.google.common.base.Suppliers
import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.core.particles.ParticleOptions
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.WitcheryParticles

// TODO Use sealed interface
class CauldronRitualStatus private constructor(val type: Type, private val problem: Failure?) {
    val failure get() = problem ?: throw IllegalStateException("CauldronRitualStatus::failure used on Type.$type and not Type.${Type.FAILED}")

    enum class Type {
        COMPLETE,
        ONGOING,
        FAILED,
    }

    class Failure(val particle: () -> ParticleOptions) {
        constructor(color: Int): this(Suppliers.memoize { ColorParticleOption.create(WitcheryParticles.coloredSmoke, color) }::get)

        companion object {
            @JvmField
            val REGISTRY = REGISTRIES.builtIn<Failure>(WitcheryResurrected.identifier("cauldron_ritual_failure_reason"))

            @JvmField
            val REGISTRAR = ContentRegistrar(REGISTRY, WitcheryResurrected.MOD_ID)

            @JvmField
            val TARGET_TOO_FAR = add("target_too_far", 0x008800)

            @JvmField
            val NO_COVEN = add("no_coven", 0x000088)

            @JvmField
            val INVALID_CIRCLES = add("invalid_circles", 0x880000)

            @JvmField
            val UNDERPOWERED = add("underpowered", 0xDD8800)

            @JvmField
            val OTHER_FAILURE = add("other", 0x880088)

            private fun add(name: String, color: Int): Failure {
                val failure = Failure(color)
                REGISTRAR.register(name) { failure }
                return failure
            }
        }
    }

    companion object {
        private val COMPLETE = CauldronRitualStatus(Type.COMPLETE, null)
        private val ONGOING = CauldronRitualStatus(Type.ONGOING, null)

        @JvmStatic
        fun success(complete: Boolean) = if (complete) {
            COMPLETE
        } else {
            ONGOING
        }

        @JvmStatic
        fun failure(failure: Failure?) = CauldronRitualStatus(Type.FAILED, failure)
    }
}
