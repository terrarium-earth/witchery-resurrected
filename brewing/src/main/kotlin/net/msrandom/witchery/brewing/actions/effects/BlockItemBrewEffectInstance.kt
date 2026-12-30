package net.msrandom.witchery.brewing.actions.effects

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.actions.TriggerRitualBrewAction
import net.msrandom.witchery.cauldron.CauldronRitualStatus

class BlockItemBrewEffectInstance(
    override val amplifier: Int,
    override val duration: Int,
    override val hasParticles: Boolean,
    val effect: BrewEffect,
    private val stack: ItemStack,
) : ItemBrewEffectInstance {
    override val type
        get() = effect.type

    override val name
        get() = effect.name

    override val color
        get() = effect.color

    override val isInstantenous
        get() = effect.isInstant

    override fun affectBlock(
        source: Entity?,
        thrower: Entity?,
        playerThrown: Boolean,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        radius: Int
    ) {
        effect.affectBlock(
            thrower,
            playerThrown,
            permissionEntity,
            world,
            position,
            side,
            radius,
            amplifier.coerceAtLeast(0),
            duration,
            stack,
        )
    }

    override fun blockRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        ritualData: TriggerRitualBrewAction.Ritual.Data,
        covenSize: Int
    ): CauldronRitualStatus? {
        return effect.blockRitual(cauldron, ritualData, duration, covenSize, stack, amplifier)
    }

    override fun blockRitualSideEffect(
        caster: Entity?,
        permissionEntity: Entity?,
        world: Level,
        pos: BlockPos,
        side: Direction,
        covenSize: Int,
        effectScale: Double
    ) {
        effect.blockRitualSideEffect(caster, permissionEntity, world, pos, side, amplifier, duration, covenSize, stack)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BlockItemBrewEffectInstance) return false

        if (amplifier != other.amplifier) return false
        if (duration != other.duration) return false
        if (hasParticles != other.hasParticles) return false
        if (effect != other.effect) return false

        return ItemStack.isSameItemSameComponents(stack, other.stack)
    }

    override fun hashCode(): Int {
        var result = amplifier
        result = 31 * result + duration
        result = 31 * result + hasParticles.hashCode()
        result = 31 * result + effect.hashCode()
        val itemHash = ItemStack.hashItemAndComponents(stack)

        return 31 * result + itemHash
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<BlockItemBrewEffectInstance> = RecordCodecBuilder.mapCodec {
            it.group(
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("Amplifier", 0).forGetter(BlockItemBrewEffectInstance::amplifier),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("Duration", 0).forGetter(BlockItemBrewEffectInstance::duration),
                Codec.BOOL.optionalFieldOf("HasParticles", true).forGetter(BlockItemBrewEffectInstance::hasParticles),
                BrewEffect.REGISTRY.byNameCodec().fieldOf("Id").forGetter(BlockItemBrewEffectInstance::effect),
                ItemStack.CODEC.fieldOf("Item").forGetter(BlockItemBrewEffectInstance::stack),
            ).apply(it, ::BlockItemBrewEffectInstance)
        }
    }
}
