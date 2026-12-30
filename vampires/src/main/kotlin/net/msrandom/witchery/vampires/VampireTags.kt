package net.msrandom.witchery.vampires

import net.minecraft.core.registries.Registries
import net.minecraft.tags.TagKey
import net.minecraft.world.level.biome.Biome
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.tags.CreatureTrait
import net.msrandom.witchery.transformation.PlayerTrait

object VampireTags {
    @JvmField
    val VAMPIRE = CreatureTrait.key(WitcheryVampires.identifier("vampire"))

    @JvmField
    val NIGHT_BIOMES: TagKey<Biome> = TagKey.create(Registries.BIOME, WitcheryVampires.identifier("eternal_darkness"))
}
