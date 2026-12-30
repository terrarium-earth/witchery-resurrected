package net.msrandom.witchery.vampires.client

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.client.Minecraft
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.HumanoidArm
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.getTraitLevel
import net.msrandom.witchery.init.hasTrait
import net.msrandom.witchery.vampires.StealthVampire
import net.msrandom.witchery.vampires.extensions.VampireDataExtensions
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits
import net.msrandom.witchery.vampires.traits.VampireAbility
import net.msrandom.witchery.vampires.traits.VampireAbility.Companion.cycle
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.InputEvent
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent
import net.neoforged.neoforge.client.event.RenderNameTagEvent
import net.neoforged.neoforge.client.gui.VanillaGuiLayers
import net.neoforged.neoforge.common.util.TriState
import java.util.*
import kotlin.jvm.optionals.getOrNull

@EventBusSubscriber(value = [Dist.CLIENT], modid = WitcheryVampires.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
object RenderEvents {
    private var scrollingVampireAbilities1 = false
    private var scrollingVampireAbilities8 = false

    @SubscribeEvent
    fun inputEvent(event: InputEvent.Key) {
        val keyBindsHotbar = Minecraft.getInstance().options.keyHotbarSlots
        for (i in keyBindsHotbar.indices) {
            val pressed = keyBindsHotbar[i].isDown

            if (i == 0) {
                if (pressed) {
                    if (scrollingVampireAbilities1) {
                        continue
                    }

                    scrollingVampireAbilities1 = true
                } else {
                    scrollingVampireAbilities1 = false
                }
            } else if (i == keyBindsHotbar.lastIndex) {
                if (pressed) {
                    if (scrollingVampireAbilities8) {
                        continue
                    }

                    scrollingVampireAbilities8 = true
                } else {
                    scrollingVampireAbilities8 = false
                }
            }

            if (pressed) {
                handleHotbarKeyPress(i)
                break
            }
        }
    }

    private fun handleHotbarKeyPress(key: Int) {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player ?: return
        val vampireLevel = player.getTraitLevel(VampiresPlayerTraits.vampirism)

        if (vampireLevel <= 0) {
            return
        }

        val power = VampireDataExtensions.SELECTED_ABILITY[player].getOrNull()

        if (key == 0 || key == 8) {
            if (minecraft.gui.chat.isChatFocused) {
                return
            }

            val max = VampireAbility.getMax(vampireLevel)
            if (player.inventory.selected == key) {
                if ((key == 0) == (player.mainArm == HumanoidArm.RIGHT)) {
                    VampireDataExtensions.SELECTED_ABILITY[player] = Optional.ofNullable(power.cycle(max))
                } else {
                    if (power == VampireAbility.DRINK) {
                        VampireDataExtensions.SELECTED_ABILITY[player] = Optional.empty()

                        player.inventory.selected = if (player.mainArm == HumanoidArm.RIGHT) {
                            0
                        } else {
                            8
                        }
                    } else {
                        VampireDataExtensions.SELECTED_ABILITY[player] = Optional.ofNullable(power.cycle(max, reverse = true))
                    }
                }
            } else {
                player.inventory.selected = key
            }
        } else if (power !== null) {
            VampireDataExtensions.SELECTED_ABILITY[player] = Optional.empty()
            minecraft.entityRenderDispatcher.itemInHandRenderer.itemUsed(InteractionHand.MAIN_HAND)
        }
    }

    @SubscribeEvent
    fun onMouseEvent(event: InputEvent.MouseScrollingEvent) {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player ?: return

        if (player.isSpectator) {
            return
        }

        val vampireLevel = player.getTraitLevel(VampiresPlayerTraits.vampirism)

        val delta = if (event.scrollDeltaY == 0.0) {
            -event.scrollDeltaX
        } else {
            event.scrollDeltaY
        }

        if (vampireLevel > 0 && delta != 0.0) {
            val power = VampireDataExtensions.SELECTED_ABILITY[player].getOrNull()
            var max = VampireAbility.getMax(vampireLevel)
            if (power === null) {
                var first = VampireAbility.DRINK

                if (player.mainArm == HumanoidArm.LEFT) {
                    first = max
                    max = VampireAbility.DRINK
                }

                if (player.inventory.selected == 0) {
                    if (delta > 0) {
                        VampireDataExtensions.SELECTED_ABILITY[player] = Optional.of(first)
                        event.isCanceled = true
                    }
                } else if (player.inventory.selected == 8) {
                    if (delta < 0) {
                        VampireDataExtensions.SELECTED_ABILITY[player] = Optional.of(max)
                        event.isCanceled = true
                    }
                }
            } else {
                val direction = if (player.mainArm == HumanoidArm.RIGHT) {
                    1
                } else {
                    -1
                }

                val offset = (delta * direction).toInt().coerceIn(-1, 1)
                val i = power.ordinal + offset

                if (i == -1 || i > max.ordinal) {
                    VampireDataExtensions.SELECTED_ABILITY[player] = Optional.empty()
                    event.isCanceled = true

                    val endDirection = if (player.mainArm == HumanoidArm.RIGHT) {
                        -1
                    } else {
                        1
                    }

                    if (offset == endDirection) {
                        if (player.inventory.selected == 8) {
                            player.inventory.selected = 0
                        }
                    } else {
                        if (player.inventory.selected == 0) {
                            player.inventory.selected = 8
                        }
                    }
                } else if (i < -1) {
                    VampireDataExtensions.SELECTED_ABILITY[player] = Optional.of(max)
                } else {
                    VampireDataExtensions.SELECTED_ABILITY[player] = Optional.of(VampireAbility.entries[i])
                    event.isCanceled = true
                }
            }
        }
    }

    @SubscribeEvent
    fun renderGuiLayer(event: RenderGuiLayerEvent.Pre) {
        val player = Minecraft.getInstance().player ?: return

        if (player.hasTrait(VampiresPlayerTraits.vampirism) && (event.name == VanillaGuiLayers.FOOD_LEVEL || event.name == VanillaGuiLayers.AIR_LEVEL)) {
            event.isCanceled = true
        }
    }

    @SubscribeEvent
    fun renderNametag(event: RenderNameTagEvent) {
        if (StealthVampire.isStealthVampire(event.entity)) {
            event.setCanRender(TriState.FALSE)
        }
    }
}
