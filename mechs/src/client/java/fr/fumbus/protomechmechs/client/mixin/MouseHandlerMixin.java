package fr.fumbus.protomechmechs.client.mixin;

import fr.fumbus.protomechmechs.entities.BaseMech;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * @author Jérémy Laurent <poulpy2k>
 * @see "https://github.com/poulpy2k"
 */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Unique
    private static final double MECH_YAW_MULTIPLIER = 0.30;

    @ModifyArg(
            method = "turnPlayer(D)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"
            ),
            index = 0
    )
    private double scaleMountedYaw(double horizontalInput) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && player.getVehicle() instanceof BaseMech) {
            return horizontalInput * MECH_YAW_MULTIPLIER;
        }
        return horizontalInput;
    }
}