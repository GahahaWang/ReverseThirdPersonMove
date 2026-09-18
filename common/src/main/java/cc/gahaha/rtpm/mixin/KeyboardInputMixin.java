package cc.gahaha.rtpm.mixin;

import cc.gahaha.rtpm.config.RtpmConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends ClientInput {

    @Inject(method = "tick", at = @At("TAIL"))
    private void reverseMoveVectorInFrontView(CallbackInfo ci) {
        if (!Minecraft.getInstance().options.getCameraType().isMirrored()) {
            return;
        }
        RtpmConfig config = RtpmConfig.get();
        // moveVector.x 是左右，moveVector.y 是前後（世界座標的 Z 軸）
        float x = config.moveReverseX() ? -moveVector.x : moveVector.x;
        float z = config.moveReverseZ() ? -moveVector.y : moveVector.y;
        moveVector = new Vec2(x, z);
    }
}
