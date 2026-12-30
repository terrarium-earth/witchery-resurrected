package net.msrandom.witchery.item.brews

import net.minecraft.core.Direction
import net.minecraft.core.Position
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ProjectileItem
import net.minecraft.world.level.Level
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.block.TrappedPlants
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.entity.familiar.hasFamiliarPower
import net.msrandom.witchery.tags.FamiliarTags
import net.msrandom.witchery.util.randomPitch

abstract class ItemKettleBrew(properties: Properties, val isPotion: Boolean = true) : Item(properties), ProjectileItem, TrappedPlants.TrappedPlant {
    override fun asProjectile(level: Level, pos: Position, stack: ItemStack, direction: Direction) =
        KettleBrewProjectile(level, pos.x(), pos.y(), pos.z(), stack).apply {
            playerInitiated = true
        }

    override fun createDispenseConfig(): ProjectileItem.DispenseConfig =
        ProjectileItem.DispenseConfig
            .builder()
            .power(ProjectileItem.DispenseConfig.DEFAULT.power * 1.25f)
            .uncertainty(ProjectileItem.DispenseConfig.DEFAULT.uncertainty * 0.5f)
            .build()

    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        val stack = player.getItemInHand(hand)
        throwStack(world, player, stack)
        stack.consume(1, player)
        return InteractionResultHolder.success(stack)
    }

    override fun isFoil(stack: ItemStack) = isPotion

    abstract fun impact(
        level: Level,
        projectile: KettleBrewProjectile,
        hit: HitResult,
    ): Boolean

    fun spawnAtLocation(world: Level, hit: HitResult): Boolean {
        drop(world, hit, ItemStack(this))

        return false
    }

    companion object {
        val Entity?.brewMastery
            get() = this is Player && hasFamiliarPower(FamiliarTags.FAMILIAR_GRANTS_KETTLE_BREW_MASTERY)

        fun throwStack(world: Level, player: Player, stack: ItemStack) {
            // TODO subtitles
            world.playSound(
                null,
                player.blockPosition(),
                SoundEvents.ARROW_SHOOT,
                player.soundSource,
                0.5f,
                world.randomPitch,
            )

            val brew = KettleBrewProjectile(world, player, stack.copy())
            brew.playerInitiated = true
            brew.shootFromRotation(player, player.xRot, player.yRot, -20f, 0.5f, 1.0f)
            world.addFreshEntity(brew)
        }

        fun drop(level: Level, hit: HitResult, stack: ItemStack) {
            when (hit) {
                is BlockHitResult -> {
                    val offset = if (hit.direction == Direction.DOWN) {
                        -1.0
                    } else {
                        1.0
                    }

                    ItemEntity(
                        level,
                        hit.blockPos.x + 0.5,
                        hit.blockPos.y.toDouble() + (offset) + 0.5,
                        hit.blockPos.z + 0.5,
                        stack,
                    )
                }

                is EntityHitResult -> ItemEntity(level, hit.entity.x, hit.entity.y, hit.entity.z, stack)
                else -> null
            }?.let(level::addFreshEntity)
        }
    }
}
