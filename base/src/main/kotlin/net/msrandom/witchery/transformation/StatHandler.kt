package net.msrandom.witchery.transformation

import net.minecraft.core.Holder
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.DefaultAttributes
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.transformation.PlayerForm.Companion.data
import java.util.*
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.iterator

// Remove every attribute modifier related to forms/traits
private fun Player.removeOldAttributes(oldTraits: Map<Holder<PlayerTrait>, Int>, newTraits: Map<Holder<PlayerTrait>, Int>) {
    val relevantModifiers = AttributeModifier.Operation.entries.asSequence().flatMap { operation ->
        (oldTraits.keys + newTraits.keys).asSequence().map { trait ->
            trait.attributeModifierId(operation)
        } + formAttributeModifierId(operation)
    }.toList()

    for (attribute in attributes.attributes.values) {
        for (modifier in relevantModifiers) {
            attribute.removeModifier(modifier)
        }
    }
}

private fun Player.applyTraitFormModifiers(traits: Map<Holder<PlayerTrait>, Int>, currentForm: Holder<PlayerForm>, applied: MutableSet<Holder<Attribute>>) {
    val visited = mutableListOf<Holder<Attribute>>()

    for ((trait, level) in traits) {
        val data = trait.getData(PlayerTrait.STATS_DATA_MAP)

        val newData = data?.get(Optional.of(currentForm))

        if (newData?.modifiers.isNullOrEmpty()) {
            continue
        }

        val modifiersAlreadyApplied = hashSetOf<Holder<Attribute>>()

        for (levelModifiers in newData.modifiers.take(level).reversed()) {
            for ((attributeType, modifiers) in levelModifiers) {
                if (attributeType in applied) {
                    continue
                }

                if (!modifiersAlreadyApplied.add(attributeType)) {
                    continue
                }

                visited.add(attributeType)

                val attribute = getAttribute(attributeType) ?: continue

                for (modifier in modifiers) {
                    attribute.addOrUpdateTransientModifier(modifier.traitModifier(trait))
                }
            }
        }
    }

    applied.addAll(visited)
}

private fun Player.applyTraitBaseModifiers(traits: Map<Holder<PlayerTrait>, Int>, applied: MutableSet<Holder<Attribute>>) {
    val visited = mutableListOf<Holder<Attribute>>()

    for ((trait, level) in traits) {
        val data = trait.getData(PlayerTrait.STATS_DATA_MAP)

        val newData = data?.get(Optional.empty())

        if (newData?.modifiers.isNullOrEmpty()) {
            continue
        }

        val modifiersAlreadyApplied = hashSetOf<Holder<Attribute>>()

        for (levelModifiers in newData.modifiers.take(level).reversed()) {
            for ((attributeType, modifiers) in levelModifiers) {
                if (attributeType in applied) {
                    continue
                }

                if (!modifiersAlreadyApplied.add(attributeType)) {
                    continue
                }

                visited.add(attributeType)

                val attribute = getAttribute(attributeType) ?: continue

                for (modifier in modifiers) {
                    attribute.addOrUpdateTransientModifier(modifier.traitModifier(trait))
                }
            }
        }
    }

    applied.addAll(visited)
}

private fun Player.applyFormModifiers(currentForm: Holder<PlayerForm>, applied: MutableSet<Holder<Attribute>>) {
    for ((attributeType, modifiers) in currentForm.data.statModifiers) {
        if (!applied.add(attributeType)) {
            continue
        }

        val attribute = getAttribute(attributeType) ?: continue

        for (modifier in modifiers) {
            attribute.addOrUpdateTransientModifier(modifier.formModifier())
        }
    }
}

/**
 * 1. Apply every trait modifier that is constrained to a specific form
 * 2. Apply form-specific non-trait-specific modifiers
 * 3. Apply every trait modifier that is not constrained to a specific form
 * In each step, exclude attributes covered by the last step
 */
private fun Player.applyNewAttributes(traits: Map<Holder<PlayerTrait>, Int>, currentForm: Holder<PlayerForm>?) {
    val applied = hashSetOf<Holder<Attribute>>()

    if (currentForm != null) {
        applyTraitFormModifiers(traits, currentForm, applied)
        applyFormModifiers(currentForm, applied)
    }

    applyTraitBaseModifiers(traits, applied)
}

fun Player.applyAttributeModifiers(oldTraits: Map<Holder<PlayerTrait>, Int>, newTraits: Map<Holder<PlayerTrait>, Int>, currentForm: Holder<PlayerForm>?) {
    removeOldAttributes(oldTraits, newTraits)
    applyNewAttributes(newTraits, currentForm)
}
