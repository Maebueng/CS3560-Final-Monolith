package com.example.rpg.config;

import com.example.rpg.model.EncounterPreset;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public class EncounterLoader {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private final String resourcePath;

    public EncounterLoader() {
        this("/encounters.json");
    }

    public EncounterLoader(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    public Map<String, EncounterPreset> loadAll() {
        try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalStateException("Resource not found: " + resourcePath);
            }
            return MAPPER.readValue(is, new TypeReference<>() {});
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load encounters from " + resourcePath, e);
        }
    }

    public EncounterPreset loadDifficulty(String difficulty) {
        String key = difficulty.trim().toUpperCase();
        EncounterPreset preset = loadAll().get(key);
        if (preset == null) {
            throw new IllegalArgumentException("Unknown difficulty preset: " + difficulty);
        }
        return preset;
    }
}