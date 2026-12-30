package net.msrandom.witchery.brewing.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.msrandom.witchery.brewing.potion.BrewingPotions;
import net.msrandom.witchery.client.shaders.WitcheryPostShader;
import net.msrandom.witchery.client.shaders.WitcheryPostShaders;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.jetbrains.annotations.NotNull;

public class ClientEvents {
    @NotNull
    private static DyeColor screenTint = DyeColor.WHITE;

    @SubscribeEvent
    public static void renderTick(ClientTickEvent event) {
        Minecraft client = Minecraft.getInstance();
        DyeColor tint = DyeColor.WHITE;

        if (client.player != null) {
            for (var tinting : BrewingPotions.TINTING_EFFECTS.values()) {
                if (client.player.hasEffect(tinting)) {
                    tint = tinting.value().getDyeColor();
                }
            }
        }

        if (tint != screenTint) {
            if (screenTint == DyeColor.WHITE) {
                WitcheryPostShaders.TINTED_VISION.load();
            } else if (tint == DyeColor.WHITE) {
                WitcheryPostShader.Companion.reset();
            }
            screenTint = tint;
        }

        PostChain post = client.gameRenderer.currentEffect();

        if (post != null) {
            float red = FastColor.ARGB32.red(tint.getTextureDiffuseColor()) / 255f;
            float green = FastColor.ARGB32.green(tint.getTextureDiffuseColor()) / 255f;
            float blue = FastColor.ARGB32.blue(tint.getTextureDiffuseColor()) / 255f;

            for (PostPass pass : post.passes) {
                if (tint != DyeColor.WHITE) {
                    var colorModulate = pass.getEffect().getUniform("ColorModulate");
                    if (colorModulate != null) {
                        float rgDiff = red - green;
                        float gbDiff = green - blue;
                        float eucDist = Mth.sqrt((rgDiff * rgDiff) + (gbDiff * gbDiff));

                        colorModulate.set(
                            red * 1.2f + eucDist,
                            green * 1.2f + eucDist,
                            blue * 1.2f + eucDist,
                            1.0f
                        );
                    }
                }
            }
        }
    }
}
