@file:JvmName("ClientEventHandler")

package net.msrandom.witchery.client

import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.msrandom.witchery.client.transformation.PlayerFormRenderingRegistry
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.init.WitcheryDataExtensions
import kotlin.jvm.optionals.getOrNull

private var perspectiveKeyDown = false

fun handleFormShaders() {
    val client = Minecraft.getInstance()
    if (client.options.keyTogglePerspective.isDown) {
        if (!perspectiveKeyDown) {
            perspectiveKeyDown = true
            if (client.options.cameraType == CameraType.FIRST_PERSON) {
                val shader = client.player
                    ?.let(WitcheryDataExtensions.playerForm::get)
                    ?.getOrNull()
                    ?.let(PlayerFormRenderingRegistry::get)
                    ?.shader

                shader?.load()
            }
        }
    } else {
        perspectiveKeyDown = false
    }
}
