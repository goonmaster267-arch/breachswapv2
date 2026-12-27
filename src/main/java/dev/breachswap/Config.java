package dev.breachswap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    public boolean enabled = true, sound = true, animations = true;
    public int durationMs = 1000;
    /** Show on the swing instead of waiting for the server's damage event. */
    public boolean instant = true;
    /** Text centre as a fraction of the screen size. */
    public float posX = 0.5f, posY = 0.65f;
    public int color = 0;
    public int requiredCharge = 0;
    public String message = "Breach Swap Successful";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("breachswap.json");
    private static Config instance = new Config();

    public static Config get() { return instance; }

    static void load() {
        try {
            if (Files.exists(FILE)) {
                Config read = GSON.fromJson(Files.readString(FILE), Config.class);
                if (read != null) instance = read;
            } else save();
        } catch (Exception e) {
            System.err.println("[breachswap] Could not load config: " + e);
        }
    }

    static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (Exception e) {
            System.err.println("[breachswap] Could not save config: " + e);
        }
    }
}
