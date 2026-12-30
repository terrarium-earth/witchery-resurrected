package net.msrandom.witchery.spell

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.allowedToSet
import net.msrandom.witchery.util.asTipKey
import net.msrandom.witchery.util.isBlockBreakable
import net.msrandom.witchery.util.isAir
import net.msrandom.witchery.util.makeDescriptionId
import java.util.function.BiConsumer
import java.util.function.Consumer
import kotlin.math.pow

abstract class SpellEffect @JvmOverloads constructor(private val chargeCost: Int = 1, val isCurse: Boolean = false) {
    val descriptionId
        get() = makeDescriptionId("spell", REGISTRY.getKey(this)!!)

    val infoKey
        get() = descriptionId.asTipKey

    val description
        get() = descriptionId.asTranslated

    abstract fun perform(world: Level, player: Player, level: Int)

    open fun getChargeCost(player: Player, level: Int) =
        Mth.floor(2.0.pow(level - 1.0) * chargeCost)

    companion object {
        @JvmField
        val REGISTRY = REGISTRIES.builtIn<SpellEffect>(WitcheryResurrected.identifier("spell_effect"))

        @JvmStatic
        protected fun applyEntityEffect(world: Level, hit: HitResult, spell: Entity, radius: Double, effect: Consumer<LivingEntity>) {
            if (radius == 0.0) {
                if (hit !is EntityHitResult) {
                    return
                }

                val target = hit.entity

                if (target !is LivingEntity) {
                    return
                }

                effect.accept(target)
            } else {
                for (entity in world.getEntitiesOfClass(LivingEntity::class.java, spell.boundingBox.inflate(radius))) {
                    if (entity.distanceToSqr(spell) <= radius * radius) {
                        effect.accept(entity)
                    }
                }
            }
        }

        @JvmStatic
        protected fun applyBlockEffect(
            world: Level,
            actor: Entity?,
            playerInitiated: Boolean,
            hit: BlockHitResult,
            radius: Int,
            effect: BiConsumer<BlockPos, BlockState>
        ) {
            val pos = hit.blockPos
            val side = hit.direction
            if (radius == 1) {
                val state = world.getBlockState(pos)
                if (!world.isAir(pos, state) && world.allowedToSet(actor, playerInitiated, pos, state) && world.isBlockBreakable(actor, playerInitiated, pos, state)) {
                    effect.accept(pos, state)
                }
            } else {
                val r = (radius - 1).coerceAtMost(3)

                for (a in -r..r) {
                    for (b in -r..r) {
                        val p = when (side.axis) {
                            Direction.Axis.X -> pos.offset(a, b, 0)
                            Direction.Axis.Z -> pos.offset(0, a, b)
                            else -> pos.offset(a, 0, b)
                        }

                        val state = world.getBlockState(p)
                        if (!world.isAir(p, state) && world.allowedToSet(actor, playerInitiated, p, state) && world.isBlockBreakable(actor, playerInitiated, p, state)) {
                            effect.accept(p, state)
                        }
                    }
                }
            }
        }
    }
}
