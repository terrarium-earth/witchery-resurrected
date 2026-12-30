package net.msrandom.witchery.rite.effect

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Unit
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.item.crafting.SingleRecipeInput
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch

class RiteEffectBroiling(private val radius: Float, private val burnChance: Double) : SimpleRiteEffect() {
    override val type
        get() = WitcheryRiteEffectTypes.broiling

    override fun update(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        context: Unit,
    ): RiteStep.Result {
        val items = level.getEntitiesOfClass(
            ItemEntity::class.java,
            AABB(
                pos.x - radius + 0.5,
                pos.y.toDouble(),
                pos.z - radius + 0.5,
                pos.x + radius + 0.5,
                pos.y + 1.0,
                pos.z + radius + 0.5
            )
        )
        var count = 0
        for (item in items) {
            val container = SingleRecipeInput(item.item)

            val cookedStack = level.recipeManager.getRecipeFor(RecipeType.SMOKING, container, level)
                .map { it.value().assemble(container, level.registryAccess()) }
                .orElse(ItemStack.EMPTY)!!

            if (cookedStack.isEmpty) {
                continue
            }

            val size = item.item.count
            var burnCount = 0

            repeat(size) {
                if (level.random.nextDouble() < burnChance) {
                    ++burnCount
                }
            }

            item.discard()

            if (size - burnCount > 0) {
                cookedStack.count = size - burnCount
                val cookedEntity = ItemEntity(level, pos.x.toDouble(), pos.y + 0.05, pos.z.toDouble(), cookedStack)
                cookedEntity.setDeltaMovement(0.0, cookedEntity.deltaMovement.y, 0.0)
                level.addFreshEntity(cookedEntity)
            }

            if (burnCount > 0) {
                val burntEntity = ItemEntity(
                    level,
                    pos.x.toDouble(),
                    pos.y + 0.05,
                    pos.z.toDouble(),
                    ItemStack(Items.CHARCOAL, burnCount)
                )
                burntEntity.setDeltaMovement(0.0, burntEntity.deltaMovement.y, 0.0)
                level.addFreshEntity(burntEntity)
            }
            ++count
        }

        if (count == 0) {
            return RiteStep.Result.Abort
        }

        level.playSound(null, pos, SoundEvents.GHAST_SHOOT, SoundSource.PLAYERS, 0.5f, level.randomPitch)
        level.addNewParticles(
            ParticleTypes.FLAME,
            pos.x + 0.5,
            pos.y.toDouble(),
            pos.z + 0.5,
            count = 60,
            xOffset = 3.0,
            yOffset = 2.0
        )

        return RiteStep.Result.Complete
    }

    companion object {
        val CODEC: MapCodec<RiteEffectBroiling> = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.FLOAT.optionalFieldOf("radius", 5f).forGetter(RiteEffectBroiling::radius),
                Codec.DOUBLE.fieldOf("burn_chance").forGetter(RiteEffectBroiling::burnChance)
            ).apply(it, ::RiteEffectBroiling)
        }
    }
}
