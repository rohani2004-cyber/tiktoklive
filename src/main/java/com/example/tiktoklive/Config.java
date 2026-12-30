package com.example.tiktoklive;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.neoforged.fml.loading.FMLPaths;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Config {
    public String url = "ws://localhost:21213/";
    public int maxRepeat = 20;
    // Placeholder: {user} {nickname} {gift} {count}
    public Map<String, List<String>> gifts = new LinkedHashMap<>();
    public List<String> defaultGift = List.of("give @s minecraft:bread 1");
    public List<String> follow = List.of("give @s minecraft:golden_apple 1");

    private static Config defaults() {
        Config c = new Config();
        c.gifts.put("rose", List.of(mob("zombie")));
        c.gifts.put("tiktok", List.of(mob("skeleton")));
        c.gifts.put("gg", List.of("give @s minecraft:diamond 1"));
        c.gifts.put("finger heart", List.of("effect give @s minecraft:regeneration 10 1"));
        c.gifts.put("doughnut", List.of(mob("creeper")));
        c.gifts.put("galaxy", List.of(mob("wither")));
        return c;
    }

    private static String mob(String type) {
        return "summon minecraft:" + type + " ~3 ~ ~3 {CustomName:'\"{user}\"',CustomNameVisible:1b}";
    }

    public static Config load() {
        Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
        Path file = FMLPaths.CONFIGDIR.get().resolve("tiktoklive.json");
        try {
            if (Files.notExists(file)) {
                Files.writeString(file, gson.toJson(defaults()), StandardCharsets.UTF_8);
            }
            Config c = gson.fromJson(Files.readString(file, StandardCharsets.UTF_8), Config.class);
            return c != null ? c : defaults();
        } catch (IOException | RuntimeException e) {
            System.err.println("[TikTok] Config rusak, memakai bawaan: " + e.getMessage());
            return defaults();
        }
    }
}
