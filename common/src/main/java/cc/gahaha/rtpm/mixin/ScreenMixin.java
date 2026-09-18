package cc.gahaha.rtpm.mixin;

import cc.gahaha.rtpm.command.RtpmCommands;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class ScreenMixin {

    /**
     * 原版會把 {@link ClickEvent.Custom} 包成封包送去伺服器，這裡先攔下屬於本 mod 的點擊自行處理。
     */
    @Inject(method = "defaultHandleGameClickEvent", at = @At("HEAD"), cancellable = true)
    private static void handleRtpmClick(ClickEvent event, Minecraft minecraft, Screen screen, CallbackInfo ci) {
        if (event instanceof ClickEvent.Custom custom && RtpmCommands.handleClick(custom.id())) {
            ci.cancel();
        }
    }
}
