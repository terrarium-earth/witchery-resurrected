package net.msrandom.witchery.init

import net.minecraft.core.BlockPos
import net.minecraft.core.registries.Registries
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.BlockDemonHeart
import net.msrandom.witchery.block.entity.*
import net.neoforged.neoforge.registries.DeferredHolder

object WitcheryTileEntities : ContentRegistrar<BlockEntityType<*>>(Registries.BLOCK_ENTITY_TYPE, WitcheryResurrected.MOD_ID) {
    @JvmStatic
    val WITCHES_OVEN by create("witches_oven", ::TileEntityWitchesOven, WitcheryBlocks::WITCHES_OVEN)

    @JvmStatic
    val DEMON_HEART by create("demon_heart", BlockDemonHeart::Entity, WitcheryBlocks::DEMON_HEART, WitcheryBlocks::WALL_DEMON_HEART)

    @JvmStatic
    val DISTILLERY by create("distillery", ::TileEntityDistillery, WitcheryBlocks::DISTILLERY)

    @JvmStatic
    val KETTLE by create("kettle", ::TileEntityKettle, WitcheryBlocks::KETTLE)

    @JvmStatic
    val PLACED_ITEM by create("placed_item", ::TileEntityPlacedItem, WitcheryBlocks::PLACED_ITEM)

    @JvmStatic
    val BARRIER by create("barrier", ::TileEntityBarrier, WitcheryBlocks::barrier)

    @JvmStatic
    val GODDESS_STATUE by create("statue_of_the_goddess", ::TileEntityStatueGoddess, WitcheryBlocks::STATUE_GODDESS)

    @JvmStatic
    val HEART_GLYPH by create("heart_glyph", ::HeartGlyphBlockEntity, WitcheryBlocks::HEART_GLYPH)

    @JvmStatic
    val ALTAR by create("altar", ::TileEntityAltar, WitcheryBlocks::ALTAR)

    @JvmStatic
    val POPPET_SHELF by create("poppet_shelf", ::TileEntityPoppetShelf, WitcheryBlocks::POPPET_SHELF)

    @JvmStatic
    val AREA_RITE_PROTECTION by create("area_rite_protection", ::TileEntityAreaRiteProtection, WitcheryBlocks::OCCLUDED_SUMMONS_STATUE, WitcheryBlocks::BROKEN_CURSES_STATUE)

    @JvmStatic
    val bloodTrap by create("blood_trap", ::TileEntityBloodTrap, WitcheryBlocks::hawthornDoor)

    @JvmStatic
    val ALDER_DOOR by create("alder_door", ::TileEntityAlderDoor, WitcheryBlocks::DISGUISED_ALDER_DOOR)

    @JvmStatic
    val VOID_BRAMBLE by create("void_bramble", ::TileEntityVoidBramble, WitcheryBlocks::VOID_BRAMBLE)

    @JvmStatic
    val fluidCauldron: BlockEntityType<FluidTileEntityWitchCauldron> by create("witch_cauldron", this) {
        BlockEntityType.Builder.of(::FluidTileEntityWitchCauldron, WitcheryBlocks.fluidCauldron)
    }

    @JvmStatic
    val candelabra: BlockEntityType<CandelabraBlockEntity> by create("candelabra", this) {
        BlockEntityType.Builder.of(
            ::CandelabraBlockEntity,
            WitcheryBlocks.CANDELABRA_3,
            WitcheryBlocks.CANDELABRA_5,
            WitcheryBlocks.CANDELABRA_7,
            WitcheryBlocks.CANDELABRA_9,
        )
    }

    private fun <T : BlockEntity> create(
        name: String,
        factory: (pos: BlockPos, state: BlockState) -> T,
        vararg validBlocks: () -> Block,
    ): DeferredHolder<BlockEntityType<*>, BlockEntityType<T>> = register(name) {
        BlockEntityType.Builder.of(factory, *validBlocks.map { it() }.toTypedArray()).build(null)
    }

    inline fun <reified T : BlockEntity> create(name: String, noinline factory: (pos: BlockPos, state: BlockState) -> T, registrar: ContentRegistrar<BlockEntityType<*>>, vararg validBlocks: () -> Block) =
        registrar.register(name) { BlockEntityType.Builder.of(factory, *validBlocks.map { it() }.toTypedArray()).build(null) }

    inline fun <reified T : BlockEntity> create(name: String, registrar: ContentRegistrar<BlockEntityType<*>>, crossinline builder: () -> BlockEntityType.Builder<T>) =
        registrar.register(name) { builder().build(null) }
}
