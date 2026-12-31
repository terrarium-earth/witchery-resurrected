package net.msrandom.witchery.entity

import net.minecraft.BlockUtil
import net.minecraft.core.Direction
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.tags.EntityTypeTags
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.*
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.animal.WaterAnimal
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.vehicle.Boat.canVehicleCollide
import net.minecraft.world.entity.vehicle.VehicleEntity
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.GameRules
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.entity.familiar.hasFamiliarPower
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.tags.FamiliarTags
import net.msrandom.witchery.util.times
import kotlin.math.*

class EntityEnchantedBroom(type: EntityType<out EntityEnchantedBroom>, world: Level) : VehicleEntity(type, world) {
    private var deltaRotation = 0f
    private var lerpSteps = 0
    private var lerpX = 0.0
    private var lerpY = 0.0
    private var lerpZ = 0.0
    private var lerpYRot = 0.0
    private var lerpXRot = 0.0
    var riderHasFamiliarBoost = false
    var riderHasSoaringBrew = false
    private var speedMultiplier = 0.07

    init {
        this.blocksBuilding = true
    }

    constructor(world: Level, x: Double, y: Double, z: Double) : this(WitcheryEntities.enchantedBroom, world) {
        setPos(x, y, z)
        deltaMovement = Vec3.ZERO
        xo = x
        yo = y
        zo = z
    }

    override fun getMovementEmission() = MovementEmission.EVENTS

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(BRUSH_COLOR, -1)
    }

    override fun getDropItem() = WitcheryIngredientItems.ENCHANTED_BROOM

    override fun destroy(dropItem: Item) {
        kill()

        if (level().gameRules.getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            val stack = ItemStack(dropItem)

            stack.set(DataComponents.CUSTOM_NAME, customName)
            WitcheryIngredientItems.ENCHANTED_BROOM.setColor(stack, brushColor)
            spawnAtLocation(stack)
        }
    }

    var brushColor: DyeColor
        get() = DyeColor.byId(entityData.get(BRUSH_COLOR))
        set(color) {
            entityData.set(BRUSH_COLOR, color.id)
        }

    override fun canCollideWith(entity: Entity): Boolean {
        return canVehicleCollide(this, entity)
    }

    override fun canBeCollidedWith(): Boolean {
        return true
    }

    override fun isPushable(): Boolean {
        return true
    }

    override fun getRelativePortalPosition(axis: Direction.Axis, portal: BlockUtil.FoundRectangle): Vec3 {
        return LivingEntity.resetForwardDirectionOfRelativePortalPosition(super.getRelativePortalPosition(axis, portal))
    }

    override fun getPassengerAttachmentPoint(entity: Entity, dimensions: EntityDimensions, partialTick: Float): Vec3 {
        var f = 0f

        if (this.passengers.size > 1) {
            val i = this.passengers.indexOf(entity)

            f = if (i == 0) {
                0.2f
            } else {
                -0.6f
            }

            if (entity is Animal) {
                f += 0.4f
            }
        }

        return Vec3(
            0.0,
            (dimensions.height() / 3.0f).toDouble(),
            f.toDouble()
        ).yRot(-this.yRot * (Math.PI / 180.0).toFloat())
    }

    override fun animateHurt(yaw: Float) {
        hurtDir = -hurtDir
        hurtTime = 10
        damage *= 11.0f
    }

    override fun isPickable(): Boolean {
        return !isRemoved
    }

    override fun lerpTo(x: Double, y: Double, z: Double, yRot: Float, xRot: Float, steps: Int) {
        lerpSteps = 10
        lerpX = x
        lerpY = y
        lerpZ = z
        lerpYRot = yRot.toDouble()
        lerpXRot = xRot.toDouble()
    }

    override fun lerpTargetX() = if (this.lerpSteps > 0) {
        lerpX
    } else {
        x
    }

    override fun lerpTargetY() = if (this.lerpSteps > 0) {
        lerpY
    } else {
        y
    }

    override fun lerpTargetZ() = if (this.lerpSteps > 0) {
        lerpZ
    } else {
        z
    }

    override fun lerpTargetXRot() = if (this.lerpSteps > 0) {
        lerpXRot.toFloat()
    } else {
        xRot
    }

    override fun lerpTargetYRot() = if (this.lerpSteps > 0) {
        lerpYRot.toFloat()
    } else {
        yRot
    }

    override fun tick() {
        val rider = if (getControllingPassenger() is Player) {
            getControllingPassenger() as Player?
        } else {
            null
        }

        if (tickCount % 100 == 0 && rider != null) {
            riderHasSoaringBrew = false // WitcheryInfusedBrews.SOARING.isActive(rider);
        }

        if (hurtTime > 0) {
            --hurtTime
        }

        if (damage > 0.0f) {
            damage -= 1.0f
        }

        super.tick()
        tickLerp()

        val speed = sqrt(deltaMovement.x * deltaMovement.x + deltaMovement.z * deltaMovement.z)

        if (isControlledByLocalInstance) {
            deltaRotation = (lerpYRot - yRot).toFloat()

            setRot(yRot + deltaRotation, (xRot + (lerpXRot - xRot)).toFloat())
            setDeltaMovement(deltaMovement.x * 0.99, deltaMovement.y, deltaMovement.z * 0.99)

            move(MoverType.SELF, deltaMovement)
        }

        if (level().isClientSide && !isVehicle) {
            return
        }

        if (rider == null) {
            riderHasFamiliarBoost = false
            val moX: Double = deltaMovement.x * 0.9
            val moZ: Double = deltaMovement.z * 0.9
            val deltaX = if (abs(moX) < 0.01) 0.0 else moX
            val deltaY = if (onGround()) deltaMovement.y else -0.2
            val deltaZ = if (abs(moZ) < 0.01) 0.0 else moZ
            setDeltaMovement(deltaX, deltaY, deltaZ)
        } else if (rider.zza > 0.0f) {
            val forwardX = -sin(Math.toRadians(rider.yRot.toDouble()))
            val forwardZ = cos(Math.toRadians(rider.yRot.toDouble()))

            val soaringBoost = if (riderHasSoaringBrew) {
                0.1
            } else {
                0.0
            }

            val familiarBoost = if (riderHasFamiliarBoost) {
                0.2
            } else {
                0.0
            }

            val speedMultiplier = soaringBoost + familiarBoost + 0.1
            val deltaX = deltaMovement.x + forwardX * speedMultiplier * speedMultiplier
            val deltaZ = deltaMovement.z + forwardZ * speedMultiplier * speedMultiplier

            var pitch = -sin(Math.toRadians(rider.xRot.toDouble()))
            if (pitch > -0.5 && pitch < 0.2) {
                pitch = 0.0
            } else if (pitch < 0.0) {
                pitch *= 0.5
            }

            val deltaY = pitch * speedMultiplier * 2.0

            setDeltaMovement(deltaX, deltaY, deltaZ)
        } else if (rider.zza == 0.0f && (riderHasFamiliarBoost || riderHasSoaringBrew)) {
            setDeltaMovement(deltaMovement.x * 0.9, deltaMovement.y, deltaMovement.z * 0.9)
        }

        var newSpeed = sqrt(deltaMovement.x * deltaMovement.x + deltaMovement.z * deltaMovement.z)

        val familiarSpeedLimitBoost = if (riderHasFamiliarBoost) {
            0.3
        } else {
            0.0
        }

        val soaringBrewSpeedLimitBoost = if (riderHasSoaringBrew) 0.3 else 0.0

        val speedLimit = familiarSpeedLimitBoost + soaringBrewSpeedLimitBoost + 0.9

        if (newSpeed > speedLimit) {
            val speedScale = speedLimit / newSpeed
            deltaMovement *= speedScale
            newSpeed = speedLimit
        }

        val accelerationLimit = if (riderHasSoaringBrew || riderHasFamiliarBoost) {
            0.5
        } else {
            0.35
        }

        val accelerationFactor = accelerationLimit * 100.0
        if (newSpeed > speed && speedMultiplier < accelerationLimit) {
            speedMultiplier += (accelerationLimit - speedMultiplier) / accelerationFactor
            if (speedMultiplier > accelerationLimit) {
                speedMultiplier = accelerationLimit
            }
        } else {
            speedMultiplier -= (speedMultiplier - 0.07) / accelerationFactor
            if (speedMultiplier < 0.07) {
                speedMultiplier = 0.07
            }
        }

        move(MoverType.SELF, deltaMovement)
        deltaMovement *= 0.99
        xRot = 0.0f
        var rotation = yRot
        val movementX = xo - this.x
        val movementZ = zo - this.z
        if (movementX * movementX + movementZ * movementZ > 0.001) {
            rotation = Math.toDegrees(atan2(movementZ, movementX)).toFloat()
        }

        deltaRotation = Mth.wrapDegrees(rotation - yRot)
        yRot += deltaRotation
        this.setRot(yRot, xRot)

        for (entity in level().getEntities(this, this.boundingBox.inflate(0.2, 0.0, 0.2))) {
            if (entity != rider && entity.isPushable && entity is EntityEnchantedBroom) {
                entity.push(this)
            }
        }

        if (rider != null && rider.isRemoved) {
            rider.dismountVehicle(this)
        }

        this.checkInsideBlocks()

        val collidingEntities = this.level().getEntities(this, this.boundingBox.inflate(0.2, -0.01, 0.2), EntitySelector.pushableBy(this))

        if (collidingEntities.isEmpty()) {
            return
        }

        val noRider = !this.level().isClientSide && this.getControllingPassenger() !is Player

        for (entity in collidingEntities) {
            if (entity.hasPassenger(this)) {
                continue
            }

            if (
                noRider &&
                this.passengers.size < 2 &&
                !entity.isPassenger &&
                this.hasEnoughSpaceFor(entity) &&
                entity is LivingEntity &&
                (entity !is WaterAnimal) &&
                (entity !is Player)
            ) {
                entity.startRiding(this)
            } else {
                this.push(entity)
            }
        }
    }

    private fun tickLerp() {
        if (isControlledByLocalInstance) {
            this.lerpSteps = 0
            this.syncPacketPositionCodec(x, y, z)
        }

        if (this.lerpSteps <= 0) {
            return
        }

        this.lerpPositionAndRotationStep(
            this.lerpSteps,
            this.lerpX,
            this.lerpY,
            this.lerpZ,
            this.lerpYRot,
            this.lerpXRot
        )
        this.lerpSteps--
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        tag.putByte("BrushColor", brushColor.id.toByte())
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        if (tag.contains("BrushColor")) {
            entityData.set(BRUSH_COLOR, tag.getByte("BrushColor").toInt())
        }
    }

    override fun interact(player: Player, hand: InteractionHand): InteractionResult {
        val stack = player.getItemInHand(hand)
        if (!level().isClientSide) {
            val color = DyeColor.getColor(stack)

            if (color != null) {
                if (passengers.isNotEmpty() && passengers[0] is Player && passengers[0] !== player) {
                    return InteractionResult.CONSUME
                }
                brushColor = color
                if (!player.abilities.instabuild) {
                    stack.shrink(1)
                }
                return InteractionResult.CONSUME
            }

            if (passengers.isEmpty()) {
                riderHasFamiliarBoost = player.hasFamiliarPower(FamiliarTags.FAMILIAR_GRANTS_BROOM_MASTERY)
                // TODO (mutations)
                riderHasSoaringBrew = false // WitcheryInfusedBrews.SOARING.isActive(player);
            }

            if (passengers.size < 2 && !passengers.contains(player)) {
                player.startRiding(this)
            }

            return InteractionResult.CONSUME
        }

        return InteractionResult.SUCCESS
    }

    override fun canAddPassenger(passenger: Entity) = passengers.size < MAX_PASSENGERS

    override fun getControllingPassenger() = firstPassenger as? LivingEntity ?: super.controllingPassenger

    fun hasEnoughSpaceFor(entity: Entity) = entity.bbWidth < bbWidth

    override fun positionRider(passenger: Entity, callback: MoveFunction) {
        super.positionRider(passenger, callback)
        if (!passenger.type.`is`(EntityTypeTags.CAN_TURN_IN_BOATS)) {
            if (passenger is Animal && this.passengers.size == MAX_PASSENGERS) {
                val i = if (passenger.id % 2 == 0) 90 else 270
                passenger.setYBodyRot(passenger.yBodyRot + i.toFloat())
            }
        }
    }

    companion object {
        private val BRUSH_COLOR =
            SynchedEntityData.defineId(EntityEnchantedBroom::class.java, EntityDataSerializers.INT)

        private const val MAX_PASSENGERS = 2
    }
}
