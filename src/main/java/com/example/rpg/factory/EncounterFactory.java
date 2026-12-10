package com.example.rpg.factory;

import com.example.rpg.model.Combatant;
import com.example.rpg.model.CombatantSpec;
import com.example.rpg.model.EncounterPreset;

import java.util.List;

public abstract class EncounterFactory {
    // Factory Method
    public Combatant createCombatant(CombatantSpec spec) {
        return new Combatant(
                spec.name(),
                spec.partyMember(),
                spec.boss(),
                spec.maxHP(),
                spec.maxMP(),
                spec.baseATK(),
                spec.baseMAG(),
                spec.potions()
        );
    }

    // Abstract Factory methods
    public abstract EncounterPreset preset();

    public List<Combatant> createParty() {
        return preset().party().stream().map(this::createCombatant).toList();
    }

    public List<Combatant> createEnemies() {
        return preset().enemies().stream().map(this::createCombatant).toList();
    }
}