package info.xcharlottex.playerkeystrokes.mod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saved in config/player-keystrokes.json */
final class KeystrokesConfig {

    static final String[] CORNERS = {"Top left", "Top right", "Bottom left", "Bottom right"};

    boolean enabled = true;
    int corner = 0;
    boolean showCps = true;
    boolean showSpace = true;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("player-keystrokes.json");
    }

    static KeystrokesConfig load() {
        try {
            Path file = file();
            if (Files.exists(file)) {
                KeystrokesConfig config = GSON.fromJson(Files.readString(file), KeystrokesConfig.class);
                if (config != null) return config;
            }
        } catch (IOException | RuntimeException ignored) {
            // a broken file just goes back to the defaults
        }
        KeystrokesConfig fresh = new KeystrokesConfig();
        fresh.save();
        return fresh;
    }

    void save() {
        try {
            Files.writeString(file(), GSON.toJson(this));
        } catch (IOException ignored) {
        }
    }
}
