package net.msrandom.witchery.data

import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.animal.CatVariant
import net.minecraft.world.item.component.CustomData
import net.msrandom.witchery.entity.familiar.FamiliarInfo
import net.msrandom.witchery.tags.FamiliarTags
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.*
import java.util.concurrent.CompletableFuture

open class FamiliarInfoProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) :
    DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        val catVariants = provider.lookupOrThrow(Registries.CAT_VARIANT)

        builder(FamiliarInfo.DATA_MAP).add(FamiliarTags.CAN_BE_FAMILIAR, FamiliarInfo(), false)

        val extraData = CompoundTag().apply {
            putString("variant", catVariants.getOrThrow(CatVariant.ALL_BLACK).key!!.location().toString())
        }

        add(EntityType.CAT, FamiliarInfo(extraData = Optional.of(CustomData.of(extraData))))
    }

    fun add(type: EntityType<*>, info: FamiliarInfo) = add(type.builtInRegistryHolder(), info)

    fun add(type: Holder<EntityType<*>>, info: FamiliarInfo) {
        builder(FamiliarInfo.DATA_MAP).add(type, info, true)
    }

    override fun getName() = "Familiar Info"
}
