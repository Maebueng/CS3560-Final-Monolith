package com.example.rpg.factory;

import com.example.rpg.config.EncounterLoader;
import com.example.rpg.model.EncounterPreset;

public class HardEncounterFactory extends EncounterFactory {
    private final EncounterPreset preset;

    public HardEncounterFactory(EncounterLoader loader) {
        this.preset = loader.loadDifficulty("HARD");
    }

    @Override
    public EncounterPreset preset() {
        return preset;
    }
}