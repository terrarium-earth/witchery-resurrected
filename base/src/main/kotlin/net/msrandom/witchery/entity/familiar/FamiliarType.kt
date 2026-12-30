package net.msrandom.witchery.entity.familiar

import com.mojang.serialization.*
import com.mojang.serialization.codecs.RecordCodecBuilder
import io.netty.buffer.ByteBuf
import net.minecraft.core.Holder
import net.minecraft.core.Registry
import net.minecraft.core.UUIDUtil
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.VariantHolder
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.item.component.CustomData
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.util.listOrScalarOf
import net.neoforged.neoforge.registries.datamaps.DataMapType
import java.util.*
import java.util.stream.Stream

private val defaultBoundAttributeBuffs = mapOf(
    Attributes.MAX_HEALTH to 40.0,
    Attributes.ARMOR to 5.0,
)

private val defaultBoundEffects = listOf(
    MobEffectInstance(MobEffects.WATER_BREATHING, MobEffectInstance.INFINITE_DURATION, 0, true, false)
)

data class FamiliarInfo(
    val unbindAbsorption: Float = 0f,
    val boundAttributeBuffs: Map<Holder<Attribute>, Double> = defaultBoundAttributeBuffs,
    val boundEffects: List<MobEffectInstance> = defaultBoundEffects,
    val extraData: Optional<CustomData> = Optional.empty(),
) {
    companion object {
        @JvmField
        val CODEC: Codec<FamiliarInfo> = RecordCodecBuilder.create {
            it.group(
                Codec.FLOAT.optionalFieldOf("unbind_absorption", 0f).forGetter(FamiliarInfo::unbindAbsorption),
                Codec
                    .simpleMap(
                        BuiltInRegistries.ATTRIBUTE.holderByNameCodec(),
                        Codec.DOUBLE,
                        BuiltInRegistries.ATTRIBUTE
                    )
                    .codec()
                    .optionalFieldOf("bound_attribute_buffs", defaultBoundAttributeBuffs)
                    .forGetter(FamiliarInfo::boundAttributeBuffs),
                MobEffectInstance.CODEC
                    .listOf()
                    .optionalFieldOf("bound_effects", defaultBoundEffects)
                    .forGetter(FamiliarInfo::boundEffects),
                CustomData.CODEC.optionalFieldOf("extra_data")
                    .forGetter(FamiliarInfo::extraData),
            ).apply(it, ::FamiliarInfo)
        }

        @JvmField
        val DATA_MAP: DataMapType<EntityType<*>, FamiliarInfo> =
            DataMapType.builder(WitcheryResurrected.identifier("familiar"), Registries.ENTITY_TYPE, CODEC).build()
    }
}

data class FamiliarInstance(
    val entityType: EntityType<*>,
    val id: UUID,
    val data: CompoundTag,
    val isSummoned: Boolean,
) {
    companion object {
        @JvmField
        val CODEC: Codec<FamiliarInstance> = RecordCodecBuilder.create {
            it.group(
                BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("Type").forGetter(FamiliarInstance::entityType),
                UUIDUtil.CODEC.fieldOf("Id").forGetter(FamiliarInstance::id),
                CompoundTag.CODEC.fieldOf("Data").forGetter(FamiliarInstance::data),
                Codec.BOOL.fieldOf("Summoned").forGetter(FamiliarInstance::isSummoned),
            ).apply(it, ::FamiliarInstance)
        }

        @JvmField
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, FamiliarInstance> = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.ENTITY_TYPE), FamiliarInstance::entityType,
            UUIDUtil.STREAM_CODEC, FamiliarInstance::id,
            ByteBufCodecs.BOOL, FamiliarInstance::isSummoned,
        ) { type, id, isSummoned ->
            FamiliarInstance(type, id, CompoundTag(), isSummoned)
        }
    }
}
