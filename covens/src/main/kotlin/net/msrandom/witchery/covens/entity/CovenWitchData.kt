package net.msrandom.witchery.covens.entity

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.Holder
import net.minecraft.core.UUIDUtil
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.ComponentSerialization
import net.minecraft.resources.RegistryFixedCodec
import net.minecraft.util.RandomSource
import net.msrandom.witchery.util.asComponent
import java.util.*

data class CovenWitchData(val name: Component, val variant: Holder<CovenWitchVariant>, val id: UUID) {
    override fun hashCode() = id.hashCode()

    override fun equals(other: Any?) = this === other || other is CovenWitchData && id == other.id

    fun identicalTo(witch: EntityCovenWitch) =
        witch.customName == name && witch.variant == this.variant

    companion object {
        @JvmField
        val CODEC: MapCodec<CovenWitchData> = RecordCodecBuilder.mapCodec {
            it.group(
                ComponentSerialization.CODEC.fieldOf("Name").forGetter(CovenWitchData::name),
                CovenWitchVariant.CODEC.fieldOf("Variant").forGetter(CovenWitchData::variant),
                UUIDUtil.CODEC.fieldOf("Id").forGetter(CovenWitchData::id),
            ).apply(it, ::CovenWitchData)
        }

        fun pickName(random: RandomSource, variant: Holder<CovenWitchVariant>): Component {
            val lastNames = variant.value().lastNames
            val lastName = lastNames[random.nextInt(lastNames.size)]
            val firstName = CovenWitchNames.NAMES[random.nextInt(CovenWitchNames.NAMES.size)]

            return "$firstName ".asComponent.append(lastName)
        }
    }
}

data class QuestCovenWitchData(val data: CovenWitchData, val quest: Holder<CovenQuest>, val plottingRevenge: Boolean = false) {
    override fun hashCode() = data.hashCode()

    override fun equals(other: Any?) = other is QuestCovenWitchData && data == other.data

    companion object {
        @JvmField
        val CODEC: Codec<QuestCovenWitchData> = RecordCodecBuilder.create {
            it.group(
                CovenWitchData.CODEC.forGetter(QuestCovenWitchData::data),
                RegistryFixedCodec.create(CovenQuest.REGISTRY).fieldOf("Quest").forGetter(QuestCovenWitchData::quest),
                Codec.BOOL.optionalFieldOf("PlottingRevenge", false).forGetter(QuestCovenWitchData::plottingRevenge),
            ).apply(it, ::QuestCovenWitchData)
        }
    }
}
