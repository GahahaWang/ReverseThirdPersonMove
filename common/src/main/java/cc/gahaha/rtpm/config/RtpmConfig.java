package cc.gahaha.rtpm.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 反轉設定。四個開關各自獨立，都只在正面第三人稱視角生效。
 */
public final class RtpmConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger("reverse_third_person_move");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "reverse_third_person_move.json";

    private static RtpmConfig instance;

    private boolean cameraReverseX = false;
    private boolean cameraReverseY = true;
    private boolean moveReverseX = true;
    private boolean moveReverseZ = true;

    private RtpmConfig() {
    }

    public static RtpmConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    public boolean cameraReverseX() {
        return cameraReverseX;
    }

    public boolean cameraReverseY() {
        return cameraReverseY;
    }

    public boolean moveReverseX() {
        return moveReverseX;
    }

    public boolean moveReverseZ() {
        return moveReverseZ;
    }

    public void toggle(Option option) {
        set(option, !get(option));
    }

    public void set(Option option, boolean value) {
        switch (option) {
            case CAMERA_X -> cameraReverseX = value;
            case CAMERA_Y -> cameraReverseY = value;
            case MOVE_X -> moveReverseX = value;
            case MOVE_Z -> moveReverseZ = value;
        }
        save();
    }

    public boolean get(Option option) {
        return switch (option) {
            case CAMERA_X -> cameraReverseX;
            case CAMERA_Y -> cameraReverseY;
            case MOVE_X -> moveReverseX;
            case MOVE_Z -> moveReverseZ;
        };
    }

    private static Path path() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve(FILE_NAME);
    }

    private static RtpmConfig load() {
        RtpmConfig config = new RtpmConfig();
        Path path = path();
        if (!Files.isRegularFile(path)) {
            return config;
        }
        try (Reader reader = Files.newBufferedReader(path)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            config.cameraReverseX = readBoolean(json, Option.CAMERA_X.id(), config.cameraReverseX);
            config.cameraReverseY = readBoolean(json, Option.CAMERA_Y.id(), config.cameraReverseY);
            config.moveReverseX = readBoolean(json, Option.MOVE_X.id(), config.moveReverseX);
            config.moveReverseZ = readBoolean(json, Option.MOVE_Z.id(), config.moveReverseZ);
        } catch (IOException | RuntimeException e) {
            LOGGER.error("Failed to read {}, falling back to defaults", path, e);
        }
        return config;
    }

    private static boolean readBoolean(JsonObject json, String key, boolean fallback) {
        return json.has(key) ? json.get(key).getAsBoolean() : fallback;
    }

    private void save() {
        Path path = path();
        JsonObject json = new JsonObject();
        for (Option option : Option.values()) {
            json.addProperty(option.id(), get(option));
        }
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(json, writer);
            }
        } catch (IOException e) {
            LOGGER.error("Failed to write {}", path, e);
        }
    }

    public enum Option {
        MOVE_Z("move_z", "moveZ", "Forward / backward (W / S)"),
        MOVE_X("move_x", "moveX", "Strafing (A / D)"),
        CAMERA_Y("camera_y", "cameraY", "Vertical mouse look (pitch)"),
        CAMERA_X("camera_x", "cameraX", "Horizontal mouse look (yaw)");

        private final String id;
        private final String label;
        private final String description;

        Option(String id, String label, String description) {
            this.id = id;
            this.label = label;
            this.description = description;
        }

        /** 檔案的鍵名，同時也是點擊事件用的 Identifier 路徑 */
        public String id() {
            return id;
        }

        public String label() {
            return label;
        }

        public String description() {
            return description;
        }

        public static Option byId(String id) {
            for (Option option : values()) {
                if (option.id.equals(id)) {
                    return option;
                }
            }
            return null;
        }
    }
}
