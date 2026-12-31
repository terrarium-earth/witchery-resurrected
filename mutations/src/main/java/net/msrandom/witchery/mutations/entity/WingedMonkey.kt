package net.msrandom.witchery.mutations.entity

import net.msrandom.witchery.mutations.WitcheryMutations
import com.mojang.serialization.Codec
import com.mojang.serialization.Dynamic
import net.minecraft.core.Holder
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.resources.RegistryFileCodec
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.navigation.PathNavigation
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.*
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.pathfinder.PathType
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.entity.TameableFlyingMob
import net.msrandom.witchery.init.WitcheryComponents.entityBinding
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.mutations.sound.MutationSounds
import net.msrandom.witchery.init.items.WitcheryGeneralItems.devilTongueCharm
import net.msrandom.witchery.init.items.WitcheryGeneralItems.polynesiaCharm
import net.msrandom.witchery.init.items.WitcheryIngredientItems.bloodedWaystone
import net.msrandom.witchery.init.items.WitcheryIngredientItems.boundWaystone
import net.msrandom.witchery.mutations.entity.MutationEntities.wingedMonkey
import net.msrandom.witchery.mutations.entity.ai.FlyingDeliveryAi
import net.msrandom.witchery.mutations.entity.ai.FlyingDeliveryAi.wingedMonkeyBrainProvider
import net.msrandom.witchery.mutations.entity.ai.MutationActivities
import net.msrandom.witchery.mutations.entity.ai.MutationMemoryModules
import net.msrandom.witchery.mutations.entity.ai.WingedMonkeyPathNavigation
import net.msrandom.witchery.mutations.item.MutationItems.wingedMonkeyFez
import net.msrandom.witchery.util.EntityBinding
import net.msrandom.witchery.util.PositionBinding
import net.msrandom.witchery.util.TeleportationUtil.bindToLocation
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.setValue
import net.msrandom.witchery.world.EntityChunkLoader
import net.neoforged.neoforge.common.ItemAbilities
import kotlin.jvm.optionals.getOrNull
import kotlin.math.max

class WingedMonkey(entityType: EntityType<WingedMonkey>, level: Level) : TameableFlyingMob(entityType, level), VariantHolder<Holder<Owl.Variant>> {
    @JvmField
    val idleAnimationState: AnimationState = AnimationState()

    @JvmField
    val flyAnimationState: AnimationState = AnimationState()

    val pathfindingBoundingBox: AABB
        get() {
            val halfWidth = max(this.bbWidth, this.passengers.firstOrNull()?.bbWidth ?: 0f) / 2f + 0.09f
            return AABB(
                x - halfWidth, this.y - (this.passengers.firstOrNull()?.bbHeight ?: 0f), z - halfWidth,
                x + halfWidth, this.y + this.bbHeight, z + halfWidth
            )
        }

    private val chunkLoader = EntityChunkLoader(this, 2) {
        this.brain.isActive(MutationActivities.delivering)
    }

    var vestColor by VEST_COLOR

    init {
        this.setPathfindingMalus(PathType.COCOA, -1.0f)
    }

    override fun createNavigation(level: Level): PathNavigation {
        return WingedMonkeyPathNavigation(this, level)
    }

    override fun collide(movement: Vec3): Vec3 {
        val aabb = this.pathfindingBoundingBox.contract(0.0, 0.25, 0.0)
        val entityColliders = this.level().getEntityCollisions(
            this,
            aabb.expandTowards(movement).expandTowards(0.0, this.maxUpStep().toDouble(), 0.0)
        )
        val movementStep = if (movement.lengthSqr() == 0.0) movement else collideBoundingBox(
            this,
            movement,
            aabb,
            this.level(),
            entityColliders
        )

        val xCollision = movement.x != movementStep.x
        val yCollision = movement.y != movementStep.y
        val zCollision = movement.z != movementStep.z
        val onGroundAfterCollision = yCollision && movement.y < 0.0

        if (this.maxUpStep() <= 0.0f || !(onGroundAfterCollision || !this.isFlying()) || !(xCollision || zCollision)) {
            return movementStep
        }

        val groundedAABB = if (onGroundAfterCollision) aabb.move(0.0, movementStep.y, 0.0) else aabb
        var stepUpAABB = groundedAABB.expandTowards(movement.x, this.maxUpStep().toDouble(), movement.z)
        if (!onGroundAfterCollision) {
            stepUpAABB = stepUpAABB.expandTowards(0.0, -1.0E-5, 0.0)
        }

        val colliders = collectColliders(this, this.level(), entityColliders, stepUpAABB)
        val stepHeightToSkip = movementStep.y.toFloat()
        val candidateStepUpHeights =
            collectCandidateStepUpHeights(groundedAABB, colliders, this.maxUpStep(), stepHeightToSkip)

        for (candidateStepUpHeight in candidateStepUpHeights) {
            val stepFromGround = collideWithShapes(
                Vec3(movement.x, candidateStepUpHeight.toDouble(), movement.z),
                groundedAABB,
                colliders
            )
            if (stepFromGround.horizontalDistanceSqr() > movementStep.horizontalDistanceSqr()) {
                val distanceToGround = aabb.minY - groundedAABB.minY
                return stepFromGround.subtract(0.0, distanceToGround, 0.0)
            }
        }

        return movementStep
    }

    override fun makeBrain(dynamic: Dynamic<*>): Brain<WingedMonkey> {
        return FlyingDeliveryAi.makeWingedMonkeyBrain(this, brainProvider().makeBrain(dynamic))
    }

    override fun brainProvider(): Brain.Provider<WingedMonkey> {
        return wingedMonkeyBrainProvider()
    }

    override fun getBrain(): Brain<WingedMonkey> {
        @Suppress("UNCHECKED_CAST")
        return super.getBrain() as Brain<WingedMonkey>
    }

    override fun customServerAiStep() {
        getBrain().tick(level() as ServerLevel, this)
        FlyingDeliveryAi.updateActivity(getBrain())
    }

    fun hasFez(): Boolean {
        return getItemBySlot(EquipmentSlot.HEAD).`is`(wingedMonkeyFez)
    }

    override fun getArmorValue(): Int {
        return super.getArmorValue() + 5
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)

        val vestColor = this.vestColor
        tag.putByte("VestColor", vestColor.id.toByte())

        getVariant().unwrapKey().ifPresent { key ->
            tag.putString("variant", key.location().toString())
        }
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)

        if (tag.contains("VestColor")) {
            this.vestColor = DyeColor.byId(tag.getByte("VestColor").toInt())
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

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)

        val registry = registryAccess().registryOrThrow(Variant.REGISTRY)

        val defaultVariant = registry.getHolder(Variant.DEFAULT).or(registry::getAny).orElseThrow()

        builder.define(VEST_COLOR, DyeColor.BROWN)
        builder.define(VARIANT, defaultVariant)
    }

    override fun finalizeSpawn(
        level: ServerLevelAccessor,
        difficulty: DifficultyInstance,
        spawnType: MobSpawnType,
        spawnGroupData: SpawnGroupData?
    ): SpawnGroupData {
        val groupData: SpawnGroupData = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData)!!

        Owl.Variant.selectVariant(this, Variant.REGISTRY)?.let(::setVariant)

        return groupData
    }

    override fun decreaseAirSupply(air: Int): Int {
        return air
    }

    override fun handleEntityEvent(id: Byte) {
        if (id == WAYPOINT_SET_EVENT_ID) {
            for (i in 0..19) {
                level().addParticle(
                    ParticleTypes.INSTANT_EFFECT,
                    getX() + random.nextDouble() * 2 - 1,
                    getY() + random.nextDouble(),
                    getZ() + random.nextDouble() * 2 - 1,
                    0.0,
                    0.0,
                    0.0
                )
            }
        } else {
            super.handleEntityEvent(id)
        }
    }

    override fun getAmbientSoundInterval(): Int {
        return super.getAmbientSoundInterval() * 2
    }

    override fun isFood(stack: ItemStack): Boolean {
        return TEMPTATIONS.test(stack)
    }

    override fun getAmbientSound(): SoundEvent? {
        return MutationSounds.ENTITY_MONKEY_AMBIENT.value()
    }

    override fun die(cause: DamageSource) {
        super.die(cause)
        this.chunkLoader.close()
    }

    override fun getHurtSound(damageSource: DamageSource): SoundEvent? {
        return MutationSounds.ENTITY_MONKEY_HURT.value()
    }

    override fun getDeathSound(): SoundEvent? {
        return MutationSounds.ENTITY_MONKEY_DEATH.value()
    }

    override fun doHurtTarget(target: Entity): Boolean {
        return target.hurt(damageSources().mobAttack(this), 2.0f)
    }

    override fun tick() {
        super.tick()

        this.chunkLoader.tick()

        if (level().isClientSide()) {
            if (isFlying()) {
                flyAnimationState.startIfStopped(tickCount)
            } else {
                flyAnimationState.stop()

                if (walkAnimation.speed() < 0.01f) {
                    idleAnimationState.startIfStopped(tickCount)
                } else {
                    idleAnimationState.stop()
                }
            }
        }
    }

    override fun hurt(damageSource: DamageSource, amount: Float): Boolean {
        if (this.isInvulnerableTo(damageSource)) {
            return false
        }

        this.setInSittingPose(false)
        return super.hurt(damageSource, amount)
    }

    override fun getPassengerAttachmentPoint(entity: Entity, dimensions: EntityDimensions, partialTick: Float): Vec3 {
        val point = super.getPassengerAttachmentPoint(entity, dimensions, partialTick)
        val viewVector = calculateViewVector(xRot, yBodyRot).scale(0.3)
        return Vec3(point.x + viewVector.x(), -entity.bbHeight.toDouble(), point.z + viewVector.z()).add(entity.getVehicleAttachmentPoint(this))
    }

    fun endDelivery() {
        this.ejectPassengers()
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.05, 0.05, 0.05))
        this.hurtMarked = true
    }

    override fun getDismountLocationForPassenger(passenger: LivingEntity): Vec3 {
        return Vec3(this.x, this.y - passenger.bbHeight + 0.1, this.z)
    }

    override fun shouldRiderSit(): Boolean {
        return false
    }

    override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
        val stack = player.getItemInHand(hand)

        if (!this.isTame()) {
            if (!stack.isEmpty() && isFood(stack) && player.distanceToSqr(this) < 9.0) {
                stack.consume(1, player)

                if (!level().isClientSide) {
                    if (this.random.nextInt(3) == 0) {
                        tame(player)
                        this.setPersistenceRequired()
                        this.getNavigation().stop()
                        this.setInSittingPose(true)
                        level().broadcastEntityEvent(this, EntityEvent.TAMING_SUCCEEDED)
                    } else {
                        level().broadcastEntityEvent(this, EntityEvent.TAMING_FAILED)
                    }
                }

                return InteractionResult.sidedSuccess(level().isClientSide)
            }

            if (!this.isFood(stack)) {
                return super.mobInteract(player, hand)
            } else {
                return InteractionResult.PASS
            }
        }

        if (!isOwnedBy(player) || this.isFood(stack)) {
            if (isOwnedBy(player) && this.isFood(stack) && this.getHealth() < this.getMaxHealth()) {
                if (!level().isClientSide) {
                    this.heal(10.0f)
                    stack.consume(1, player)
                }

                return InteractionResult.sidedSuccess(level().isClientSide)
            }

            return super.mobInteract(player, hand)
        }

        val dyeColor = DyeColor.getColor(stack)
        if (dyeColor != null) {
            if (!level().isClientSide) {
                this.vestColor = dyeColor

                stack.consume(1, player)
            }

            return InteractionResult.SUCCESS
        }

        if (stack.item === Items.NAME_TAG || stack.item === polynesiaCharm || stack.item === devilTongueCharm) {
            return InteractionResult.PASS
        }

        if (!isPassenger && (stack.item === bloodedWaystone || stack.item === boundWaystone)) {
            val target = getItemTarget(stack)

            if (target == null) {
                playSound(WitcherySounds.GENERIC_FAILURE.value(), 0.5f, this.randomPitch)
                level().addNewParticles(ParticleTypes.SMOKE, x, y, z)
                return InteractionResult.FAIL
            }

            if (unableToFollowTarget(target)) {
                return InteractionResult.FAIL
            }

            val binding = target.getBindingIfInlevel() ?: return InteractionResult.FAIL

            if (!level().isClientSide) {
                brain.setMemory(MutationMemoryModules.pickupTarget, EntityBinding.from(player))
                brain.setMemory(MutationMemoryModules.deliveryTarget, binding)
                brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)
                brain.setActiveActivityIfPossible(MutationActivities.delivering)
            }

            // Set waystone position to allow getting back easily
            if (stack.item === boundWaystone) {
                bindToLocation(
                    player.blockPosition(),
                    level().dimension(),
                    stack
                )
            } else {
                val newItem = boundWaystone.defaultInstance

                bindToLocation(
                    player.blockPosition(),
                    level().dimension(),
                    newItem
                )

                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, newItem))
            }

            if (!level().isClientSide && this.isInSittingPose) {
                isOrderedToSit = false
            }

            this.addDeltaMovement(Vec3(0.0, 0.25, 0.0))
            playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.5f, this.randomPitch)
            level().addNewParticles(ParticleTypes.INSTANT_EFFECT, x, y, z)
            level().broadcastEntityEvent(this, WAYPOINT_SET_EVENT_ID)
        } else if (!stack.isEmpty && stack.has(entityBinding)) {
            val entityBinding = stack.get(entityBinding)

            if (unableToFollowEntity(entityBinding!!)) {
                return InteractionResult.FAIL
            }

            brain.setMemory(MutationMemoryModules.pickupTarget, entityBinding)
            brain.setMemory(MutationMemoryModules.deliveryTarget, PositionBinding.Position(player.blockPosition()))
            brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)
            brain.setActiveActivityIfPossible(MutationActivities.delivering)

            this.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.5f, this.randomPitch)
            level().broadcastEntityEvent(this, WAYPOINT_SET_EVENT_ID)
            stack.consume(1, player)
        } else if (stack.`is`(wingedMonkeyFez)) {
            this.setItemSlot(EquipmentSlot.HEAD, stack.copyWithCount(1))
            stack.consume(1, player)
            return InteractionResult.SUCCESS
        } else if (!stack.canPerformAction(ItemAbilities.SHEARS_REMOVE_ARMOR) || !this.isOwnedBy(player) || !this.hasFez()) {
            if (this.distanceToSqr(player) < 9.0 && !level().isClientSide) {
                if (!isInSittingPose) {
                    getNavigation().stop()
                }
                isOrderedToSit = !isOrderedToSit
                return InteractionResult.SUCCESS
            }
        } else {
            stack.hurtAndBreak(1, player, getSlotForHand(hand))
            this.playSound(SoundEvents.ARMOR_UNEQUIP_WOLF)
            val fez = this.getItemBySlot(EquipmentSlot.HEAD)
            setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY)
            this.spawnAtLocation(fez)
            return InteractionResult.SUCCESS
        }

        return InteractionResult.SUCCESS
    }

    override fun canMate(otherAnimal: Animal): Boolean {
        if (otherAnimal === this) {
            return false
        }

        if (!this.isTame()) {
            return false
        }

        if (otherAnimal !is WingedMonkey) {
            return false
        }

        return otherAnimal.isTame() && this.isInLove() && otherAnimal.isInLove()
    }

    override fun getBreedOffspring(level: ServerLevel, otherParent: AgeableMob): AgeableMob? {
        val monkey = wingedMonkey.create(level)

        if (!isTame) {
            return monkey
        }

        monkey!!.setPersistenceRequired()

        val variant = if (otherParent is WingedMonkey && level.random.nextBoolean()) {
            otherParent.variant
        } else {
            variant
        }

        monkey.variant = variant

        return monkey
    }

    override fun setVariant(variant: Holder<Owl.Variant>) {
        entityData.set(VARIANT, variant)
    }

    override fun getVariant(): Holder<Owl.Variant> = entityData[VARIANT]

    companion object {
        private val VEST_COLOR: EntityDataAccessor<DyeColor> = SynchedEntityData.defineId(WingedMonkey::class.java, MutationsEntityDataSerializers.color)
        private val VARIANT: EntityDataAccessor<Holder<Owl.Variant>> = SynchedEntityData.defineId(WingedMonkey::class.java, MutationsEntityDataSerializers.wingedMonkeyVariant)

        private val TEMPTATIONS: Ingredient = Ingredient.of(Items.PORKCHOP, Items.BEEF, Items.MUTTON)

        private const val WAYPOINT_SET_EVENT_ID = Byte.MAX_VALUE
    }

    object Variant {
        @JvmField
        val REGISTRY = WitcheryMutations.REGISTRIES.syncedData(
            WitcheryMutations.identifier("winged_monkey_variant"),
            Owl.Variant.DIRECT_CODEC,
            Owl.Variant.DIRECT_CODEC,
        )

        @JvmField
        val DEFAULT: ResourceKey<Owl.Variant> = ResourceKey.create(
            REGISTRY,
            WitcheryMutations.identifier("blue"),
        )

        @JvmField
        val CODEC: Codec<Holder<Owl.Variant>> = RegistryFileCodec.create(REGISTRY, Owl.Variant.DIRECT_CODEC)

        @JvmField
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, Holder<Owl.Variant>> = ByteBufCodecs.holderRegistry(REGISTRY)
    }
}
