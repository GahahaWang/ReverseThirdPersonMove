package cc.gahaha.rtpm.command;

import cc.gahaha.rtpm.config.RtpmConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

import java.util.Optional;

/**
 * 純客戶端指令 {@code /rtpm}，直接註冊進客戶端的指令樹，不依賴任何 loader 的指令 API。
 * <p>
 * 指令只有根節點，沒有任何子指令或參數：執行後會在聊天室印出一排可點擊的開關，
 * 點擊靠 {@link ClickEvent.Custom} 觸發，並在送到伺服器之前於客戶端攔下處理。
 */
public final class RtpmCommands {

    public static final String ROOT = "reverse_third_person_move";
    private static final String NAMESPACE = "reverse_third_person_move";
    private static final String CLICK_PATH_PREFIX = "toggle/";

    private RtpmCommands() {
    }

    /**
     * 每次伺服器送來指令樹（{@code ClientboundCommandsPacket}）後都要重新註冊，因為那時整棵樹會被換掉。
     */
    public static void register(CommandDispatcher<ClientSuggestionProvider> dispatcher) {
        dispatcher.register(LiteralArgumentBuilder.<ClientSuggestionProvider>literal(ROOT)
                .executes(context -> {
                    showPanel();
                    return 1;
                }));
    }

    /**
     * @return 這串指令是否由本 mod 處理掉了（處理掉就不該再送到伺服器）
     */
    public static boolean tryExecute(String command, ClientSuggestionProvider source, CommandDispatcher<ClientSuggestionProvider> dispatcher) {
        if (!isOurCommand(command)) {
            return false;
        }
        try {
            dispatcher.execute(command, source);
        } catch (CommandSyntaxException e) {
            feedback(Component.literal(e.getMessage()).withStyle(ChatFormatting.RED));
        }
        return true;
    }

    /**
     * 處理聊天室裡按下開關按鈕產生的點擊事件。
     *
     * @return 是否為本 mod 的點擊事件（是的話就不該送封包給伺服器）
     */
    public static boolean handleClick(Identifier id) {
        if (!NAMESPACE.equals(id.getNamespace()) || !id.getPath().startsWith(CLICK_PATH_PREFIX)) {
            return false;
        }
        RtpmConfig.Option option = RtpmConfig.Option.byId(id.getPath().substring(CLICK_PATH_PREFIX.length()));
        if (option == null) {
            return false;
        }
        RtpmConfig.get().toggle(option);
        feedback(row(option));
        return true;
    }

    private static boolean isOurCommand(String command) {
        if (!command.startsWith(ROOT)) {
            return false;
        }
        // 避免把 /rtpmsomething 之類的別的指令攔下來
        return command.length() == ROOT.length() || command.charAt(ROOT.length()) == ' ';
    }

    private static void showPanel() {
        feedback(Component.literal("Reverse Third-Person Move")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
                .append(Component.literal(" — click a button to toggle")
                        .withStyle(Style.EMPTY.withColor(ChatFormatting.GRAY).withBold(false))));
        for (RtpmConfig.Option option : RtpmConfig.Option.values()) {
            feedback(row(option));
        }
    }

    /** 一行：選項名稱 + 可點擊的開關按鈕 */
    private static MutableComponent row(RtpmConfig.Option option) {
        boolean value = RtpmConfig.get().get(option);
        return Component.literal(" " + option.label() + " ")
                .withStyle(ChatFormatting.WHITE)
                .append(button(option, value))
                .append(Component.literal(" " + option.description()).withStyle(ChatFormatting.DARK_GRAY));
    }

    private static MutableComponent button(RtpmConfig.Option option, boolean value) {
        Identifier id = Identifier.fromNamespaceAndPath(NAMESPACE, CLICK_PATH_PREFIX + option.id());
        Component tooltip = Component.literal("Click to turn " + (value ? "off" : "on"));
        return Component.literal(value ? "[ ON ]" : "[ OFF ]")
                .withStyle(Style.EMPTY
                        .withColor(value ? ChatFormatting.GREEN : ChatFormatting.RED)
                        .withBold(true)
                        .withClickEvent(new ClickEvent.Custom(id, Optional.empty()))
                        .withHoverEvent(new HoverEvent.ShowText(tooltip)));
    }

    private static void feedback(Component message) {
        Minecraft.getInstance().gui.getChat().addClientSystemMessage(message);
    }
}
