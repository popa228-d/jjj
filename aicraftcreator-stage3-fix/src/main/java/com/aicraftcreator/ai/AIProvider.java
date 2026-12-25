package com.aicraftcreator.ai;

import com.aicraftcreator.config.APIConfig;
import com.google.gson.JsonArray;

public interface AIProvider {
    /** Blocking call. Never run it on the game thread. */
    String complete(APIConfig config, JsonArray messages);
}
