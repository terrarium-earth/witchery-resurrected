package net.msrandom.witchery.vampires.traits

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.core.BlockPos
import net.minecraft.core.BlockPos.MutableBlockPos
import net.minecraft.core.Direction
import net.minecraft.core.GlobalPos
import net.minecraft.core.Holder
import net.minecraft.core.SectionPos
import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.DamageTypeTags
import net.minecraft.util.Mth
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.npc.AbstractVillager
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BedBlock
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.*
import net.msrandom.witchery.integration.IntegrationManager.canVampireBeKilled
import net.msrandom.witchery.tags.hasCreatureTrait
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.transformation.PlayerTrait
import net.msrandom.witchery.transformation.PlayerTrait.Companion.levelUp
import net.msrandom.witchery.util.*
import net.msrandom.witchery.util.Cooldown.Companion.reset
import net.msrandom.witchery.util.playSoundAt
import net.msrandom.witchery.util.spawnPos
import net.msrandom.witchery.vampires.VampireTags
import net.msrandom.witchery.vampires.VampiresConfig
import net.msrandom.witchery.vampires.client.TransformationSounds
import net.msrandom.witchery.vampires.damage.VampireDamageTypes
import net.msrandom.witchery.vampires.entity.BloodContainer
import net.msrandom.witchery.vampires.entity.VampireAttributes
import net.msrandom.witchery.vampires.entity.VampireEntities
import net.msrandom.witchery.vampires.extensions.VampireDataExtensions
import net.msrandom.witchery.vampires.extensions.bloodPower
import net.msrandom.witchery.vampires.extensions.tryDecreaseBloodPower
import net.msrandom.witchery.vampires.item.ItemVampireClothes
import net.msrandom.witchery.vampires.potion.TransformationPotions
import net.msrandom.witchery.vampires.potion.TransformationPotions.isTransfixed
import java.util.*
import kotlin.jvm.optionals.getOrNull
import kotlin.math.ceil
import kotlin.math.ln
import kotlin.streams.asSequence

private val NIGHT_VISION_EFFECT = MobEffectInstance(
    MobEffects.NIGHT_VISION,
    MobEffectInstance.INFINITE_DURATION,
    0,
    true,
    false,
    false,
)

// TODO Avoid cast by making all blood-power related things to be a double
val Player.maxBloodPower: Int
    get() = getAttributeValue(VampireAttributes.bloodPower).toInt()

class VampirismPlayerTrait : PlayerTrait() {
    override fun clearPerLevelData(player: Player) {
        VampireDataExtensions.TIME_SPENT_IN_DARKNESS[player] = 0
        VampireDataExtensions.TIMES_DRANK_CLEANLY_FROM_VILLAGER[player] = 0
        VampireDataExtensions.TIMES_DRANK_CLEANLY_FROM_CAGED_VILLAGER[player] = 0
        VampireDataExtensions.BLAZES_DIRECTLY_KILLED[player] = 0
        VampireDataExtensions.SUN_GRENADES_TAKEN[player] = 0
        VampireDataExtensions.ULTIMATE[player] = Optional.empty()

        player.removeData(VampireDataExtensions.villagesVisited)
    }

    override fun levelUp(player: Player, trait: Holder<PlayerTrait>): Boolean {
        if (!super.levelUp(player, trait)) {
            return false
        }

        player.sendChatMessage("entity.${WitcheryVampires.MOD_ID}.vampire.level_up".asTranslated)
        player.playSoundAt(SoundEvents.PLAYER_LEVELUP)

        return true
    }

    override fun infect(player: Player, trait: Holder<PlayerTrait>): Boolean {
        if (!super.infect(player, trait)) {
            return false
        }

        VampireDataExtensions.BLOOD_POWER[player] = 125

        player.getCapability(BloodContainer.CAPABILITY)?.clear()

        // TODO subtitle
        player.playSound(
            TransformationSounds.ENTITY_VAMPIRE_POOF,
            0.5f,
            player.randomPitch,
        )

        player.level().addNewParticles(
            ParticleTypes.SMOKE,
            player.x,
            player.y,
            player.z,
            xOffset = 0.8,
            yOffset = 1.5,
        )

        return true
    }

    override fun reset(player: Player, trait: Holder<PlayerTrait>) {
        super.reset(player, trait)

        if (WitcheryDataExtensions.playerForm[player].getOrNull()?.`is`(TransformationCreatureForms.BAT) == true) {
            WitcheryDataExtensions.playerForm[player] = Optional.empty()
        }

        VampireDataExtensions.BLOOD_POWER[player] = 0

        player.getCapability(BloodContainer.CAPABILITY)?.let {
            it.set(it.maxQuantity / 10)
        }

        VampireDataExtensions.ULTIMATE[player] = Optional.empty()
    }
}

fun Player.drinkHumanBlood(quantity: Int) {
    if (bloodPower < maxBloodPower) {
        bloodPower = (bloodPower + quantity).coerceAtMost(maxBloodPower)
        if (VampiresConfig.allowVampireQuests && getTraitLevel(VampiresPlayerTraits.vampirism) == 1 && bloodPower == maxBloodPower) {
            levelUp(VampiresPlayerTraits.vampirism)
        }
    }
}

fun drinkBlood(player: Player, target: Entity?, vampireLevel: Int) {
    if (target !is LivingEntity) {
        return
    }

    val r = if (target.isTransfixed()) {
        2.1f
    } else {
        1.3f
    }

    if (target.distanceToSqr(player.x, target.y, player.z) > r * r) {
        return
    }

    val drinkAmount = if (ItemVampireClothes.isDrinkBoostActive(player)) {
        15
    } else {
        10
    }

    /* TODO (werewolves)
if (WitcheryTransformations.LYCANTHROPY in target.creatureTraits) {
    player.hurt(DamageSource(level.damageSources().magic().getDamageType(), player), 4.0f)
    player.world.playSound(
        null,
        target.x,
        target.y + target.height * 0.8,
        target.z,
        TransformationSounds.ENTITY_VAMPIRE_BLOOD_DRINK,
        player.soundSource,
        0.5f,
        player.randomPitch
    )
    player.world.addNewParticles(ParticleTypes.FLAME, target.x, target.y + target.height * 0.8, target.z, 0.0, 20, 0.5, 0.2)
} else {*/

    var drankBlood = false
    target.getCapability(BloodContainer.CAPABILITY)?.let { bloodContainer ->
        val amount = if (WitcheryDataExtensions.playerForm[player].isEmpty) {
            drinkAmount
        } else {
            2
        }

        player.drinkHumanBlood(bloodContainer.take(amount, player))
        drankBlood = true

        if (bloodContainer.notifyWitnesses) {
            checkWitnesses(player, target)
        }

        if (target !is Villager) {
            return@let
        }

        if (vampireLevel == 2) {
            if (bloodContainer.currentQuantity in 250..280) {
                val timesDrank =
                    VampireDataExtensions.TIMES_DRANK_CLEANLY_FROM_VILLAGER[player]

                if (timesDrank >= 5) {
                    player.levelUp(VampiresPlayerTraits.vampirism)
                } else {
                    player.playSoundAt(
                        SoundEvents.NOTE_BLOCK_PLING,
                        volume = 1f,
                        pitch = 1f,
                    )
                    VampireDataExtensions.TIMES_DRANK_CLEANLY_FROM_VILLAGER[player] =
                        timesDrank + 1
                }
            } else if (bloodContainer.currentQuantity < 240) {
                VampireDataExtensions.TIMES_DRANK_CLEANLY_FROM_VILLAGER[player] = 0
            }
        } else if (vampireLevel == 8 && player.canLevelUp && villagerInCage(target)) {
            if (bloodContainer.currentQuantity in 250..280) {
                val timesDrank =
                    VampireDataExtensions.TIMES_DRANK_CLEANLY_FROM_CAGED_VILLAGER[player]

                if (timesDrank >= 5) {
                    player.levelUp(VampiresPlayerTraits.vampirism)
                } else {
                    player.playSoundAt(
                        SoundEvents.NOTE_BLOCK_PLING,
                        volume = 1f,
                        pitch = 1f,
                    )
                    VampireDataExtensions.TIMES_DRANK_CLEANLY_FROM_CAGED_VILLAGER[player] =
                        timesDrank + 1
                }
            } else if (bloodContainer.currentQuantity < 240) {
                VampireDataExtensions.TIMES_DRANK_CLEANLY_FROM_CAGED_VILLAGER[player] = 0
            }
        }
    } ?: run {
        if (target is Animal) {
            drankBlood = true
            target.hurt(
                player.damageSources().source(DamageTypes.MAGIC, player),
                1.0f,
            )

            val maximum = Mth.ceil(player.maxBloodPower * 0.25f)
            val bloodPower = player.bloodPower
            if (bloodPower < maximum) {
                player.bloodPower = (bloodPower + 2).coerceAtMost(maximum)
            }
        }
    }

    if (drankBlood) {
        player.level().playSound(
            null,
            target.x,
            target.y + target.bbHeight * 0.8,
            target.z,
            TransformationSounds.ENTITY_VAMPIRE_BLOOD_DRINK,
            player.soundSource,
            0.5f,
            player.randomPitch
        )
        player.level().addNewParticles(
            DustParticleOptions.REDSTONE,
            target.x,
            target.y + target.bbHeight * 0.8,
            target.z,
            xOffset = 0.5,
            yOffset = 0.2
        )
    }
    // }
}

fun Player.useMesmerize(target: Entity) {
    if (target !is AbstractVillager && target !is Player) {
        playSoundAt(WitcherySounds.GENERIC_FAILURE, volume = 1f, pitch = 0.5f)
        return
    }

    if (target.isTransfixed()) {
        playSoundAt(WitcherySounds.GENERIC_FAILURE, volume = 1f, pitch = 0.5f)
        return
    }

    if (!tryDecreaseBloodPower(VampireAbility.TRANSFIX.initialCost)) {
        playSoundAt(WitcherySounds.GENERIC_FAILURE, volume = 1f, pitch = 0.5f)
        return
    }

    val vampireLevel = getTraitLevel(VampiresPlayerTraits.vampirism)

    val offsetFactor = if (ItemVampireClothes.isMesmeriseBoostActive(this)) {
        3
    } else {
        0
    }

    val extraDuration = ((vampireLevel - 4) / 2).coerceAtLeast(0) + 5
    val duration = ((vampireLevel / 2) + extraDuration + offsetFactor) * 20

    // TODO (release, villages) Check villager guards & wandering traders
    if (vampireLevel >= 8 && target is AbstractVillager) {
        val brain = target.brain

        target.addEffect(MobEffectInstance(TransformationPotions.mesmerized, duration), this)

        brain.setMemory(WitcheryVampires.mesmerizerMemory, uuid)
        brain.setDefaultActivity(WitcheryVampires.mesmerizedActivity)
        brain.setActiveActivityIfPossible(WitcheryVampires.mesmerizedActivity)
    } else {
        target.addEffect(MobEffectInstance(TransformationPotions.transfixed, duration), this)
    }

    level().playSound(
        null,
        blockPosition(),
        TransformationSounds.ENTITY_VAMPIRE_HYPNOSIS,
        soundSource,
        0.5f,
        1.0f,
    )
}

private fun useSpeed(player: Player, vampireLevel: Int) {
    if (!WitcheryDataExtensions.playerForm[player].isEmpty) {
        player.playSoundAt(WitcherySounds.GENERIC_FAILURE)
        return
    }

    val effect = player.getEffect(MobEffects.MOVEMENT_SPEED)

    val currentLevel = if (effect == null) {
        0
    } else {
        Mth.ceil(ln(effect.amplifier + 1.0) / ln(2.0))
    }

    if (currentLevel > ceil((vampireLevel - 3) / 2.0)) {
        player.playSoundAt(WitcherySounds.GENERIC_FAILURE)
        return
    }

    if (!player.tryDecreaseBloodPower(VampireAbility.SPEED.initialCost)) {
        player.playSoundAt(WitcherySounds.GENERIC_FAILURE)
        return
    }

    player.playSoundAt(SoundEvents.FIRE_EXTINGUISH)

    val speedAmplifier = if (effect == null) {
        1
    } else {
        (effect.amplifier + 1) * 2 - 1
    }

    val duration = if (effect == null) {
        200
    } else {
        effect.duration + 60
    }

    player.addEffect(
        MobEffectInstance(
            MobEffects.MOVEMENT_SPEED,
            duration,
            speedAmplifier,
            true,
            true,
        )
    )

    player.addEffect(
        MobEffectInstance(
            MobEffects.JUMP,
            duration,
            currentLevel + 1,
            true,
            true,
        )
    )
}

private fun Player.toggleBatForm() {
    val form = WitcheryDataExtensions.playerForm[this].getOrNull()

    if (form == null && tryDecreaseBloodPower(VampireAbility.BAT.initialCost)) {
        playSoundAt(SoundEvents.FIRE_EXTINGUISH)

        val bat = registryAccess().registry(PlayerForm.REGISTRY).flatMap<Holder<PlayerForm>> { it.getHolder(TransformationCreatureForms.BAT) }

        WitcheryDataExtensions.playerForm[this] = bat
    } else if (form != null && form.`is`(TransformationCreatureForms.BAT)) {
        playSoundAt(SoundEvents.FIRE_EXTINGUISH)
        WitcheryDataExtensions.playerForm[this] = Optional.empty()
    } else {
        playSoundAt(WitcherySounds.GENERIC_FAILURE)
    }
}

private fun Player.toggleNightVision() {
    if (!level().isClientSide) {
        if (NIGHT_VISION_EFFECT !in activeEffects) {
            addEffect(MobEffectInstance(NIGHT_VISION_EFFECT))
        } else {
            removeEffect(MobEffects.NIGHT_VISION)
        }
    }
}

private fun Player.consumeCharges(ultimate: VampireUltimate) {
    if (abilities.instabuild) {
        return
    }

    if (ultimate.charges == 1) {
        VampireDataExtensions.ULTIMATE[this] = Optional.empty()
    } else {
        VampireDataExtensions.ULTIMATE[this] = Optional.of(ultimate.copy(charges = ultimate.charges - 1))
    }
}

private fun Player.useUltimate() {
    val ultimate = VampireDataExtensions.ULTIMATE[this].getOrNull()

    if (ultimate == null || WitcheryDataExtensions.playerForm[this].isPresent) {
        playSoundAt(WitcherySounds.GENERIC_FAILURE)
        return
    }

    when (ultimate.type) {
        VampireUltimate.Type.CALL_STORM -> {
            val level = level() as ServerLevel
            if (!level.isRaining) {
                val time: Int = (level().random.nextInt(600) + 300) * 20
                level.setWeatherParameters(0, time, true, true)
                playSoundAt(SoundEvents.FIRE_EXTINGUISH)
                consumeCharges(ultimate)
            } else {
                playSoundAt(WitcherySounds.GENERIC_FAILURE)
            }
        }

        VampireUltimate.Type.BAT_SWARM -> {
            var i = 0

            while (i < 15) {
                level().summonEntity(
                    VampireEntities.attackBat,
                    MobSpawnType.TRIGGERED,
                    blockPosition().above(3),
                    1,
                    4,
                ) {
                    playSound(TransformationSounds.ENTITY_VAMPIRE_POOF, 0.5f, randomPitch)

                    level().addNewParticles(
                        ParticleTypes.SMOKE,
                        x,
                        y,
                        z,
                        yOffset = bbHeight.toDouble(),
                    )

                    setOwner(this@useUltimate)
                    isResting = false
                }

                ++i
            }

            consumeCharges(ultimate)
        }

        VampireUltimate.Type.TELEPORT -> {
            var done = false
            val home: GlobalPos = (this as ServerPlayer).spawnPos

            if (home.dimension == level().dimension()) {
                val pos = BedBlock.findStandUpPosition(
                    type,
                    level(),
                    home.pos,
                    direction,
                    yRot,
                ).getOrNull() ?: Vec3.atBottomCenterOf(home.pos)

                if (distanceToSqr(pos.x, y, pos.z) <= 36.0) {
                    val sectionPos = SectionPos.of(this)

                    // TODO
                    //  x > 0 does not mean we're in the village.
                    //  x = 0 means there are village POIs in the section.
                    //  There is no guaranteed center of the village, except maybe picking the center between all grouped x = 0 sections
                    //  We... probably want a village in the 32 section radius, but how do we tell if it's part of the village?
                    //  x = 0 could be too far, x <= radius could mean in the village, but could also just mean a section around the village
                    //  isCloseToVillage is used with values 1, 2, and 6. So I guess radius/3 distance is typically close enough to be in the village.
                    //  ServerLevel considers x <= 1 to be in the village
                    //  Should probably follow that definition. If x <= 1 or 2, we're inside the village.
                    //   And, we can pick the center of x = 0
                    // 512?
                    val village = SectionPos.cube(sectionPos, 32).asSequence().filter {
                        (level() as ServerLevel).isVillage(it)
                    }.minByOrNull {
                        sectionPos.distSqr(it)
                    }

                    if (village != null) {
                        val townPos = village.center()
                        if (teleport(Vec3.atBottomCenterOf(townPos), home.dimension, this)) {
                            done = true
                        }
                    }
                } else {
                    if (teleport(pos, home.dimension, this)) {
                        done = true
                    }
                }
            }

            if (!done) {
                playSoundAt(WitcherySounds.GENERIC_FAILURE)
            } else {
                consumeCharges(ultimate)
            }
        }
    }
}

val Player.canLevelUp get() =
    VampiresConfig.allowVampireQuests &&
            getTraitLevel(VampiresPlayerTraits.vampirism) < VampireDataExtensions.BOOK_PAGES_READ[this] + 3

fun triggerSelectedPower(player: Player) {
    val vampireLevel = player.getTraitLevel(VampiresPlayerTraits.vampirism)
    val selectedPower = VampireDataExtensions.SELECTED_ABILITY[player].getOrNull() ?: return

    val cooldown = VampireDataExtensions.ABILITY_COOLDOWN[player]

    if (!cooldown.isReady(player.level())) {
        player.playSoundAt(WitcherySounds.GENERIC_FAILURE)
        return
    }

    VampireDataExtensions.ABILITY_COOLDOWN.reset(player)

    if (vampireLevel < selectedPower.levelCap) {
        player.playSoundAt(WitcherySounds.GENERIC_FAILURE)
        return
    }

    when (selectedPower) {
        VampireAbility.NIGHT_VISION -> player.toggleNightVision()
        VampireAbility.SPEED -> useSpeed(player, vampireLevel)
        VampireAbility.BAT -> player.toggleBatForm()
        else -> player.useUltimate()
    }
}

private fun checkWitnesses(player: Player, victim: LivingEntity) {
    /*
    // TODO (villages)
    for (guard in victim.world.getEntitiesOfClass(EntityVillageGuard::class.java, victim.boundingBox.inflate(16.0, 8.0, 16.0))) {
        if (!guard.hasEffect(TransformationPotions.mesmerized) && guard.sensing.hasLineOfSight(victim)) {
            guard.target = player
        }
    }*/
}

private fun villagerInCage(target: Villager): Boolean {
    val pos = target.blockPosition()
    val mutable = pos.mutable()
    for (x in -1..1) {
        for (z in -1..1) {
            if (isCaged(target.level(), mutable.move(Direction.EAST, x).move(Direction.SOUTH, z))) {
                return true
            }

            mutable.set(pos)
        }
    }
    return false
}

private fun isCaged(world: Level, mutable: MutableBlockPos): Boolean {
    var barCount = 0
    val pos = mutable.immutable()

    for (y in 0..1) {
        for (x in -1..1) {
            for (z in -1..1) {
                if (x == 0 && z == 0) {
                    continue
                }
                val ironBarPos = mutable.move(Direction.EAST, x).move(Direction.SOUTH, z).move(Direction.UP, y)

                if (world.getBlockState(ironBarPos).isOf(Blocks.IRON_BARS)) {
                    ++barCount
                }

                mutable.set(pos)
            }
        }
    }

    if (barCount < 15) {
        return false
    }

    var woodCount = 0
    mutable.move(Direction.UP, 2)

    for (x in -1..1) {
        for (z in -1..1) {
            val woodPos = mutable.move(Direction.EAST, x).move(Direction.SOUTH, z)

            if (!canReplace(world, woodPos, null, true)) {
                ++woodCount
            }

            mutable.set(pos)
            mutable.move(Direction.UP, 2)
        }
    }

    return woodCount >= 9
}

fun Player.teleport(
    position: Vec3,
    dimension: ResourceKey<Level>,
    entity: Entity
): Boolean {
    val targetWorld = server!!.getLevel(dimension)!!
    val original = BlockPos.containing(position).above()
    val current = original.mutable()

    if (
        current.y < level().maxBuildHeight - 5 &&
        !canReplace(targetWorld, current, null, true) &&
        canReplace(targetWorld, current.move(Direction.UP), null, true) &&
        canReplace(targetWorld, current.move(Direction.UP), null, true)
    ) {
        TeleportationUtil.teleport(current.move(Direction.DOWN), dimension, entity)
        return true
    }

    for (i in 0..15) {
        current.set(original)
        current.move(Direction.DOWN, i)

        if (
            i > 0 &&
            current.y > level().minBuildHeight + 1 &&
            !canReplace(targetWorld, current, null, true) &&
            canReplace(targetWorld, current.move(Direction.UP), null, true) &&
            canReplace(targetWorld, current.move(Direction.UP), null, true)
        ) {
            TeleportationUtil.teleport(current.move(Direction.DOWN), dimension, entity)
            return true
        }
    }

    return false
}

fun Entity?.isVampire(): Boolean {
    if (this == null) {
        return false
    }

    return hasCreatureTrait(VampireTags.VAMPIRE)
}

fun checkForVampireDeath(creature: LivingEntity, source: DamageSource): Boolean {
    val level = creature.level()
    var dead = false
    // TODO Replace most of this with a damage type tag
    if (source.`is`(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.isCreativePlayer) {
        dead = true
    } else if (source.`is`(DamageTypeTags.IS_FIRE) || source.`is`(VampireDamageTypes.VAMPIRE_FIRE)) {
        dead = if (ItemVampireClothes.isExtendedFlameProtectionActive(creature)) {
            level.random.nextInt(4) == 0
        } else {
            !ItemVampireClothes.isFlameProtectionActive(creature) || level.random.nextInt(4) != 0
        }
    } else if (source.`is`(VampireDamageTypes.SUN) || source.`is`(BoilDamage.DAMAGE_TYPE) || source.`is`(VampireDamageTypes.STAKE)) {
        dead = true
    } else if (creature is Player && canVampireBeKilled(creature)) {
        dead = true
    } else if (source.`is`(DamageTypes.IN_WALL)) {
        dead = true
    } else if (source.entity.let { it is LivingEntity && (/*it in WitcheryTransformations.TRANSFORMED_LYCANTHROPE || */it.isVampire() || it.isBoss) }) {
        dead = true
    }/* else if (WitcheryTransformations.LYCANTHROPY in creature.creatureTraits && EntityWolfman.isSilverDamage(source)) {
        TODO (release, lycanthropy)
        dead = true
    }*/

    if (!dead) {
        creature.health = 1.0f
        if (creature is Player) {
            creature.causeFoodExhaustion(5.0f)
        }
        if (source.`is`(DamageTypeTags.IS_EXPLOSION) && level.random.nextInt(4) == 0) {
            creature.igniteForSeconds(2f)
        }
        return true
    }
    return false
}

fun LivingEntity.isInSunlight(): Boolean {
    val dimensionType = level().dimensionTypeRegistration().value()
    // TODO (dreams, torment) tag
    if (/*WitcheryDimensions.SPIRIT_WORLD.isInDimension(this) || WitcheryDimensions.TORMENT.isInDimension(this) ||*/ !dimensionType.hasSkyLight || dimensionType.hasCeiling || !level().isDay) {
        return false
    }

    val pos = blockPosition()
    val biome = level().getBiome(pos)
    return !biome.`is`(VampireTags.NIGHT_BIOMES) &&
            (!level().isRaining || !biome.value().hasPrecipitation()) &&
            level().canSeeSky(pos.offset(0, Mth.ceil(bbHeight), 0))
}
