package net.msrandom.witchery.infusions.creature

import net.msrandom.witchery.infusions.WitcheryInfusions
import com.mojang.serialization.MapCodec
import net.minecraft.world.entity.projectile.LargeFireball
import net.minecraft.world.entity.projectile.SmallFireball
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.infusions.creature.ability.ActiveEffectCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.AttributeModifierCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.ClimbCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.FallFlyBoostCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.FlyCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.JumpCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.PassiveEffectCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.RandomTeleportCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.ShootArrowCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.SubmergedMiningCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.WindChargeCreatureAbility

object InfusionsCreatureAbilitySerializers : ContentRegistrar<CreatureAbility.Type<*>>(
    CreatureAbility.Type.REGISTRY, WitcheryInfusions.MOD_ID
) {
    val blindTarget by register("blind_target", BlindTargetCreatureAbility::Serializer)
    val climb by register("climb") { CreatureAbility.Type { MapCodec.unit(::ClimbCreatureAbility) } }
    val drownPrevention by register("drown_prevention", DrownPreventionCreatureAbility::Serializer)
    val explosion by register("explosion", ExplosionCreatureAbility::Serializer)
    val smallFireballs by register("small_fireballs") { FireballsCreatureAbility.Serializer(::SmallFireball) }

    val largeFireballs by register("large_fireballs") {
        FireballsCreatureAbility.Serializer { level, player, movement ->
            LargeFireball(
                level,
                player,
                movement,
                1,
            )
        }
    }

    val fireProtection by register("fire_protection", FireProtectionCreatureAbility::Serializer)
    val fly by register("fly") { CreatureAbility.Type { MapCodec.unit { FlyCreatureAbility } } }
    val jump by register("jump") { CreatureAbility.Type { MapCodec.unit { JumpCreatureAbility } } }
    val lightningRecharge by register("lightning_recharge", LightningRechargeCreatureAbility::Serializer)
    val activeEffect by register("active_effect", ActiveEffectCreatureAbility::Serializer)
    val passiveEffect by register("passive_effect", PassiveEffectCreatureAbility::Serializer)
    val shootArrow by register("shoot_arrow", ShootArrowCreatureAbility::Type)
    val shootWeb by register("shoot_web") { CreatureAbility.Type { MapCodec.unit(::ShootWebCreatureAbility) } }
    val sound by register("sound", SoundCreatureAbility::Serializer)
    val teleport by register("teleport") { CreatureAbility.Type { MapCodec.unit(::TeleportCreatureAbility) } }
    val submergedMining by register("submerged_mining") { CreatureAbility.Type { MapCodec.unit(::SubmergedMiningCreatureAbility) } }
    val fallFlyingBoost by register("fall_flying_boost") { CreatureAbility.Type { MapCodec.unit(::FallFlyBoostCreatureAbility) } }
    val randomTeleport by register("random_teleport") { CreatureAbility.Type { MapCodec.unit(::RandomTeleportCreatureAbility) } }
    val windCharge by register("wind_charge") { CreatureAbility.Type { MapCodec.unit(::WindChargeCreatureAbility) } }
    val attributeModifier by register("attribute_modifier", AttributeModifierCreatureAbility::TYPE)
}
