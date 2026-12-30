package net.msrandom.witchery.mutations.entity.ai

import net.minecraft.core.BlockPos
import net.minecraft.core.registries.Registries
import net.minecraft.util.Unit
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.mutations.WitcheryMutations
import net.msrandom.witchery.util.EntityBinding
import net.msrandom.witchery.util.PositionBinding
import java.util.*

object MutationMemoryModules : ContentRegistrar<MemoryModuleType<*>>(Registries.MEMORY_MODULE_TYPE, WitcheryMutations.MOD_ID) {
    @JvmStatic
    val deliveryTarget by registering {
        MemoryModuleType(Optional.of(PositionBinding.CODEC))
    }

    @JvmStatic
    val pickupTarget by registering {
        MemoryModuleType(Optional.of(EntityBinding.CODEC))
    }

    @JvmStatic
    val cantReachPickTargetSince by registering {
        MemoryModuleType<Long>(Optional.empty())
    }

    @JvmStatic
    val returnTarget by registering {
        MemoryModuleType(Optional.of(BlockPos.CODEC))
    }

    @JvmStatic
    val orderedToSit by registering {
        MemoryModuleType<Unit>(Optional.empty())
    }


}
