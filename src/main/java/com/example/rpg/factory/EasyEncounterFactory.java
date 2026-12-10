package com.example.rpg.factory;

import com.example.rpg.config.EncounterLoader;
import com.example.rpg.model.EncounterPreset;

public class EasyEncounterFactory extends EncounterFactory {
    private final EncounterPreset preset;

    public EasyEncounterFactory(EncounterLoader loader) {
        this.preset = loader.loadDifficulty("EASY");
    }

    @Override
    public EncounterPreset preset() {
        return preset;
    }
}