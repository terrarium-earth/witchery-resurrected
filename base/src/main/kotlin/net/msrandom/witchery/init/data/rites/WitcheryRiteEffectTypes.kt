package net.msrandom.witchery.init.data.rites

import com.mojang.serialization.MapCodec
import net.minecraft.util.Unit
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.rite.effect.*

object WitcheryRiteEffectTypes : ContentRegistrar<RiteEffectType<*, *>>(RiteEffectType.REGISTRY, WitcheryResurrected.MOD_ID) {
    val itemSummoning by registerCodec("item_summoning", RiteEffectItemSummoning::CODEC)

    val imprisonment by registerCodec("imprisonment", RiteEffectImprisonment::CODEC)
    val sanctity by registerCodec("sanctity", RiteEffectSanctity::CODEC)
    val protection by registerCodec("protection", RiteEffectProtection::CODEC)

    val earthWrath by registerCodec("earth_wrath", RiteEffectEarthWrath::CODEC)
    val totalEclipse by registerCodec("total_eclipse", RiteEffectEclipse::CODEC)
    val skyWrath by register("sky_wrath") { SkyWrathRiteEffect.Type }
    val banishing by registerCodec("banishing", RiteEffectBanishDemon::CODEC)
    val blightCurse by registerCodec("blight_curse", RiteEffectBlight::CODEC)
    val blindnessCurse by registerCodec("blindness_curse", RiteEffectBlindness::CODEC)
    val broiling by registerCodec("broiling", RiteEffectBroiling::CODEC)
    val shiftingSeasons by registerCodec("shifting_seasons", ShiftingSeasonsRiteEffect::CODEC)
    val fertility by registerCodec("fertility", RiteEffectFertility::CODEC)
    val forestation by registerCodec("forestation", RiteEffectForestation::CODEC)
    val earthHellCurse by registerCodec("earth_hell_curse", RiteEffectHellOnEarth::CODEC)
    val glyphicTransformation by registerCodec("glyphic_transformation") { MapCodec.unit(RiteEffectGlyphicTransformation()) }
    val waystoneTransposition by registerCodec("waystone_transposition", RiteEffectTeleportToWaystone::CODEC)
    val entityTransposition by registerCodec("entity_transposition", RiteEffectTeleportEntity::CODEC)
    val oreTransposition by registerCodec("ore_transposition", RiteEffectTransposeOres::CODEC)
    val sphericalExpansion by registerCodec("spherical_expansion", RiteEffectPlaceSphere::CODEC)
    val brokenEarth by register("broken_earth") { RiteEffectBrokenEarth.Type }
    val movingEarth by registerCodec("moving_earth", RiteEffectMovingEarth::CODEC)
    val naturesPower by registerCodec("natures_power", RiteEffectNaturesPower::CODEC)
    val entitySummoning by registerCodec("entity_summoning", RiteEffectSummonCreature::CODEC)

    val familiarBinding by registerCodec("familiar_binding", RiteEffectBindFamiliar::CODEC)
    val familiarSummoning by registerCodec("familiar_summoning", RiteEffectSummonFamiliar::CODEC)

    val curse by registerCodec("curse", RiteEffectCurseCreature::CODEC)
    val curseRemoval by registerCodec("curse_removal", RiteEffectRemoveCurse::CODEC)

    val command by registerCodec("command", RiteEffectExecuteCommand::CODEC)

    val corruptPoppetCurse by register("corrupt_poppet_curse", RiteEffectCursePoppets::TYPE)

    private fun <T : RiteEffect<Unit>> registerCodec(name: String, codec: () -> MapCodec<T>) = register(name) {
        SimpleRiteEffectType(codec)
    }
}
