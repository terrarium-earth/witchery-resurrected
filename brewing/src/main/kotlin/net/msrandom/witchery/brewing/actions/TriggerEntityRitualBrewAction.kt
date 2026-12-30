package net.msrandom.witchery.brewing.actions

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.GlobalPos
import net.minecraft.core.HolderSet
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.block.entity.AreaMarkerRegistry
import net.msrandom.witchery.brewing.BrewingCauldronData
import net.msrandom.witchery.brewing.actions.TriggerRitualBrewAction.Companion.isDistanceAllowed
import net.msrandom.witchery.brewing.actions.effects.ItemBrewEffectInstance
import net.msrandom.witchery.brewing.block.entity.CapacityCounter
import net.msrandom.witchery.cauldron.RitualBrewData
import net.msrandom.witchery.cauldron.TriggeredCauldronRitual
import net.msrandom.witchery.cauldron.CauldronRitualStatus
import net.msrandom.witchery.init.WitcheryPointsOfInterest
import net.msrandom.witchery.init.items.WitcheryPoppetItems
import net.msrandom.witchery.item.ItemTaglockKit
import net.msrandom.witchery.rite.curse.Curse.Companion.isCurseImmune
import net.msrandom.witchery.util.asComponent
import java.util.*
import kotlin.jvm.optionals.getOrElse

class TriggerEntityRitualBrewAction(nullifiers: HolderSet<Item>, yieldPenalty: Int, hidden: Boolean) : BrewAction(nullifiers, yieldPenalty, hidden) {
    override val type get() = BrewingActionSerializers.setVictim

    override fun setupRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        brewingData: BrewingCauldronData,
        stack: ItemStack,
        itemEntity: ItemEntity?,
    ) {
        val builder = brewingData.brewBuilder
        val brewData = builder.data

        brewingData.setupRitual(
            Ritual.Data(
                brewData.effects,
                stack,
                Optional.ofNullable(builder.ritualTargets.getOrNull(0)),
                brewingData.hasLeonardBoost(),
                brewingData.covenSize(),
            ),
            itemEntity,
        )
    }

    override fun isCauldronReady(cauldron: AbstractTileEntityWitchCauldron): Boolean {
        return super.isCauldronReady(cauldron) && cauldron.isFull
    }

    override fun checkRuined(brewBuilder: BrewBuilder, capacityCounter: CapacityCounter) =
        brewBuilder.data.effects.isEmpty()

    object Ritual : TriggeredCauldronRitual<Ritual.Data> {
        override val codec = Data.CODEC

        override fun update(
            cauldron: AbstractTileEntityWitchCauldron,
            data: Data,
        ): CauldronRitualStatus {
            val targetEntity = ItemTaglockKit.getBoundEntity(cauldron.level!!, data.stack)
                ?: return CauldronRitualStatus.failure(CauldronRitualStatus.Failure.OTHER_FAILURE)

            if (!isDistanceAllowed(cauldron.level!!, cauldron.blockPos, targetEntity.blockPosition(), targetEntity.level().dimension(), data.covenSize, data.leonard)) {
                return CauldronRitualStatus.failure(CauldronRitualStatus.Failure.TARGET_TOO_FAR)
            }

            if (data.effects.any { !it.validRitualCircles(cauldron, data.mainTarget(cauldron)) }) {
                return CauldronRitualStatus.failure(CauldronRitualStatus.Failure.INVALID_CIRCLES)
            }

            var isImmune = targetEntity.isCurseImmune

            if (!isImmune) {
                isImmune = WitcheryPointsOfInterest.areaProtectionPointsOfInterest.any {
                    AreaMarkerRegistry.isProtectionActive(targetEntity, it)
                }
            }

            if (!isImmune && !WitcheryPoppetItems.voodooProtectionActivated(null, ItemStack.EMPTY, targetEntity, 1)) {
                data.effects.forEach {
                    it.entityRitual(cauldron, data, targetEntity, data.covenSize)
                }
            }

            return CauldronRitualStatus.success(true)
        }

        data class Data(
            val effects: List<ItemBrewEffectInstance>,
            val stack: ItemStack,
            val ritualTarget: Optional<GlobalPos>,
            val leonard: Boolean,
            val covenSize: Int,
        ): RitualBrewData {
            override val ritual
                get() = BrewingCauldronRitualTypes.entity

            override val risk
                get() = if (leonard) {
                    1
                } else {
                    0
                }

            fun mainTarget(cauldron: AbstractTileEntityWitchCauldron): GlobalPos =
                ritualTarget.getOrElse {
                    GlobalPos.of(cauldron.level!!.dimension(), cauldron.blockPos)
                }

            companion object {
                @JvmField
                val CODEC: MapCodec<Data> = RecordCodecBuilder.mapCodec {
                    it.group(
                        ItemBrewEffectInstance.CODEC.listOf().fieldOf("Effects").forGetter(Data::effects),
                        ItemStack.CODEC.fieldOf("Trigger").forGetter(Data::stack),
                        GlobalPos.CODEC.optionalFieldOf("Target").forGetter(Data::ritualTarget),
                        Codec.BOOL.optionalFieldOf("Leonard", false).forGetter(Data::leonard),
                        Codec.BYTE.xmap(Byte::toInt, Int::toByte).fieldOf("CovenSize").forGetter(Data::covenSize)
                    ).apply(it, ::Data)
                }
            }
        }
    }
}
