package com.example.rpg.factory;

import com.example.rpg.config.EncounterLoader;
import com.example.rpg.model.EncounterPreset;

public class MediumEncounterFactory extends EncounterFactory {
    private final EncounterPreset preset;

    public MediumEncounterFactory(EncounterLoader loader) {
        this.preset = loader.loadDifficulty("MEDIUM");
    }

    @Override
    public EncounterPreset preset() {
        return preset;
    }
}