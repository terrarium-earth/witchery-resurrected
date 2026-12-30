package net.msrandom.witchery.werewolves

import net.minecraft.util.StringRepresentable

enum class VillagerWerewolfState : StringRepresentable {
    None, // Not a werewolf villager
    Infectious,  // Infected & Infectious werewolf villager
    Infected; // Infected but not infectious werewolf villager

    override fun getSerializedName() = name.lowercase()
}
