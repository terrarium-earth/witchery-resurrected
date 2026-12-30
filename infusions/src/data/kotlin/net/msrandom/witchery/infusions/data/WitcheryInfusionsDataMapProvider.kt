package net.msrandom.witchery.infusions.data

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.item.alchemy.PotionContents
import net.msrandom.witchery.infusions.creature.BlindTargetCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.ClimbCreatureAbility
import net.msrandom.witchery.infusions.creature.CreaturePower
import net.msrandom.witchery.infusions.creature.DrownPreventionCreatureAbility
import net.msrandom.witchery.infusions.creature.ExplosionCreatureAbility
import net.msrandom.witchery.infusions.creature.FireProtectionCreatureAbility
import net.msrandom.witchery.infusions.creature.FireballsCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.FlyCreatureAbility
import net.msrandom.witchery.infusions.creature.InfusionsCreatureAbilitySerializers
import net.msrandom.witchery.infusions.creature.ability.JumpCreatureAbility
import net.msrandom.witchery.infusions.creature.LightningRechargeCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.ActiveEffectCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.ShootArrowCreatureAbility
import net.msrandom.witchery.infusions.creature.ShootWebCreatureAbility
import net.msrandom.witchery.infusions.creature.SoundCreatureAbility
import net.msrandom.witchery.infusions.creature.TeleportCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.AttributeModifierCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.FallFlyBoostCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.PassiveEffectCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.RandomTeleportCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.SubmergedMiningCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.WindChargeCreatureAbility
import net.msrandom.witchery.init.WitcheryEntityAttributes
import net.msrandom.witchery.transformation.TraitAttributeModifierData
import net.neoforged.neoforge.common.NeoForgeMod
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.Optional
import java.util.concurrent.CompletableFuture

class WitcheryInfusionsDataMapProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>
) : DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        // TODO In 1.7 this also reduced the speed reduction of walking while drawing mystic branch spells or preparing brew bag brews
        //  Should that be re-implemented?
        //  It also had an ice-specific boost I think
        fun speed(leapMultiplier: Int = 1) = arrayOf(
            AttributeModifierCreatureAbility(
                Attributes.MOVEMENT_SPEED,
                TraitAttributeModifierData(0.075),
            ),
            AttributeModifierCreatureAbility(
                WitcheryEntityAttributes.leapVelocity,
                TraitAttributeModifierData(0.4 * leapMultiplier),
            ),
        )

        fun fish() = CreaturePower(
            listOf(
                DrownPreventionCreatureAbility(1, 1200, 1, 300),
                ActiveEffectCreatureAbility(
                    MobEffectInstance(
                        MobEffects.HEAL,
                        10,
                    ),
                ),
                AttributeModifierCreatureAbility(
                    NeoForgeMod.SWIM_SPEED,
                    TraitAttributeModifierData(0.5),
                ),
            ),
            sacrificeCharges = 1,
        )

        fun passive() = CreaturePower(
            abilities = listOf(
                ActiveEffectCreatureAbility(
                    MobEffectInstance(
                        MobEffects.HEAL,
                        10,
                    ),
                ),
                SoundCreatureAbility(SoundEvents.FIRE_EXTINGUISH),
            ),
            sacrificeCharges = 1,
        )

        builder(CreaturePower.DATA_MAP)
            .add(
                EntityType.DOLPHIN.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(MobEffects.DOLPHINS_GRACE, 1800),
                        ),
                        AttributeModifierCreatureAbility(
                            NeoForgeMod.SWIM_SPEED,
                            TraitAttributeModifierData(3.0),
                        ),
                        DrownPreventionCreatureAbility(2, 600, 1, 100),
                    ),
                    extraRenderWidth = 2f,
                    extraRenderHeight = 0.5f,
                ),
                false,
            ).add(
                EntityType.SQUID.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        BlindTargetCreatureAbility(200),
                        PassiveEffectCreatureAbility(
                            MobEffectInstance(MobEffects.DOLPHINS_GRACE, 600),
                        ),
                        AttributeModifierCreatureAbility(
                            NeoForgeMod.SWIM_SPEED,
                            TraitAttributeModifierData(0.5),
                        ),
                        DrownPreventionCreatureAbility(1, 1200, 1, 300),
                    ),
                ),
                false,
            ).add(
                EntityType.GLOW_SQUID.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(MobEffectInstance(MobEffects.GLOWING, 200, 1)),
                        PassiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DOLPHINS_GRACE,
                                20,
                                0,
                                false,
                                false,
                            ),
                        ),
                        AttributeModifierCreatureAbility(
                            NeoForgeMod.SWIM_SPEED,
                            TraitAttributeModifierData(0.5),
                        ),
                        DrownPreventionCreatureAbility(1, 1200, 1, 300),
                    ),
                ),
                false,
            ).add(
                EntityType.BAT.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.NIGHT_VISION,
                                400,
                            ),
                        ),
                        FlyCreatureAbility,
                    ),
                    extraRenderWidth = 0.5f,
                ),
                false,
            ).add(
                EntityType.BEE.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.SLOW_FALLING,
                                400,
                            ),
                        ),
                        FlyCreatureAbility,
                    ),
                ),
                false,
            ).add(
                EntityType.PARROT.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.SLOW_FALLING,
                                400,
                            ),
                        ),
                        FlyCreatureAbility,
                    ),
                ),
                false,
            )
            .add(
                EntityType.BLAZE.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        FireballsCreatureAbility(InfusionsCreatureAbilitySerializers.smallFireballs, 3),
                        FireProtectionCreatureAbility(3, 200, 0),
                        PassiveEffectCreatureAbility(MobEffectInstance(MobEffects.SLOW_FALLING, 200)),
                    ),
                ),
                false,
            )
            .add(
                EntityType.BREEZE.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        WindChargeCreatureAbility(),
                        PassiveEffectCreatureAbility(MobEffectInstance(MobEffects.SLOW_FALLING, 200)),
                    ),
                ),
                false,
            )
            .add(
                EntityType.CAVE_SPIDER.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ClimbCreatureAbility(),
                        ShootWebCreatureAbility(),
                    ),
                    extraRenderWidth = 1f,
                ),
                false,
            )
            .add(EntityType.CHICKEN.builtInRegistryHolder(), passive(), false)
            .add(EntityType.COW.builtInRegistryHolder(), passive(), false)
            .add(EntityType.PIG.builtInRegistryHolder(), passive(), false)
            .add(EntityType.SHEEP.builtInRegistryHolder(), passive(), false)
            .add(EntityType.RABBIT.builtInRegistryHolder(), passive(), false)
            .add(
                EntityType.PANDA.builtInRegistryHolder(), CreaturePower(
                    abilities = listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.HEAL,
                                10,
                            ),
                        ),
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_RESISTANCE,
                                200,
                                2,
                            ),
                        ),
                    ),
                ), false
            )
            .add(
                EntityType.POLAR_BEAR.builtInRegistryHolder(), CreaturePower(
                    abilities = listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.HEAL,
                                10,
                            ),
                        ),
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_RESISTANCE,
                                200,
                                2,
                            ),
                        ),
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_BOOST,
                                200,
                            ),
                        ),
                    ),
                ), false
            )
            .add(
                EntityType.CREEPER.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ExplosionCreatureAbility(60, 3f),
                        LightningRechargeCreatureAbility(25),
                    ),
                ),
                false,
            )
            .add(
                EntityType.ENDERMAN.builtInRegistryHolder(),
                CreaturePower(
                    listOf(TeleportCreatureAbility()),
                ),
                false,
            ).add(
                EntityType.ENDERMITE.builtInRegistryHolder(),
                CreaturePower(
                    listOf(RandomTeleportCreatureAbility()),
                ),
                false,
            )
            .add(
                EntityType.GHAST.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        FireballsCreatureAbility(InfusionsCreatureAbilitySerializers.largeFireballs, 1),
                        FireProtectionCreatureAbility(3, 200, 0),
                    ),
                    extraRenderHeight = 4f,
                ),
                false,
            )
            .add(
                EntityType.HORSE.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.MOVEMENT_SPEED,
                                400,
                                3,
                            ),
                        ),
                        SoundCreatureAbility(SoundEvents.FIRE_EXTINGUISH),
                        *speed(2),
                    ),
                ),
                false,
            )
            .add(
                EntityType.DONKEY.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.MOVEMENT_SPEED,
                                400,
                                3,
                            ),
                        ),
                        SoundCreatureAbility(SoundEvents.FIRE_EXTINGUISH),
                        *speed(2),
                    ),
                ),
                false,
            )
            .add(
                EntityType.MULE.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.MOVEMENT_SPEED,
                                400,
                                3,
                            ),
                        ),
                        SoundCreatureAbility(SoundEvents.FIRE_EXTINGUISH),
                        *speed(2),
                    ),
                ),
                false,
            )
            .add(
                EntityType.MAGMA_CUBE.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.JUMP,
                                400,
                                3,
                            ),
                        ),
                        SoundCreatureAbility(SoundEvents.FIRE_EXTINGUISH),
                        JumpCreatureAbility,
                    ),
                ),
                false,
            )
            .add(
                EntityType.MOOSHROOM.builtInRegistryHolder(),
                CreaturePower(
                    sacrificeCharges = 2,
                    abilities = listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.HEAL,
                                10,
                            ),
                        ),
                        SoundCreatureAbility(SoundEvents.FIRE_EXTINGUISH),
                    ),
                ),
                false,
            )
            .add(
                EntityType.OCELOT.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.MOVEMENT_SPEED,
                                400,
                                3,
                            ),
                        ),
                        SoundCreatureAbility(SoundEvents.FIRE_EXTINGUISH),
                        *speed(),
                    ),
                ),
                false,
            )
            .add(
                EntityType.CAT.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.MOVEMENT_SPEED,
                                400,
                                3,
                            ),
                        ),
                        SoundCreatureAbility(SoundEvents.FIRE_EXTINGUISH),
                        *speed(),
                    ),
                ),
                false,
            )
            .add(
                EntityType.SILVERFISH.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.MOVEMENT_SPEED,
                                400,
                                3,
                            ),
                        ),
                        SoundCreatureAbility(SoundEvents.FIRE_EXTINGUISH),
                        *speed(),
                    ),
                ),
                false,
            )
            .add(
                EntityType.SKELETON.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ShootArrowCreatureAbility(),
                        DrownPreventionCreatureAbility(
                            5,
                            600,
                            0,
                            30,
                        ),
                    ),
                ),
                false,
            )
            .add(
                EntityType.STRAY.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ShootArrowCreatureAbility(
                            PotionContents(
                                Optional.empty(),
                                Optional.empty(),
                                listOf(MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 600))
                            )
                        ),
                        DrownPreventionCreatureAbility(
                            5,
                            600,
                            0,
                            30,
                        ),
                    ),
                ),
                false,
            )
            .add(
                EntityType.BOGGED.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ShootArrowCreatureAbility(
                            PotionContents(
                                Optional.empty(),
                                Optional.empty(),
                                listOf(MobEffectInstance(MobEffects.POISON, 100))
                            )
                        ),
                        DrownPreventionCreatureAbility(
                            5,
                            600,
                            0,
                            30,
                        ),
                    ),
                ),
                false,
            )
            .add(
                EntityType.SLIME.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.JUMP,
                                400,
                                3,
                            ),
                        ),
                        SoundCreatureAbility(SoundEvents.FIRE_EXTINGUISH),
                        JumpCreatureAbility,
                    ),
                ),
                false,
            )
            .add(
                EntityType.FROG.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.JUMP,
                                400,
                                3,
                            ),
                        ),
                        SoundCreatureAbility(SoundEvents.FIRE_EXTINGUISH),
                        JumpCreatureAbility,
                    ),
                ),
                false,
            )
            .add(
                EntityType.TADPOLE.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.JUMP,
                                400,
                                2,
                            ),
                        ),
                        SoundCreatureAbility(SoundEvents.FIRE_EXTINGUISH),
                        JumpCreatureAbility,
                    ),
                ),
                false,
            )
            .add(
                EntityType.SPIDER.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ClimbCreatureAbility(),
                        ShootWebCreatureAbility(),
                    ),
                    extraRenderWidth = 1f,
                ),
                false,
            )
            .add(
                EntityType.VILLAGER.builtInRegistryHolder(),
                CreaturePower(
                    sacrificeCharges = 2,
                    abilities = listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.HEAL,
                                10,
                            ),
                        ),
                        SoundCreatureAbility(SoundEvents.FIRE_EXTINGUISH),
                    ),
                    extraRenderWidth = 0.5f,
                ),
                false,
            )
            .add(
                EntityType.WOLF.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.MOVEMENT_SPEED,
                                400,
                                3,
                            ),
                        ),
                        SoundCreatureAbility(SoundEvents.FIRE_EXTINGUISH),
                        *speed(),
                    ),
                ),
                false,
            )
            .add(
                EntityType.FOX.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.MOVEMENT_SPEED,
                                400,
                                3,
                            ),
                        ),
                        SoundCreatureAbility(SoundEvents.FIRE_EXTINGUISH),
                        *speed(),
                    ),
                ),
                false,
            )
            .add(
                EntityType.RAVAGER.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_RESISTANCE,
                                600,
                                3,
                            ),
                        ),
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_BOOST,
                                600,
                                3,
                            ),
                        ),
                        *speed(),
                    ),
                ),
                false,
            )
            .add(
                EntityType.ZOGLIN.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_RESISTANCE,
                                600,
                                3,
                            ),
                        ),
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_BOOST,
                                600,
                                3,
                            ),
                        ),
                        *speed(),
                        FireProtectionCreatureAbility(3, 1200, 0),
                    ),
                ),
                false,
            )
            .add(
                EntityType.HOGLIN.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_RESISTANCE,
                                600,
                                3,
                            ),
                        ),
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_BOOST,
                                600,
                                2,
                            ),
                        ),
                        *speed(),
                    ),
                ),
                false,
            )
            .add(
                EntityType.ZOMBIE.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_RESISTANCE,
                                600,
                                1,
                            ),
                        ),
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_BOOST,
                                600,
                            ),
                        ),
                    ),
                    extraRenderWidth = 1f,
                ),
                false,
            )
            .add(
                EntityType.SHULKER.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_RESISTANCE,
                                600,
                                3,
                            ),
                        ),
                    ),
                ),
                false,
            )
            .add(
                EntityType.PHANTOM.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.NIGHT_VISION,
                                600,
                            ),
                        ),
                        FallFlyBoostCreatureAbility(),
                    ),
                    extraRenderHeight = 1f,
                ),
                false,
            )
            .add(
                EntityType.VEX.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.INVISIBILITY,
                                600,
                            ),
                        ),
                        FlyCreatureAbility,
                    ),
                ),
                false,
            )
            .add(
                EntityType.ALLAY.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.NIGHT_VISION,
                                600,
                            ),
                        ),
                        FlyCreatureAbility,
                    ),
                ),
                false,
            )
            .add(
                EntityType.HUSK.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_RESISTANCE,
                                600,
                                1,
                            ),
                        ),
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_BOOST,
                                600,
                            ),
                        ),
                    ),
                    extraRenderWidth = 1f,
                ),
                false,
            )
            .add(
                EntityType.DROWNED.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_RESISTANCE,
                                600,
                                1,
                            ),
                        ),
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_BOOST,
                                600,
                            ),
                        ),
                        DrownPreventionCreatureAbility(1, 1200, 1, 300),
                        SubmergedMiningCreatureAbility(),
                        PassiveEffectCreatureAbility(
                            MobEffectInstance(MobEffects.DOLPHINS_GRACE, 600),
                        ),
                        AttributeModifierCreatureAbility(
                            NeoForgeMod.SWIM_SPEED,
                            TraitAttributeModifierData(0.5),
                        ),
                    ),
                    extraRenderWidth = 1f,
                ),
                false,
            )
            .add(
                EntityType.AXOLOTL.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_BOOST,
                                600,
                            ),
                        ),
                        DrownPreventionCreatureAbility(1, 1200, 1, 300),
                        PassiveEffectCreatureAbility(
                            MobEffectInstance(MobEffects.DOLPHINS_GRACE, 600),
                        ),
                        AttributeModifierCreatureAbility(
                            NeoForgeMod.SWIM_SPEED,
                            TraitAttributeModifierData(1.0),
                        ),
                    ),
                ),
                false,
            )
            .add(EntityType.TROPICAL_FISH.builtInRegistryHolder(), fish(), false)
            .add(EntityType.PUFFERFISH.builtInRegistryHolder(), fish(), false)
            .add(EntityType.COD.builtInRegistryHolder(), fish(), false)
            .add(EntityType.SALMON.builtInRegistryHolder(), fish(), false)
            .add(
                EntityType.ZOMBIFIED_PIGLIN.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_RESISTANCE,
                                600,
                                2,
                            ),
                        ),
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_BOOST,
                                600,
                                2,
                            ),
                        ),
                        FireProtectionCreatureAbility(3, 1200, 0),
                    ),
                    extraRenderWidth = 1f,
                ),
                false,
            )
            .add(
                EntityType.ARMADILLO.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_RESISTANCE,
                                400,
                                3,
                            ),
                        ),
                    ),
                ),
                false,
            )
            .add(
                EntityType.TURTLE.builtInRegistryHolder(),
                CreaturePower(
                    listOf(
                        ActiveEffectCreatureAbility(
                            MobEffectInstance(
                                MobEffects.DAMAGE_RESISTANCE,
                                400,
                                2,
                            ),
                        ),
                        DrownPreventionCreatureAbility(1, 1200, 1, 300),
                    ),
                ),
                false,
            )
            .add(
                EntityType.GOAT.builtInRegistryHolder(),
                CreaturePower(
                    listOf(JumpCreatureAbility),
                ),
                false,
            )
    }
}
