package net.msrandom.witchery.covens.entity

import net.msrandom.witchery.covens.WitcheryCovens
import com.google.common.collect.ImmutableMap
import com.mojang.serialization.Dynamic
import com.mojang.serialization.MapCodec
import net.minecraft.ChatFormatting
import net.minecraft.Util
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.GlobalPos
import net.minecraft.core.Holder
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.DebugPackets
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.DamageTypeTags
import net.minecraft.util.Mth
import net.minecraft.util.random.SimpleWeightedRandomList
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.ai.village.poi.PoiTypes
import net.minecraft.world.entity.monster.RangedAttackMob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.ThrownPotion
import net.minecraft.world.entity.schedule.Activity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.block.entity.MAX_COVEN_SIZE
import net.msrandom.witchery.covens.entity.ai.CovenWitchAi
import net.msrandom.witchery.entity.EntitySpellEffect
import net.msrandom.witchery.entity.WitchEntity
import net.msrandom.witchery.entity.WitchEntity.Companion.doWitchAttack
import net.msrandom.witchery.entity.familiar.activeFamiliarType
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryPointsOfInterest
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.WitcherySpellEffects
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.spell.ProjectileSpellEffect
import net.msrandom.witchery.symbology.item.SymbologyItems
import net.msrandom.witchery.util.*
import java.util.*
import java.util.function.Predicate
import kotlin.jvm.optionals.getOrNull
import kotlin.math.sqrt

@Suppress("UNCHECKED_CAST")
class EntityCovenWitch(type: EntityType<EntityCovenWitch>, world: Level) : TamableAnimal(type, world), RangedAttackMob, WitchEntity, VariantHolder<Holder<CovenWitchVariant>> {
    private var quest: Holder<CovenQuest>? = null
    private var lifetime = -1
    private var plottingRevenge = false

    private var questOfferedTo by QUEST_OFFER.orNull()
    private var isQuestAccepted by QUEST_ACCEPTED

    override var lastItem: ItemStack = ItemStack.EMPTY
    override var isDrinkingPotion: Boolean by DRINKING_POTION
    override var potionUseTimer = 0

    val isAssignedToPlayer
        get() = questOfferedTo != null && isQuestAccepted

    init {
        setCanPickUpLoot(true)
    }

    override fun wantsToPickUp(stack: ItemStack): Boolean {
        return super.wantsToPickUp(stack) && stack.`is`(SymbologyItems.mysticBranch)
    }

    override fun setVariant(variant: Holder<CovenWitchVariant>) {
        entityData[VARIANT] = variant
    }

    override fun getVariant(): Holder<CovenWitchVariant> = entityData[VARIANT]

    private fun playWitchTalk() {
        val sound = if (random.nextBoolean()) {
            WitcherySounds.ENTITY_BABA_DEATH.value()
        } else {
            WitcherySounds.ENTITY_BABA_AMBIENT.value()
        }

        playSound(sound, 1f, 1f)
    }

    override fun finalizeSpawn(
        level: ServerLevelAccessor,
        difficulty: DifficultyInstance,
        spawnType: MobSpawnType,
        spawnGroupData: SpawnGroupData?
    ): SpawnGroupData? {
        registryAccess().registryOrThrow(CovenWitchVariant.REGISTRY).getRandom(random).ifPresent(::setVariant)

        customName = CovenWitchData.pickName(random, variant)

        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData)
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        val registry = registryAccess().registryOrThrow(CovenWitchVariant.REGISTRY)
        builder.define(VARIANT, registry.getHolder(CovenWitchVariant.DEFAULT).or(registry::getAny).orElseThrow())
        builder.define(DRINKING_POTION, false)
        builder.define(QUEST_OFFER, Optional.empty())
        builder.define(QUEST_ACCEPTED, false)
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)
        tag.putString("variant", variant.key!!.location().toString())
        tag.putBoolean("QuestAccepted", isQuestAccepted)
        tag.putInt("Lifetime", lifetime)
        tag.putBoolean("PlottingRevenge", plottingRevenge)

        questOfferedTo?.let { tag.putUUID("QuestOffered", it) }

        quest?.key?.let {
            tag.putString("Quest", it.location().toString())
        }
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)

        val loadedVariant = registryAccess().registry(CovenWitchVariant.REGISTRY).flatMap {
            it.getHolder(ResourceLocation.parse(tag.getString("variant")))
                .or { it.getHolder(CovenWitchVariant.DEFAULT) }
        }.getOrNull()

        if (loadedVariant != null) {
            variant = loadedVariant
        }

        isQuestAccepted = tag.getBoolean("QuestAccepted")

        if (tag.contains("Lifetime")) {
            lifetime = tag.getInt("Lifetime")
        }

        plottingRevenge = tag.getBoolean("PlottingRevenge")

        questOfferedTo = if (tag.contains("QuestOffered")) {
            tag.getUUID("QuestOffered")
        } else {
            null
        }

        if (tag.contains("Quest")) {
            registryAccess().registryOrThrow(CovenQuest.REGISTRY).getHolder(ResourceLocation.parse(tag.getString("Quest"))).ifPresent {
                quest = it
            }
        } else {
            quest = null
        }
    }

    fun setLifetime(lifetime: Int) {
        this.lifetime = lifetime
    }

    override fun getBrain() = super.getBrain() as Brain<EntityCovenWitch>

    override fun brainProvider(): Brain.Provider<EntityCovenWitch> {
        val sensorTypes = listOf<SensorType<out Sensor<in EntityCovenWitch>>>(
            CovenWitchAi.ownerLastHurtSensor,
            SensorType.NEAREST_LIVING_ENTITIES,
            SensorType.NEAREST_BED,
            SensorType.HURT_BY,
        )

        return Brain.provider(listOf(
            CovenWitchAi.ownerLastHurtEntity,
            CovenWitchAi.timeOwnerLastHurt,
            MemoryModuleType.HOME,
            MemoryModuleType.JOB_SITE,
            MemoryModuleType.POTENTIAL_JOB_SITE,
            MemoryModuleType.MEETING_POINT,
            MemoryModuleType.NEAREST_LIVING_ENTITIES,
            MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
            MemoryModuleType.WALK_TARGET,
            MemoryModuleType.LOOK_TARGET,
            MemoryModuleType.NEAREST_LIVING_ENTITIES,
            MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
            MemoryModuleType.NEAREST_VISIBLE_PLAYER,
            MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER,
            MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM, // TODO
            MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS,
            MemoryModuleType.ATTACK_TARGET,
            MemoryModuleType.ATTACK_COOLING_DOWN,
            MemoryModuleType.INTERACTION_TARGET,
            MemoryModuleType.PATH,
            MemoryModuleType.DOORS_TO_CLOSE,
            MemoryModuleType.NEAREST_BED,
            MemoryModuleType.HURT_BY,
            MemoryModuleType.HURT_BY_ENTITY,
            MemoryModuleType.HIDING_PLACE,
            MemoryModuleType.HEARD_BELL_TIME,
            MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
            MemoryModuleType.LAST_SLEPT,
            MemoryModuleType.LAST_WOKEN,
            MemoryModuleType.LAST_WORKED_AT_POI,
            MemoryModuleType.PATH,
            MemoryModuleType.ANGRY_AT,
            MemoryModuleType.NEAREST_PLAYER_HOLDING_WANTED_ITEM, // TODO
        ), sensorTypes)
    }

    override fun makeBrain(dynamic: Dynamic<*>) = CovenWitchAi.makeBrain(this, brainProvider().makeBrain(dynamic))

    fun releasePoi(moduleType: MemoryModuleType<GlobalPos>) {
        if (level() is ServerLevel) {
            val server = (this.level() as ServerLevel).server

            this.getBrain().getMemory(moduleType).ifPresent { pos ->
                val level = server.getLevel(pos.dimension())

                if (level != null) {
                    val poiManager = level.poiManager
                    val type = poiManager.getType(pos.pos())
                    val memoryPoiType = MEMORY_POI_TYPES.getValue(moduleType)

                    if (type.isPresent && type.get().`is`(memoryPoiType)) {
                        poiManager.release(pos.pos())
                        DebugPackets.sendPoiTicketCountPacket(level, pos.pos())
                    }
                }
            }
        }
    }

    public override fun customServerAiStep() {
        this.getBrain().tick(level() as ServerLevel, this);

        super.customServerAiStep()

        getBrain().setActiveActivityToFirstValid(listOf(Activity.FIGHT))

        if (!isRemoved && !level().isClientSide && lifetime != -1) {
            if (lifetime > 0) {
                --lifetime
            }

            if (targetFromBrain == null && lifetime == 0) {
                poofAway()
            }
        }
    }

    override fun hurt(source: DamageSource, amount: Float): Boolean {
        if (questOfferedTo != null && isQuestAccepted) {
            if (source.entity?.uuid == questOfferedTo) {
                val player = source.entity as? Player

                // Attacked by quest owner, take revenge after they finish their task
                if (player != null) {
                    val data = CovenDataExtensions.questGiver[player]?.getOrNull()

                    if (data != null && data.data.id == uuid) {
                        CovenDataExtensions.questGiver[player] = Optional.of(data.copy(plottingRevenge = true))
                    }
                }
            }

            poofAway()

            return false
        }

        val hurt = super.hurt(source, amount)

        val hurtBy = source.entity
        if (hurtBy is LivingEntity && !level().isClientSide) {
            CovenWitchAi.wasHurtBy(this, hurtBy)
        }

        return hurt
    }

    override fun die(damageSource: DamageSource) {
        if (level().isClientSide || !this.isTame) {
            super.die(damageSource)
            return
        }

        val owner = this.owner
        if (owner is Player) {
            CovenDataExtensions.covenWitches[owner] = CovenDataExtensions.covenWitches[owner].filter { it.id != uuid }
        }

        super.die(damageSource)
    }

    override fun getHurtSound(damageSource: DamageSource): SoundEvent? = SoundEvents.WITCH_HURT

    override fun getDeathSound(): SoundEvent? = SoundEvents.WITCH_DEATH

    override fun aiStep() {
        doWitchAttack()
        super.aiStep()
    }

    override fun getDamageAfterMagicAbsorb(source: DamageSource, damage: Float) = when {
        source.entity === this -> 0f
        source.`is`(DamageTypeTags.WITCH_RESISTANT_TO) -> super.getDamageAfterMagicAbsorb(source, damage) * 0.15f
        else -> super.getDamageAfterMagicAbsorb(source, damage)
    }

    override fun handleEntityEvent(id: Byte) = when (id) {
        EntityEvent.WITCH_HAT_MAGIC -> repeat(random.nextInt(35) + 10) { level().addParticle(ParticleTypes.WITCH, x + random.nextGaussian() * 0.12999999523162842, this.boundingBox.maxY + 0.5 + random.nextGaussian() * 0.12999999523162842, z + random.nextGaussian() * 0.12999999523162842, 0.0, 0.0, 0.0) }
        EntityEvent.ZOMBIE_CONVERTING -> repeat(20) { level().addParticle(ParticleTypes.PORTAL, x + random.nextDouble() * 2 - 1, y + random.nextDouble(), z + random.nextDouble() * 2 - 1, 0.0, 0.0, 0.0) }
        else -> super.handleEntityEvent(id)
    }

    override fun getPermissionLevel() = 2

    override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
        if (level().isClientSide || this.isTame || isDrinkingPotion) {
            return InteractionResult.sidedSuccess(level().isClientSide)
        }

        val id = questOfferedTo
        val existingQuestGiver = CovenDataExtensions.questGiver[player].getOrNull()

        if (isQuestAccepted) {
            if (player.uuid != id) {
                return InteractionResult.FAIL
            }

            val questValue = quest!!.value()

            when {
                isCovenFull(player) -> {
                    isQuestAccepted = false
                    questOfferedTo = null
                    this.quest = null
                    sayCovenFull(player)
                }

                questValue.tryCompleteQuest(player, hand, this) -> {
                    CovenDataExtensions.questGiver[player] = Optional.empty();

                    val betrayalChance = if (plottingRevenge) {
                        1f
                    } else {
                        val context = EntityPredicate.createContext(player as ServerPlayer, this)

                        questValue.options.betrayalChance.getFloat(context)
                    }

                    if (addToPlayerCoven(player, betrayalChance)) {
                        val key = quest!!.key!!.location()
                        talkQuest(key.namespace, "${key.path}.joined_coven", player)

                        if (player is ServerPlayer) {
                            questValue.options.rewards.grant(player)
                        }
                    } else {
                        val betrayalMessages = questValue.options.betrayalMessages

                        val betrayalMessage = if (betrayalMessages.isEmpty()) {
                            val messageId = "entity.witchery_covens.coven_witch.quest.generic.tricked." + (random.nextInt(5) + 1)

                            messageId.asTranslated
                        } else {
                            betrayalMessages[random.nextInt(betrayalMessages.size)]
                        }

                        talk(betrayalMessage, player)

                        questValue.options.betrayalAction.ifPresent {
                            it.betray(this, player)
                        }

                        lastHurtByMob = player
                        target = player
                        isDrinkingPotion = true
                        this.quest = null
                        isQuestAccepted = false
                        questOfferedTo = null
                    }

                    playWitchTalk()
                }

                else -> {
                    questValue.refresh(level(), this, player)

                    if (!questValue.options.repeat) {
                        poofAway()
                    }
                }
            }
        } else if (player.uuid != id) {
            setPersistenceRequired()
            val registry = registryAccess().registryOrThrow(CovenQuest.REGISTRY)

            if (existingQuestGiver != null && existingQuestGiver.data.id != uuid) {
                say("already_has_quest", player)
            } else if (isCovenFull(player)) {
                sayCovenFull(player)
            } else if (registry.size() == 0 || player.activeFamiliarType == null) {
                say("not_interested." + (random.nextInt(6) + 1), player)
            } else {
                val maxLevel = registry.maxOf { it.options.level }
                val covenQuestLevel = CovenDataExtensions.covenWitches[player].size.coerceAtMost(maxLevel)
                val validQuests = registry.holders().filter { it.value().options.level == covenQuestLevel }.toList()

                val quest = Util.getRandomSafe(validQuests, random).orElseThrow()

                questOfferedTo = player.uuid
                val questId = quest.key().location()
                this.quest = quest
                talkQuest(questId.namespace, questId.path, player)
            }
        } else if (existingQuestGiver != null && existingQuestGiver.data.id != id) {
            questOfferedTo = null
            say("already_has_quest", player)
        } else if (isCovenFull(player)) {
            questOfferedTo = null
            sayCovenFull(player)
        } else {
            val quest = quest

            if (quest == null) {
                questOfferedTo = null
                return InteractionResult.FAIL
            }

            val covenQuestLevel = CovenDataExtensions.covenWitches[player].size
            if (quest.value().options.level != covenQuestLevel) {
                questOfferedTo = null
                isQuestAccepted = false

                return mobInteract(player, hand)
            }

            this.isQuestAccepted = true

            val id = quest.key!!.location()

            quest.value().activate(level(), this, player)

            if (!quest.value().options.repeat) {
                CovenDataExtensions.questGiver[player] = Optional.of(
                    QuestCovenWitchData(
                        CovenWitchData(customName ?: Component.empty(), variant, uuid),
                        quest
                    )
                )

                poofAway()
            }

            talkQuest(id.namespace, "${id.path}.go", player, *quest.value().chatArgs)

            playWitchTalk()
        }

        return InteractionResult.sidedSuccess(level().isClientSide)
    }

    fun say(message: String, player: Player, vararg formatting: Any) =
        talk(getMessage(message), player, *formatting)

    fun talkQuest(owner: String, message: String?, player: Player, vararg args: Any) =
        talk("entity.$owner.coven_witch.quest.$message", player, *args)

    private fun sayCovenFull(player: Player) {
        say("coven_full." + (random.nextInt(5) + 1), player)
    }

    internal fun getMessage(message: String) = "entity." + WitcheryCovens.MOD_ID + ".coven_witch.say." + message
    private fun isCovenFull(player: Player) = CovenDataExtensions.covenWitches[player].size >= MAX_COVEN_SIZE

    private fun talk(message: String, player: Player, vararg formatting: Any) {
        talk(Component.translatable(message, *formatting), player)
    }

    fun talk(message: Component, player: Player) {
        val message = customName?.let {
            "[".asComponent.append(it).append("] ").append(message)
        } ?: message

        player.sendChatMessage(message.copy().withStyle(ChatFormatting.BLUE))
        playWitchTalk()
    }

    override fun removeWhenFarAway(distanceToClosestPlayer: Double): Boolean {
        if (this.isTame) {
            val player: Entity? = this.owner
            return player == null || player.distanceToSqr(this) > 4096.0 || super.removeWhenFarAway(distanceToClosestPlayer)
        }

        return super.removeWhenFarAway(distanceToClosestPlayer)
    }

    override fun isFood(stack: ItemStack) = false

    private fun addToPlayerCoven(player: Player, betrayalChance: Float): Boolean {
        val coven = CovenDataExtensions.covenWitches[player]

        // Avoid adding a witch that's identical to one already in the coven, to avoid confusion
        if (coven.any { it.identicalTo(this) }) {
            return false
        }

        if (random.nextFloat() < betrayalChance) {
            return false
        }

        CovenDataExtensions.covenWitches[player] = coven + CovenWitchData(customName ?: Component.empty(), variant, uuid)
        poofAway()
        return true
    }

    private fun readFromData(data: CovenWitchData) {
        customName = data.name
        variant = data.variant
        uuid = data.id
    }

    override fun getDefaultLootTable(): ResourceKey<LootTable> = EntityType.WITCH.defaultLootTable

    override fun performRangedAttack(target: LivingEntity, distanceFactor: Float) {
        if (isDrinkingPotion) {
            return
        }

        val heldItem = getItemInHand(InteractionHand.MAIN_HAND)

        var cast = false
        if (heldItem.`is`(SymbologyItems.mysticBranch) && random.nextFloat() < 0.75f) {
            val deltaX = target.x - this.x
            val deltaY = target.boundingBox.minY + target.bbHeight / 2.0f - (this.y + this.bbHeight / 2.0f)
            val deltaZ = target.z - this.z

            val variance = Mth.sqrt(distanceFactor) * 0.5f

            SPELLS.getRandomValue(random).ifPresent { spell ->
                this.level().levelEvent(LevelEvent.SOUND_EXTINGUISH_FIRE, this.blockPosition(), 0)
                val effect = EntitySpellEffect(
                    this.level(),
                    this,
                    Vec3(
                        deltaX + this.random.nextGaussian() * variance,
                        deltaY,
                        deltaZ + this.random.nextGaussian() * variance
                    ),
                    spell,
                    1
                )
                effect.setPos(x, y + bbHeight / 2f, z)
                this.level().addFreshEntity(effect)
                cast = true
            }
        }

        if (cast) {
            return
        }

        val targetMovement = target.deltaMovement
        val xd = target.x + targetMovement.x - x
        val yd = target.eyeY - 1.1 - y
        val zd = target.z + targetMovement.z - z
        val dist = sqrt(xd * xd + zd * zd)
        var potion = Potions.HARMING
        if (dist >= 8.0 && !target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
            potion = Potions.SLOWNESS
        } else if (target.health >= 8.0f && !target.hasEffect(MobEffects.POISON)) {
            potion = Potions.POISON
        } else if (dist <= 3.0 && !target.hasEffect(MobEffects.WEAKNESS) && random.nextFloat() < 0.25f) {
            potion = Potions.WEAKNESS
        }

        val thrownPotion = ThrownPotion(this.level(), this)
        thrownPotion.item = PotionContents.createItemStack(Items.SPLASH_POTION, potion)
        thrownPotion.xRot += 20.0f
        thrownPotion.shoot(xd, yd + dist * 0.2, zd, 0.75f, 8.0f)
        if (!this.isSilent) {
            this.level().playSound(
                null as Player?,
                x,
                y,
                z,
                SoundEvents.WITCH_THROW,
                soundSource,
                1.0f,
                random.nextFloat() * 0.4f + 0.8f
            )
        }

        this.level().addFreshEntity(thrownPotion)
    }

    override fun getBreedOffspring(level: ServerLevel, otherParent: AgeableMob) = null

    companion object {
        private val FACING = floatArrayOf(-45.0f, 45.0f, -135.0f, 135.0f, 180.0f, 0.0f)
        private val VARIANT = SynchedEntityData.defineId(EntityCovenWitch::class.java, WitcheryCovens.covenWitchVariantDataSerializer)
        private val DRINKING_POTION = SynchedEntityData.defineId(EntityCovenWitch::class.java, EntityDataSerializers.BOOLEAN)
        private val QUEST_OFFER = SynchedEntityData.defineId(EntityCovenWitch::class.java, EntityDataSerializers.OPTIONAL_UUID)
        private val QUEST_ACCEPTED = SynchedEntityData.defineId(EntityCovenWitch::class.java, EntityDataSerializers.BOOLEAN)

        private val COVEN_WITCH_POSITIONS = arrayOf(BlockPos(-2, 0, -2), BlockPos(2, 0, -2), BlockPos(-2, 0, 2), BlockPos(2, 0, 2), BlockPos(0, 0, 3), BlockPos(0, 0, -3))

        private val MEMORY_POI_TYPES = ImmutableMap.of(
            MemoryModuleType.HOME, PoiTypes.HOME,
            MemoryModuleType.JOB_SITE, WitcheryPointsOfInterest.witchCauldron.key!!,
            MemoryModuleType.POTENTIAL_JOB_SITE, WitcheryPointsOfInterest.witchCauldron.key!!,
            MemoryModuleType.MEETING_POINT, PoiTypes.MEETING,
        )

        private val SPELLS = SimpleWeightedRandomList.builder<ProjectileSpellEffect>()
            .add(WitcherySpellEffects.deprive, 20)
            .add(WitcherySpellEffects.rot, 15)
            .add(WitcherySpellEffects.reel, 10)
            .add(WitcherySpellEffects.hinder, 5)
            .add(WitcherySpellEffects.cloy, 5)
            .build()

        private fun Entity.poofAway() {
            playSound(SoundEvents.ENDERMAN_TELEPORT, 0.5f, randomPitch)
            level().broadcastEntityEvent(this, EntityEvent.ZOMBIE_CONVERTING)
            discard()
        }

        fun <T : Entity> entityAround(type: EntityType<T>, player: Player, id: UUID, predicate: Predicate<T>): T? {
            val entity = player.level().getEntities(type, player.boundingBox.inflate(64.0, 16.0, 64.0)) {
                predicate.test(it) && it.uuid == id
            }.firstOrNull()

            return entity
        }

        @JvmStatic
        fun summonCoven(world: Level, player: Player, target: BlockPos, ticks: Int) {
            if (ticks <= 0 || ticks % 20 != 0) {
                return
            }

            val coven = CovenDataExtensions.covenWitches[player]
            val questGiver = CovenDataExtensions.questGiver[player].getOrNull()
            val witchIndex = ticks / 20 - 1

            if (questGiver == null) {
                if (witchIndex >= coven.size) {
                    return
                }
            } else {
                if (witchIndex >= coven.size + 1) {
                    return
                }
            }

            val witchData = if (questGiver != null) {
                if (witchIndex == 0) {
                    questGiver.data
                } else {
                    coven.elementAt(witchIndex - 1)
                }
            } else {
                coven.elementAt(witchIndex)
            }

            var witch = entityAround(WitcheryCovens.covenWitch, player, witchData.id) {
                it.questOfferedTo == player.uuid || it.ownerUUID == player.uuid
            }

            var spawn = false
            if (witch == null) {
                world.findEntity(witchData.id)?.poofAway()

                witch = WitcheryCovens.covenWitch.create(world)!!
                witch.readFromData(witchData)

                if (questGiver != null && witchData == questGiver.data) {
                    witch.quest = questGiver.quest
                    witch.plottingRevenge = questGiver.plottingRevenge
                    witch.isQuestAccepted = true
                    witch.questOfferedTo = player.uuid
                } else {
                    witch.setTame(true, false)
                }
                witch.ownerUUID = player.uuid
                spawn = true
            }

            witch.moveTo(target.x + world.random.nextInt(3) - 1.0, target.y + 0.01, target.z + world.random.nextInt(3) - 1.0, 0.0f, 0.0f)
            witch.brain = CovenWitchAi.makeCauldronSummonBrain(witch.brain.copyWithoutBehaviors() as Brain<EntityCovenWitch>)
            witch.isInSittingPose = false

            witch.setLifetime(1200)
            if (spawn) {
                world.addFreshEntity(witch)
            }
            witch.playSound(SoundEvents.ENDERMAN_TELEPORT, 0.5f, witch.randomPitch)
            world.broadcastEntityEvent(witch, EntityEvent.ZOMBIE_CONVERTING)
        }

        @JvmStatic
        fun summonCovenMember(world: Level, player: Player, lifetime: Int) {
            val coven = CovenDataExtensions.covenWitches[player]
            if (coven.isEmpty()) {
                player.playSoundAt(WitcherySounds.GENERIC_FAILURE)
            } else {
                val entities =
                    world.getEntitiesOfClass(EntityCovenWitch::class.java, player.boundingBox.inflate(64.0, 16.0, 64.0))
                entities.shuffle()
                for (witch in entities) {
                    if (witch.isTame && witch.owner === player) {
                        // Same logic as EntityAIDimensionalFollowOwner, can we just use that?
                        val x = Mth.floor(player.x) - 2
                        val y = Mth.floor(player.boundingBox.minY)
                        val z = Mth.floor(player.z) - 2
                        for (xOffset in 0..4) {
                            for (zOffset in 0..4) {
                                val pos = BlockPos(x + xOffset, y, z + zOffset)

                                if ((xOffset < 1 || zOffset < 1 || xOffset > 3 || zOffset > 3) && world.getBlockState(pos.below()).isFaceSturdy(world, pos.below(), Direction.UP) && !world.getBlockState(pos).isRedstoneConductor(world, pos) && !world.getBlockState(pos.above()).isRedstoneConductor(world, pos.above())) {
                                    TeleportationUtil.teleport(x + xOffset + 0.5, y.toDouble(), z + zOffset + 0.5, player.level().dimension(), witch)
                                    witch.getNavigation().stop()
                                    return
                                }
                            }
                        }
                    }
                }

                val witchData = coven.elementAt(world.random.nextInt(coven.size))
                val witch = WitcheryCovens.covenWitch.create(world)!!
                val blockX = player.blockX - 2
                val blockY = Mth.floor(player.boundingBox.minY)
                val blockZ = player.blockZ - 2
                for (offsetX in 0..4) {
                    for (offsetZ in 0..4) {
                        val pos = BlockPos(blockX + offsetX, blockY, blockZ + offsetZ)

                        if (
                            (offsetX < 1 || offsetZ < 1 || offsetX > 3 || offsetZ > 3) &&
                            world.getBlockState(pos.below()).isFaceSturdy(world, pos.below(), Direction.UP) &&
                            !world.getBlockState(pos).isRedstoneConductor(world, pos) &&
                            !world.getBlockState(pos.above()).isRedstoneConductor(world, pos.above())
                        ) {
                            witch.moveTo(blockX + offsetX + 0.5, blockY.toDouble(), blockZ + offsetZ + 0.5, 0.0f, 0.0f)
                            break
                        }
                    }
                }

                witch.setTame(true, false)
                witch.ownerUUID = player.uuid
                witch.readFromData(witchData)
                witch.setLifetime(lifetime)
                world.addFreshEntity(witch)
                witch.playSound(SoundEvents.ENDERMAN_TELEPORT, 0.5f, witch.randomPitch)
                world.broadcastEntityEvent(witch, EntityEvent.ZOMBIE_CONVERTING)
            }
        }

        @JvmStatic
        fun processCovenSummon(player: Player, index: Int, position: BlockPos) {
            val coven = CovenDataExtensions.covenWitches[player]
            val entities = player.level().getEntitiesOfClass(EntityCovenWitch::class.java, player.boundingBox.inflate(64.0, 16.0, 64.0))
            val witchData = coven.elementAt(index)
            var witch: EntityCovenWitch? = null

            for (witchAround in entities) {
                if (witchAround.isTame && witchAround.owner === player && witchAround.uuid == witchData.id) {
                    witch = witchAround
                    break
                }
            }

            var spawn = false
            if (witch == null) {
                witch = WitcheryCovens.covenWitch.create(player.level())!!
                witch.readFromData(witchData)
                witch.setTame(true, false)
                witch.ownerUUID = player.uuid
                spawn = true
            }

            witch.brain = CovenWitchAi.makeRitualSummonBrain(witch.brain.copyWithoutBehaviors() as Brain<EntityCovenWitch>)
            witch.moveTo(position.x + 0.5, position.y + 0.01, position.z + 0.5, FACING[index], 0.0f)
            witch.yHeadRot = witch.yRot
            witch.yBodyRot = witch.yRot
            witch.yRotO = witch.yRot
            witch.setLifetime(300)

            if (spawn) {
                player.level().addFreshEntity(witch)
            }

            witch.playSound(SoundEvents.ENDERMAN_TELEPORT, 0.5f, witch.randomPitch)
            player.level().broadcastEntityEvent(witch, EntityEvent.ZOMBIE_CONVERTING)
        }
    }

    object SummonCovenRiteStep : RiteStep {
        override val codec: MapCodec<SummonCovenRiteStep> = MapCodec.unit(this)

        override fun process(
            world: Level,
            position: BlockPos,
            ticks: Int,
            ritual: ActiveRite,
        ): RiteStep.Result {
            val player = ritual.getActivePlayer(world) ?: return RiteStep.Result.Abort

            val covenWitches = CovenDataExtensions.covenWitches[player].size
            val index = ticks / runInterval

            processCovenSummon(player, index, position.offset(COVEN_WITCH_POSITIONS[index]))

            return if (index == covenWitches - 1) {
                RiteStep.Result.Complete
            } else {
                RiteStep.Result.Ongoing
            }
        }
    }
}
