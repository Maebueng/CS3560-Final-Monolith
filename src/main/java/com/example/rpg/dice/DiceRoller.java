package com.example.rpg.dice;

public interface DiceRoller {
    int rollInitiative(String combatantName);

    int pickTieBreaker(String combatantName);
}