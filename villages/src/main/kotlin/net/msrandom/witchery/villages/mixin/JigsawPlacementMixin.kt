@file:Mixin(JigsawPlacement::class)
@file:JvmName("JigsawPlacementMixin")

package net.msrandom.witchery.villages.mixin

import com.llamalad7.mixinextras.injector.wrapoperation.Operation
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
import com.llamalad7.mixinextras.sugar.Share
import com.llamalad7.mixinextras.sugar.ref.LocalRef
import net.minecraft.core.Registry
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelHeightAccessor
import net.minecraft.world.level.chunk.ChunkGenerator
import net.minecraft.world.level.levelgen.RandomState
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.villages.world.WallJigsawPlacer
import org.apache.commons.lang3.mutable.MutableObject
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

@WrapOperation(
    method = ["addPieces(Lnet/minecraft/world/level/levelgen/RandomState;IZLnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplateManager;Lnet/minecraft/world/level/LevelHeightAccessor;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/Registry;Lnet/minecraft/world/level/levelgen/structure/PoolElementStructurePiece;Ljava/util/List;Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/world/level/levelgen/structure/pools/alias/PoolAliasLookup;Lnet/minecraft/world/level/levelgen/structure/templatesystem/LiquidSettings;)V"],
    at = [At("NEW", target = "org.apache.commons.lang3.mutable.MutableObject")],
)
private fun wrapMutableFreeShape(
    shape: Any,
    operation: Operation<MutableObject<VoxelShape>>,
    @Share("free") structureFreeSpace: LocalRef<MutableObject<VoxelShape>>,
): MutableObject<VoxelShape> {
    val value = operation.call(shape)
    structureFreeSpace.set(value)
    return value
}

@Inject(
    method = ["addPieces(Lnet/minecraft/world/level/levelgen/RandomState;IZLnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplateManager;Lnet/minecraft/world/level/LevelHeightAccessor;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/Registry;Lnet/minecraft/world/level/levelgen/structure/PoolElementStructurePiece;Ljava/util/List;Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/world/level/levelgen/structure/pools/alias/PoolAliasLookup;Lnet/minecraft/world/level/levelgen/structure/templatesystem/LiquidSettings;)V"],
    at = [At("TAIL")],
)
private fun addExtraWallPieces(
    randomState: RandomState,
    maxDepth: Int,
    useExpansionHack: Boolean,
    chunkGenerator: ChunkGenerator,
    structureTemplateManager: StructureTemplateManager,
    level: LevelHeightAccessor,
    random: RandomSource,
    pools: Registry<StructureTemplatePool>,
    startPiece: PoolElementStructurePiece,
    pieces: MutableList<PoolElementStructurePiece>,
    free: VoxelShape,
    aliasLookup: PoolAliasLookup,
    liquidSettings: LiquidSettings,
    callbackInfo: CallbackInfo,
    @Share("free") structureFreeSpace: LocalRef<MutableObject<VoxelShape>>,
) {
    WallJigsawPlacer.placeWall(
        pools,
        startPiece,
        chunkGenerator,
        structureTemplateManager,
        pieces,
        random,
        useExpansionHack,
        level,
        randomState,
        aliasLookup,
        liquidSettings,
    )
}
