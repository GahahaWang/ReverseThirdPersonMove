package cc.gahaha.rtpm.mixin;

import cc.gahaha.rtpm.command.RtpmCommands;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {

    @Shadow
    private CommandDispatcher<ClientSuggestionProvider> commands;

    @Shadow
    public abstract ClientSuggestionProvider getSuggestionsProvider();

    @Inject(method = "handleCommands", at = @At("TAIL"))
    private void registerClientCommands(CallbackInfo ci) {
        RtpmCommands.register(commands);
    }

    @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
    private void runClientCommand(String command, CallbackInfo ci) {
        if (RtpmCommands.tryExecute(command, getSuggestionsProvider(), commands)) {
            ci.cancel();
        }
    }
}
