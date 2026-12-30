package net.msrandom.witchery.world.gen.structure

import com.mojang.datafixers.util.Pair
import com.mojang.serialization.Codec
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.util.component1
import net.msrandom.witchery.util.component2
import net.msrandom.witchery.util.globalServer
import net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType
import net.neoforged.neoforge.registries.datamaps.DataMapValueMerger
import net.neoforged.neoforge.registries.datamaps.DataMapValueRemover
import java.util.*
import java.util.stream.Collector
import java.util.stream.IntStream
import java.util.stream.Stream

data class AddNewStructureTemplates(
    val templates: List<Pair<StructurePoolElement, Int>>,
) : TemplatePoolModificationRule {
    override fun update(unpackedElements: ObjectArrayList<StructurePoolElement>) {
        for ((element, weight) in templates) {
            repeat(weight) {
                unpackedElements.add(element)
            }
        }
    }

    companion object {
        @JvmField
        val CODEC: Codec<AddNewStructureTemplates> = Codec.mapPair(
            StructurePoolElement.CODEC.fieldOf("element"),
            Codec.intRange(1, 150).fieldOf("weight"),
        )
            .codec()
            .listOf()
            .fieldOf("elements")
            .codec()
            .xmap(::AddNewStructureTemplates, AddNewStructureTemplates::templates)
    }
}

fun interface TemplatePoolModificationRule {
    fun update(unpackedElements: ObjectArrayList<StructurePoolElement>)

    companion object {
        @JvmField
        val DATA_MAP: AdvancedDataMapType<
            StructureTemplatePool,
            List<TemplatePoolModificationRule>,
            DataMapValueRemover.Default<List<TemplatePoolModificationRule>, StructureTemplatePool>
        > = AdvancedDataMapType.builder(
            WitcheryResurrected.identifier("structure_template_pool_modifiers"),
            Registries.TEMPLATE_POOL,
            AddNewStructureTemplates.CODEC.xmap(
                { it as TemplatePoolModificationRule },
                { it as AddNewStructureTemplates },
            ).listOf(),
        ).merger(DataMapValueMerger.listMerger()).build()
    }
}

object ModifiedStructureTemplatePool {
    fun modify(templatePool: Holder<StructureTemplatePool>) {
        val modifiers = templatePool.getData(TemplatePoolModificationRule.DATA_MAP) ?: return
        val templates = templatePool.value().templates

        for (rule in modifiers) {
            rule.update(templates)
        }
    }
}
