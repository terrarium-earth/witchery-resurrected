package net.msrandom.witchery.brewing.data

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.DamageTypeTagsProvider
import net.minecraft.data.tags.ItemTagsProvider
import net.minecraft.tags.DamageTypeTags
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.brewing.potions.PotionMortalCoil
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

val HURTS_FIRE_LOST_SOUL: TagKey<DamageType> = TagKey.create(Registries.DAMAGE_TYPE, WitcheryBrewing.identifier("hurts_fire_lost_soul"))
val HURTS_PHYSICAL_LOST_SOUL: TagKey<DamageType> = TagKey.create(Registries.DAMAGE_TYPE, WitcheryBrewing.identifier("hurts_physical_lost_soul"))
val PHYSICAL_LOST_SOUL_IMMUNE: TagKey<DamageType> = TagKey.create(Registries.DAMAGE_TYPE, WitcheryBrewing.identifier("physical_lost_soul_immune"))
val HURTS_MAGICAL_LOST_SOUL: TagKey<DamageType> = TagKey.create(Registries.DAMAGE_TYPE, WitcheryBrewing.identifier("hurts_magical_lost_soul"))

class BrewingDamageTypeTagsProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : DamageTypeTagsProvider(packOutput, lookupProvider, WitcheryBrewing.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(HURTS_FIRE_LOST_SOUL).addTags(DamageTypeTags.IS_FIRE, DamageTypeTags.IS_EXPLOSION)
        tag(HURTS_MAGICAL_LOST_SOUL).addTag(Tags.DamageTypes.IS_MAGIC)

        tag(HURTS_PHYSICAL_LOST_SOUL).addTag(Tags.DamageTypes.IS_PHYSICAL)

        // Physical souls are immune to projectiles, do not need to breathe therefore can't suffocate, are not affected by shockwaves
        tag(PHYSICAL_LOST_SOUL_IMMUNE).addTags(DamageTypeTags.IS_PROJECTILE, HURTS_FIRE_LOST_SOUL, HURTS_MAGICAL_LOST_SOUL)

        tag(PHYSICAL_LOST_SOUL_IMMUNE).add(
            DamageTypes.IN_WALL,
            DamageTypes.CACTUS,
            DamageTypes.STING,
            DamageTypes.SWEET_BERRY_BUSH,
            DamageTypes.SONIC_BOOM,
        )

        tag(DamageTypeTags.BYPASSES_INVULNERABILITY).add(PotionMortalCoil.DAMAGE_TYPE)
        tag(DamageTypeTags.BYPASSES_ARMOR).add(PotionMortalCoil.DAMAGE_TYPE)
        tag(DamageTypeTags.BYPASSES_SHIELD).add(PotionMortalCoil.DAMAGE_TYPE)
        tag(DamageTypeTags.BYPASSES_EFFECTS).add(PotionMortalCoil.DAMAGE_TYPE)
        tag(DamageTypeTags.BYPASSES_ENCHANTMENTS).add(PotionMortalCoil.DAMAGE_TYPE)
        tag(DamageTypeTags.BYPASSES_RESISTANCE).add(PotionMortalCoil.DAMAGE_TYPE)
        tag(DamageTypeTags.BYPASSES_WOLF_ARMOR).add(PotionMortalCoil.DAMAGE_TYPE)
        tag(Tags.DamageTypes.IS_MAGIC).add(PotionMortalCoil.DAMAGE_TYPE)
    }
}
