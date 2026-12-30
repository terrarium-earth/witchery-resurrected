package net.msrandom.witchery.init.items

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.Container
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.TooltipFlag
import net.msrandom.events.SimpleEventHandler
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.CheckMagicalImmunityEventArgs
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.WitcheryResurrected.Companion.canUseMagic
import net.msrandom.witchery.block.entity.PoppetShelfData.getPoppetShelfData
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.item.ItemPoppet
import net.msrandom.witchery.item.ItemTaglockKit
import net.msrandom.witchery.item.VoodooPoppetItem
import net.msrandom.witchery.network.PacketUsePoppet
import net.msrandom.witchery.network.sendTo
import net.msrandom.witchery.util.asTipKey
import net.msrandom.witchery.util.entityName
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.translationComponent

object WitcheryPoppetItems : ItemContentRegistrar(WitcheryResurrected.MOD_ID) {
    @JvmStatic
    val POPPET by register("poppet") { ItemPoppet(Item.Properties().stacksTo(1)) }

    @JvmStatic
    val EARTH_PROTECTION by register("earth_protection_poppet") {
        ItemPoppet(
            Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
        )
    }

    @JvmStatic
    val WATER_PROTECTION by register("water_protection_poppet") {
        ItemPoppet(
            Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
        )
    }

    @JvmStatic
    val FIRE_PROTECTION by register("fire_protection_poppet") {
        ItemPoppet(
            Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
        )
    }

    @JvmStatic
    val STARVATION_PROTECTION by register("hunger_protection_poppet") {
        ItemPoppet(
            Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
        )
    }

    @JvmStatic
    val TOOL_PROTECTION by register("tool_protection_poppet") {
        ItemPoppet(
            Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
        )
    }

    @JvmStatic
    val DEATH_PROTECTION by register("death_protection_poppet") {
        ItemPoppet(
            Item.Properties().stacksTo(1).rarity(Rarity.RARE)
        )
    }

    @JvmStatic
    val voodooProtection by register("voodoo_protection_poppet") {
        ItemPoppet(
            Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
        )
    }

    @JvmStatic
    val VOODOO by register("voodoo_poppet") {
        VoodooPoppetItem(
            Item.Properties().durability(1000).rarity(Rarity.UNCOMMON)
        )
    }

    @JvmStatic
    val VAMPIRIC by register("vampiric_poppet", {
        object : ItemPoppet(Properties().durability(1000).rarity(Rarity.RARE)) {
            override val hasTargetTaglock get() = true

            override fun appendHoverText(
                stack: ItemStack,
                context: TooltipContext,
                tooltipComponents: MutableList<Component>,
                tooltipFlag: TooltipFlag,
            ) {
                val entityBindingName = stack.get(WitcheryComponents.entityBinding)?.entityName(context.level())
                val targetBindingName = stack.get(WitcheryComponents.targetEntityBinding)?.entityName(context.level())

                if (entityBindingName == null && targetBindingName == null) {
                    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
                    return
                }

                val component = translationComponent(
                    descriptionId.asTipKey,
                    entityBindingName ?: "??",
                    targetBindingName ?: "??"
                )

                tooltipComponents.add(component.withStyle(ChatFormatting.DARK_PURPLE))

                if (targetBindingName == null) {
                    tooltipComponents.add(
                        translationComponent(
                            "$descriptionId.target_taglock_merge",
                            WitcheryGeneralItems.BOUND_TAGLOCK_KIT.description
                                .copy()
                                .withStyle(ChatFormatting.ITALIC)
                        )
                    )
                }
            }
        }
    })

    @JvmStatic
    val ARMOR_PROTECTION by register("armor_protection_poppet") {
        ItemPoppet(
            Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
        )
    }

    @JvmStatic
    val poppetProtectionPoppet by register("poppet_protection_poppet") {
        ItemPoppet(
            Item.Properties().durability(1000).rarity(Rarity.RARE)
        )
    }

    @JvmStatic
    val CHECK_VOODOO_PROTECTION_EVENT = SimpleEventHandler<Player, CheckMagicalImmunityEventArgs>()

    @JvmStatic
    fun usePoppet(poppetType: Item, player: Player, allIndices: Boolean, onlyDirect: Boolean): ItemStack? {
        return usePoppet(poppetType, player, -1, allIndices, onlyDirect)
    }

    @JvmStatic
    @JvmOverloads
    fun usePoppet(
        poppetType: Item,
        player: Player,
        foundItemDamage: Int = -1,
        checkTargetBinding: Boolean = false,
        onlyDirect: Boolean = false,
    ): ItemStack? {
        if (!player.canUseMagic) {
            return null
        }

        var poppetStack = usePoppet(poppetType, player, player.inventory, foundItemDamage, checkTargetBinding, onlyDirect)
        if (poppetStack != null) {
            return poppetStack
        }

        if (player.level().isClientSide || onlyDirect) return null

        val server = (player as ServerPlayer).server

        val poppetShelfData = server.overworld().getPoppetShelfData() ?: emptyMap()

        for ((_, value) in poppetShelfData) {
            poppetStack = usePoppet(poppetType, player, value, foundItemDamage, checkTargetBinding, false)

            if (poppetStack != null) {
                return poppetStack
            }
        }

        return null
    }

    private fun usePoppet(
        item: Item,
        player: Player,
        inventory: Container,
        foundItemDamage: Int,
        checkTargetBinding: Boolean,
        onlyDirect: Boolean
    ): ItemStack? {
        var i = 0

        while (i < inventory.containerSize) {
            val stack = inventory.getItem(i)

            if (stack.item != item) {
                ++i
                continue
            }
            if (!ItemTaglockKit.containsTaglockForEntity(stack, player)) {
                ++i
                continue
            }

            if (checkTargetBinding && !stack.has(WitcheryComponents.targetEntityBinding)) {
                ++i
                continue
            }

            if (!onlyDirect) {
                return damagePoppet(player, foundItemDamage, stack)
            }

            if (!voodooProtection(player)) {
                return null
            }

            return damagePoppet(player, foundItemDamage, stack)
        }
        return null
    }

    private fun damagePoppet(player: Player, foundItemDamage: Int, stack: ItemStack): ItemStack {
        val result = stack.copy()
        if (stack.isDamageableItem) {
            val slot = EquipmentSlot.values().firstOrNull { player.getItemBySlot(it) == stack }

            if (foundItemDamage < 0) {
                if (slot != null) {
                    player.onEquippedItemBroken(stack.item, slot)
                }
                stack.shrink(1)
            } else {
                stack.hurtAndBreak(foundItemDamage, player.level() as ServerLevel, player) {
                    if (slot != null) {
                        player.onEquippedItemBroken(it, slot)
                    }
                }
            }
        } else {
            stack.shrink(1)
        }
        return result
    }

    private fun voodooProtection(player: Player): Boolean {
        val args = CheckMagicalImmunityEventArgs()
        CHECK_VOODOO_PROTECTION_EVENT.accept(player, args)
        return args.isImmune
        /*        for (Map.Entry<? extends ResourceLocation, ? extends InfusedSpiritEffect> entry : InfusedSpiritEffect.REGISTRY) {
            if (entry.getValue().isVoodooProtection() && entry.getValue().isNearTo(player)) {
                return true;
            }
        }
        return false;*/
    }

    @JvmStatic
    fun voodooProtectionActivated(
        attackingEntity: Player?,
        voodooStack: ItemStack?,
        targetEntity: LivingEntity?,
        misfortune: Boolean,
        onlyDirect: Boolean,
    ): Boolean {
        if (targetEntity !is Player) return false

        val defenseStack = usePoppet(voodooProtection, targetEntity, 350, false, onlyDirect)

        if (defenseStack == null || targetEntity.level().isClientSide) {
            return false
        }

        if (attackingEntity != null && voodooStack != null && !voodooStack.isEmpty) {
            val slot = EquipmentSlot.values().firstOrNull { attackingEntity.getItemBySlot(it) == voodooStack }

            voodooStack.hurtAndBreak(350, attackingEntity.level() as ServerLevel, attackingEntity) {
                if (slot != null) {
                    attackingEntity.onEquippedItemBroken(it, slot)
                }
            }
        }

        if (attackingEntity != null && misfortune) {
            val lightning = EntityType.LIGHTNING_BOLT.create(attackingEntity.level())!!
            lightning.moveTo(attackingEntity.position())
            attackingEntity.level().addFreshEntity(lightning)
        }

        return true
    }

    fun voodooProtectionActivated(
        attackingEntity: Player?,
        voodooStack: ItemStack?,
        targetEntity: LivingEntity?,
        strength: Int
    ): Boolean {
        if (strength <= 1 || !(targetEntity !is Player || !voodooProtection(targetEntity))) {
            return voodooProtectionActivated(attackingEntity, voodooStack, targetEntity, true, false)
        }

        for (i in 1..strength) {
            val allowLightning = i == strength
            if (!voodooProtectionActivated(attackingEntity, voodooStack, targetEntity, allowLightning, false)) {
                return false
            }
        }

        return true
    }

    @JvmOverloads
    @JvmStatic
    fun cancelDamage(player: Player, poppetType: ItemPoppet, heal: Boolean, onlyHandheld: Boolean = false): Boolean {
        usePoppet(poppetType, player, false, onlyHandheld) ?: return false

        if (heal && player.health < 10.0f) {
            player.health = 10.0f
        }

        sendTo(PacketUsePoppet(poppetType), player as ServerPlayer)

        return true
    }

    @JvmStatic
    fun checkForArmorProtection(player: Player) {
        for (i in 0 until player.inventory.armor.size) {
            val armorPiece: ItemStack = player.inventory.armor[i]

            if (armorPiece.isEmpty || !armorPiece.isDamageableItem) continue

            val damageValue = armorPiece.damageValue
            val maxDamage = armorPiece.maxDamage
            val repairThreshold = (maxDamage * 0.9f).toInt()

            if (damageValue < repairThreshold) continue

            usePoppet(ARMOR_PROTECTION, player) ?: continue

            armorPiece.damageValue = 0
            player.level().playSound(
                null,
                player.blockPosition(),
                SoundEvents.EXPERIENCE_ORB_PICKUP,
                player.soundSource,
                0.5f,
                player.randomPitch
            )
        }
    }
}
