package net.msrandom.witchery.covens.entity

import net.msrandom.witchery.covens.WitcheryCovens
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.ChatFormatting
import net.minecraft.advancements.AdvancementRewards
import net.minecraft.core.Holder
import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.util.StringRepresentable
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.findEntity
import net.msrandom.witchery.util.sendChatMessage
import net.msrandom.witchery.util.translationComponent
import java.util.*
import kotlin.jvm.optionals.getOrNull

class FightPetCovenQuest(
    private val entityType: EntityType<*>,
    private val equipment: Map<EquipmentSlot, ItemStack>,
    level: Int,
    repeat: Boolean,
    betrayalChance: NumberProvider,
    betrayalAction: Optional<CovenQuestBetrayalAction>,
    rewards: AdvancementRewards,
) :
    CovenQuest(null, level, repeat, betrayalChance, betrayalAction, rewards) {
    override val type: CovenQuestSerializer<*>
        get() = Serializer

    override fun refresh(world: Level, witch: EntityCovenWitch, player: Player) {
        val petId = CovenDataExtensions.covenWitchQuestPetId[player].getOrNull() ?: return

        if (CovenDataExtensions.killedCovenWitchQuestPet[player]) {
            return
        }

        val nearby = EntityCovenWitch.entityAround(entityType, player, petId) { true }

        if (nearby != null) {
            witch.say("task_not_finished", player)
            return
        }

        val pet = world.findEntity(petId)

        pet?.discard()

        witch.say("pet_lost", player)

        activate(world, witch, player)
    }

    override fun activate(world: Level, witch: EntityCovenWitch, player: Player) {
        val pet = entityType.create(world)
        if (pet is Mob) {
            pet.moveTo(witch.x, witch.y, witch.z, witch.yRot, witch.xRot)
            world.addFreshEntity(pet)

            fun Holder<Attribute>.raise(value: Double) {
                pet.getAttribute(this)?.let {
                    if (it.value < value) {
                        pet.attributes.getInstance(this)
                            ?.addPermanentModifier(
                                AttributeModifier(
                                    WitcheryCovens.identifier("witch_pet"),
                                    it.value - value,
                                    AttributeModifier.Operation.ADD_VALUE,
                                )
                            )
                    }
                }
            }

            Attributes.MAX_HEALTH.raise(100.0)
            Attributes.ATTACK_DAMAGE.raise(5.0)

            for ((slot, stack) in equipment) {
                pet.setItemSlot(slot, stack.copy())
            }

            pet.health = pet.maxHealth.coerceAtLeast(100.0f)

            if (!player.abilities.instabuild) {
                pet.target = player
                pet.lastHurtByMob = player
            }

            pet.customName = translationComponent("entity.${WitcheryCovens.MOD_ID}.coven_witch.pet", witch.name)

            CovenDataExtensions.covenWitchQuestPetId[player] = Optional.of(pet.uuid)

            world.addNewParticles(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0), pet.x, pet.y, pet.z, 0.0, 40, 2.0, 2.0)
        }
    }

    override fun tryCompleteQuest(player: Player, hand: InteractionHand, witch: EntityCovenWitch): Boolean {
        if (CovenDataExtensions.killedCovenWitchQuestPet[player]) {
            CovenDataExtensions.killedCovenWitchQuestPet[player] = false

            return true
        }

        player.sendChatMessage(translationComponent(witch.getMessage("pet_alive"), witch.customName!!).withStyle(ChatFormatting.BLUE))

        return false
    }

    object Serializer : CovenQuestSerializer<FightPetCovenQuest> {
        override fun codec(): MapCodec<FightPetCovenQuest> = RecordCodecBuilder.mapCodec {
            it.group(
                BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("pet").forGetter(FightPetCovenQuest::entityType),
                Codec
                    .simpleMap(
                        EquipmentSlot.CODEC,
                        ItemStack.CODEC,
                        StringRepresentable.keys(EquipmentSlot.entries.toTypedArray()),
                    )
                    .codec()
                    .optionalFieldOf("equipment", emptyMap())
                    .forGetter(FightPetCovenQuest::equipment),
            ).and(basicOptions(it)).apply(it, ::FightPetCovenQuest)
        }
    }
}
