package net.msrandom.witchery.block

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import it.unimi.dsi.fastutil.ints.Int2ObjectMap
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.UUIDUtil
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.ChunkPosValue.Companion.get
import net.msrandom.witchery.block.ChunkPosValue.Companion.remove
import net.msrandom.witchery.block.ChunkPosValue.Companion.set
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.tags.WitcheryTags
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.capabilities.ItemCapability
import net.neoforged.neoforge.registries.NeoForgeRegistries
import java.util.Optional
import java.util.UUID
import kotlin.jvm.optionals.getOrNull

object TrappedPlants {
    val attachmentRegistrar = ContentRegistrar(NeoForgeRegistries.ATTACHMENT_TYPES, WitcheryResurrected.MOD_ID)

    @JvmStatic
    private val trappedPlants: AttachmentType<Int2ObjectMap<PlacedEffectBinding>> by attachmentRegistrar.register("trapped_plants") {
        ChunkPosValue.attachmentType(PlacedEffectBinding.CODEC).build()
    }

    const val DESCRIPTION_ID = "${WitcheryResurrected.MOD_ID}.trap_effect"

    fun onBlockPlaced(level: Level, pos: BlockPos, ownerId: UUID?, stack: ItemStack) {
        val effect = stack.get(WitcheryComponents.effectBinding) ?: return

        trappedPlants[level, pos] = effect.place(ownerId)
    }

    fun onRemove(level: Level, pos: BlockPos, state: BlockState) {
        if (!state.`is`(WitcheryTags.CAN_BE_TRAPPED_PLANT_BLOCK)) {
            return
        }

        trappedPlants.remove(level, pos)
    }

    // Note, this function is in a very hot path, thus we filter as many conditions as possible and return as early as possible
    fun entityInside(state: BlockState, level: Level, pos: BlockPos, entity: Entity) {
        if (level.isClientSide) {
            return
        }

        if (state.isAir) {
            return
        }

        if (!state.`is`(WitcheryTags.CAN_BE_TRAPPED_PLANT_BLOCK)) {
            return
        }

        val effect = trappedPlants[level, pos] ?: return

        if (!effect.trigger(level, pos, entity)) {
            return
        }

        trappedPlants.remove(level, pos)
        level.removeBlock(pos, false) // This will save the attachment data, so no need for an explicit setUnsaved

        level.playSound(
            null,
            pos.x + 0.5,
            pos.y + 0.05,
            pos.z + 0.5,
            SoundEvents.GENERIC_EXPLODE,
            entity.soundSource,
            0.5f,
            level.randomPitch,
        )

        level.addNewParticles(ParticleTypes.ENCHANTED_HIT, pos.x + 0.5, pos.y + 0.05, pos.z + 0.5, xOffset = 0.5)
    }

    // TODO (release) This is incorrect since the data will be removed before drops
    //  Follow what block entities do which is store the data locally before removing it from the chunk. Can probably use a thread local
    fun handleDrops(
        level: Level,
        pos: BlockPos,
        state: BlockState,
        tool: ItemStack,
        drops: List<ItemEntity>,
    ) {
        if (!state.`is`(WitcheryTags.CAN_BE_TRAPPED_PLANT_BLOCK)) {
            return
        }

        if (!tool.`is`(WitcheryGeneralItems.boline)) {
            return
        }

        val effect = trappedPlants[level, pos]?.take() ?: return

        for (entity in drops) {
            if (entity.item.`is`(WitcheryTags.CAN_BE_TRAPPED_PLANT_ITEM)) {
                entity.item.set(WitcheryComponents.effectBinding, effect)
            }
        }
    }

    fun interface TrappedPlant {
        fun triggerTrap(level: Level, pos: BlockPos, entity: Entity, ownerId: UUID?, stack: ItemStack): Boolean

        companion object {
            @JvmField
            val CAPABILITY: ItemCapability<TrappedPlant, Void?> = ItemCapability.createVoid(WitcheryResurrected.identifier("trapped_plant"), TrappedPlant::class.java)
        }
    }

    class EffectBinding(private val stack: ItemStack) {
        val name: Component
            get() = stack.hoverName.copy().withStyle(ChatFormatting.BOLD)

        override fun hashCode() = ItemStack.hashItemAndComponents(stack)
        override fun equals(other: Any?) = other is EffectBinding && ItemStack.isSameItemSameComponents(stack, other.stack)

        fun place(ownerId: UUID?) = PlacedEffectBinding(stack.copy(), Optional.ofNullable(ownerId))

        companion object {
            val CODEC: Codec<EffectBinding> = ItemStack.CODEC.xmap(::EffectBinding, EffectBinding::stack)
        }
    }

    class PlacedEffectBinding(private val stack: ItemStack, private val ownerId: Optional<UUID>) {
        fun take() = EffectBinding(stack.copy())

        fun trigger(level: Level, pos: BlockPos, entity: Entity): Boolean {
            val capability = stack.getCapability(TrappedPlant.CAPABILITY, null)

            return capability != null && capability.triggerTrap(level, pos, entity, ownerId.getOrNull(), stack.copy())
        }

        companion object {
            @JvmField
            val CODEC: Codec<PlacedEffectBinding> = RecordCodecBuilder.create {
                it.group(
                    ItemStack.CODEC.fieldOf("EffectStack").forGetter(PlacedEffectBinding::stack),
                    UUIDUtil.CODEC.optionalFieldOf("PlacerId").forGetter(PlacedEffectBinding::ownerId),
                ).apply(it, ::PlacedEffectBinding)
            }
        }
    }
}
