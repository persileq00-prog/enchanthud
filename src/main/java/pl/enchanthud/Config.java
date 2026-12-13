package pl.enchanthud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("enchanthud.json");

    /** Pozycja jako ułamek wolnego miejsca na ekranie: 0 = lewo/góra, 1 = prawo/dół. */
    public float x = 0.98f;
    public float y = 0.40f;
    public float scale = 1.0f;
    public int range = 32;
    public boolean playersOnly = true;
    public boolean enabled = true;
    public boolean showDurability = true;

    public static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null) return c;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[EnchantHUD] Nie udalo sie wczytac configu: " + e);
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            System.err.println("[EnchantHUD] Nie udalo sie zapisac configu: " + e);
        }
    }
}
