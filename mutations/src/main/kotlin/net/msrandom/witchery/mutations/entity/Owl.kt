package net.msrandom.witchery.mutations.entity

import net.msrandom.witchery.mutations.WitcheryMutations
import net.msrandom.witchery.mutations.sound.MutationSounds
import com.mojang.serialization.Codec
import com.mojang.serialization.Dynamic
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.Holder
import net.minecraft.core.Registry
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.resources.RegistryFileCodec
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.util.random.Weight
import net.minecraft.util.random.WeightedEntry
import net.minecraft.util.random.WeightedRandom
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.ThrownPotion
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.entity.TameableFlyingMob
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.mutations.entity.Owl.Variant
import net.msrandom.witchery.mutations.entity.ai.FlyingDeliveryAi
import net.msrandom.witchery.mutations.entity.ai.MutationActivities
import net.msrandom.witchery.mutations.entity.ai.MutationMemoryModules
import net.msrandom.witchery.util.*
import net.neoforged.bus.api.Event
import net.neoforged.bus.api.ICancellableEvent
import net.neoforged.neoforge.common.NeoForge
import kotlin.jvm.optionals.getOrNull

class Owl(entityType: EntityType<out Owl>, level: Level) : TameableFlyingMob(entityType, level), VariantHolder<Holder<Variant>> {
    companion object {
        private val EYE_COLOR = SynchedEntityData.defineId(Owl::class.java, MutationsEntityDataSerializers.color)
        private val VARIANT = SynchedEntityData.defineId(Owl::class.java, MutationsEntityDataSerializers.owlVariant)
        private val TEMPTATIONS = Ingredient.of(Items.PORKCHOP, Items.BEEF, Items.MUTTON)
    }

    private var lifetime = -1
    private var deltaMovementOnPreviousTick: Vec3 = Vec3.ZERO

    var eyeColor: DyeColor by EYE_COLOR

    constructor(level: Level) : this(MutationEntities.owl, level)

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)

        val registry = registryAccess().registryOrThrow(Variant.REGISTRY)

        val defaultVariant = registry.getHolder(Variant.DEFAULT).or(registry::getAny).orElseThrow()

        builder.define(EYE_COLOR, DyeColor.PURPLE)
        builder.define(VARIANT, defaultVariant)
    }

    override fun makeBrain(dynamic: Dynamic<*>) = FlyingDeliveryAi.makeOwlBrain(this, brainProvider().makeBrain(dynamic))

    override fun brainProvider() = FlyingDeliveryAi.owlBrainProvider()

    @Suppress("UNCHECKED_CAST")
    override fun getBrain() = super.getBrain() as Brain<Owl>

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)
        tag.putByte("EyeColor", eyeColor.id.toByte())
        tag.putInt("Lifetime", lifetime)

        getVariant().unwrapKey().ifPresent { key ->
            tag.putString("variant", key.location().toString())
        }
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)
        eyeColor = DyeColor.byId(tag.getByte("EyeColor").toInt())

        // TODO Standardize "Lifetime" pattern
        lifetime = if (tag.contains("Lifetime")) {
            tag.getInt("Lifetime")
        } else {
            -1
        }

        ResourceLocation.tryParse(tag.getString("variant"))
            ?.let { ResourceKey.create(Variant.REGISTRY, it) }
            ?.let {
                registryAccess()
                    .registryOrThrow(it.registryKey())
                    .getHolder(it)
                    .getOrNull()
            }
            ?.let {
                variant = it
            }
    }

    override fun removeWhenFarAway(distanceToClosestPlayer: Double) = false

    override fun tick() {
        this.deltaMovementOnPreviousTick = deltaMovement
        super.tick()
    }

    fun getDeltaMovementLerped(partialTick: Float): Vec3 =
        deltaMovementOnPreviousTick.lerp(deltaMovement, partialTick.toDouble())

    override fun customServerAiStep() {
        getBrain().tick(level() as ServerLevel, this)
        FlyingDeliveryAi.updateActivity(getBrain())

        if (!isRemoved && !level().isClientSide && lifetime != -1) {
            if (--lifetime == 0 || targetFromBrain.let { it == null || it.isRemoved }) {
                level().broadcastEntityEvent(this, EntityEvent.STOP_ATTACKING)
                discard()
            }
        }
    }

    override fun finalizeSpawn(
        level: ServerLevelAccessor,
        difficulty: DifficultyInstance,
        spawnType: MobSpawnType,
        spawnGroupData: SpawnGroupData?
    ): SpawnGroupData? {
        Variant.selectVariant(this, Variant.REGISTRY)?.let(::setVariant)

        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData)
    }

    override fun shouldDropLoot() = super.shouldDropLoot() && lifetime == -1
    override fun getAmbientSoundInterval() = super.getAmbientSoundInterval() * 2
    override fun getAmbientSound(): SoundEvent = MutationSounds.ENTITY_OWL_HOOT.value()
    override fun getHurtSound(damageSource: DamageSource): SoundEvent = MutationSounds.ENTITY_OWL_HURT.value()
    override fun getDeathSound(): SoundEvent = MutationSounds.ENTITY_OWL_HURT.value()
    override fun doHurtTarget(entity: Entity) = entity.hurt(damageSources().mobAttack(this), 2.0f)

    override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
        if (lifetime >= 0) {
            return InteractionResult.FAIL
        }

        val stack = player.getItemInHand(hand)
        if (!this.isTame) {
            if (isFood(stack) && player.distanceToSqr(this) < 9.0) {
                stack.consume(1, player)
                if (!level().isClientSide) {
                    if (random.nextInt(3) == 0) {
                        tame(player)
                        setPersistenceRequired()
                        isOrderedToSit = true
                        getNavigation().stop()
                        level().broadcastEntityEvent(this, EntityEvent.TAMING_SUCCEEDED)
                    } else {
                        level().broadcastEntityEvent(this, EntityEvent.TAMING_FAILED)
                    }
                }

                return InteractionResult.sidedSuccess(level().isClientSide)
            }

            if (!isFood(stack)) {
                return super.mobInteract(player, hand)
            }

            return InteractionResult.PASS
        }

        if (!isOwnedBy(player) || isFood(stack)) {
            if (isOwnedBy(player) && isFood(stack) && this.health < this.maxHealth) {
                if (!level().isClientSide) {
                    heal(10.0f)
                    stack.consume(1, player)
                }
                return InteractionResult.sidedSuccess(level().isClientSide)
            }
            return super.mobInteract(player, hand)
        }

        DyeColor.getColor(stack)?.let {
            stack.consume(1, player)
            eyeColor = it
            return InteractionResult.sidedSuccess(level().isClientSide)
        }

        if (!stack.isEmpty && (stack.item === Items.NAME_TAG || stack.item === WitcheryGeneralItems.polynesiaCharm || stack.item === WitcheryGeneralItems.devilTongueCharm)) {
            return InteractionResult.PASS
        }

        if (!stack.isEmpty && mainHandItem.isEmpty) {
            if (stack.count == 1) {
                setItemInHand(InteractionHand.MAIN_HAND, stack)
                player.setItemInHand(hand, ItemStack.EMPTY)
            } else {
                setItemInHand(InteractionHand.MAIN_HAND, stack.split(1))
            }
        } else if (stack.item === WitcheryIngredientItems.bloodedWaystone || stack.item === WitcheryIngredientItems.boundWaystone) {
            val target = getItemTarget(stack)

            if (target == null) {
                playSound(WitcherySounds.GENERIC_FAILURE.value(), 0.5f, this.randomPitch)
                level().addNewParticles(ParticleTypes.SMOKE, getX(), getY(), getZ())
                return InteractionResult.FAIL
            }

            if (unableToFollowTarget(target)) {
                return InteractionResult.FAIL
            }

            val binding = target.getBindingIfInlevel() ?: return InteractionResult.FAIL

            brain.setMemory(MutationMemoryModules.deliveryTarget, binding)
            brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)
            brain.setMemory(MutationMemoryModules.returnTarget, blockPosition())
            brain.setActiveActivityIfPossible(MutationActivities.delivering)

            level().playSound(
                null,
                blockPosition(),
                SoundEvents.EXPERIENCE_ORB_PICKUP,
                soundSource,
                0.5f,
                randomPitch
            )
            if (level().isClientSide) {
                repeat(20) {
                    level().addParticle(
                        ParticleTypes.POOF,
                        x + level().random.nextDouble() * 2 - 1,
                        y + level().random.nextDouble(),
                        z + level().random.nextFloat() * 2 - 1,
                        0.0,
                        0.0,
                        0.0,
                    )
                }
            }
        } else if (!mainHandItem.isEmpty && !brain.hasMemoryValue(MutationMemoryModules.deliveryTarget)) {
            val heldStack = mainHandItem

            setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY)

            if (!level().isClientSide) {
                spawnAtLocation(heldStack, 0f)
            }
        } else if (this.distanceToSqr(player) < 9.0 && !level().isClientSide) {
            if (!this.isInSittingPose) {
                getNavigation().stop()
            }
            isOrderedToSit = !isOrderedToSit
        }
        return InteractionResult.sidedSuccess(level().isClientSide)
    }

    override fun handleEntityEvent(id: Byte) {
        if (id == EntityEvent.STOP_ATTACKING) {
            repeat(20) {
                level().addParticle(
                    ParticleTypes.POOF,
                    x + level().random.nextDouble() * 2 - 1,
                    y + level().random.nextDouble(),
                    z + level().random.nextFloat() * 2 - 1,
                    0.0,
                    0.0,
                    0.0
                )
            }
        } else {
            super.handleEntityEvent(id)
        }
    }

    override fun isFood(stack: ItemStack) = TEMPTATIONS.test(stack)

    override fun canMate(otherAnimal: Animal) =
        otherAnimal !== this && isTame && otherAnimal is Owl && otherAnimal.isTame && this.isInLove && otherAnimal.isInLove

    override fun getBreedOffspring(serverLevel: ServerLevel, mate: AgeableMob): AgeableMob? {
        val child = MutationEntities.owl.create(serverLevel)

        if (child == null || !this.isTame) {
            return child
        }

        child.setPersistenceRequired()

        val eyeColor = if (mate is Owl && serverLevel.random.nextBoolean()) {
            mate.eyeColor
        } else {
            eyeColor
        }

        val variant = if (mate is Owl && serverLevel.random.nextBoolean()) {
            mate.variant
        } else {
            variant
        }

        child.eyeColor = eyeColor
        child.variant = variant

        return child
    }

    fun setLifetime(lifetime: Int) {
        this.lifetime = lifetime
    }

    private fun handOverDelivery() {
        val stack = mainHandItem

        val event = DeliverItemEvent(this, stack)
        NeoForge.EVENT_BUS.post(event)

        if (event.isCanceled) {
            if (event.isDelivered) {
                setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY)
            }

            return
        }

        setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY)

        if (TeleportationUtil.isBrew(stack)) {
            level().playSound(
                null,
                blockPosition(),
                SoundEvents.ARROW_SHOOT,
                soundSource,
                0.5f,
                randomPitch,
            )

            val projectile = KettleBrewProjectile(level(), this, stack)
            projectile.playerInitiated = true

            projectile.ownerUUID = ownerUUID
            projectile.shootFromRotation(this, xRot, yRot, -20f, 0.5f, 1f)
            projectile.setDeltaMovement(0.0, projectile.deltaMovement.y, 0.0)
            level().addFreshEntity(projectile)
        } else if (stack.item === Items.SPLASH_POTION || stack.item === Items.LINGERING_POTION) {
            level().playSound(
                null,
                blockPosition(),
                SoundEvents.ARROW_SHOOT,
                soundSource,
                0.5f,
                randomPitch,
            )

            val projectile = ThrownPotion(level(), this)

            projectile.ownerUUID = ownerUUID
            projectile.item = stack
            projectile.shootFromRotation(this, xRot, yRot, -20f, 0.5f, 1f)
            projectile.setDeltaMovement(0.0, projectile.deltaMovement.y, 0.0)
            level().addFreshEntity(projectile)
        } else {
            val item = ItemEntity(
                level(),
                x,
                y,
                z,
                stack,
            )

            item.thrower = ownerUUID
            level().addFreshEntity(item)
        }
    }

    fun endDelivery() {
        handOverDelivery()
        returnHome()
    }

    fun returnHome() {
        val home = brain.getMemory(MutationMemoryModules.returnTarget)

        brain.setMemory(MutationMemoryModules.deliveryTarget, home.map(PositionBinding::Position))
        brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)
        brain.eraseMemory(MutationMemoryModules.returnTarget)
    }

    override fun setVariant(variant: Holder<Variant>) {
        entityData.set(VARIANT, variant)
    }

    override fun getVariant(): Holder<Variant> = entityData.get(VARIANT)

    class DeliverItemEvent(
        val owl: Owl,
        val item: ItemStack,
    ) : Event(), ICancellableEvent {
        var isDelivered = false
            private set

        fun markDelivered() {
            isDelivered = true
            isCanceled = true
        }
    }

    class Variant(
        private val innerTexture: ResourceLocation,
        private val weight: Weight,
    ) : WeightedEntry {
        val texture: ResourceLocation = innerTexture.withPath {
            "textures/$it.png"
        }

        override fun getWeight() = weight

        companion object {
            @JvmField
            val DIRECT_CODEC: Codec<Variant> = RecordCodecBuilder.create {
                it.group(
                    ResourceLocation.CODEC.fieldOf("texture").forGetter(Variant::innerTexture),
                    Weight.CODEC.fieldOf("weight").forGetter(Variant::getWeight),
                ).apply(it, ::Variant)
            }

            @JvmField
            val REGISTRY = WitcheryMutations.REGISTRIES.syncedData(
                WitcheryMutations.identifier("owl_variant"),
                DIRECT_CODEC,
                DIRECT_CODEC,
            )

            @JvmField
            val DEFAULT: ResourceKey<Variant> = ResourceKey.create(
                REGISTRY,
                WitcheryMutations.identifier("brown"),
            )

            @JvmField
            val CODEC: Codec<Holder<Variant>> = RegistryFileCodec.create(REGISTRY, DIRECT_CODEC)

            @JvmField
            val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, Holder<Variant>> =
                ByteBufCodecs.holderRegistry(REGISTRY)

            fun selectVariant(entity: Entity, registry: ResourceKey<Registry<Variant>>): Holder<Variant>? {
                val registry = entity.registryAccess().registryOrThrow(registry)
                val entries = mutableListOf<WeightedEntry.Wrapper<Holder<Variant>>>()
                var weight = 0

                for (holder in registry.holders()) {
                    val entryWeight = holder.value().weight

                    entries.add(WeightedEntry.Wrapper(holder, entryWeight))
                    weight += entryWeight.asInt()
                }

                return WeightedRandom.getRandomItem(entity.random, entries, weight).getOrNull()?.data()
            }
        }
    }
}
