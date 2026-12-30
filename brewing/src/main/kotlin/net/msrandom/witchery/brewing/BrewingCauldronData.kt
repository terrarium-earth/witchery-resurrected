package net.msrandom.witchery.brewing

import net.minecraft.core.GlobalPos
import net.minecraft.util.FastColor
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.block.entity.FluidTileEntityWitchCauldron
import net.msrandom.witchery.brewing.WitcheryBrewing.Companion.increaseBottlingSkill
import net.msrandom.witchery.brewing.actions.*
import net.msrandom.witchery.brewing.block.entity.CapacityCounter
import net.msrandom.witchery.brewing.entity.EntityLeonard
import net.msrandom.witchery.brewing.item.BrewingComponents
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.brewing.potion.BrewingPotions
import net.msrandom.witchery.cauldron.RitualBrewData
import net.msrandom.witchery.cauldron.BrewItemDataManager
import net.msrandom.witchery.entity.familiar.hasFamiliarPower
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.init.items.WitcheryEquipmentItems
import net.msrandom.witchery.util.sendBlockUpdated
import net.neoforged.neoforge.attachment.AttachmentType

fun AbstractTileEntityWitchCauldron.targetLevel(target: GlobalPos) = level!!.server!!.getLevel(target.dimension)

/**
 * The way the cauldron is handled is meant to store the least amount of data while doing the least amount of "lookback" for what items have been used.
 *
 * What this means is, we do not store any in-flight brewing data, as it can all be loaded from the item list.
 * Everything is instead stored in memory, to avoid having to iterate over the item list unless strictly necessary.
 * Currently, a reload can only happen with reloading the world, so there is no risk of the in-memory data being stale.
 */
class BrewingCauldronData(val cauldron: FluidTileEntityWitchCauldron) {
    var brewBuilder = BrewBuilder()
        private set

    var capacityCounter = CapacityCounter()
        private set

    var yieldPenalty = 0
        private set

    var forcedColor: DyeColor? = null

    private val alreadyUsed = hashSetOf<BrewAction>()
    private var ruined = false

    init {
        for (i in 0 until cauldron.size()) {
            val stack = cauldron.getItem(i)

            BrewAction.forItem(stack.item)?.let { action ->
                applyAction(action, stack)
            }
        }
    }

    private fun ruin() {
        ruined = true
        capacityCounter = CapacityCounter()
        yieldPenalty = 0
        brewBuilder = BrewBuilder()
        alreadyUsed.clear()
        forcedColor = DyeColor.BLACK
        cauldron.color = DyeColor.BLACK.textureDiffuseColor
        cauldron.colorComponents = 1
        cauldron.removeBaseColor = true
        cauldron.smoke = true

        if (!cauldron.level!!.isClientSide) {
            cauldron.checkForMisfortune()
        }
    }

    fun canBottle() = cauldron.size() > 0

    /**
     * Attempts to return the current brew data as a brew [ItemStack]
     * @return An [ItemStack] of a brew item if it's possible to bottle this brew, otherwise [ItemStack.EMPTY]
     */
    fun tryBottle(player: Player): ItemStack {
        if (ruined) {
            cauldron.drain(FluidTileEntityWitchCauldron.CAPACITY_MILLI_BOTTLES)
            cauldron.sync()

            return BrewingItems.brew.defaultInstance.apply {
                set(BrewingComponents.drinkableBrewData, brewBuilder.data.buildDrinkable(forcedColor))
            }
        }

        if (cauldron.ritualData != null) {
            return ItemStack.EMPTY
        }

        if (!cauldron.isPowered) {
            return ItemStack.EMPTY
        }

        if (cauldron.isEmpty) {
            return ItemStack.EMPTY
        }

        val drain = FluidTileEntityWitchCauldron.CAPACITY_MILLI_BOTTLES / getDrainDivider(player)

        if (!cauldron.canDrain(drain)) {
            return ItemStack.EMPTY
        }

        var bottled = ItemStack.EMPTY

        for (slot in cauldron.size() - 1 downTo 0) {
            val action = BrewAction.forItem(cauldron.getItem(slot).item) ?: continue

            bottled = action.bottle(brewBuilder.data, capacityCounter.used, forcedColor)

            if (!bottled.isEmpty) {
                break
            }
        }

        if (bottled.isEmpty) {
            bottled = BrewingItems.brew.defaultInstance.apply {
                set(BrewingComponents.drinkableBrewData, brewBuilder.data.buildDrinkable(forcedColor))
            }
        }

        increaseSkill(player)

        cauldron.drain(drain)
        cauldron.sync()

        return bottled
    }

    private fun getDrainDivider(player: Player): Int {
        var yieldAmount = 0
        val levelSkill = WitcheryBrewing.BOTTLING_SKILL[player] / 30
        val decanting = player.getEffect(BrewingPotions.decanting)?.let { it.amplifier + 1 } ?: 0
        var gearLevel = 0

        when (player.getItemBySlot(EquipmentSlot.HEAD).item) {
            WitcheryEquipmentItems.WITCH_HAT -> gearLevel += 1
            // TODO (foresight) WitcheryEquipmentItems.BABAS_HAT -> gearLevel += 2
        }

        when (player.getItemBySlot(EquipmentSlot.CHEST).item) {
            WitcheryEquipmentItems.WITCH_ROBES -> gearLevel += 1
            // TODO (necromancy) WitcheryEquipmentItems.NECROMANCERS_ROBES -> gearLevel += 2
        }

        val brewMastery = player.hasFamiliarPower(WitcheryBrewing.FAMILIAR_GRANTS_CAULDRON_BREW_MASTERY)
        if (levelSkill == 1) {
            yieldAmount = if (gearLevel >= 1 || decanting >= 1) 2 else 1
        } else if (levelSkill >= 2) {
            yieldAmount = when {
                gearLevel >= 3 && decanting >= 3 && brewMastery -> 9
                gearLevel >= 2 && decanting >= 3 && brewMastery -> 8
                gearLevel >= 2 && decanting >= 3 -> 7
                gearLevel >= 2 && decanting >= 2 -> 6
                gearLevel >= 2 && decanting >= 1 -> 5
                gearLevel >= 2 || decanting >= 1 -> 4
                gearLevel >= 1 -> 3
                else -> 2
            }
        }

        yieldAmount = (yieldAmount - yieldPenalty).coerceAtLeast(0)
        return when {
            yieldAmount < 6 -> yieldAmount + 1
            yieldAmount < 8 -> yieldAmount * 2 - 6
            else -> yieldAmount * 15 - 120
        }
    }

    fun mayPlace(stack: ItemStack): Boolean {
        val action = BrewAction.forItem(stack.item) ?: return false

        return action.isCauldronReady(cauldron)
    }

    private fun augmentColor(action: BrewAction, item: Item) {
        if (forcedColor != null && action.dyeColor == null) {
            return
        }

        cauldron.lastColor = cauldron.color
        cauldron.lastColorTime = cauldron.level!!.gameTime

        if (action.dyeColor != null) {
            forcedColor = action.dyeColor
            cauldron.color = action.dyeColor!!.textureDiffuseColor
            cauldron.colorComponents = 1
            cauldron.removeBaseColor = true
            return
        }

        val itemColor = BrewItemDataManager.getColor(item)
        val currentRed = FastColor.ARGB32.red(cauldron.color)
        val currentGreen = FastColor.ARGB32.green(cauldron.color)
        val currentBlue = FastColor.ARGB32.blue(cauldron.color)

        val itemRed = FastColor.ARGB32.red(itemColor)
        val itemGreen = FastColor.ARGB32.green(itemColor)
        val itemBlue = FastColor.ARGB32.blue(itemColor)

        val colorComponents = cauldron.colorComponents
        val newRed = (currentRed * colorComponents + itemRed) / (colorComponents + 1)
        val newGreen = (currentGreen * colorComponents + itemGreen) / (colorComponents + 1)
        val newBlue = (currentBlue * colorComponents + itemBlue) / (colorComponents + 1)

        cauldron.color = FastColor.ARGB32.color(0, newRed, newGreen, newBlue)
        ++cauldron.colorComponents
    }

    fun handleNewItem(stack: ItemStack, entity: ItemEntity?): Boolean {
        val action = BrewAction.forItem(stack.item) ?: return false

        action.processNullifiers(cauldron)

        applyAction(action, stack)

        sendBlockUpdated(cauldron.level!!, cauldron.blockPos)

        action.updateCauldron(cauldron, entity)

        if (!ruined) {
            yieldPenalty = yieldPenalty.coerceAtLeast(0)
            action.setupRitual(cauldron, this, stack, entity)
        } else {
            return false
        }

        return true
    }

    private fun applyAction(action: BrewAction, stack: ItemStack) {
        if (ruined) {
            return
        }

        if (brewBuilder.locked) {
            ruin()
            return
        }

        if (action in alreadyUsed) {
            ruin()
            return
        } else if (action.effectFactory != null) {
            alreadyUsed.removeAll { it.effectFactory == null }
        }

        alreadyUsed.add(action)

        if (action.checkRuined(brewBuilder, capacityCounter)) {
            ruin()
            return
        }

        augmentColor(action, stack.item)

        action.updateCapacity(capacityCounter)
        action.augmentBrew(brewBuilder, stack)
        yieldPenalty += action.yieldPenalty

        brewBuilder.tryAddEffect(action, stack)
    }

    fun increaseSkill(player: Player) {
        val currentSkillLevel = WitcheryBrewing.BOTTLING_SKILL[player]

        if (currentSkillLevel < 100 && capacityCounter.used >= currentSkillLevel / 30 * 2) {
            player.increaseBottlingSkill(currentSkillLevel)
        }
    }

    fun setupRitual(data: RitualBrewData, itemEntity: ItemEntity?) {
        val initiator = itemEntity?.thrower?.let(itemEntity.level()::getPlayerByUUID)

        cauldron.startRitual(data, initiator)
    }

    fun hasLeonardBoost(): Boolean {
        val pos = cauldron.blockPos
        val level = cauldron.level!!

        val leonardPresent = level.getEntitiesOfClass(
            EntityLeonard::class.java,
            AABB.encapsulatingFullBlocks(pos.offset(-16, -16, -16), pos.offset(16, 16, 16))
        ).any { !it.isRemoved && it.health > 1 }

        return leonardPresent
    }

    fun covenSize(): Int {
        val covenSize = 0

        /*
        TODO Move to covens module via event
        var players = false
        val bounds = AABB(blockPos.x - 5.5, blockPos.y - 5.5, blockPos.z - 5.5, blockPos.x + 6.5, blockPos.y + 6.5, blockPos.z + 6.5)
        for (witch in level!!.getEntitiesOfClass(LivingEntity::class.java, bounds)) {
            if (witch is EntityCovenWitch) {
                if (witch.ownerUUID != null) {
                    ++count
                }
            } else if (witch is Player && witch.extension.coven.isNotEmpty()) {
                if (players) {
                    ++count
                } else {
                    players = true
                }
            }
        }*/

        return covenSize
    }

    companion object {
        @JvmField
        val ATTACHMENT_TYPE: AttachmentType<BrewingCauldronData> = AttachmentType.builder { cauldron ->
            BrewingCauldronData(cauldron as FluidTileEntityWitchCauldron)
        }.build()
    }
}
