package dev.aurora;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    public static String season = "autumn";   // autumn | winter | off
    public static int density = 60;           // 0..100
    public static int wind = 50;              // 0..100
    public static boolean atmosphere = true;
    public static String cape = "aurora";     // off | aurora | autumn | winter

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("aurora_seasons.json");

    private static class Data {
        String season = "autumn";
        int density = 60;
        int wind = 50;
        boolean atmosphere = true;
        String cape = "aurora";
    }

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            Data d = GSON.fromJson(Files.readString(FILE), Data.class);
            if (d == null) return;
            season = d.season; density = d.density; wind = d.wind;
            atmosphere = d.atmosphere; cape = d.cape;
        } catch (Exception ignored) {
        }
    }

    public static void save() {
        try {
            Data d = new Data();
            d.season = season; d.density = density; d.wind = wind;
            d.atmosphere = atmosphere; d.cape = cape;
            Files.writeString(FILE, GSON.toJson(d));
        } catch (Exception ignored) {
        }
    }
}
