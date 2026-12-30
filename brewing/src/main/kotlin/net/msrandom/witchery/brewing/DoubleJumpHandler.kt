package net.msrandom.witchery.brewing

import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.brewing.potion.BrewingPotions
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set

object DoubleJumpHandler {
    private val isJumping = WitcheryBrewing.extensionType<Player, Boolean>("is_jumping", false)
    private val remainingJumps = WitcheryBrewing.extensionType<Player, Int>("remaining_jumps", 0)
    private val clearFall = WitcheryBrewing.extensionType<Player, Boolean>("clear_fall", false)
    private val jumpKeyDown = WitcheryBrewing.extensionType<Player, Boolean>("jump_key_down", false)

    fun handle(player: Player) {
        val effect = player.getEffect(BrewingPotions.frogsLeg)

        if (!player.jumping) {
            jumpKeyDown[player] = false
        } else if (!jumpKeyDown[player]) {
            if (!player.abilities.instabuild) {
                if (isJumping[player]) {
                    val remainingJumps = remainingJumps[player]
                    if (remainingJumps > 0) {
                        DoubleJumpHandler.remainingJumps[player] = remainingJumps - 1
                        player.setDeltaMovement(player.deltaMovement.x, 0.42, player.deltaMovement.z)
                        clearFall[player] = true
                        player.getEffect(MobEffects.JUMP)?.let {
                            player.deltaMovement = player.deltaMovement.add(0.0, (1 + it.amplifier) * 0.1, 0.0)
                        }
                    }
                } else {
                    isJumping[player] = player.hurtMarked

                    if (effect != null) {
                        remainingJumps[player] += effect.amplifier + 1
                    }
                }
            }

            if (clearFall[player]) {
                clearFall[player] = false
                player.fallDistance = 0.0f
            }

            jumpKeyDown[player] = true
        }

        if (player.onGround()) {
            isJumping[player] = false
            remainingJumps[player] = 0
        }
    }
}
