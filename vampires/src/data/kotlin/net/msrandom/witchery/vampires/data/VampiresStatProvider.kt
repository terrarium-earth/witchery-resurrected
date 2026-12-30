package net.msrandom.witchery.vampires.data

import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderSet
import net.minecraft.data.PackOutput
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.msrandom.witchery.transformation.EntitySize
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.transformation.PlayerTrait
import net.msrandom.witchery.transformation.TraitAttributeModifierData
import net.msrandom.witchery.vampires.entity.VampireAttributes
import net.msrandom.witchery.vampires.traits.TransformationCreatureForms
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits
import net.neoforged.neoforge.common.NeoForgeMod
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.Optional
import java.util.concurrent.CompletableFuture

const val BASE_BLOOD_POWER = 500
const val BLOOD_POWER_PER_LEVEL = 250

fun bloodPowerIncreaseOffset(): Int {
    val maxLevel = VampiresPlayerTraits.vampirism.value().maxLevel
    val halfLevels = maxLevel / 2
    val levels = (halfLevels * 3 + 1) / 2

    return BASE_BLOOD_POWER + levels * BLOOD_POWER_PER_LEVEL
}

class VampiresStatProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) :
    DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        val offset = bloodPowerIncreaseOffset()

        fun bloodPowerAttributes(level: Int): List<TraitAttributeModifierData> {
            val halfPower = BASE_BLOOD_POWER + BLOOD_POWER_PER_LEVEL * (level / 2)
            val fullPower = BASE_BLOOD_POWER + BLOOD_POWER_PER_LEVEL * level

            val gap = offset * 2 - fullPower

            return listOf(
                TraitAttributeModifierData(
                    fullPower / 2.0,
                    AttributeModifier.Operation.ADD_VALUE,
                ),
                TraitAttributeModifierData(
                    (gap - halfPower) / (gap + halfPower).toDouble(),
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE,
                ),
                TraitAttributeModifierData(
                    halfPower / gap.toDouble(),
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                ),
            )
        }

        builder(PlayerForm.STATS_DATA_MAP)
            .add(
                TransformationCreatureForms.BAT,
                PlayerForm.Data(
                    mapOf(
                        Attributes.ATTACK_DAMAGE to listOf(
                            TraitAttributeModifierData(
                                -6.0,
                                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                            ),
                        ),
                        Attributes.STEP_HEIGHT to listOf(
                            TraitAttributeModifierData(
                                -0.5,
                                AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                            ),
                        ),
                        NeoForgeMod.CREATIVE_FLIGHT to listOf(
                            TraitAttributeModifierData(1.0),
                        ),
                    ),
                    mapOf(Pose.STANDING to EntitySize(0.3f, 0.6f, 0.48f)),
                ),
                false,
            )

        builder(PlayerTrait.STATS_DATA_MAP)
            .add(
                VampiresPlayerTraits.vampirism,
                mapOf(
                    Optional.empty<Holder<PlayerForm>>() to PlayerTrait.Stats.from(
                        HolderSet.empty(),
                        listOf(
                            PlayerTrait.Stats.ModifiersLevelEntry(
                                1,
                                mapOf(
                                    Attributes.ATTACK_DAMAGE to listOf(
                                        TraitAttributeModifierData(1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                                    ),
                                    VampireAttributes.bloodPower to bloodPowerAttributes(1),
                                ),
                            ),
                            PlayerTrait.Stats.ModifiersLevelEntry(
                                2,
                                mapOf(VampireAttributes.bloodPower to bloodPowerAttributes(2)),
                            ),
                            PlayerTrait.Stats.ModifiersLevelEntry(
                                3,
                                mapOf(VampireAttributes.bloodPower to bloodPowerAttributes(3)),
                            ),
                            PlayerTrait.Stats.ModifiersLevelEntry(
                                4,
                                mapOf(
                                    Attributes.ATTACK_DAMAGE to listOf(
                                        TraitAttributeModifierData(2.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                                    ),
                                    VampireAttributes.bloodPower to bloodPowerAttributes(4),
                                ),
                            ),
                            PlayerTrait.Stats.ModifiersLevelEntry(
                                5,
                                mapOf(VampireAttributes.bloodPower to bloodPowerAttributes(5)),
                            ),
                            PlayerTrait.Stats.ModifiersLevelEntry(
                                6,
                                mapOf(VampireAttributes.bloodPower to bloodPowerAttributes(6)),
                            ),
                            PlayerTrait.Stats.ModifiersLevelEntry(
                                7,
                                mapOf(
                                    Attributes.ATTACK_DAMAGE to listOf(
                                        TraitAttributeModifierData(3.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                                    ),
                                    VampireAttributes.bloodPower to bloodPowerAttributes(7),
                                ),
                            ),
                            PlayerTrait.Stats.ModifiersLevelEntry(
                                8,
                                mapOf(VampireAttributes.bloodPower to bloodPowerAttributes(8)),
                            ),
                            PlayerTrait.Stats.ModifiersLevelEntry(
                                9,
                                mapOf(VampireAttributes.bloodPower to bloodPowerAttributes(9)),
                            ),
                            PlayerTrait.Stats.ModifiersLevelEntry(
                                10,
                                mapOf(VampireAttributes.bloodPower to bloodPowerAttributes(10)),
                            ),
                        ),
                    )
                ),
                false,
            )
    }

    override fun getName() = "Vampire stat provider"
}
