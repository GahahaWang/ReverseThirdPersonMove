package cc.gahaha.rtpm.mixin;

import cc.gahaha.rtpm.config.RtpmConfig;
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
    private void reverseMouseInFrontView(Args args) {
        if (!minecraft.options.getCameraType().isMirrored()) {
            return;
        }
        RtpmConfig config = RtpmConfig.get();
        if (config.cameraReverseX()) {
            // 參數 0 是水平轉向（yaw）
            args.set(0, -(double) args.get(0));
        }
        if (config.cameraReverseY()) {
            // 參數 1 是垂直轉向（pitch）
            args.set(1, -(double) args.get(1));
        }
    }
}
