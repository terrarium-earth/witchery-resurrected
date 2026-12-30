package net.msrandom.witchery.symbology.spell

import net.msrandom.witchery.symbology.WitcherySymbology
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.EntitySpellEffect
import net.msrandom.witchery.spell.ProjectileSpellEffect
import net.msrandom.witchery.util.copyStateProperties
import net.msrandom.witchery.util.findSourceOwner
import net.neoforged.neoforge.registries.datamaps.DataMapType

// TODO (release) rename to something starting with C
class TemperSpellEffect : ProjectileSpellEffect() {
    init {
        color = 0x303030
        size = 3f
    }

    override fun onCollision(world: Level, hit: HitResult, spell: EntitySpellEffect) {
        if (hit.type != HitResult.Type.BLOCK) {
            return
        }

        applyBlockEffect(world, spell.findSourceOwner(), spell.playerCast, hit as BlockHitResult, spell.effectLevel) { pos, state ->
            val hardenedForm = state.blockHolder.getData(HARDENED_FORM_DATA_MAP) ?: return@applyBlockEffect

            // Remove block and update neighbors to handle properly breaking double blocks
            world.removeBlock(pos, false)
            world.updateNeighborsAt(pos, state.block)

            val newState = copyStateProperties(state, hardenedForm.defaultBlockState())

            if (world.setBlock(pos, newState, Block.UPDATE_ALL)) {
                hardenedForm.setPlacedBy(world, pos, newState, spell.owner as? LivingEntity, ItemStack.EMPTY)
            }
        }
    }

    companion object {
        @JvmField
        val HARDENED_FORM_DATA_MAP: DataMapType<Block, Block> = DataMapType.builder(
            WitcherySymbology.identifier("hardened_form"),
            Registries.BLOCK,
            BuiltInRegistries.BLOCK.byNameCodec(),
        ).build()
    }
}
