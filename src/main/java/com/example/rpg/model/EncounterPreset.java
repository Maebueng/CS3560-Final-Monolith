package com.example.rpg.model;

import java.util.List;

public record EncounterPreset(
        String difficulty,
        List<CombatantSpec> party,
        List<CombatantSpec> enemies
){}
