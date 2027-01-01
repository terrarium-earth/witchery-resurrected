package net.msrandom.witchery.dreams

import net.minecraft.sounds.SoundSource
import net.minecraft.tags.DamageTypeTags
import net.minecraft.util.RandomSource
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.SwordItem
import net.minecraft.world.item.Tiers
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.dreams.item.BarkBelt
import net.msrandom.witchery.dreams.item.BarkBelt.getMaxChargeLevel
import net.msrandom.witchery.entity.monster.EntityHornedHuntsman
import net.msrandom.witchery.dreams.sound.DreamSounds
import net.msrandom.witchery.item.WitcheryTiers
import net.msrandom.witchery.tags.WitcheryTags
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent
import net.neoforged.neoforge.event.tick.EntityTickEvent
import kotlin.math.max
import kotlin.math.min

@EventBusSubscriber(modid = WitcheryDreams.MOD_ID)
object CommonEvents {
    private fun isWoodenDamage(source: DamageSource): Boolean {
        if (source.`is`(WitcheryTags.WOODEN_DAMAGE)) {
            return true
        }

        val directEntity = source.directEntity
        if (directEntity is EntityHornedHuntsman && !source.`is`(DamageTypeTags.IS_PROJECTILE)) {
            return true
        }

        val item = source.weaponItem?.item ?: return false
        return item is SwordItem && (item.tier === Tiers.WOOD || item.tier === WitcheryTiers.SpearOfTheHuntsmanTier)
    }

    @SubscribeEvent
    fun tick(event: EntityTickEvent.Pre) {
        val entity = event.entity

        if (entity !is LivingEntity) {
            return
        }

        if (entity.level().isClientSide) {
            return
        }

        if (entity.tickCount % 100 != 0) {
            return
        }

        val belt: ItemStack = entity.getItemBySlot(EquipmentSlot.LEGS)
        if (!belt.`is`(BarkBelt.BARK_BELT)) {
            return
        }

        val block: Block = entity.level().getBlockState(entity.blockPosition().below()).getBlock()

        // TODO (release) Tag
        if (block !== Blocks.GRASS_BLOCK && block !== Blocks.MYCELIUM) {
            return
        }

        val maxChargeLevel = getMaxChargeLevel(entity)
        val currentChargeLevel = belt.getOrDefault(WitcheryDreams.barkCharges, 0)

        if (currentChargeLevel < maxChargeLevel) {
            belt.set(WitcheryDreams.barkCharges, min(currentChargeLevel + 1, maxChargeLevel))

            entity.level().playSound(
                null,
                entity.blockPosition(),
                DreamSounds.ITEM_BARKBELT_WOOD_CREAK.value(),
                SoundSource.VOICE,
                0.5f,
                (entity.level().random.nextGaussian().toFloat()) * 2.0f + 0.8f
            )
        }
    }

    @SubscribeEvent
    fun onLivingHurt(event: LivingDamageEvent.Pre) {
        val player = event.entity

        if (player.level().isClientSide || player !is Player) {
            return
        }

        if (event.source.entity == null) {
            return
        }

        val belt: ItemStack = player.getItemBySlot(EquipmentSlot.LEGS)

        if (!belt.`is`(BarkBelt.BARK_BELT)) {
            return
        }

        if (isWoodenDamage(event.source)) {
            return
        }

        val currentLevel = belt.getOrDefault(WitcheryDreams.barkCharges, 0).coerceAtMost(getMaxChargeLevel(player))
        if (currentLevel <= 0) {
            return
        }

        val world: Level = player.level()
        val random: RandomSource = player.getRandom()
        val cost = if (currentLevel > 1 && random.nextDouble() < 0.25) 2 else 1
        belt.set(WitcheryDreams.barkCharges, max(currentLevel - cost, 0))
        event.newDamage = 0f

        for (i in 0..<cost) {
            val dx = (if (random.nextBoolean()) -1 else 1).toDouble()
            val dz = (if (random.nextBoolean()) -1 else 1).toDouble()
            val item = ItemEntity(
                world,
                player.x + dx,
                player.y + 1.5,
                player.z + dz,
                ItemStack(Items.STICK)
            )
            item.setPickUpDelay(60)
            item.lifespan = 60
            world.addFreshEntity(item)
        }
    }
}
