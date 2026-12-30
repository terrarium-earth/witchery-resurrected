package net.msrandom.witchery.infusions.creature

import net.msrandom.witchery.infusions.WitcheryInfusions
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.entity.EntityType
import net.neoforged.neoforge.registries.datamaps.DataMapType
import java.util.*

data class CreaturePower(
    val abilities: List<CreatureAbility>,
    val sacrificeCharges: Int = 10,
    val extraRenderWidth: Float = 0f,
    val extraRenderHeight: Float = 0f,
) {
    companion object {
        @JvmField
        val CODEC: Codec<CreaturePower> = RecordCodecBuilder.create {
            it.group(
                CreatureAbility.CODEC.listOf().fieldOf("abilities").forGetter(CreaturePower::abilities),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("sacrifice_charges", 10).forGetter(CreaturePower::sacrificeCharges),
                Codec.FLOAT.optionalFieldOf("extra_render_width", 0f).forGetter(CreaturePower::extraRenderWidth),
                Codec.FLOAT.optionalFieldOf("extra_render_height", 0f).forGetter(CreaturePower::extraRenderHeight),
            ).apply(it, ::CreaturePower)
        }

        @JvmField
        val DATA_MAP: DataMapType<EntityType<*>, CreaturePower> = DataMapType
            .builder(
                WitcheryInfusions.identifier("creature_power"),
                Registries.ENTITY_TYPE,
                CODEC,
            ).synced(CODEC, false).build()
    }
}

data class CreaturePowerData(val entityType: EntityType<*>, val charges: Int) {
    val power
        get() = entityType.builtInRegistryHolder().getData(CreaturePower.DATA_MAP)

    fun hasAbility(type: CreatureAbility.Type<*>) =
        power?.abilities?.any { it.type == type } == true

    companion object {
        @JvmField
        val CODEC: Codec<CreaturePowerData> = RecordCodecBuilder.create { instance ->
            instance.group(
                BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("EntityType").forGetter(CreaturePowerData::entityType),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("Charges", 0).forGetter(CreaturePowerData::charges),
            ).apply(instance, ::CreaturePowerData)
        }

        @JvmField
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, CreaturePowerData> = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.ENTITY_TYPE), CreaturePowerData::entityType,
            ByteBufCodecs.VAR_INT, CreaturePowerData::charges,
            ::CreaturePowerData,
        )
    }
}
