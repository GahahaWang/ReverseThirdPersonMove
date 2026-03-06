package cc.gahaha.RTPM.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    
    @Shadow
    @Final
    private Minecraft minecraft;
    
    @ModifyArgs(
        method = "turnPlayer",
        at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V")
    )
    private void reverseVerticalMouseInFrontView(Args args) {
        if (minecraft.options.getCameraType().isMirrored()) {
            double yRot = args.get(1);
            args.set(1, -yRot);
        }
    }
}
