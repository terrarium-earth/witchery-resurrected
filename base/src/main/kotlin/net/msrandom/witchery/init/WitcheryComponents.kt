package net.msrandom.witchery.init

import com.mojang.serialization.Codec
import net.minecraft.core.GlobalPos
import net.minecraft.core.Holder
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.world.item.Item
import net.minecraft.world.level.biome.Biome
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.kotlinutils.registry.DataComponentTypeRegistrar.registering
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.TrappedPlants
import net.msrandom.witchery.item.KeyringKeys
import net.msrandom.witchery.network.book.CIRCLE_MAGIC_PAGE_CODEC
import net.msrandom.witchery.network.book.RitualPage
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.util.EntityBinding
import net.msrandom.witchery.util.getValue
import java.util.function.UnaryOperator

object WitcheryComponents : ContentRegistrar<DataComponentType<*>>(Registries.DATA_COMPONENT_TYPE, WitcheryResurrected.MOD_ID) {
    @JvmStatic
    val locationBinding: DataComponentType<GlobalPos> by register("location_binding") {
        DataComponentType.builder<GlobalPos>().persistent(GlobalPos.CODEC).build()
    }

    @JvmStatic
    val entityBinding: DataComponentType<EntityBinding> by register("entity_binding") {
        DataComponentType.builder<EntityBinding>().persistent(EntityBinding.CODEC).build()
    }

    @JvmStatic
    val additionalTradeCost: DataComponentType<Int> by registering<Int> {
        networkSynchronized(ByteBufCodecs.VAR_INT)
    }

    // TODO Maybe swap entityBinding and targetEntityBinding to be sourceBinding and targetBinding where the latter is the usual one to use?
    @JvmStatic
    val targetEntityBinding: DataComponentType<EntityBinding> by register("target_entity_binding") {
        DataComponentType.builder<EntityBinding>().persistent(EntityBinding.CODEC).build()
    }

    @JvmStatic
    val keyRingKeys: DataComponentType<KeyringKeys> by register("key_ring_keys") {
        DataComponentType.builder<KeyringKeys>().persistent(KeyringKeys.CODEC).build()
    }

    @JvmStatic
    val circles: DataComponentType<List<RitualCircle>> by register("circles") {
        DataComponentType.builder<List<RitualCircle>>().persistent(RitualCircle.CODEC.listOf()).build()
    }

    @JvmStatic
    val page: DataComponentType<Int> by register("page") {
        DataComponentType.builder<Int>().persistent(Codec.INT).build()
    }

    @JvmStatic
    val ritualPage: DataComponentType<RitualPage> by register("ritual_page") {
        DataComponentType.builder<RitualPage>().persistent(CIRCLE_MAGIC_PAGE_CODEC).build()
    }

    @JvmStatic
    val itemBinding: DataComponentType<Item> by register("item_binding") {
        DataComponentType.builder<Item>().persistent(BuiltInRegistries.ITEM.byNameCodec()).build()
    }

    @JvmStatic
    val effectBinding: DataComponentType<TrappedPlants.EffectBinding> by register("effect_binding") {
        DataComponentType.builder<TrappedPlants.EffectBinding>().persistent(TrappedPlants.EffectBinding.CODEC).build()
    }

    @JvmStatic
    val biome: DataComponentType<Holder<Biome>> by register("biome") {
        DataComponentType.builder<Holder<Biome>>().persistent(Biome.CODEC).build()
    }
}
