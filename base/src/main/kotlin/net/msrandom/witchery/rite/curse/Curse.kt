package net.msrandom.witchery.rite.curse

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.msrandom.events.EventArgs
import net.msrandom.events.EventHandler
import net.msrandom.events.SimpleEventHandler
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.CheckMagicalImmunityEventArgs
import net.msrandom.witchery.WitcheryResurrected

abstract class Curse {
    companion object {
        @JvmField
        val REGISTRY = REGISTRIES.builtIn<Curse>(WitcheryResurrected.identifier("curse"))

        @JvmStatic
        val checkCurseImmunityEvent: EventHandler<LivingEntity, CheckMagicalImmunityEventArgs> = SimpleEventHandler()

        @JvmStatic
        val LivingEntity.isCurseImmune: Boolean
            get() {
                val args = CheckMagicalImmunityEventArgs()
                checkCurseImmunityEvent.accept(this, args)

                return args.isImmune
            }
    }

    abstract fun affectEntity(level: Int, entity: LivingEntity)
}
