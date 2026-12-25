package com.aicraftcreator.ai;

import com.aicraftcreator.AICraftCreator;
import com.aicraftcreator.config.APIConfig;
import com.google.gson.JsonArray;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public final class AIService {
    private static final AIProvider PROVIDER = new OpenAICompatibleProvider();
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2, task -> {
        Thread thread = new Thread(task, "aicraftcreator-ai");
        thread.setDaemon(true);
        return thread;
    });
    private static final Semaphore QUEUE = new Semaphore(8);
    private static final Map<UUID, Long> NEXT_ALLOWED = new ConcurrentHashMap<>();

    /** Completes with a validated design as JSON, or fails with an AIException. */
    public static CompletableFuture<String> generate(UUID player, String idea) {
        APIConfig config;
        try {
            config = APIConfig.load();
        } catch (IOException e) {
            return CompletableFuture.failedFuture(new AIException("config"));
        }
        if (config.apiKey.isEmpty()) return CompletableFuture.failedFuture(new AIException("no_key"));
        long now = System.currentTimeMillis();
        if (now < NEXT_ALLOWED.getOrDefault(player, 0L)) {
            return CompletableFuture.failedFuture(new AIException("cooldown"));
        }
        if (!QUEUE.tryAcquire()) return CompletableFuture.failedFuture(new AIException("busy"));
        NEXT_ALLOWED.put(player, Long.MAX_VALUE); // one request per player at a time
        return CompletableFuture.supplyAsync(() -> request(config, idea), EXECUTOR)
                // hard limit: the player always gets an answer, even if the connection stalls
                .orTimeout((long) config.timeoutSeconds * config.maxAttempts + 5, TimeUnit.SECONDS)
                .whenComplete((result, error) -> {
                    QUEUE.release();
                    NEXT_ALLOWED.put(player, System.currentTimeMillis() + config.cooldownSeconds * 1000L);
                });
    }

    private static String request(APIConfig config, String idea) {
        JsonArray messages = PromptBuilder.build(idea);
        for (int attempt = 0; attempt < config.maxAttempts; attempt++) {
            AICraftCreator.LOGGER.info("AI request, attempt {}, model {}", attempt + 1, config.model);
            String content = PROVIDER.complete(config, messages);
            AICraftCreator.LOGGER.info("AI answered, {} characters", content.length());
            try {
                return AIResponseParser.parse(content).toString();
            } catch (IllegalArgumentException e) {
                AICraftCreator.LOGGER.warn("AI answer rejected: {}", e.getMessage());
                messages.add(PromptBuilder.message("assistant", content));
                messages.add(PromptBuilder.message("user", "Fix this and resend the JSON: " + e.getMessage()));
            }
        }
        throw new AIException("invalid");
    }

    private AIService() {}
}
