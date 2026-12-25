package com.aicraftcreator.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Server-side only file. Deliberately not a Forge config, so it is never synced to clients. */
public class APIConfig {
    public String apiUrl = "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions";
    public String apiKey = "";
    public String model = "gemini-flash-latest";
    public int timeoutSeconds = 60;
    public int maxAttempts = 2;
    public int maxResponseBytes = 100_000;
    public int cooldownSeconds = 10;

    public static APIConfig load() throws IOException {
        Path path = FMLPaths.CONFIGDIR.get().resolve("aicraftcreator.json");
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        if (!Files.exists(path)) {
            Files.writeString(path, gson.toJson(new APIConfig()));
        }
        APIConfig config;
        try {
            config = gson.fromJson(Files.readString(path), APIConfig.class);
        } catch (RuntimeException e) {
            throw new IOException("Invalid JSON in " + path.getFileName());
        }
        if (config == null || config.apiUrl == null || config.model == null) {
            throw new IOException("Incomplete config " + path.getFileName());
        }
        String env = System.getenv("AICRAFTCREATOR_API_KEY");
        if (env != null && !env.isBlank()) config.apiKey = env;
        config.apiKey = config.apiKey == null ? "" : config.apiKey.trim();
        config.timeoutSeconds = Math.clamp(config.timeoutSeconds, 5, 180);
        config.maxAttempts = Math.clamp(config.maxAttempts, 1, 3);
        config.maxResponseBytes = Math.clamp(config.maxResponseBytes, 4_000, 1_000_000);
        config.cooldownSeconds = Math.clamp(config.cooldownSeconds, 1, 600);
        return config;
    }
}
