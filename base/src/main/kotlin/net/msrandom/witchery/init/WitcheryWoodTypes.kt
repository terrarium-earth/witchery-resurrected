package net.msrandom.witchery.init

import net.minecraft.resources.ResourceKey
import net.minecraft.sounds.SoundEvents
import net.minecraft.util.random.SimpleWeightedRandomList
import net.minecraft.world.entity.vehicle.Boat
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.LeavesBlock
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider
import net.msrandom.kotlinutils.registry.BlockContentRegistrar
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.AlderLeavesBlock
import net.msrandom.witchery.block.BlockRowanLeaves
import net.msrandom.witchery.block.HawthornLeavesBlock
import net.msrandom.witchery.block.wood.WitcheryWoodType
import net.msrandom.witchery.util.enums.EnumExtension
import net.msrandom.witchery.util.enums.enumExtension
import net.msrandom.witchery.world.gen.feature.WitcheryConfiguredFeatures
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.asm.enumextension.EnumProxy
import java.util.function.Supplier

object WitcheryBoatTypes {
    @EnumExtension([Supplier::class, String::class, Supplier::class, Supplier::class, Supplier::class, Boolean::class])
    @JvmField
    val ROWAN: EnumProxy<Boat.Type> = boatExtension("rowan", WitcheryWoodTypes::ROWAN)

    @EnumExtension([Supplier::class, String::class, Supplier::class, Supplier::class, Supplier::class, Boolean::class])
    @JvmField
    val ALDER: EnumProxy<Boat.Type> = boatExtension("alder", WitcheryWoodTypes::ALDER)

    @EnumExtension([Supplier::class, String::class, Supplier::class, Supplier::class, Supplier::class, Boolean::class])
    @JvmField
    val HAWTHORN: EnumProxy<Boat.Type> = boatExtension("hawthorn", WitcheryWoodTypes::HAWTHORN)

    private fun boatExtension(name: String, woodType: () -> WitcheryWoodType) =
        enumExtension<Boat.Type>(
            Supplier { woodType().planks },
            WitcheryResurrected.identifier(name).toString(),
            Supplier { woodType().boat },
            Supplier { woodType().chestBoat },
            Supplier { Items.STICK },
            false,
        )
}

object WitcheryWoodTypes {
    val blockRegistrar = BlockContentRegistrar(WitcheryResurrected.MOD_ID)
    val itemRegistrar = ItemContentRegistrar(WitcheryResurrected.MOD_ID)

    @JvmField
    val ROWAN = add(
        "rowan",
        leafFactory = ::BlockRowanLeaves,
        boatType = { WitcheryBoatTypes.ROWAN.value },
        tree = WitcheryConfiguredFeatures.ROWAN_TREE,
        blockSetType = {
            BlockSetType(
                it,
                false,
                false,
                true,
                BlockSetType.PressurePlateSensitivity.EVERYTHING,
                SoundType.WOOD,
                SoundEvents.WOODEN_DOOR_CLOSE,
                SoundEvents.WOODEN_DOOR_OPEN,
                SoundEvents.WOODEN_TRAPDOOR_CLOSE,
                SoundEvents.WOODEN_TRAPDOOR_OPEN,
                SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_OFF,
                SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
            )
        },
        randomLeafGetter = { leavesBlock ->
            WeightedStateProvider(
                SimpleWeightedRandomList.builder<BlockState>()
                    .add(leavesBlock.defaultBlockState().setValue(BlockRowanLeaves.HAS_BERRIES, false), 3)
                    .add(leavesBlock.defaultBlockState().setValue(BlockRowanLeaves.HAS_BERRIES, true), 1)
            )
        }
    )

    @JvmField
    val ALDER = add(
        "alder",
        leafFactory = ::AlderLeavesBlock,
        boatType = { WitcheryBoatTypes.ALDER.value },
        tree = WitcheryConfiguredFeatures.ALDER_TREE
    )

    @JvmField
    val HAWTHORN = add(
        "hawthorn",
        leafFactory = ::HawthornLeavesBlock,
        boatType = { WitcheryBoatTypes.HAWTHORN.value },
        tree = WitcheryConfiguredFeatures.HAWTHORN_TREE,
        flammability = 1,
        fireSpreadSpeed = 1
    )

    private fun add(
        name: String,
        leafFactory: (properties: BlockBehaviour.Properties) -> LeavesBlock = ::LeavesBlock,
        tree: ResourceKey<ConfiguredFeature<*, *>>,
        boatType: () -> Boat.Type,
        flammability: Int = 5,
        fireSpreadSpeed: Int = 20,
        blockSetType: (key: String) -> BlockSetType = ::BlockSetType,
        randomLeafGetter: (leafBlock: LeavesBlock) -> BlockStateProvider = BlockStateProvider::simple,
    ): WitcheryWoodType {
        val key = WitcheryResurrected.identifier(name)

        return WitcheryWoodType(
            key,
            blockRegistrar,
            itemRegistrar,
            boatType,
            flammability,
            fireSpreadSpeed,
            blockSetType(key.toString()),
            leafFactory,
            randomLeafGetter,
            tree,
        )
    }

    fun bootstrap(bus: IEventBus) {
        blockRegistrar.initialize(bus)
        itemRegistrar.initialize(bus)
    }
}
