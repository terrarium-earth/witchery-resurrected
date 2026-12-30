package net.msrandom.witchery.brewing.dispersal.triggered

import net.msrandom.witchery.brewing.WitcheryBrewing
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.TagKey
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.CurseMap
import net.msrandom.witchery.brewing.actions.SplashBrewData
import net.msrandom.witchery.brewing.actions.TriggerRitualBrewAction
import net.msrandom.witchery.brewing.actions.effects.ItemBrewEffectInstance
import net.msrandom.witchery.brewing.dispersal.Dispersal
import net.msrandom.witchery.brewing.item.BrewingComponents
import net.msrandom.witchery.cauldron.CauldronRitualStatus
import net.msrandom.witchery.entity.familiar.hasFamiliarPower
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.findEntity
import net.msrandom.witchery.util.findSourceOwner
import net.msrandom.witchery.util.isBlockBreakable
import net.msrandom.witchery.util.randomPitch

data class ItemBrewCurse(
    val data: List<ItemBrewEffectInstance>,
    val count: Int,
    val lastActivated: Long = 0,
) {
    companion object {
        @JvmField
        val CODEC: Codec<ItemBrewCurse> = RecordCodecBuilder.create {
            it.group(
                ItemBrewEffectInstance.CODEC.listOf().fieldOf("Data").forGetter(ItemBrewCurse::data),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("Count", 1).forGetter(ItemBrewCurse::count),
                Codec.LONG.optionalFieldOf("LastActivated", 0).forGetter(ItemBrewCurse::lastActivated),
            ).apply(it, ::ItemBrewCurse)
        }
    }
}

class TriggeredDispersal : Dispersal {
    override fun impact(
        world: Level,
        hit: HitResult,
        brewData: SplashBrewData,
        potionEntity: ThrowableItemProjectile,
        playerThrown: Boolean,
    ) {
        val position = when (hit.type) {
            HitResult.Type.BLOCK -> (hit as BlockHitResult).blockPos
            HitResult.Type.ENTITY -> (hit as EntityHitResult).entity.blockPosition()
            else -> potionEntity.blockPosition()
        }

        val permissionEntity = potionEntity.findSourceOwner()

        if (!world.isBlockBreakable(permissionEntity, playerThrown, position)) {
            return
        }

        val otherPosition = if (hit.type == HitResult.Type.BLOCK) {
            position.relative((hit as BlockHitResult).direction)
        } else {
            position
        }

        val testOther = otherPosition != position && world.isBlockBreakable(permissionEntity, playerThrown, otherPosition)
        val state = world.getBlockState(position)
        val thrower = potionEntity.owner

        // TODO Filter by RELOCATION_NOT_SUPPORTED for blocks that don't have explicit compat in findConnectedBlocks
        if (testOther) {
            val otherState = world.getBlockState(otherPosition)

            if (!otherState.isAir && !otherState.`is`(TRIGGERED_CURSE_NOT_ALLOWED)) {
                CurseMap.curseBlock(world, otherPosition, otherState, brewData, thrower)
                return
            }
        }

        if (!state.`is`(TRIGGERED_CURSE_NOT_ALLOWED)) {
            CurseMap.curseBlock(world, position, state, brewData, thrower)
        }
    }

    override fun updateRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        ritualData: TriggerRitualBrewAction.Ritual.Data,
        covenSize: Int
    ): CauldronRitualStatus {
        val world = cauldron.level!!
        val position = cauldron.blockPos.above()
        val radius = ritualData.extent
        val bounds = AABB.encapsulatingFullBlocks(position.offset(-radius, -1, -radius), position.offset(radius + 1, radius + 1, radius + 1))

        val entities = world.getEntitiesOfClass(ItemEntity::class.java, bounds)

        if (entities.isEmpty()) {
            return CauldronRitualStatus.failure(CauldronRitualStatus.Failure.OTHER_FAILURE)
        }

        val entity = entities.minBy { position.distToCenterSqr(it.position()) }

        var stack = entity.item

        if (stack.count > 1) {
            stack = stack.split(1)
            val newEntity = ItemEntity(entity.level(), entity.x, entity.y, entity.z, stack)
            world.addFreshEntity(newEntity)
        }

        val curseMaster = world.getEntitiesOfClass(Player::class.java, bounds.inflate(3.0, 3.0, 3.0)).any {
            it.hasFamiliarPower(WitcheryBrewing.FAMILIAR_GRANTS_TRIGGERED_DISPERSAL_ITEM_CURSE_MASTERY)
        }

        val count = if (curseMaster) {
            2
        } else {
            1
        }

        stack.set(BrewingComponents.curse, ItemBrewCurse(ritualData.effects, count))

        entity.level().playSound(null, entity.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5f, entity.randomPitch)
        world.addNewParticles(ParticleTypes.POOF, entity.x, entity.y, entity.z, xOffset = 0.5, yOffset = 0.5)
        return CauldronRitualStatus.success(true)
    }

    private companion object {
        private val TRIGGERED_CURSE_NOT_ALLOWED = TagKey.create(Registries.BLOCK, WitcheryBrewing.identifier("triggered_curse_not_allowed"))
    }
}
