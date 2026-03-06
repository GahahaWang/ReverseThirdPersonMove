package cc.gahaha.RTPM.mixin;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public class KeyMappingMixin {

    @Unique
    private static final ThreadLocal<Boolean> CHECKING = ThreadLocal.withInitial(() -> false);
    
    @Inject(method = "isDown", at = @At("HEAD"), cancellable = true)
    private void reverseKeysInFrontView(CallbackInfoReturnable<Boolean> cir) {
        if (CHECKING.get()) {
            return;
        }
        
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.options.getCameraType().isMirrored()) {
            Options options = minecraft.options;
            KeyMapping thisKey = (KeyMapping) (Object) this;
            
            CHECKING.set(true);
            try {
                if (thisKey == options.keyUp) {
                    cir.setReturnValue(options.keyDown.isDown());
                } else if (thisKey == options.keyDown) {
                    cir.setReturnValue(options.keyUp.isDown());
                } else if (thisKey == options.keyLeft) {
                    cir.setReturnValue(options.keyRight.isDown());
                } else if (thisKey == options.keyRight) {
                    cir.setReturnValue(options.keyLeft.isDown());
                }
            } finally {
                CHECKING.set(false);
            }
        }
    }
}
