package net.msrandom.witchery.entity.ai

import com.google.common.collect.ImmutableList
import com.mojang.datafixers.util.Pair
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.AgeableMob
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.SpawnGroupData
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.monster.piglin.AbstractPiglin
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.schedule.Activity
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent

object LoveBrewVillagerHandler {
    val activityRegistrar = ContentRegistrar(Registries.ACTIVITY, WitcheryResurrected.MOD_ID)

    val loveBrewBreeding by activityRegistrar.registering {
        Activity("${WitcheryResurrected.MOD_ID}_love_brew_breeding")
    }

    @SubscribeEvent
    fun onEntityJoinWorld(event: EntityJoinLevelEvent) {
        val entity = event.entity

        if (entity is Villager) {
            @Suppress("UNCHECKED_CAST")
            val brain = entity.brain as Brain<Villager>

            brain.addActivity(
                loveBrewBreeding,
                ImmutableList.of(
                    Pair.of(
                        0,
                        LoveBrewMakeLoveBehavior<Villager>({ level, partner ->
                            entity.getBreedOffspring(level, partner as AgeableMob)?.apply {
                                setAge(-24000)
                            }
                        }, {
                            it is AgeableMob && it.type == EntityType.VILLAGER && !it.isBaby
                        })
                    )
                ),
            )

            return
        }

        if (entity is AbstractPiglin) {
            @Suppress("UNCHECKED_CAST")
            val brain = entity.brain as Brain<out AbstractPiglin>

            brain.addActivity(
                loveBrewBreeding,
                ImmutableList.of(
                    Pair.of(
                        0,
                        LoveBrewMakeLoveBehavior<AbstractPiglin>({ level, partner ->
                            val piglin = EntityType.PIGLIN.create(level)!!

                            piglin.isBaby = true

                            piglin.finalizeSpawn(
                                level,
                                level.getCurrentDifficultyAt(entity.blockPosition()),
                                MobSpawnType.BREEDING,
                                null as SpawnGroupData?,
                            )

                            piglin
                        }, {
                            it is AbstractPiglin && !it.isBaby
                        })
                    )
                ),
            )
        }
    }
}
