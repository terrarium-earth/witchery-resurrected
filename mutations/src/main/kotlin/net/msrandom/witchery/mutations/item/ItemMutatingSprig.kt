package net.msrandom.witchery.mutations.item

import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.block.state.pattern.BlockPattern
import net.msrandom.witchery.mutations.BlockReplacement
import net.msrandom.witchery.mutations.MutationPattern
import net.msrandom.witchery.mutations.ProvidedBlockReplacement
import net.msrandom.witchery.mutations.RemoveBlockReplacement
import net.msrandom.witchery.mutations.mixin.DeathSoundAccessor
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.registry

class ItemMutatingSprig(properties: Properties) : Item(properties) {
    override fun onItemUseFirst(stack: ItemStack, context: UseOnContext): InteractionResult {
        val level = context.level

        if (level.isClientSide) {
            return InteractionResult.PASS
        }

        val pos = context.clickedPos
        val player = context.player
        val hand = context.hand

        val cache = BlockPattern.createLevelCache(level, false)

        val registry = level.registryAccess().registryOrThrow(MutationPattern.REGISTRY)
        val match = registry.firstNotNullOfOrNull { pattern ->
            pattern.match(pos, level, cache)
        }

        if (match != null) {
            for ((first, second) in match.blocks) {
                second.process(level, first)
            }

            for (entity in match.entities) {
                if (entity is LivingEntity) {
                    (entity as DeathSoundAccessor).callGetDeathSound()?.let {
                        entity.playSound(it, 0.5f, entity.randomPitch)
                    }
                }

                level.addNewParticles(ParticleTypes.ITEM_SLIME, entity.x, entity.y, entity.z, 0.0, 60, 3.0, 2.0)

                entity.remove(Entity.RemovalReason.KILLED)
            }

            match.pattern.sound.ifPresent {
                // TODO subtitles
                level.playSound(null, pos, it, SoundSource.PLAYERS, 0.5f, level.randomPitch)
            }

            match.pattern.particle.ifPresent {
                level.addNewParticles(it, pos.x + 0.5, pos.y.toDouble(), pos.z + 0.5, 0.0, 60, 3.0, 2.0)
            }

            match.pattern.postReplacements.ifPresent {
                for (i in it.toHeight downTo 0) {
                    val above = pos.above(i)
                    val entities = it.predicate.match(cache[above])

                    if (entities != null) {
                        val replacement = it.replacement.map<BlockReplacement> { ProvidedBlockReplacement(it, entities) }.orElse(RemoveBlockReplacement(entities))

                        replacement.process(level, above)

                        level.addNewParticles(ParticleTypes.ITEM_SLIME, above.x + 0.5, above.y.toDouble(), above.z + 0.5)
                    }
                }
            }

            player?.getItemInHand(hand)?.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand))
            return InteractionResult.SUCCESS
        }
        return InteractionResult.PASS
    }
}
