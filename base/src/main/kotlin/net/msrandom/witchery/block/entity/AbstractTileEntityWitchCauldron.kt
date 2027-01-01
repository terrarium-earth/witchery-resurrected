package net.msrandom.witchery.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderSet
import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.Tag
import net.minecraft.network.Connection
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.WorldlyContainer
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.monster.Enemy
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeInput
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.cauldron.RitualBrewData
import net.msrandom.witchery.cauldron.TriggeredCauldronRitual
import net.msrandom.witchery.cauldron.BrewItemDataManager
import net.msrandom.witchery.cauldron.CauldronRitualData
import net.msrandom.witchery.cauldron.CauldronRitualStatus
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryMobEffects
import net.msrandom.witchery.init.WitcheryParticles
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.findEntity
import net.msrandom.witchery.util.getCircleGlyph
import net.msrandom.witchery.util.isNotBoss
import net.msrandom.witchery.util.randomPitch
import net.neoforged.bus.api.Event
import net.neoforged.bus.api.ICancellableEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.registries.holdersets.AndHolderSet
import java.util.UUID

abstract class AbstractTileEntityWitchCauldron(
    type: BlockEntityType<out AbstractTileEntityWitchCauldron>,
    pos: BlockPos,
    state: BlockState,
) : BlockEntity(type, pos, state), WorldlyContainer, RecipeInput {
    internal val items = mutableListOf<ItemStack>()

    abstract val isFull: Boolean

    abstract val fillPercentage: Float

    abstract val isReady: Boolean

    abstract val color: Int

    // TODO Separate power and heat requirements for recipes?
    val power: Int
        get() = items.sumOf { BrewItemDataManager.getPower(it.item) }

    val requiredHeatSources: HolderSet<Block>? = items
        .mapNotNull { BrewItemDataManager.requiredHeatSources(it.item) }
        .takeUnless { it.isEmpty() }
        ?.let { AndHolderSet(it) }

    var ritualData: CauldronRitualData? = null
        private set

    var ritualInitiator: Player? = null
        get() {
            if (field != null) {
                return field
            }

            return ritualInitiatorId?.let {
                level!!.findEntity(it) as? Player
            }
        }
        private set

    var ritualInitiatorId: UUID? = null
        private set

    val ritualStage get() = ritualData?.stage ?: 0

    private var powerData: PowerRequirements? = null

    val isPowered get() = powerData?.powered == true

    fun startRitual(data: RitualBrewData, initiator: Player?) {
        ritualData = CauldronRitualData(data)
        ritualInitiatorId = initiator?.uuid
        ritualInitiator = initiator
        sync()
    }

    fun tryAddStack(itemEntity: ItemEntity) {
        val stack = itemEntity.item

        if (ritualData == null && mayPlace(stack, itemEntity)) {
            addNewItem(stack, itemEntity)
            itemEntity.discard()
        }
    }

    override fun setLevel(level: Level) {
        super.setLevel(level)

        NeoForge.EVENT_BUS.post(CauldronLoadedEvent(this))
    }

    fun sync() {
        setChanged()
        val state = blockState
        level?.sendBlockUpdated(blockPos, state, state, Block.UPDATE_ALL)
    }

    private fun requiredRitualPower(power: Int = this.power): PowerRequirements {
        val source = PowerSources.findClosestPowerSource(this)

        val smallCircleGlyph = getCircleGlyph(level!!, blockPos, RitualCircle.CAULDRON_SMALL)
        val mediumCircleGlyph = getCircleGlyph(level!!, blockPos, RitualCircle.CAULDRON_MEDIUM)
        val smallSafe = smallCircleGlyph == WitcheryBlocks.GLYPH_RITUAL
        val smallRisky = smallCircleGlyph == WitcheryBlocks.GLYPH_INFERNAL
        val mediumSafe = mediumCircleGlyph == WitcheryBlocks.GLYPH_RITUAL
        val mediumRisky = mediumCircleGlyph == WitcheryBlocks.GLYPH_INFERNAL

        var risk = if (!smallSafe && !mediumSafe) {
            1
        } else {
            0
        }

        var powerScale = RITUAL_POWER_COST_FACTOR

        if (smallSafe) {
            powerScale -= 0.2f
        }

        if (mediumSafe) {
            powerScale -= 0.2f
        }

        if (smallRisky) {
            powerScale -= 0.37f
            ++risk
        }

        if (mediumRisky) {
            powerScale -= 0.37f
            ++risk
        }

        val scaledPower = power * powerScale
        val powered = power == 0 || (source != null && source.power >= scaledPower)

        // TODO Is this cast safe? are we losing enough precision to care?
        return PowerRequirements(scaledPower.toInt(), powered, risk)
    }

    private fun updatePower() {
        val power = power
        val wasPowered = powerData?.powered == true

        powerData = if (power <= 0) {
            if (items.isNotEmpty() && isFull && ritualData != null) {
                requiredRitualPower(0)
            } else {
                PowerRequirements(0, true, 0)
            }
        } else {
            val source = PowerSources.findClosestPowerSource(this)
            if (source == null) {
                null
            } else {
                if (items.isNotEmpty() && isFull && ritualData != null) {
                    requiredRitualPower(power)
                } else {
                    PowerRequirements(power, source.power >= power, 0)
                }
            }
        }

        val isPowered = powerData?.powered == true

        if (isPowered != wasPowered) {
            sync()
        }
    }

    open fun update() {
        if (level!!.isClientSide) {
            return
        }

        var powerUpdated = false
        if (isReady && level!!.gameTime % 20 == 7L) {
            powerUpdated = true
            updatePower()
        }

        if (level!!.gameTime % 10 != 8L) {
            return
        }

        if (!powerUpdated || powerData == null) {
            updatePower()
        }

        val powerRequirements = powerData
        val heatSource = level!!.getBlockState(blockPos.below())

        if (
            !isReady ||
            powerRequirements == null ||
            !powerRequirements.powered ||
            requiredHeatSources.let { it != null && !heatSource.`is`(it) } ||
            !isFull
        ) {
            val data = ritualData

            if (data != null && data.stage > INITIAL_RITUAL_STAGES) {
                clearCauldron()

                level!!.playSound(
                    null,
                    this.blockPos,
                    SoundEvents.ITEM_PICKUP,
                    SoundSource.BLOCKS,
                    0.5f,
                    level!!.randomPitch,
                )

                level!!.addNewParticles(
                    ColorParticleOption.create(WitcheryParticles.coloredSmoke, -0x777800),
                    blockPos.x + 0.5,
                    blockPos.y + 0.6,
                    blockPos.z + 0.5,
                    xOffset = 0.5,
                )
            }

            return
        }

        val ritual = ritualData ?: return

        ++ritual.stage
        sync()

        if (ritual.stage <= INITIAL_RITUAL_STAGES) {
            return
        }

        if (powerRequirements.value > 0f && PowerSources.findClosestPowerSource(this)?.tryUse(powerRequirements.value) != true) {
            if (ritual.stage <= INITIAL_RITUAL_STAGES + 1) {
                return
            }

            clearCauldron()
            level!!.playSound(
                null,
                this.blockPos,
                SoundEvents.ITEM_PICKUP,
                SoundSource.BLOCKS,
                0.5f,
                level!!.randomPitch
            )
            level!!.addNewParticles(
                ColorParticleOption.create(WitcheryParticles.coloredSmoke, -0x777800),
                blockPos.x + 0.5,
                blockPos.y + 0.6,
                blockPos.z + 0.5,
                xOffset = 0.5
            )

            return
        }

        @Suppress("UNCHECKED_CAST")
        fun <T : RitualBrewData> update(ritual: T) =
            (ritual.ritual as TriggeredCauldronRitual<T>).update(this, ritual)

        val risk = powerRequirements.risk + ritual.data.risk

        val status = update(ritual.data)

        when (status.type) {
            CauldronRitualStatus.Type.ONGOING -> {
                checkForMisfortune(risk.toFloat(), powerRequirements.value)
            }

            CauldronRitualStatus.Type.COMPLETE -> {
                level!!.playSound(
                    null,
                    this.blockPos,
                    SoundEvents.FIRE_EXTINGUISH,
                    SoundSource.BLOCKS,
                    0.5f,
                    level!!.randomPitch
                )
                level!!.addNewParticles(
                    ParticleTypes.EFFECT,
                    blockPos.x + 0.5,
                    blockPos.y + 0.6,
                    blockPos.z + 0.5,
                    xOffset = 0.5
                )
                clearCauldron()
                checkForMisfortune(risk.toFloat(), powerRequirements.value)
            }

            CauldronRitualStatus.Type.FAILED -> {
                level!!.playSound(
                    null,
                    this.blockPos,
                    SoundEvents.ITEM_PICKUP,
                    SoundSource.BLOCKS,
                    0.5f,
                    level!!.randomPitch
                )
                level!!.addNewParticles(
                    status.failure.particle(),
                    blockPos.x + 0.5,
                    blockPos.y.toDouble(),
                    blockPos.z + 0.5,
                    xOffset = 0.5,
                )

                val index = items.size - 1
                level!!.addFreshEntity(
                    ItemEntity(
                        level!!,
                        blockPos.x + 0.5,
                        blockPos.y + 0.6,
                        blockPos.z + 0.5,
                        items[index],
                    )
                )

                setItem(index, ItemStack.EMPTY)
                clearRitual()
            }
        }
    }

    open fun clearCauldron() {
        clearContent()

        ritualData = null

        if (blockState.block != WitcheryBlocks.fluidCauldron) {
            level!!.setBlock(blockPos, WitcheryBlocks.fluidCauldron.defaultBlockState(), Block.UPDATE_ALL)
        }

        NeoForge.EVENT_BUS.post(ClearCauldronEvent(this))
    }

    fun checkForMisfortune() {
        val powerData = powerData ?: return

        checkForMisfortune(powerData.risk + powerData.value / 3500f, powerData.value)
    }

    private fun checkForMisfortune(risk: Float, power: Int) {
        if (risk <= 0 || power <= 0f) {
            return
        }

        val roll = level!!.random.nextDouble() * (risk * 0.2 + 0.8)
        if (roll < 0.5) {
            return
        }

        when {
            roll < 0.75 -> applyToAllNear(MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 1200, 1))
            roll < 0.9 -> applyToAllNear(MobEffectInstance(WitcheryMobEffects.PARALYZED, 400, 2))
            roll < 0.98 -> applyToAllNear(MobEffectInstance(WitcheryMobEffects.insanity, 3600, 2))
            else -> {
                applyToAllNear(MobEffectInstance(WitcheryMobEffects.PARALYZED, 200, 2))

                repeat(level!!.random.nextInt(3) + 2) {
                    spawnBolt(level!!, blockPos.x, blockPos.y, blockPos.z)
                }
            }
        }
    }

    private fun applyToAllNear(effect: MobEffectInstance) {
        val entities = level!!.getEntitiesOfClass(LivingEntity::class.java, AABB.encapsulatingFullBlocks(blockPos.offset(-16, -16, -16), blockPos.offset(16, 16, 16)))
        for (entity in entities) {
            if (entity.distanceToSqr(blockPos.x + 0.5, entity.y, blockPos.z + 0.5) < 256 && entity !is Enemy && entity.isNotBoss) {
                val goodEffects = mutableListOf<Holder<MobEffect>>()
                val effects = entity.activeEffects
                for (buff in effects) {
                    val potion = buff.effect
                    if (WitcheryPotion.isGood(potion.value())) {
                        goodEffects.add(potion)
                    }
                }

                for (potion in goodEffects) {
                    entity.removeEffect(potion)
                }

                entity.addEffect(MobEffectInstance(effect))
            }
        }
    }

    private fun spawnBolt(level: Level, x: Int, y: Int, z: Int) {
        val xOffset = level.random.nextInt(7).let {
            if (it > 3) {
                it - 2.0
            } else {
                it - 4.0
            }
        }

        val zOffset = level.random.nextInt(7).let {
            if (it > 3) {
                it - 2.0
            } else {
                it - 4.0
            }
        }

        val lightningBolt = EntityType.LIGHTNING_BOLT.create(level)!!
        lightningBolt.moveTo(x + xOffset, y.toDouble(), z + zOffset)
        level.addFreshEntity(lightningBolt)
    }

    override fun getContainerSize() = items.size + 1
    override fun isEmpty() = items.isEmpty() || items.all(ItemStack::isEmpty)
    override fun getItem(index: Int): ItemStack = items.getOrElse(index) { ItemStack.EMPTY }
    override fun removeItem(index: Int, count: Int) = removeItemNoUpdate(index) // TODO This implementation doesn't seem right
    override fun removeItemNoUpdate(index: Int) = items.removeAt(index)

    override fun setItem(index: Int, stack: ItemStack) {
        if (index == items.size) {
            addNewItem(stack, null)
        } else {
            items[index] = stack
        }
    }

    private fun addNewItem(stack: ItemStack, entity: ItemEntity?) {
        val containerItem = stack.craftingRemainingItem
        items.add(stack)

        if (!containerItem.isEmpty) {
            level!!.addFreshEntity(
                ItemEntity(
                    level!!,
                    blockPos.x + 0.5,
                    blockPos.y + 1.0,
                    blockPos.z + 0.5,
                    containerItem
                )
            )
        }

        val event = NewItemAddedEvent(this, stack, entity)
        NeoForge.EVENT_BUS.post(event)

        if (!level!!.isClientSide) {
            if (!event.isCanceled) {
                val (particle, sound) = BrewItemDataManager.getSplashEffects(stack.item)

                level!!.playSound(null, blockPos, sound.value(), SoundSource.BLOCKS, 0.5f, level!!.randomPitch)

                level!!.addNewParticles(
                    particle,
                    blockPos.x + 0.5,
                    blockPos.y + 0.6,
                    blockPos.z + 0.5,
                    xOffset = 0.5,
                )
            } else {
                level!!.playSound(
                    null,
                    blockPos,
                    SoundEvents.PLAYER_SPLASH,
                    SoundSource.BLOCKS,
                    0.5f,
                    level!!.randomPitch,
                )
            }
        }

        setChanged()
    }

    override fun getMaxStackSize() = 1
    override fun stillValid(player: Player) = true
    override fun startOpen(player: Player) = Unit
    override fun stopOpen(player: Player) = Unit

    override fun canPlaceItem(index: Int, stack: ItemStack) =
        index == items.size && ritualData == null && mayPlace(stack, null)

    fun mayPlace(stack: ItemStack, entity: ItemEntity?): Boolean {
        val event = CheckCanAddItemEvent(this, stack, entity)

        NeoForge.EVENT_BUS.post(event)

        return event.isCanceled
    }

    fun clearRitual() {
        ritualData = null
    }

    override fun clearContent() {
        items.clear()
    }

    override fun getSlotsForFace(side: Direction) = (items.indices.toList() + items.size).toIntArray()
    override fun canPlaceItemThroughFace(index: Int, stack: ItemStack, direction: Direction?) = direction == Direction.UP && canPlaceItem(index, stack)
    override fun canTakeItemThroughFace(index: Int, stack: ItemStack, direction: Direction) = false

    override fun getUpdatePacket(): ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)

    override fun onDataPacket(
        net: Connection,
        pkt: ClientboundBlockEntityDataPacket,
        lookupProvider: HolderLookup.Provider
    ) = handleUpdateTag(pkt.tag, lookupProvider)

    override fun getUpdateTag(registries: HolderLookup.Provider) = CompoundTag().also { writeExtra(it, registries, true) }

    override fun handleUpdateTag(tag: CompoundTag, lookupProvider: HolderLookup.Provider) {
        readExtra(tag, lookupProvider, true)
    }

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        writeExtra(tag, registries, false)

        if (items.isNotEmpty()) {
            val list = ListTag()

            for (stack in items) {
                list.add(stack.save(registries))
            }

            tag.put("Items", list)
        }
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)
        readExtra(tag, registries, false)

        items.clear()
        val list = tag.getList("Items", Tag.TAG_COMPOUND.toInt())

        for (i in list.indices) {
            val itemTag = list.getCompound(i)

            val stack = ItemStack.parseOptional(registries, itemTag)

            if (stack.isEmpty) {
                continue
            }

            items.add(stack)
        }
    }

    protected open fun writeExtra(tag: CompoundTag, registries: HolderLookup.Provider, client: Boolean) {
        ritualData?.save(registries)?.let {
            tag.put("Ritual", it)
        }

        ritualInitiatorId?.let {
            tag.putUUID("RitualInitiatorId", it)
        }

        if (client) {
            tag.putBoolean("IsPowered", isPowered)
        }
    }

    protected open fun readExtra(tag: CompoundTag, registries: HolderLookup.Provider, client: Boolean) {
        ritualData = if (tag.contains("Ritual", Tag.TAG_COMPOUND.toInt())) {
            CauldronRitualData.load(tag.getCompound("Ritual"), registries)
        } else {
            null
        }

        if (tag.contains("RitualInitiator")) {
            ritualInitiatorId = tag.getUUID("RitualInitiator")
        } else {
            ritualInitiatorId = null
            ritualInitiator = null
        }

        if (client) {
            powerData = if (tag.getBoolean("IsPowered")) {
                PowerRequirements(0, true, 0)
            } else {
                null
            }
        }
    }

    companion object {
        const val CAPACITY_PER_BUCKET = 3
        const val INITIAL_RITUAL_STAGES = 20

        const val RITUAL_POWER_COST_FACTOR = 1.4f
    }

    private data class PowerRequirements(val value: Int, val powered: Boolean, val risk: Int)

    data class CauldronLoadedEvent(val cauldron: AbstractTileEntityWitchCauldron) : Event()
    data class ClearCauldronEvent(val cauldron: AbstractTileEntityWitchCauldron) : Event()

    data class CheckCanAddItemEvent(
        val cauldron: AbstractTileEntityWitchCauldron,
        val stack: ItemStack,
        val entity: ItemEntity?,
    ) : Event(), ICancellableEvent {
        fun allow() {
            isCanceled = true
        }
    }

    data class NewItemAddedEvent(
        val cauldron: AbstractTileEntityWitchCauldron,
        val stack: ItemStack,
        val entity: ItemEntity?,
    ) : Event(), ICancellableEvent
}
