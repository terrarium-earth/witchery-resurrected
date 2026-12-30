package net.msrandom.witchery.ritual

import net.minecraft.core.BlockPos
import net.minecraft.util.FastColor
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.BlockCircleGlyph
import net.msrandom.witchery.cauldron.BrewItemDataManager
import net.msrandom.witchery.init.WitcheryParticles.naturePower
import net.msrandom.witchery.particle.NaturePowerParticleOptions
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.util.findCircleBlocks
import net.neoforged.bus.api.IEventBus

abstract class SmallRitual(val circle: RitualCircle, vararg val items: () -> Item) {
    abstract fun activate(level: Level, item: ItemEntity, stack: ItemStack, position: BlockPos): Result

    fun addParticles(level: Level, pos: Vec3, age: Int, needsPower: Boolean) {
        val item = circle.glyph.asItem()

        val color = if (item == Items.AIR) {
            0x00E696
        } else {
            BrewItemDataManager.getColor(item)
        }

        val red = FastColor.ARGB32.red(color)
        val green = FastColor.ARGB32.green(color)
        val blue = FastColor.ARGB32.blue(color)

        val distance = if (needsPower) {
            0.0
        } else {
            (RITUAL_TICKS - age) / RITUAL_TICKS.toDouble()
        }

        val particles = if (needsPower) {
            4
        } else {
            ((age * 10) / RITUAL_TICKS).coerceIn(5, 10)
        }

        val random = level.random

        repeat(particles + 1) {
            val colorModifier = random.nextFloat() * 0.6f + 0.4f
            val xPos = random.nextDouble() * 0.8 - 0.4
            val zPos = random.nextDouble() * 0.8 - 0.4
            val color = FastColor.ARGB32.color(0xFF, (red * colorModifier).toInt(), (green * colorModifier).toInt(), (blue * colorModifier).toInt())

            val lifetime = if (needsPower) {
                random.nextInt(5) + 1
            } else {
                random.nextInt(10) + 10
            }

            level.addParticle(
                NaturePowerParticleOptions(
                    naturePower,
                    color,
                    lifetime = lifetime,
                    gravity = 0.25f,
                    scale = random.nextFloat() * 0.2f + 0.5f,
                    speed = distance + 0.5,
                    canMove = true,
                    isCircling = true,
                ),
                pos.x + xPos,
                pos.y + 0.4,
                pos.z + zPos,
                random.nextDouble() * 0.08 - 0.04,
                random.nextDouble() * 0.05 + 0.08,
                random.nextDouble() * 0.08 - 0.04,
            )
        }
    }

    companion object {
        const val RITUAL_TICKS = 80

        @JvmField
        val REGISTRY = REGISTRIES.builtIn<SmallRitual>(WitcheryResurrected.identifier("small_ritual"))

        @JvmStatic
        val smallRituals by lazy {
            REGISTRY
                .asSequence()
                .flatMap { ritual -> ritual.items.map { it() to ritual } }
                .groupBy { it.first }
                .mapValues { (_, rituals) ->
                    rituals.map { it.second }
                }
        }

        fun bootstrap(bus: IEventBus) {
            val initializer = ContentRegistrar(REGISTRY, WitcheryResurrected.MOD_ID)

            initializer.register("bind_waystone", ::BindWaystoneRitual)
            initializer.register("transpose", ::TransposeRitual)
            initializer.register("find_structure", ::FindStructureRitual)

            initializer.initialize(bus)
        }
    }

    enum class Result {
        EXPLODE, DONE, NO_POWER
    }

    data class ActiveRitual(
        val type: SmallRitual,
        val pos: BlockPos,
        val start: Int,
    ) {
        fun reset(level: Level) {
            findCircleBlocks(pos, type.circle.size) { pos ->
                val state = level.getBlockState(pos)
                if (!state.properties.contains(BlockCircleGlyph.ACTIVE)) {
                    return@findCircleBlocks false
                }
                level.setBlockAndUpdate(pos, state.setValue(BlockCircleGlyph.ACTIVE, false))
                true
            }
        }
    }
}
