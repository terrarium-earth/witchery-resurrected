package net.msrandom.witchery.villages.world

import com.mojang.datafixers.util.Either
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.Holder
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.levelgen.structure.pools.LegacySinglePoolElement
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate
import java.util.*

class WallStructurePoolElement(
    val wallPool: Holder<StructureTemplatePool>,
    val targetName: ResourceLocation,
    template: Either<ResourceLocation, StructureTemplate>,
    processors: Holder<StructureProcessorList>,
    projection: StructureTemplatePool.Projection,
    overrideLiquidSettings: Optional<LiquidSettings>,
) : LegacySinglePoolElement(template, processors, projection, overrideLiquidSettings) {
    override fun getType() = TYPE

    companion object {
        @JvmField
        val CODEC: MapCodec<WallStructurePoolElement> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                StructureTemplatePool.CODEC.fieldOf("wall_pool").forGetter(WallStructurePoolElement::wallPool),
                ResourceLocation.CODEC.fieldOf("target_name").forGetter(WallStructurePoolElement::targetName),
                templateCodec(),
                processorsCodec(),
                projectionCodec(),
                overrideLiquidSettingsCodec(),
            ).apply(instance, ::WallStructurePoolElement)
        }

        @JvmField
        val TYPE = StructurePoolElementType(::CODEC)
    }
}
