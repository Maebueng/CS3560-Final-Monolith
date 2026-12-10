package com.example.rpg.initiative;

import com.example.rpg.dice.DiceRoller;
import com.example.rpg.model.Combatant;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class InitiativeSorter {
    public record InitiativeEntry(Combatant combatant, int roll, int tieBreaker) {}

    public List<InitiativeEntry> rollAndSort(List<Combatant> combatants, DiceRoller roller) {
        List<InitiativeEntry> entries = new ArrayList<>();
        for (Combatant c : combatants) {
            if (!c.isAlive()) {
                continue;
            }
            int roll = roller.rollInitiative(c.getName());
            int tie = roller.pickTieBreaker(c.getName());
            entries.add(new InitiativeEntry(c, roll, tie));
        }

        entries.sort(Comparator
                .comparingInt(InitiativeEntry::roll).reversed()
                .thenComparing(Comparator.comparingInt(InitiativeEntry::tieBreaker).reversed())
                .thenComparing(e -> e.combatant().getName()));

        return entries;
    }
}