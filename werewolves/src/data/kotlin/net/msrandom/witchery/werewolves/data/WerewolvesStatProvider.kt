package net.msrandom.witchery.werewolves.data

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderSet
import net.minecraft.data.PackOutput
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.msrandom.witchery.init.WitcheryEntityAttributes
import net.msrandom.witchery.transformation.EntitySize
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.transformation.PlayerTrait
import net.msrandom.witchery.transformation.TraitAttributeModifierData
import net.msrandom.witchery.vampires.data.bloodPowerIncreaseOffset
import net.msrandom.witchery.vampires.entity.VampireAttributes
import net.msrandom.witchery.werewolves.WerewolvesAttributes
import net.msrandom.witchery.werewolves.item.WerewolvesItems
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerForms
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerTraits
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.*
import java.util.concurrent.CompletableFuture

class WerewolvesStatProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) :
    DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        val playerForms = provider.lookupOrThrow(PlayerForm.REGISTRY)
        val wolf: Holder<PlayerForm> = playerForms.getOrThrow(WerewolvesPlayerForms.WOLF)
        val wolfman: Holder<PlayerForm> = playerForms.getOrThrow(WerewolvesPlayerForms.WOLFMAN)

        builder(PlayerForm.STATS_DATA_MAP)
            .add(
                wolf,
                PlayerForm.Data(
                    mapOf(
                        Attributes.STEP_HEIGHT to listOf(TraitAttributeModifierData(0.4)),
                        WitcheryEntityAttributes.damageCap to listOf(TraitAttributeModifierData(4.0)),
                    ),
                    mapOf(Pose.STANDING to EntitySize(0.6f, 0.8f, 0.68f)),
                ),
                false,
            )
            .add(
                wolfman,
                PlayerForm.Data(
                    mapOf(
                        Attributes.STEP_HEIGHT to listOf(TraitAttributeModifierData(0.4)),
                        WitcheryEntityAttributes.damageCap to listOf(TraitAttributeModifierData(4.0)),
                    ),
                ),
                false,
            )

        val wolfStats = PlayerTrait.Stats.from(
            HolderSet.empty(),
            listOf(
                PlayerTrait.Stats.ModifiersLevelEntry(
                    1,
                    mapOf(
                        WerewolvesAttributes.TOTAL_DAMAGE_BONUS to listOf(TraitAttributeModifierData(1.13333333333)),
                        Attributes.SAFE_FALL_DISTANCE to listOf(TraitAttributeModifierData(2.0)),
                        Attributes.MOVEMENT_SPEED to listOf(TraitAttributeModifierData(
                            0.5,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )),
                        WitcheryEntityAttributes.extraJumpVelocity to listOf(TraitAttributeModifierData(0.2)),
                        WitcheryEntityAttributes.leapVelocity to listOf(TraitAttributeModifierData(0.2)),
                        WerewolvesAttributes.NO_WEAPON_DAMAGE_SPRINTING_BONUS to listOf(TraitAttributeModifierData(1.0)),
                    ),
                ),
                PlayerTrait.Stats.ModifiersLevelEntry(
                    2,
                    mapOf(
                        WitcheryEntityAttributes.damageCap to listOf(TraitAttributeModifierData(3.0)),
                    ),
                ),
                PlayerTrait.Stats.ModifiersLevelEntry(
                    3,
                    mapOf(
                        Attributes.ATTACK_DAMAGE to listOf(TraitAttributeModifierData(
                            0.3,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )),
                        WerewolvesAttributes.TOTAL_DAMAGE_BONUS to listOf(TraitAttributeModifierData(1.7)),
                        Attributes.MOVEMENT_SPEED to listOf(TraitAttributeModifierData(
                            0.75,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )),
                        WitcheryEntityAttributes.leapVelocity to listOf(TraitAttributeModifierData(0.3)),
                        WerewolvesAttributes.NO_WEAPON_DAMAGE_SPRINTING_BONUS to listOf(TraitAttributeModifierData(2.0)),
                    ),
                ),
                PlayerTrait.Stats.ModifiersLevelEntry(
                    4,
                    mapOf(
                        Attributes.SAFE_FALL_DISTANCE to listOf(TraitAttributeModifierData(3.0)),
                        WitcheryEntityAttributes.leapVelocity to listOf(TraitAttributeModifierData(0.4)),
                    ),
                ),
                PlayerTrait.Stats.ModifiersLevelEntry(
                    5,
                    mapOf(
                        WitcheryEntityAttributes.damageCap to listOf(TraitAttributeModifierData(2.0)),
                        WitcheryEntityAttributes.leapVelocity to listOf(TraitAttributeModifierData(0.5)),
                    ),
                ),
                PlayerTrait.Stats.ModifiersLevelEntry(
                    6,
                    mapOf(
                        WitcheryEntityAttributes.hurtDamageReduction to listOf(TraitAttributeModifierData(1.0)),
                        Attributes.MOVEMENT_SPEED to listOf(TraitAttributeModifierData(
                            1.0,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )),
                        WitcheryEntityAttributes.leapVelocity to listOf(TraitAttributeModifierData(0.6)),
                    ),
                ),
                PlayerTrait.Stats.ModifiersLevelEntry(
                    7,
                    mapOf(
                        Attributes.MAX_HEALTH to listOf(TraitAttributeModifierData(4.0)),
                        Attributes.MOVEMENT_SPEED to listOf(TraitAttributeModifierData(
                            1.25,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )),
                        Attributes.SAFE_FALL_DISTANCE to listOf(TraitAttributeModifierData(4.0)),
                        WitcheryEntityAttributes.extraJumpVelocity to listOf(TraitAttributeModifierData(0.3)),
                        WitcheryEntityAttributes.leapVelocity to listOf(TraitAttributeModifierData(0.7)),
                    ),
                ),
                PlayerTrait.Stats.ModifiersLevelEntry(
                    8,
                    mapOf(
                        Attributes.MAX_HEALTH to listOf(TraitAttributeModifierData(8.0)),
                        Attributes.ATTACK_DAMAGE to listOf(TraitAttributeModifierData(
                            0.73333333333333,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )),
                        WerewolvesAttributes.TOTAL_DAMAGE_BONUS to listOf(TraitAttributeModifierData(2.2666666666666666)),
                        WitcheryEntityAttributes.hurtDamageReduction to listOf(TraitAttributeModifierData(2.0)),
                        Attributes.MOVEMENT_SPEED to listOf(TraitAttributeModifierData(
                            1.5,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )),
                        WitcheryEntityAttributes.leapVelocity to listOf(TraitAttributeModifierData(0.8)),
                        WerewolvesAttributes.NO_WEAPON_DAMAGE_SPRINTING_BONUS to listOf(TraitAttributeModifierData(3.0)),
                    ),
                ),
                PlayerTrait.Stats.ModifiersLevelEntry(
                    9,
                    mapOf(
                        Attributes.MAX_HEALTH to listOf(TraitAttributeModifierData(12.0)),
                        WitcheryEntityAttributes.hurtDamageReduction to listOf(TraitAttributeModifierData(3.0)),
                        Attributes.MOVEMENT_SPEED to listOf(TraitAttributeModifierData(
                            1.75,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )),
                        Attributes.SAFE_FALL_DISTANCE to listOf(TraitAttributeModifierData(5.0)),
                        WitcheryEntityAttributes.leapVelocity to listOf(TraitAttributeModifierData(0.9)),
                    ),
                ),
                PlayerTrait.Stats.ModifiersLevelEntry(
                    10,
                    mapOf(
                        WitcheryEntityAttributes.leapVelocity to listOf(TraitAttributeModifierData(1.0)),
                    ),
                ),
            ),
        )

        val wolfmanStats = PlayerTrait.Stats.from(
            HolderSet.empty(),
            listOf(
                PlayerTrait.Stats.ModifiersLevelEntry(
                    2,
                    mapOf(
                        WitcheryEntityAttributes.damageCap to listOf(TraitAttributeModifierData(3.0)),
                    ),
                ),
                PlayerTrait.Stats.ModifiersLevelEntry(
                    5,
                    mapOf(
                        Attributes.MAX_HEALTH to listOf(TraitAttributeModifierData(20.0)),
                        Attributes.ATTACK_DAMAGE to listOf(TraitAttributeModifierData(
                            1.166666666666666,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )),
                        WerewolvesAttributes.TOTAL_DAMAGE_BONUS to listOf(TraitAttributeModifierData(2.833333333333333)),
                        WitcheryEntityAttributes.hurtDamageReduction to listOf(TraitAttributeModifierData(3.0)),
                        WitcheryEntityAttributes.damageCap to listOf(TraitAttributeModifierData(2.0)),
                        Attributes.SAFE_FALL_DISTANCE to listOf(TraitAttributeModifierData(3.0)),
                        Attributes.MOVEMENT_SPEED to listOf(TraitAttributeModifierData(
                            0.2,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )),
                        WitcheryEntityAttributes.extraJumpVelocity to listOf(TraitAttributeModifierData(0.2)),
                        WitcheryEntityAttributes.leapVelocity to listOf(TraitAttributeModifierData(0.2)),
                        WerewolvesAttributes.NO_WEAPON_DAMAGE_SPRINTING_BONUS to listOf(TraitAttributeModifierData(4.0)),
                        WerewolvesAttributes.SMASH_DAMAGE_PER_FALLEN_BLOCK to listOf(TraitAttributeModifierData(0.0)),
                    ),
                ),
                PlayerTrait.Stats.ModifiersLevelEntry(
                    6,
                    mapOf(
                        Attributes.SAFE_FALL_DISTANCE to listOf(TraitAttributeModifierData(4.0)),
                        WitcheryEntityAttributes.extraJumpVelocity to listOf(TraitAttributeModifierData(0.3)),
                        WerewolvesAttributes.SMASH_DAMAGE_PER_FALLEN_BLOCK to listOf(TraitAttributeModifierData(0.5)),
                        WerewolvesAttributes.ARMOR_EFFECTIVENESS_REDUCTION to listOf(TraitAttributeModifierData(0.05)),
                    ),
                ),
                PlayerTrait.Stats.ModifiersLevelEntry(
                    7,
                    mapOf(
                        Attributes.ATTACK_DAMAGE to listOf(TraitAttributeModifierData(
                            1.6,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )),
                        WerewolvesAttributes.TOTAL_DAMAGE_BONUS to listOf(TraitAttributeModifierData(3.4)),
                        Attributes.SAFE_FALL_DISTANCE to listOf(TraitAttributeModifierData(5.0)),
                        Attributes.MOVEMENT_SPEED to listOf(TraitAttributeModifierData(
                            0.4,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )),
                        WitcheryEntityAttributes.extraJumpVelocity to listOf(TraitAttributeModifierData(0.4)),
                        WitcheryEntityAttributes.leapVelocity to listOf(TraitAttributeModifierData(0.4)),
                        WerewolvesAttributes.NO_WEAPON_DAMAGE_SPRINTING_BONUS to listOf(TraitAttributeModifierData(5.0)),
                        WerewolvesAttributes.SMASH_DAMAGE_PER_FALLEN_BLOCK to listOf(TraitAttributeModifierData(1.0)),
                        WerewolvesAttributes.ARMOR_EFFECTIVENESS_REDUCTION to listOf(TraitAttributeModifierData(0.2)),
                    ),
                ),
                PlayerTrait.Stats.ModifiersLevelEntry(
                    8,
                    mapOf(
                        Attributes.MAX_HEALTH to listOf(TraitAttributeModifierData(30.0)),
                        Attributes.ATTACK_DAMAGE to listOf(TraitAttributeModifierData(
                            2.033333333333333,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )),
                        WerewolvesAttributes.TOTAL_DAMAGE_BONUS to listOf(TraitAttributeModifierData(3.966666666666666)),
                        WitcheryEntityAttributes.hurtDamageReduction to listOf(TraitAttributeModifierData(4.0)),
                        Attributes.SAFE_FALL_DISTANCE to listOf(TraitAttributeModifierData(6.0)),
                        WitcheryEntityAttributes.extraJumpVelocity to listOf(TraitAttributeModifierData(0.5)),
                        WitcheryEntityAttributes.leapVelocity to listOf(TraitAttributeModifierData(0.5)),
                        WerewolvesAttributes.NO_WEAPON_DAMAGE_SPRINTING_BONUS to listOf(TraitAttributeModifierData(6.0)),
                        WerewolvesAttributes.SMASH_DAMAGE_PER_FALLEN_BLOCK to listOf(TraitAttributeModifierData(1.5)),
                        WerewolvesAttributes.ARMOR_EFFECTIVENESS_REDUCTION to listOf(TraitAttributeModifierData(0.35)),
                    ),
                ),
                PlayerTrait.Stats.ModifiersLevelEntry(
                    9,
                    mapOf(
                        Attributes.MAX_HEALTH to listOf(TraitAttributeModifierData(40.0)),
                        Attributes.ATTACK_DAMAGE to listOf(TraitAttributeModifierData(
                            2.466666666666666,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )),
                        WerewolvesAttributes.TOTAL_DAMAGE_BONUS to listOf(TraitAttributeModifierData(4.533333333333333)),
                        WitcheryEntityAttributes.hurtDamageReduction to listOf(TraitAttributeModifierData(5.0)),
                        Attributes.SAFE_FALL_DISTANCE to listOf(TraitAttributeModifierData(7.0)),
                        Attributes.MOVEMENT_SPEED to listOf(TraitAttributeModifierData(
                            0.5,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )),
                        WitcheryEntityAttributes.extraJumpVelocity to listOf(TraitAttributeModifierData(0.6)),
                        WitcheryEntityAttributes.leapVelocity to listOf(TraitAttributeModifierData(0.6)),
                        WerewolvesAttributes.NO_WEAPON_DAMAGE_SPRINTING_BONUS to listOf(TraitAttributeModifierData(7.0)),
                        WerewolvesAttributes.SMASH_DAMAGE_PER_FALLEN_BLOCK to listOf(TraitAttributeModifierData(2.0)),
                        WerewolvesAttributes.ARMOR_EFFECTIVENESS_REDUCTION to listOf(TraitAttributeModifierData(0.5)),
                    ),
                ),
                PlayerTrait.Stats.ModifiersLevelEntry(
                    10,
                    mapOf(
                        WerewolvesAttributes.SMASH_DAMAGE_PER_FALLEN_BLOCK to listOf(TraitAttributeModifierData(2.5)),
                    ),
                ),
            ),
        )

        builder(PlayerTrait.STATS_DATA_MAP)
            .add(
                WerewolvesPlayerTraits.lycanthropy,
                mapOf(
                    Optional.empty<Holder<PlayerForm>>() to PlayerTrait.Stats.from(HolderSet.empty(), modifiers = listOf(
                        PlayerTrait.Stats.ModifiersLevelEntry(
                            2,
                            mapOf(
                                VampireAttributes.bloodPower to listOf(
                                    TraitAttributeModifierData(
                                        -bloodPowerIncreaseOffset().toDouble(),
                                        AttributeModifier.Operation.ADD_VALUE,
                                    ),
                                    TraitAttributeModifierData(
                                        -2.0,
                                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE,
                                    ),
                                )
                            )
                        )
                    )),
                    Optional.of(wolf) to wolfStats,
                    Optional.of(wolfman) to wolfmanStats,
                ),
                false,
            )
    }

    override fun getName() = "Werewolf stat provider"
}
