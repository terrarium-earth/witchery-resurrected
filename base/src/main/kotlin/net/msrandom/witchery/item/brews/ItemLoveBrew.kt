package net.msrandom.witchery.item.brews

import net.minecraft.core.BlockPos
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.goal.BreedGoal
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.monster.Drowned
import net.minecraft.world.entity.monster.Husk
import net.minecraft.world.entity.monster.Zombie
import net.minecraft.world.entity.monster.ZombieVillager
import net.minecraft.world.entity.monster.ZombifiedPiglin
import net.minecraft.world.entity.monster.piglin.AbstractPiglin
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.npc.VillagerType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.entity.ai.LoveBrewVillagerHandler
import net.msrandom.witchery.potion.PotionEnslaved
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent
import java.util.UUID

class ItemLoveBrew(properties: Properties) : ItemKettleBrew(properties) {
    override fun impact(
        level: Level,
        projectile: KettleBrewProjectile,
        hit: HitResult,
    ): Boolean {
        val r = if (projectile.owner.brewMastery) {
            5.0
        } else {
            4.0
        }

        val caster = projectile.owner as? Player
        var villagers = 0
        var piglin = 0
        var zombies = 0

        for (entity in level.getEntitiesOfClass(Mob::class.java, projectile.boundingBox.inflate(r, 2.0, r))) {
            val distance = entity.distanceToSqr(projectile.x, projectile.y, projectile.z)

            if (distance >= r * r) {
                continue
            }

            if (entity is Animal) {
                if (entity.isBaby || entity.isInLove) {
                    continue
                }

                fallInLove(entity, caster as? Player)
            } else if (entity is Villager) {
                if (entity.isBaby) {
                    continue
                }

                if (villagers >= 10) {
                    continue
                }

                ++villagers
                fallInLove(entity)
            } else if (entity is Zombie && !entity.isBaby && caster != null && PotionEnslaved.isMobEnslavedBy(entity, caster)) {
                if (zombies >= 10) {
                    continue
                }

                if (convertZombie(entity, caster)) {
                    ++zombies
                }
            } else if (entity is AbstractPiglin && !entity.isBaby && caster != null && PotionEnslaved.isMobEnslavedBy(entity, caster)) {
                if (piglin >= 10) {
                    continue
                }

                ++piglin
                fallInLove(entity)
            }
        }

        return true
    }

    override fun triggerTrap(level: Level, pos: BlockPos, entity: Entity, ownerId: UUID?, stack: ItemStack): Boolean {
        if (entity is Villager && !entity.isBaby) {
            fallInLove(entity)
            return true
        }

        if (entity is Animal && !entity.isBaby) {
            fallInLove(entity, null)
            return true
        }

        if (entity is Zombie && !entity.isBaby && PotionEnslaved.getMobEnslaverId(entity) != null && convertZombie(entity, null)) {
            return true
        }

        if (entity is AbstractPiglin && !entity.isBaby && PotionEnslaved.getMobEnslaverId(entity) != null) {
            fallInLove(entity)
            return true
        }

        return false
    }

    companion object {
        @JvmField
        val LOVE_BREW_OVERRIDE: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, WitcheryResurrected.identifier("love_brew_breeding_override"))

        @JvmStatic
        fun convertZombie(zombie: Zombie, caster: LivingEntity?): Boolean {
            if (zombie is ZombifiedPiglin || zombie is Drowned) {
                return false
            }

            val zombieVillager = if (zombie !is ZombieVillager) {
                zombie.convertTo(EntityType.ZOMBIE_VILLAGER, true)?.apply {
                    finalizeSpawn(
                        level() as ServerLevelAccessor,
                        level().getCurrentDifficultyAt(blockPosition()),
                        MobSpawnType.CONVERSION,
                        null,
                    )

                    if (zombie is Husk) {
                        villagerData.type = VillagerType.DESERT
                    }
                }
            } else {
                zombie
            }

            if (zombieVillager != null && !zombieVillager.isConverting) {
                zombieVillager.startConverting(caster?.uuid, zombieVillager.random.nextInt(2401) + 3600)

                return true
            }

            return false
        }

        @JvmStatic
        fun fallInLove(villager: Villager) {
            villager.brain.setActiveActivityIfPossible(LoveBrewVillagerHandler.loveBrewBreeding)
        }

        @JvmStatic
        fun fallInLove(animal: Animal, cause: Player?) {
            if (animal.type.`is`(LOVE_BREW_OVERRIDE) && animal.goalSelector.availableGoals.none { it.goal is BreedGoal }) {
                animal.goalSelector.addGoal(0, object : BreedGoal(animal, 1.0) {
                    private val targetingConditions: TargetingConditions =
                        TargetingConditions.forNonCombat().range(8.0).ignoreLineOfSight()

                    override fun canUse(): Boolean {
                        if (!this.animal.isInLove) {
                            return false
                        }

                        val animals = this.level.getNearbyEntities(
                            animal.javaClass,
                            targetingConditions,
                            this.animal,
                            this.animal.boundingBox.inflate(8.0),
                        )

                        var distance = Double.MAX_VALUE

                        for (target in animals) {
                            if (target.isInLove && !target.isPanicking && this.animal.distanceToSqr(target) < distance) {
                                this.partner = target
                                distance = this.animal.distanceToSqr(target)
                            }
                        }

                        return this.partner != null
                    }

                    override fun stop() {
                        super.stop()
                        animal.goalSelector.removeGoal(this)
                    }

                    @Suppress("UNCHECKED_CAST")
                    private fun <T> copyVariant(
                        animal: VariantHolder<T>,
                        partner: VariantHolder<*>,
                        baby: VariantHolder<*>
                    ) {
                        val variant = if (level.random.nextBoolean()) {
                            animal.variant
                        } else {
                            (partner as VariantHolder<T>).variant
                        }

                        try {
                            (baby as VariantHolder<T>).variant = variant
                        } catch (_: ClassCastException) {
                        }
                    }

                    override fun breed() {
                        val level = level as ServerLevel
                        val partner = partner!!
                        var baby: AgeableMob? = animal.type.create(level)!! as AgeableMob

                        if (animal is VariantHolder<*> && partner is VariantHolder<*> && baby is VariantHolder<*>) {
                            copyVariant(animal, partner, baby)
                        }

                        val event = BabyEntitySpawnEvent(animal, partner, baby)
                        val cancelled = NeoForge.EVENT_BUS.post(event).isCanceled()

                        baby = event.child

                        if (cancelled) {
                            animal.setAge(6000)
                            partner.setAge(6000)
                            animal.resetLove()
                            partner.resetLove()
                        } else if (baby != null) {
                            baby.isBaby = true
                            baby.moveTo(animal.x, animal.y, animal.z, 0.0f, 0.0f)
                            animal.finalizeSpawnChildFromBreeding(level, partner, baby)
                            level.addFreshEntityWithPassengers(baby)
                        }
                    }
                })
            }

            animal.age = 0
            animal.setInLove(cause)
        }

        @JvmStatic
        fun fallInLove(piglin: AbstractPiglin) {
            piglin.brain.setActiveActivityIfPossible(LoveBrewVillagerHandler.loveBrewBreeding)
        }
    }
}
