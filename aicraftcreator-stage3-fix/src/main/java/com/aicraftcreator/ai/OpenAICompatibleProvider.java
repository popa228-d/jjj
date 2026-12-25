package com.aicraftcreator.ai;

import com.aicraftcreator.config.APIConfig;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class OpenAICompatibleProvider implements AIProvider {
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

    @Override
    public String complete(APIConfig config, JsonArray messages) {
        JsonObject body = new JsonObject();
        body.addProperty("model", config.model);
        body.add("messages", messages);
        JsonObject format = new JsonObject();
        format.addProperty("type", "json_object");
        body.add("response_format", format);
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(config.apiUrl))
                    .timeout(Duration.ofSeconds(config.timeoutSeconds))
                    .header("Authorization", "Bearer " + config.apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                    .build();
            HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
            try (InputStream in = response.body()) {
                int status = response.statusCode();
                com.aicraftcreator.AICraftCreator.LOGGER.info("AI HTTP status {}", status);
                if (status == 401 || status == 403) throw new AIException("auth");
                if (status == 404) throw new AIException("model");
                if (status == 429) throw new AIException("limit");
                if (status != 200) throw new AIException("http");
                byte[] bytes = in.readNBytes(config.maxResponseBytes + 1);
                if (bytes.length > config.maxResponseBytes) throw new AIException("too_big");
                return JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)).getAsJsonObject()
                        .getAsJsonArray("choices").get(0).getAsJsonObject()
                        .getAsJsonObject("message").get("content").getAsString();
            }
        } catch (AIException e) {
            throw e;
        } catch (IOException e) {
            com.aicraftcreator.AICraftCreator.LOGGER.warn("AI connection failed: {}", e.toString());
            throw new AIException("network");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AIException("network");
        } catch (RuntimeException e) {
            throw new AIException("invalid");
        }
    }
}
