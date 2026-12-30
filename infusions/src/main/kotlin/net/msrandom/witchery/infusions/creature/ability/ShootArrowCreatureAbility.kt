package net.msrandom.witchery.infusions.creature.ability

import com.mojang.serialization.MapCodec
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ArrowItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.infusions.creature.CreatureAbility
import net.msrandom.witchery.infusions.creature.InfusionsCreatureAbilitySerializers

// TODO Generic "shoot projectile" ability, reuse for arrows and fireballs
class ShootArrowCreatureAbility(private val contents: PotionContents = PotionContents.EMPTY) : CreatureAbility() {
    override val type
        get() = InfusionsCreatureAbilitySerializers.shootArrow

    override fun onActivate(level: Level, player: Player, elapsedTicks: Int, hit: HitResult?) {
        if (level.isClientSide) {
            return
        }

        var f = elapsedTicks / 20.0f
        f = (f * f + f * 2.0f) / 3.0f

        if (f > 1.0f) {
            f = 1.0f
        }

        level.playSound(
            null,
            player.blockPosition(),
            SoundEvents.ARROW_SHOOT,
            player.soundSource,
            1.0f,
            1.0f / (level.random.nextFloat() * 0.4f + 1.2f) + f * 0.5f,
        )

        // We need a weapon with punch to apply knockback, so we just make one
        // TODO (fortune)
        val weapon = level.registryAccess()
            .lookup(Registries.ENCHANTMENT)
            .flatMap { it.get(Enchantments.PUNCH) }
            .map { ItemStack(Items.BOW).apply { enchant(it, 1) } }
            .orElse(null)

        val arrow = if (contents == PotionContents.EMPTY) {
            (Items.ARROW as ArrowItem).createArrow(level, ItemStack(Items.ARROW), player, weapon)
        } else {
            val arrow = ItemStack(Items.TIPPED_ARROW)
            arrow.set(DataComponents.POTION_CONTENTS, contents)

            (Items.TIPPED_ARROW as ArrowItem).createArrow(level, arrow, player, weapon)
        }

        arrow.shootFromRotation(player, player.xRot, player.yRot, 0.0f, f * 3.0f, 1.0f)

        if (f == 1.0f) {
            arrow.isCritArrow = true
        }

        ++arrow.baseDamage
        level.addFreshEntity(arrow)
    }

    class Type : CreatureAbility.Type<ShootArrowCreatureAbility> {
        override fun codec(): MapCodec<ShootArrowCreatureAbility> = PotionContents.CODEC.optionalFieldOf("potion", PotionContents.EMPTY)
            .xmap(::ShootArrowCreatureAbility, ShootArrowCreatureAbility::contents)
    }
}
